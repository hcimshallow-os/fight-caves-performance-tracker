package com.fightcavestracker.model;

import com.google.common.collect.ImmutableSet;
import lombok.Getter;
import lombok.Setter;
import net.runelite.api.Constants;

import java.time.Duration;
import java.util.Set;

@Getter
@Setter
public class Wave {
  private final int id;
  private final long start;
  private long duration;
  private int idleTicks;
  private WaveState state;
  private Location location;

  private static final Set<Integer> FIGHT_CAVE_SPLIT_WAVES = ImmutableSet.of(
      7, 15, 31, 46, 53, 61, 62, 63
  );

  public Wave(int id, long start) {
    this.id = id;
    this.start = start;
    this.duration = 0;
    this.idleTicks = 0;
    this.state = WaveState.STARTED;
  }

  public boolean isSplit() {
    return FIGHT_CAVE_SPLIT_WAVES.contains(this.getId());
  }

  public Duration start() {
    return Duration.ofMillis(this.start * Constants.GAME_TICK_LENGTH);
  }
}
