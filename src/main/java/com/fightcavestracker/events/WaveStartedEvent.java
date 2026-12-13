package com.fightcavestracker.events;

import com.fightcavestracker.model.Wave;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class WaveStartedEvent {
	Wave wave;
}
