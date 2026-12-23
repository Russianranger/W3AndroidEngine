package com.etheller.warsmash.input.gamepad;

/**
 * What a gamepad's player holds, put together from what the platform reports of the pad: which buttons are down, by
 * their print, and where the sticks lean. All of it is told on one thread, the platform's; the sticks, the settings
 * and the face buttons may be asked on any.
 */
public final class GamepadState {
	/** Hears of the buttons, on the platform's thread. */
	public interface Listener {
		void button(GamepadButton button, boolean down);

		/** Everything that is down has been let go of without the player doing so. */
		void allReleased();
	}

	/** A trigger counts as pressed from the first mark on, and until it is back under the second. */
	private static final float TRIGGER_PRESS = 0.5f;
	private static final float TRIGGER_RELEASE = 0.35f;
	private static final float HAT_PRESS = 0.5f;
	private static final int BY_KEY = 1;
	private static final int BY_AXIS = 2;

	private final Listener listener;
	private final int[] pressedBy = new int[GamepadButton.values().length];
	/** What each button that the system names was taken for when it went down. */
	private final GamepadButton[] pressedAs = new GamepadButton[GamepadButton.values().length];
	private int vendorId;
	private int productId;
	private volatile GamepadSettings settings;
	private volatile GamepadFaces faces;
	private volatile float leftX;
	private volatile float leftY;
	private volatile float rightX;
	private volatile float rightY;

	public GamepadState(final GamepadSettings settings, final Listener listener) {
		this.settings = settings;
		this.listener = listener;
		this.faces = facesNow();
	}

	/** Whether the pad is played with; its events are the system's while it is not. */
	public boolean isEnabled() {
		return this.settings.enabled;
	}

	public GamepadSettings settings() {
		return this.settings;
	}

	/** Takes effect at once, also in the middle of a game; what is held is let go of. */
	public void setSettings(final GamepadSettings settings) {
		releaseAll();
		this.settings = settings;
		this.faces = facesNow();
	}

	public GamepadFaces faces() {
		return this.faces;
	}

	/**
	 * The pad that the following events come from. Some handhelds report their buttons and their sticks as two devices,
	 * so a change lets go of nothing.
	 */
	public void setPad(final int vendorId, final int productId) {
		if ((vendorId != this.vendorId) || (productId != this.productId)) {
			this.vendorId = vendorId;
			this.productId = productId;
			this.faces = facesNow();
		}
	}

	private GamepadFaces facesNow() {
		return GamepadFaces.of(this.vendorId, this.productId, this.settings.faces, this.settings.swapFaces);
	}

	/** A button as the system names it; it comes up as what it went down as. */
	public void button(final GamepadButton systemName, final boolean down) {
		final int index = systemName.ordinal();
		if (down) {
			if (this.pressedAs[index] == null) {
				this.pressedAs[index] = this.faces.printed(systemName);
			}
			source(this.pressedAs[index], BY_KEY, true);
		}
		else if (this.pressedAs[index] != null) {
			source(this.pressedAs[index], BY_KEY, false);
			this.pressedAs[index] = null;
		}
	}

	/** How far the triggers are pulled, 0 to 1, for a pad that reports them as axes, alone or beside their keys. */
	public void triggers(final float left, final float right) {
		trigger(GamepadButton.LT, left);
		trigger(GamepadButton.RT, right);
	}

	private void trigger(final GamepadButton button, final float pull) {
		final boolean held = (this.pressedBy[button.ordinal()] & BY_AXIS) != 0;
		source(button, BY_AXIS, pull >= (held ? TRIGGER_RELEASE : TRIGGER_PRESS));
	}

	/** The D-pad of a pad that reports it as a pair of axes, -1 to 1 with y down. */
	public void hat(final float x, final float y) {
		source(GamepadButton.DPAD_LEFT, BY_AXIS, x <= -HAT_PRESS);
		source(GamepadButton.DPAD_RIGHT, BY_AXIS, x >= HAT_PRESS);
		source(GamepadButton.DPAD_UP, BY_AXIS, y <= -HAT_PRESS);
		source(GamepadButton.DPAD_DOWN, BY_AXIS, y >= HAT_PRESS);
	}

	/** Many pads report a trigger or the D-pad twice, as a key and as an axis: it is down while either says so. */
	private void source(final GamepadButton button, final int source, final boolean down) {
		final int before = this.pressedBy[button.ordinal()];
		final int after = down ? before | source : before & ~source;
		this.pressedBy[button.ordinal()] = after;
		if ((before == 0) != (after == 0)) {
			this.listener.button(button, down);
		}
	}

	/** Where the sticks lean, -1 to 1 with y down. */
	public void sticks(final float leftX, final float leftY, final float rightX, final float rightY) {
		this.leftX = leftX;
		this.leftY = leftY;
		this.rightX = rightX;
		this.rightY = rightY;
	}

	public float leftX() {
		return this.leftX;
	}

	public float leftY() {
		return this.leftY;
	}

	public float rightX() {
		return this.rightX;
	}

	public float rightY() {
		return this.rightY;
	}

	/** The pad is gone or its events go elsewhere now: nothing is held and no stick is pushed any more. */
	public void releaseAll() {
		for (int i = 0; i < this.pressedBy.length; i++) {
			this.pressedBy[i] = 0;
			this.pressedAs[i] = null;
		}
		sticks(0, 0, 0, 0);
		this.listener.allReleased();
	}
}
