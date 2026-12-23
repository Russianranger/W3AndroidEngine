package com.etheller.warsmash.input.gamepad;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.UnaryOperator;

import com.etheller.warsmash.units.Element;

/** How a gamepad plays, from the [Gamepad] section of warsmash.ini. It never changes; Options makes a new one. */
public final class GamepadSettings {
	public static final String SECTION = "Gamepad";
	public static final String KEY_ENABLED = "Enabled";
	public static final String KEY_CURSOR_SPEED = "CursorSpeed";
	public static final String KEY_CAMERA_SPEED = "CameraSpeed";
	public static final String KEY_DEAD_ZONE = "DeadZone";
	public static final String KEY_SNAP = "SnapToUnits";
	public static final String KEY_EDGE_SCROLL = "EdgeScroll";
	public static final String KEY_LABELS = "ButtonLabels";
	public static final String KEY_FACES = "FaceButtons";
	public static final String KEY_SWAP = "SwapFaceButtons";

	/** What the pointer's speed is multiplied by at each step Options offers, the middle one being the usual speed. */
	private static final float[] CURSOR_FACTORS = { 0.5f, 0.75f, 1f, 1.4f, 1.9f };
	private static final float[] CAMERA_FACTORS = { 0.5f, 0.75f, 1f, 1.5f, 2f };
	public static final int SPEED_STEPS = CURSOR_FACTORS.length;
	public static final int DEFAULT_SPEED_STEP = 3;
	/** How far a stick is pushed before it counts, in percent of its way. */
	public static final int MIN_DEAD_ZONE = 5;
	public static final int MAX_DEAD_ZONE = 40;
	public static final int DEAD_ZONE_STEP = 5;
	public static final int DEFAULT_DEAD_ZONE = 15;

	public final boolean enabled;
	public final int cursorSpeedStep;
	public final int cameraSpeedStep;
	public final int deadZonePercent;
	/** Whether the pointer takes a unit it only just misses. */
	public final boolean snapToUnits;
	/** Whether the pointer at an edge of the screen scrolls the camera, as a mouse does. */
	public final boolean edgeScroll;
	/** Whether the command card, the items and the control groups show their buttons while a shoulder button is held. */
	public final boolean buttonLabels;
	/** Where the player says the pad has its letters, null when it is left to the pad. */
	public final GamepadFaces.Layout faces;
	public final boolean swapFaces;
	private final Map<GamepadButton, GamepadAction> actions = new EnumMap<>(GamepadButton.class);

	private GamepadSettings(final UnaryOperator<String> values) {
		this.enabled = flag(values.apply(KEY_ENABLED), true);
		this.cursorSpeedStep = number(values.apply(KEY_CURSOR_SPEED), 1, SPEED_STEPS, DEFAULT_SPEED_STEP);
		this.cameraSpeedStep = number(values.apply(KEY_CAMERA_SPEED), 1, SPEED_STEPS, DEFAULT_SPEED_STEP);
		this.deadZonePercent = number(values.apply(KEY_DEAD_ZONE), MIN_DEAD_ZONE, MAX_DEAD_ZONE, DEFAULT_DEAD_ZONE);
		this.snapToUnits = flag(values.apply(KEY_SNAP), true);
		this.edgeScroll = flag(values.apply(KEY_EDGE_SCROLL), false);
		this.buttonLabels = flag(values.apply(KEY_LABELS), true);
		this.faces = GamepadFaces.Layout.parse(values.apply(KEY_FACES));
		this.swapFaces = flag(values.apply(KEY_SWAP), false);
		for (final GamepadButton button : GamepadButton.values()) {
			this.actions.put(button, GamepadAction.parse(values.apply(button.iniKey), button.usual));
		}
	}

	/** @param values gives the text of a key, null or empty for one that is not set */
	public static GamepadSettings parse(final UnaryOperator<String> values) {
		return new GamepadSettings(values);
	}

	/** @param section the [Gamepad] section, or null when the configuration has none */
	public static GamepadSettings fromIni(final Element section) {
		return section == null ? defaults() : parse(section::getField);
	}

	public static GamepadSettings defaults() {
		return parse(key -> null);
	}

	private static boolean flag(final String value, final boolean fallback) {
		if ("On".equalsIgnoreCase(value)) {
			return true;
		}
		return !"Off".equalsIgnoreCase(value) && fallback;
	}

	/** The text of a switch as {@link #parse} reads it. */
	public static String flagText(final boolean on) {
		return on ? "On" : "Off";
	}

	private static int number(final String value, final int least, final int most, final int fallback) {
		if (value == null) {
			return fallback;
		}
		try {
			return Math.max(least, Math.min(most, Integer.parseInt(value.trim())));
		}
		catch (final NumberFormatException e) {
			return fallback;
		}
	}

	public GamepadAction action(final GamepadButton button) {
		return this.actions.get(button);
	}

	public float cursorFactor() {
		return CURSOR_FACTORS[this.cursorSpeedStep - 1];
	}

	public float cameraFactor() {
		return CAMERA_FACTORS[this.cameraSpeedStep - 1];
	}

	public float deadZone() {
		return this.deadZonePercent / 100f;
	}
}
