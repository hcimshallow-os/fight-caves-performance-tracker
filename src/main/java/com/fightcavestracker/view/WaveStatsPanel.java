package com.fightcavestracker.view;

import com.fightcavestracker.FightCavesTrackerConfig;
import com.fightcavestracker.model.Wave;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.ui.ColorScheme;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@Slf4j
@Getter
@Setter
public class WaveStatsPanel extends JPanel {
    private Wave wave;

    private JLabel waveNumber;
    private JLabel duration;
    private JLabel idleTicks;
    private JPanel textPanel;

    private FightCavesTrackerConfig config;

    private static final Border normalBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 4, 0, ColorScheme.DARK_GRAY_COLOR),
            new EmptyBorder(4, 6, 4, 6));

    private static final Border hoverBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 4, 0, ColorScheme.DARK_GRAY_COLOR),
            BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ColorScheme.DARKER_GRAY_HOVER_COLOR),
                    new EmptyBorder(3, 5, 3, 5)));

    public WaveStatsPanel(FightCavesTrackerConfig config, Wave wave) {
        this.config = config;

        this.wave = wave;

        setLayout(new BorderLayout(5, 5));
        setBackground(ColorScheme.DARKER_GRAY_COLOR);
        setBorder(normalBorder);

        JPanel wavePanel = new JPanel();
        wavePanel.setLayout(new BoxLayout(wavePanel, BoxLayout.Y_AXIS));
        wavePanel.setBackground(null);

        JPanel wavePanelTop = new JPanel();
        wavePanelTop.setLayout(new BoxLayout(wavePanelTop, BoxLayout.Y_AXIS));
        wavePanelTop.setBackground(null);

        JPanel waveNumberLine = new JPanel();
        waveNumberLine.setLayout(new BorderLayout());
        waveNumberLine.setBackground(null);

        waveNumber = new JLabel();

        if (wave.isSplit()) {
            waveNumber.setText(
                    "Wave " + wave.getId() + " - "
                            + TimeFormatting.getSplitTime(wave)
                            + (config.showTargetSplitTimes()
                            ? com.fightcavestracker.model.WaveSplit.GoalDifference(wave)
                            : "")
            );
        } else {
            waveNumber.setText("Wave " + wave.getId());
        }

        waveNumber.setHorizontalAlignment(SwingConstants.CENTER);
        waveNumber.setForeground(Color.WHITE);
        waveNumberLine.add(waveNumber);

        JPanel wavePanelBottom = new JPanel();
        wavePanelBottom.setLayout(new BoxLayout(wavePanelBottom, BoxLayout.X_AXIS));
        wavePanelBottom.setBackground(null);

        textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(null);

        JPanel durationLine = new JPanel();
        durationLine.setLayout(new BorderLayout());
        durationLine.setBackground(null);

        duration = new JLabel();
        duration.setText("Time: 00:00");
        duration.setForeground(Color.WHITE);
        durationLine.add(duration, BorderLayout.WEST);

        JPanel idleTicksLine = new JPanel();
        idleTicksLine.setLayout(new BorderLayout());
        idleTicksLine.setBackground(null);

        idleTicks = new JLabel();
        idleTicks.setText("Idle Ticks: 0");
        idleTicks.setForeground(Color.WHITE);
        idleTicksLine.add(idleTicks, BorderLayout.WEST);

        textPanel.add(durationLine);

        if (config.showIdleTicksInSidePanel())
            textPanel.add(idleTicksLine);

        wavePanelTop.add(waveNumberLine);
        wavePanelBottom.add(textPanel);

        wavePanel.add(wavePanelTop, BorderLayout.NORTH);
        wavePanel.add(wavePanelBottom, BorderLayout.SOUTH);

        add(wavePanel, BorderLayout.NORTH);
    }

    public void update() {
        switch (this.getWave().getState()) {
            case FINISHED:
            case STARTED:
                this.getWaveNumber().setForeground(Color.WHITE);
                break;
            case SUCCESS:
                this.getWaveNumber().setForeground(Color.GREEN);
                break;
            case FAILED:
                this.getWaveNumber().setForeground(Color.RED);
                break;
        }

        this.duration.setText("Time: " + TimeFormatting.getCurrentWaveTime(wave));
        this.idleTicks.setText("Idle Ticks: " + this.wave.getIdleTicks());
    }
}
