package com.fightcavestracker.events;

import com.fightcavestracker.model.WaveState;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class WaveFinishedEvent {
	WaveState state;
}
