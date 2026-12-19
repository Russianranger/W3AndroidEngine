package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.channel;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.save.SavedTransient;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityPointTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;

/** Channel that targets a point. */
public class CAbilityChannelPointTarget extends CAbilityPointTargetSpellBase implements ChannelAbility {
	private final ChannelSpell spell = new ChannelSpell();
	@SavedTransient
	private boolean widgetOrder;

	@Override
	public ChannelSpell getChannelSpell() {
		return this.spell;
	}

	public CAbilityChannelPointTarget(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	// Measured on 1.29: a Channel ability's cast ends at its effect (or when its follow through ends), without the
	// backswing of the caster.
	@Override
	public boolean hasCastBackswing() {
		return false;
	}

	@Override
	public int getBaseOrderId() {
		return this.spell.getBaseOrderId();
	}

	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.spell.populate(worldEditorAbility, level);
		if (!this.spell.isVisible()) {
			setIconShowing(false);
		}
	}

	// Measured on 1.29: a unit order to a point Channel ability is taken even where a point order is refused (the first
	// Channel ability of the order has no target).
	@Override
	public void checkCanTargetWidgetPosition(final CSimulation game, final CUnit unit, final int playerIndex,
			final int orderId, final CWidget widget, final AbilityPointTarget point,
			final AbilityTargetCheckReceiver<AbilityPointTarget> receiver) {
		this.widgetOrder = true;
		try {
			super.checkCanTargetWidgetPosition(game, unit, playerIndex, orderId, widget, point, receiver);
		}
		finally {
			this.widgetOrder = false;
		}
	}

	@Override
	protected void innerCheckCanTarget(final CSimulation game, final CUnit unit, final int orderId,
			final AbilityPointTarget target, final AbilityTargetCheckReceiver<AbilityPointTarget> receiver) {
		if (!this.widgetOrder && game.getAbilityData().isChannelPointOrderRefused(this.spell.getBaseOrderId())) {
			receiver.orderIdNotAccepted();
			return;
		}
		super.innerCheckCanTarget(game, unit, orderId, target, receiver);
	}

	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		return this.spell.begin(simulation, caster, this);
	}

	@Override
	public boolean doChannelTick(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		return this.spell.tick(simulation, caster, getAlias());
	}

	@Override
	public void doChannelEnd(final CSimulation game, final CUnit unit, final AbilityTarget target,
			final boolean interrupted) {
		this.spell.end(unit, this);
	}

	@Override
	public float getUIAreaOfEffect() {
		return this.spell.getTargetImageArea();
	}

	@Override
	public boolean isUniqueCast() {
		return this.spell.isUniqueCast();
	}

	@Override
	public boolean isPhysical() {
		return this.spell.isPhysical();
	}

	@Override
	public boolean isUniversal() {
		return this.spell.isUniversal();
	}

	@Override
	public boolean isMagic() {
		return !this.spell.isPhysical();
	}
}
