package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks;

import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.list.ABSortableListCallback;

public class ABCallbackGetIntegerFromList extends ABIntegerCallback {

	private ABSortableListCallback<Integer> list;
	private ABIntegerCallback index;

	@Override
	public Integer callback(CSimulation game, CUnit caster, Map<String, Object> localStore,
			final int castId) {
		final var values = list.callback(game, caster, localStore, castId);
		final Integer at = index.callback(game, caster, localStore, castId);
		if ((values == null) || (at == null) || (at < 0) || (at >= values.size())) {
			return 0;
		}
		return values.get(at);
	}

}
