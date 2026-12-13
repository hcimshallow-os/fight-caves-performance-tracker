package com.fightcavestracker;

import com.fightcavestracker.model.Wave;
import com.fightcavestracker.view.*;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

import javax.inject.Inject;
import javax.swing.*;
import java.awt.*;

@Getter(AccessLevel.PACKAGE)
public class FightCavesTrackerPanel extends PluginPanel {
	private WaveStatsPanel waveStatsPanel;
	private final JLabel runSummary = new JLabel();

	private final TitlePanel titlePanel = new TitlePanel();
	private final WaveSplitsPanel waveSplitsPanel = new WaveSplitsPanel();
	private final WaveListPanel waveListPanel = new WaveListPanel();
	private final WaveListContainer waveListContainer = new WaveListContainer(waveListPanel);

	private final FightCavesTrackerPlugin plugin;
	private final FightCavesTrackerConfig config;

	@Inject
	private FightCavesTrackerPanel(FightCavesTrackerPlugin plugin, FightCavesTrackerConfig config) {
		this.plugin = plugin;
		this.config = config;

		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel headerPanel = new JPanel(new BorderLayout());
		headerPanel.setBackground(ColorScheme.DARKER_GRAY_COLOR);

		runSummary.setForeground(Color.WHITE);
		runSummary.setBorder(
				BorderFactory.createEmptyBorder(8, 8, 8, 8));
		runSummary.setText("<html>Waiting for Fight Caves...</html>");

		headerPanel.add(this.titlePanel, BorderLayout.NORTH);
		headerPanel.add(runSummary, BorderLayout.CENTER);

		add(headerPanel, BorderLayout.NORTH, 0);
		add(this.waveSplitsPanel, BorderLayout.CENTER, 1);
		add(this.waveListContainer, BorderLayout.SOUTH, 2);

		waveSplitsPanel.setWaves(this.plugin.getWaves());
	}

	void AddWave(Wave wave) {
		SwingUtilities.invokeLater(() ->
		{
			waveStatsPanel = new WaveStatsPanel(config, wave);
			waveListPanel.add(waveStatsPanel, 0);

			updateUI();
		});
	}

	void UpdateWave() {
		Wave currentWave = plugin.getCurrentWave();

		if (currentWave == null)
			return;

		int totalIdleTicks = plugin.getWaves().stream()
				.mapToInt(Wave::getIdleTicks)
				.sum();

		String summary = String.format(
				java.util.Locale.ROOT,
				"<html>" +
						"<b>Current Run</b><br><br>" +
						"Wave: %d / 63<br>" +
						"Elapsed time: %s<br>" +
						"Wave idle ticks: %d<br>" +
						"Total idle ticks: %d<br>" +
						"Total idle time: %.1fs" +
						"</html>",
				currentWave.getId(),
				TimeFormatting.getCurrentTotalTime(currentWave),
				currentWave.getIdleTicks(),
				totalIdleTicks,
				totalIdleTicks * 0.6
		);

		SwingUtilities.invokeLater(() -> {
			runSummary.setText(summary);

			if (waveStatsPanel != null)
				waveStatsPanel.update();
		});
	}

	public void ClearWaves() {
		waveListPanel.removeAll();
		waveListPanel.validate();
		waveListPanel.repaint();
	}
}
