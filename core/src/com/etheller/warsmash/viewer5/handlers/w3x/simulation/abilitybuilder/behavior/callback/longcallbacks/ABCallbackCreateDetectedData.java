package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.longcallbacks;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks.ABIntegerCallback;

public class ABCallbackCreateDetectedData extends ABLongCallback {

	private ABIntegerCallback detectionLevel;
	private ABIntegerCallback playerDetectedData;
	
	@Override
	public Long callback(CSimulation game, CUnit caster, Map<String, Object> localStore, final int castId) {
		final Integer playerData = playerDetectedData.callback(game, caster, localStore, castId);
		final Integer level = detectionLevel.callback(game, caster, localStore, castId);
		long ply = playerData == null ? 0 : playerData;
		byte val = level == null ? 0 : level.byteValue();
		return val + (ply<<8);
	}

}
