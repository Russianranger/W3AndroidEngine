package com.etheller.warsmash.input.gamepad;

/**
 * What a stick's lean means. A stick at rest never quite stands in its middle, so a small lean counts for nothing, in
 * every direction alike; past it the push starts from zero and grows slowly at first, for small corrections, to its
 * full strength just before the rim, which many sticks do not reach in the corners.
 */
public final class GamepadStick {
	/** The lean that counts as all the way. */
	private static final float RIM = 0.95f;
	private float x;
	private float y;

	/**
	 * @param rawX     the stick's lean to the right, -1 to 1
	 * @param rawY     its lean down, -1 to 1
	 * @param deadZone the lean that counts for nothing, 0 to less than 1
	 * @param curve    1 for a push that grows with the lean, more for a gentler start
	 */
	public void set(final float rawX, final float rawY, final float deadZone, final float curve) {
		final float lean = (float) Math.sqrt((rawX * rawX) + (rawY * rawY));
		if (!(lean > deadZone)) {
			this.x = 0;
			this.y = 0;
			return;
		}
		final float way = Math.min(1, (lean - deadZone) / Math.max(0.01f, RIM - deadZone));
		final float push = (float) Math.pow(way, curve);
		this.x = (rawX / lean) * push;
		this.y = (rawY / lean) * push;
	}

	/** The push to the right, -1 to 1. */
	public float x() {
		return this.x;
	}

	/** The push down, -1 to 1. */
	public float y() {
		return this.y;
	}

	public boolean isPushed() {
		return (this.x != 0) || (this.y != 0);
	}

	float strength() {
		return (float) Math.sqrt((this.x * this.x) + (this.y * this.y));
	}
}
