package com.fightcavestracker;

import com.fightcavestracker.view.TimeFormatting;
import net.runelite.client.ui.overlay.infobox.InfoBox;

import java.awt.*;
import java.awt.image.BufferedImage;

public class FightCavesTrackerTimer extends InfoBox {
  private final FightCavesTrackerPlugin plugin;

  public FightCavesTrackerTimer(BufferedImage image, FightCavesTrackerPlugin plugin) {
    super(image, plugin);

    this.plugin = plugin;
  }

  @Override
  public String getText() {
    return getTime();
  }

  @Override
  public String getTooltip() {
    return "Elapsed time: " + getTime();
  }

  @Override
  public Color getTextColor() {
    return Color.WHITE;
  }

  private String getTime() {
    return TimeFormatting.formatTicksShort(plugin.getRunDuration());
  }
}
