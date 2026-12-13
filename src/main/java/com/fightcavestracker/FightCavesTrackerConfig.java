package com.fightcavestracker;

import com.fightcavestracker.controller.TimerHandler;
import lombok.AllArgsConstructor;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(FightCavesTrackerConfig.GROUP)
public interface FightCavesTrackerConfig extends Config {
	String GROUP = "FightCavesPerformanceTracker";

	@ConfigSection(
			name = "Overlays",
			description = "Overlays Section",
			position = 0,
			closedByDefault = true
	)
	String overlays = "overlays";

	@ConfigItem(
			position = 0,
			keyName = "splitsOverlay",
			name = "Splits Overlay",
			description = "Displays an overlay with the wave number and splits/predicted time.",
			section = overlays
	)
	default boolean splitsOverlay() {
		return false;
	}

	@ConfigItem(
			position = 1,
			keyName = "showInfernoTimer",
			hidden = true,
			name = "Inferno Timer",
			description = "Display elapsed time in the Inferno",
			section = overlays
	)
	default boolean showInfernoTimer() {
		return false;
	}

	@ConfigItem(
			position = 2,
			keyName = "showFightCavesTimer",
			name = "Fight Caves Timer",
			description = "Display elapsed time in the Fight Caves",
			section = overlays
	)
	default boolean showFightCavesTimer() {
		return true;
	}

	@ConfigItem(
			keyName = "tzhaarDuration",
			name = "",
			description = "",
			section = overlays,
			hidden = true
	)
	long tzhaarDuration();

	@ConfigItem(
			keyName = "tzhaarDuration",
			name = "",
			description = "",
			section = overlays
	)
	void tzhaarDuration(long tzhaarDuration);

	@ConfigItem(
			keyName = "tzhaarTimerState",
			name = "",
			description = "",
			section = overlays,
			hidden = true
	)
	TimerHandler.TimerState tzhaarTimerState();

	@ConfigItem(
			keyName = "tzhaarTimerState",
			name = "",
			description = "",
			section = overlays
	)
	void tzhaarTimerState(TimerHandler.TimerState tzhaarTimerState);

	@ConfigSection(
			name = "Wave and Split Times",
			description = "Wave and Split Times Section",
			position = 1,
			closedByDefault = true
	)
	String waveAndSplitTimes = "waveAndSplitTimes";

	@ConfigItem(
			position = 0,
			keyName = "showWaveTimes",
			name = "Wave Times",
			description = "Displays a chat message of the time taken to complete the previous wave",
			section = waveAndSplitTimes
	)
	default boolean waveTimes() {
		return false;
	}

	@ConfigItem(
			position = 1,
			keyName = "showSplitTimes",
			name = "Split Times",
			description = "Displays a chat message of the total time taken to reach the current wave",
			section = waveAndSplitTimes
	)
	default boolean splitTimes() {
		return true;
	}

	@ConfigItem(
			position = 2,
			keyName = "predictedCompletionTime",
			name = "Predicted Time",
			description = "Show predicted completion time",
			section = waveAndSplitTimes
	)
	default boolean predictedCompletionTime() {
		return true;
	}

	@ConfigItem(
			position = 3,
			keyName = "saveWaveTimes",
			name = "Save Wave Times",
			description = "Saves the time of every wave after a run",
			section = waveAndSplitTimes
	)
	default boolean saveWaveTimes() {
		return true;
	}

	@ConfigItem(
			position = 4,
			keyName = "saveSplitTimes",
			name = "Save Split Times",
			description = "Saves the time of every split after a run",
			section = waveAndSplitTimes
	)
	default boolean saveSplitTimes() {
		return true;
	}

	@AllArgsConstructor
	enum FileType {
		TEXT,
		CSV
	}

	@ConfigItem(
			position = 5,
			keyName = "splitsFileType",
			name = "Splits File Type",
			description = "File type to save splits as",
			section = waveAndSplitTimes
	)
	default FileType splitsFileType() {
		return FileType.TEXT;
	}

	@ConfigSection(
			name = "Target Split Times",
			description = "Fight Caves speedrun target splits",
			position = 2,
			closedByDefault = true
	)
	String targetSplitTimes = "targetSplitTimes";

	@ConfigItem(
			position = 0,
			keyName = "targetSplitTimes",
			name = "Target Split Times",
			description = "Enable target split comparisons",
			section = targetSplitTimes
	)
	default boolean showTargetSplitTimes() {
		return true;
	}

	@ConfigItem(
			position = 1,
			keyName = "targetWave7Split",
			name = "Wave 7",
			description = "Target time to reach Wave 7",
			section = targetSplitTimes
	)
	default String targetWave7Split() {
		return "1:00";
	}

	@ConfigItem(
			position = 2,
			keyName = "targetWave15Split",
			name = "Wave 15",
			description = "Target time to reach Wave 15",
			section = targetSplitTimes
	)
	default String targetWave15Split() {
		return "2:30";
	}

	@ConfigItem(
			position = 3,
			keyName = "targetWave31Split",
			name = "Wave 31",
			description = "Target time to reach Wave 31",
			section = targetSplitTimes
	)
	default String targetWave31Split() {
		return "6:40";
	}

	@ConfigItem(
			position = 4,
			keyName = "targetWave46Split",
			name = "Wave 46",
			description = "Target time to reach Wave 46",
			section = targetSplitTimes
	)
	default String targetWave46Split() {
		return "11:35";
	}

	@ConfigItem(
			position = 5,
			keyName = "targetWave53Split",
			name = "Wave 53",
			description = "Target time to reach Wave 53",
			section = targetSplitTimes
	)
	default String targetWave53Split() {
		return "14:20";
	}

	@ConfigItem(
			position = 6,
			keyName = "targetWave61Split",
			name = "Wave 61",
			description = "Target time to reach Wave 61",
			section = targetSplitTimes
	)
	default String targetWave61Split() {
		return "18:00";
	}

	@ConfigSection(
			name = "Idle Ticks",
			description = "Settings around tracking player idle ticks",
			position = 4,
			closedByDefault = true
	)
	String idleTicks = "idleTicks";

	@ConfigItem(
			keyName = "showIdleTicksInSidePanel",
			name = "Show Idle Ticks in Side Panel",
			description = "Show idle ticks in the side panel",
			position = 0,
			section = idleTicks
	)
	default boolean showIdleTicksInSidePanel() {
		return true;
	}

	@ConfigItem(
			keyName = "showIdleTicksInChatbox",
			name = "Show Idle Ticks in Chatbox",
			description = "Show idle ticks in the chat box",
			position = 1,
			section = idleTicks
	)
	default boolean showIdleTicksInChatbox() {
		return false;
	}

	@AllArgsConstructor
	enum URL {
		LINE_OF_SIGHT("https://infernostats.github.io/inferno.html?"),
		TRAINER("https://www.infernotrainer.com/?");

		public final String base;
	}

	@ConfigItem(
			position = 5,
			keyName = "url",
			hidden = true,
			name = "Wave Tool",
			description = "Tool to use when opening wave spawns"
	)
	default URL url() {
		return URL.LINE_OF_SIGHT;
	}

	@ConfigItem(
			position = 6,
			keyName = "hide",
			name = "Hide when outside Fight Caves",
			description = "Hide the sidebar button when outside Fight Caves"
	)
	default boolean hide() {
		return false;
	}
}
