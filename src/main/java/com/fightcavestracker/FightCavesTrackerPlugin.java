package com.fightcavestracker;

import com.google.inject.Provides;
import com.fightcavestracker.controller.ChatHandler;
import com.fightcavestracker.controller.TickLossHandler;
import com.fightcavestracker.controller.TimerHandler;
import com.fightcavestracker.controller.WaveHandler;
import com.fightcavestracker.events.*;
import com.fightcavestracker.model.Wave;
import com.fightcavestracker.model.WaveSplit;
import com.fightcavestracker.model.WaveState;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.Filepath;
import java.io.IOException;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.GameState;

import javax.inject.Inject;
import java.util.ArrayList;

import static net.runelite.api.gameval.ItemID.TZHAAR_CAPE_FIRE;

@PluginDescriptor(
        name = "Fight Caves Performance Tracker",
        internalName = "fight-caves-performance-tracker",
        legacyDataDirectory = "fight-caves-tracker",
        description = "Track idle ticks, wave splits and speedrun performance in the Fight Caves.",
        tags = {"combat", "fight caves", "speedrun", "idle ticks"}
)
@Slf4j
public class FightCavesTrackerPlugin extends Plugin {
  private static final int FIGHT_CAVES_REGION_ID = 9551;
  private int outsideFightCavesTicks = 0;
  private boolean refreshNavAfterLoad = false;

  @Getter(AccessLevel.PACKAGE)
  private FightCavesTrackerPanel panel;

  @Getter(AccessLevel.PACKAGE)
  private NavigationButton navButton;

  @Inject
  private ChatHandler chatHandler;

  @Inject
  private TimerHandler timerHandler;

  @Inject
  private WaveHandler waveHandler;

  @Inject
  private TickLossHandler tickLossHandler;

  @Inject
  private Client client;

  @Inject
  private EventBus eventBus;

  @Inject
  private ClientToolbar clientToolbar;

  @Inject
  private ItemManager itemManager;

  @Inject
  private InfoBoxManager infoBoxManager;

  @Inject
  private OverlayManager overlayManager;

  @Inject
  private FightCavesTrackerOverlay overlay;

  @Inject
  private FightCavesTrackerConfig config;

  @Provides
  FightCavesTrackerConfig getConfig(ConfigManager configManager) {
    return configManager.getConfig(FightCavesTrackerConfig.class);
  }

  @Override
  protected void startUp() {
    panel = injector.getInstance(FightCavesTrackerPanel.class);
    navButton = NavigationButton.builder()
            .tooltip("Fight Caves Performance Tracker")
        .icon(ImageUtil.loadImageResource(getClass(), "/fight-caves-tzkih.png"))
        .priority(6)
        .panel(panel)
        .build();

    if (isInFightCaves() || !config.hide())
      clientToolbar.addNavigation(navButton);

    if (config.splitsOverlay())
      overlayManager.add(overlay);

    WaveSplit.UpdateTargetSplits(this.config);

    eventBus.register(waveHandler);
    eventBus.register(timerHandler);
    eventBus.register(chatHandler);
    eventBus.register(tickLossHandler);

    eventBus.register(TimerStartedEvent.class);
    eventBus.register(TimerPausedEvent.class);
    eventBus.register(TimerStoppedEvent.class);
  }

  @Override
  protected void shutDown() {
    removeTimer();
    overlayManager.remove(overlay);
    clientToolbar.removeNavigation(navButton);

    eventBus.unregister(TimerStartedEvent.class);
    eventBus.unregister(TimerPausedEvent.class);
    eventBus.unregister(TimerStoppedEvent.class);

    eventBus.unregister(tickLossHandler);
    eventBus.unregister(chatHandler);
    eventBus.unregister(timerHandler);
    eventBus.unregister(waveHandler);
  }

  @Subscribe
  public void onConfigChanged(ConfigChanged event) {
    if (!event.getGroup().equals(this.config.GROUP))
      return;

    switch (event.getKey()) {
      case "hide":
        resetNav();
        break;
      case "showFightCavesTimer":
        createTimer();
        break;
      case "splitsOverlay":
        if (config.splitsOverlay()) {
          overlayManager.add(overlay);
        } else {
          overlayManager.remove(overlay);
        }
    }

    WaveSplit.UpdateTargetSplits(this.config);
  }

  @Subscribe
  public void onGameStateChanged(GameStateChanged gameStateChanged) {
    switch (gameStateChanged.getGameState()) {
      case LOADING:
        outsideFightCavesTicks = 0;
        refreshNavAfterLoad = true;
        break;
      case LOGIN_SCREEN:
      case HOPPING:
        if (timerHandler.getState() == TimerHandler.TimerState.RUNNING)
          eventBus.post(new TimerPausedEvent());
        break;
    }
  }

  @Subscribe
  protected void onGameTick(GameTick e) {
    if (client.getGameState() != GameState.LOGGED_IN
            || client.getLocalPlayer() == null) {
      return;
    }

    if (refreshNavAfterLoad) {
      resetNav();
      refreshNavAfterLoad = false;
    }

    if (isInFightCaves()) {
      outsideFightCavesTicks = 0;
      this.panel.UpdateWave();
      return;
    }

    if (timerHandler.getState()
            != TimerHandler.TimerState.RUNNING) {
      outsideFightCavesTicks = 0;
      return;
    }

    outsideFightCavesTicks++;

    if (outsideFightCavesTicks >= 2) {
      outsideFightCavesTicks = 0;

      log.info(
              "Fight Caves exit confirmed. Wave: {}, Duration: {} ticks",
              getCurrentWave() == null
                      ? -1 : getCurrentWave().getId(),
              getRunDuration()
      );

      eventBus.post(new TimerStoppedEvent());
      eventBus.post(new RunCompletedEvent(WaveState.FAILED));
      resetNav();
    }
  }

  @Subscribe
  protected void onWaveStartedEvent(WaveStartedEvent e) {
    Wave wave = e.getWave();
    if (wave.getId() == 1)
      this.panel.ClearWaves();
    this.panel.AddWave(wave);
  }

  @Subscribe
  protected void onWaveFinishedEvent(WaveFinishedEvent e) {
    this.panel.UpdateWave();
  }

  @Subscribe
  protected void onRunCompletedEvent(RunCompletedEvent e) {
    Wave wave = getCurrentWave();

    if (wave == null) {
      return;
    }

    wave.setState(e.getState());

    // Set the duration on successful runs to the final time.
    // This is mainly for fight caves which has a variable start time.
    if (e.getDuration() > 0) {
      wave.setDuration(e.getDuration() - wave.getStart());
    }

    this.panel.UpdateWave();
    this.waveHandler.WriteWaves();
  }

  @Subscribe
  protected void onTimerStartedEvent(TimerStartedEvent e) {
    createTimer();
  }

  @Subscribe
  protected void onTimerStoppedEvent(TimerStoppedEvent e) {
    removeTimer();
    overlay.reset();
  }

  private void resetNav() {
    if (isInFightCaves() || !config.hide())
      clientToolbar.addNavigation(navButton);
    else
      clientToolbar.removeNavigation(navButton);
  }

  private void createTimer() {
    removeTimer();

    if (config.showFightCavesTimer() && isInFightCaves()) {
      infoBoxManager.addInfoBox(
              new FightCavesTrackerTimer(
                      itemManager.getImage(TZHAAR_CAPE_FIRE), this));
    }
  }

  private void removeTimer() {
    infoBoxManager.removeIf(FightCavesTrackerTimer.class::isInstance);
  }

  public Wave getCurrentWave() {
    return waveHandler.getWave();
  }

  public ArrayList<Wave> getWaves() {
    return waveHandler.getWaves();
  }

  public TimerHandler.TimerState getTimerState() {
    return timerHandler.getState();
  }

  public Filepath getRunDataDirectory() throws IOException {
    return getPluginDirectory();
  }

  public long getRunDuration() {
    return timerHandler.getDuration();
  }

  public boolean isInFightCaves() {
    Player player = client.getLocalPlayer();

    if (player == null) {
      return false;
    }

    WorldPoint location = WorldPoint.fromLocalInstance(
            client, player.getLocalLocation());

    return location.getRegionID() == FIGHT_CAVES_REGION_ID;
  }
}