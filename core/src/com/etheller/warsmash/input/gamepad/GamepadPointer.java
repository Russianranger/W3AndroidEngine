package com.etheller.warsmash.input.gamepad;

/** The pointer that a stick moves over the screen: slowly for a small push, and faster on a long way. */
public final class GamepadPointer {
	/** Its speed with the stick pushed all the way, in screen heights per second. */
	static final float SPEED = 1.2f;
	private static final float CURVE = 1.8f;
	/** What a stick that stays pushed all the way adds to the speed, and when. */
	private static final float BOOST = 0.6f;
	private static final float BOOST_PUSH = 0.97f;
	private static final float BOOST_AFTER_SECONDS = 0.12f;
	private static final float BOOST_GROWS_SECONDS = 0.3f;
	/** A frame longer than this moves the pointer no further, so that a stutter does not throw it across the screen. */
	private static final float MAX_FRAME_SECONDS = 0.05f;

	private final GamepadStick stick = new GamepadStick();
	private boolean placed;
	private float x;
	private float y;
	private float fullPushSeconds;

	/** Whether the pointer has a place yet; the first one is the middle of the screen. */
	public boolean isPlaced() {
		return this.placed;
	}

	/** Gives the pointer its first place, and keeps it inside the screen from then on. */
	public void keepInside(final int width, final int height) {
		if (!this.placed) {
			moveTo(width / 2f, height / 2f);
		}
		this.x = Math.max(0, Math.min(Math.max(0, width - 1), this.x));
		this.y = Math.max(0, Math.min(Math.max(0, height - 1), this.y));
	}

	public void moveTo(final float x, final float y) {
		this.placed = true;
		this.x = x;
		this.y = y;
	}

	/**
	 * Moves the pointer for a frame.
	 *
	 * @param stickX the stick's lean to the right, -1 to 1
	 * @param stickY its lean down, -1 to 1
	 * @return whether the stick is pushed
	 */
	public boolean push(final float stickX, final float stickY, final GamepadSettings settings, final float seconds,
			final int width, final int height) {
		this.stick.set(stickX, stickY, settings.deadZone(), CURVE);
		if (!this.stick.isPushed()) {
			this.fullPushSeconds = 0;
			return false;
		}
		final float frame = Math.min(MAX_FRAME_SECONDS, seconds);
		this.fullPushSeconds = this.stick.strength() >= BOOST_PUSH ? this.fullPushSeconds + frame : 0;
		final float boost = Math.max(0,
				Math.min(1, (this.fullPushSeconds - BOOST_AFTER_SECONDS) / BOOST_GROWS_SECONDS));
		final float way = height * SPEED * settings.cursorFactor() * (1 + (BOOST * boost)) * frame;
		keepInside(width, height);
		this.x += this.stick.x() * way;
		this.y += this.stick.y() * way;
		keepInside(width, height);
		return true;
	}

	public int x() {
		return Math.round(this.x);
	}

	public int y() {
		return Math.round(this.y);
	}
}
