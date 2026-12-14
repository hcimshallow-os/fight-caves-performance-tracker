package com.fightcavestracker.controller;

import com.fightcavestracker.FightCavesTrackerConfig;
import com.fightcavestracker.FightCavesTrackerPlugin;
import com.fightcavestracker.events.WaveFinishedEvent;
import com.fightcavestracker.events.WaveStartedEvent;
import com.fightcavestracker.model.Location;
import com.fightcavestracker.model.Wave;
import com.fightcavestracker.model.WaveState;
import com.fightcavestracker.view.TimeFormatting;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Filepath;

import javax.inject.Inject;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.concurrent.ScheduledExecutorService;

@Slf4j
public class WaveHandler {
  @Getter
  private Wave wave;

  @Getter
  @Setter
  private Location location;

  @Getter
  private final ArrayList<Wave> waves;

  @Inject
  private Client client;

  @Inject
  private ScheduledExecutorService executor;

  @Inject
  private EventBus eventBus;

  private final FightCavesTrackerPlugin plugin;
  private final FightCavesTrackerConfig config;

  @Inject
  protected WaveHandler(FightCavesTrackerPlugin plugin, FightCavesTrackerConfig config) {
    this.plugin = plugin;
    this.config = config;
    this.wave = null;
    this.waves = new ArrayList<>();
  }

  @Subscribe
  protected void onGameTick(GameTick e) {
    if (!this.plugin.isInFightCaves() || this.wave == null)
      return;

    if (this.wave.getState() != WaveState.STARTED)
      return;

    if (this.plugin.getTimerState() == TimerHandler.TimerState.RUNNING)
      this.wave.setDuration(this.wave.getDuration() + 1);

  }

  @Subscribe(priority = 1)
  protected void onWaveStartedEvent(WaveStartedEvent e) {
    if (!this.plugin.isInFightCaves()) {
      return;
    }

    setLocation(Location.FIGHT_CAVES);

    this.wave = e.getWave();
    if (this.wave.getId() == 1)
      waves.clear();
    this.waves.add(this.wave);
  }

  @Subscribe(priority = 1)
  protected void onWaveFinishedEvent(WaveFinishedEvent e) {
    if (this.wave == null) {
      return;
    }
    this.wave.setState(e.getState());
  }

  public void WriteWaves() {
    Player player = client.getLocalPlayer();
    if (player == null)
      return;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH-mm-ss");
    String time = formatter.format(LocalDateTime.now());

    if (config.saveWaveTimes()) {
      switch (config.splitsFileType()) {
        case TEXT:
          toFile(player.getName(), fileName(time, false), formatRunStatistics(waves));
          break;
        case CSV:
          toFile(player.getName(), fileName(time, false), toCSV(false));
          break;
      }
    }

    if (config.saveSplitTimes()) {
      switch (config.splitsFileType()) {
        case TEXT:
          toFile(player.getName(), fileName(time, true), toText(true));
          break;
        case CSV:
          toFile(player.getName(), fileName(time, true), toCSV(true));
          break;
      }
    }
  }

  private void toFile(String username, String filename, String contents) {
    executor.execute(() -> {
      try {
        Filepath directory = plugin.getRunDataDirectory()
                .joinSegment(username)
                .joinSegment("fight-caves");

        directory.createDirectories();

        directory.joinSegment(filename).write(contents);
      } catch (IOException | IllegalArgumentException ex) {
        log.warn("Unable to save Fight Caves statistics", ex);
      }
    });
  }
  public static String formatRunStatistics(java.util.List<Wave> waves) {
    if (waves == null || waves.isEmpty()) {
      return "No Fight Caves run recorded.";
    }

    StringBuilder output = new StringBuilder();
    int totalIdleTicks = 0;

    for (Wave wave : waves) {
      totalIdleTicks += wave.getIdleTicks();

      output.append("Wave ").append(wave.getId())
              .append(" | Time: ")
              .append(TimeFormatting.formatTicks(wave.getDuration()))
              .append(" | Idle ticks: ")
              .append(wave.getIdleTicks())
              .append("\n");
    }

    Wave lastWave = waves.get(waves.size() - 1);

    output.append("\nTotal Time: ")
            .append(TimeFormatting.getCurrentTotalTime(lastWave))
            .append("\nRun Status: ")
            .append(lastWave.getState())
            .append("\nTotal Idle Ticks: ")
            .append(totalIdleTicks)
            .append("\nTotal Idle Time: ")
            .append(String.format(java.util.Locale.ROOT,
                    "%.1fs", totalIdleTicks * 0.6));

    return output.toString();
  }

  private String toText(boolean splitWaves) {
    StringBuilder text = new StringBuilder();
    ArrayList<Wave> waves = this.getWaves();

    if (splitWaves) {
      Wave prev = null;
      for (Wave wave : waves) {
        if (!wave.isSplit())
          continue;

        text.append("Wave: ").append(wave.getId())
            .append(", ")
            .append("Split: ").append(TimeFormatting.getSplitTime(wave))
            .append(" ")
            .append("(+").append(TimeFormatting.getSplitDelta(wave, prev)).append(")")
            .append("\n");

        prev = wave;
      }
    } else {
      for (Wave wave : waves) {
        text.append("Wave: ").append(wave.getId())
            .append(", ")
            .append("Split: ").append(TimeFormatting.getSplitTime(wave))
            .append("\n");
      }
    }

    if (waves.isEmpty()) {
      text.append("Duration (Not Started): N/a");
      return text.toString();
    }

    String duration = TimeFormatting.getCurrentTotalTime(wave);
    switch (wave.getState()) {
      case FINISHED:
      case STARTED:
        text.append("Duration (Unfinished): ").append(duration);
        break;
      case SUCCESS:
        text.append("Duration (Success): ").append(duration);
        break;
      case FAILED:
        text.append("Duration (Failed): ").append(duration);
        break;
    }

    return text.toString();
  }

  private String toCSV(boolean splitWaves) {
    StringBuilder csv = new StringBuilder();

    if (splitWaves) {
      csv.append("wave,split,time,delta,idle\n");

      Wave prev = null;
      for (Wave wave : waves) {
        if (!wave.isSplit())
          continue;

        csv.append(wave.getId())
            .append(",")
            .append(TimeFormatting.getSplitTime(wave))
            .append(",")
            .append(TimeFormatting.getCurrentWaveTime(wave))
            .append(",")
            .append(TimeFormatting.getSplitDelta(wave, prev))
            .append(",")
            .append(wave.getIdleTicks())
            .append("\n");

        prev = wave;
      }
    } else {
      csv.append("wave,split,time,idle\n");

      for (Wave wave : waves) {
        csv.append(wave.getId())
            .append(",")
            .append(TimeFormatting.getSplitTime(wave))
            .append(",")
            .append(TimeFormatting.getCurrentWaveTime(wave))
            .append(",")
            .append(wave.getIdleTicks())
            .append("\n");
      }
    }

    return csv.toString();
  }

  private String fileName(String time, boolean splitWaves) {
    String wavesText = (splitWaves ? "Splits" : "Full") + getExtension();

    switch (wave.getState()) {
      case SUCCESS:
        return time + " Successful KC on Wave " + wave.getId() + ", " + wavesText;
      case FAILED:
      default:
        return time + " Failed KC on Wave " + wave.getId() + ", " + wavesText;
    }
  }

  private String getExtension() {
    switch (config.splitsFileType()) {
      case CSV:
        return ".csv";
      default:
      case TEXT:
        return ".txt";
    }
  }
}
