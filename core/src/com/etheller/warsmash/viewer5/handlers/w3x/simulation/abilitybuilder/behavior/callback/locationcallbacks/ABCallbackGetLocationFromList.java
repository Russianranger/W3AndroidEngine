package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.locationcallbacks;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks.ABIntegerCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.list.ABListCallback;

public class ABCallbackGetLocationFromList extends ABLocationCallback {

	private ABListCallback<AbilityPointTarget> list;
	private ABIntegerCallback index;

	@Override
	public AbilityPointTarget callback(CSimulation game, CUnit caster, Map<String, Object> localStore,
			final int castId) {
		final var values = list.callback(game, caster, localStore, castId);
		final Integer at = index.callback(game, caster, localStore, castId);
		if ((values == null) || (at == null) || (at < 0) || (at >= values.size())) {
			return null;
		}
		return values.get(at);
	}

}
