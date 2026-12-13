package com.fightcavestracker.model;

import com.fightcavestracker.FightCavesTrackerConfig;

import java.util.Map;
import java.util.Locale;

public final class WaveSplit {

	private static volatile Map<Integer, String> targetSplits =
			Map.of();

	public static void UpdateTargetSplits(FightCavesTrackerConfig config) {
		targetSplits = Map.of(
				7, config.targetWave7Split(),
				15, config.targetWave15Split(),
				31, config.targetWave31Split(),
				46, config.targetWave46Split(),
				53, config.targetWave53Split(),
				61, config.targetWave61Split()
		);
	}

	public static String GoalDifference(Wave wave) {
		String target = targetSplits.get(wave.getId());

		if (target == null || !target.matches("\\d{1,4}:[0-5]\\d")) {
			return "";
		}

		String[] parts = target.split(":");

		long targetMillis =
				(Long.parseLong(parts[0]) * 60
						+ Long.parseLong(parts[1])) * 1000;

		long actualMillis = wave.start().toMillis();
		long difference = actualMillis - targetMillis;

		if (difference == 0) {
			return " (On pace)";
		}

		long absolute = Math.abs(difference);

		return String.format(
				Locale.ROOT,
				" (%s%d:%04.1f)",
				difference < 0 ? "-" : "+",
				absolute / 60000,
				(absolute % 60000) / 1000.0
		);
	}
}