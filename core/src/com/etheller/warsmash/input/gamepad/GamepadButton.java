package com.etheller.warsmash.input.gamepad;

/**
 * The buttons of a gamepad by what is printed on them, with what each does until the player chooses otherwise. The
 * sticks' own movement is not here: the right one is always the mouse and the left one the camera.
 */
public enum GamepadButton {
	A("A", "A", GamepadAction.ATTACK_MOVE),
	B("B", "B", GamepadAction.CANCEL),
	X("X", "X", GamepadAction.IDLE_WORKER),
	Y("Y", "Y", GamepadAction.NEXT_SUBGROUP),
	DPAD_LEFT("DpadLeft", null, GamepadAction.HERO_1),
	DPAD_UP("DpadUp", null, GamepadAction.HERO_2),
	DPAD_RIGHT("DpadRight", null, GamepadAction.HERO_3),
	DPAD_DOWN("DpadDown", null, GamepadAction.TOWN_HALL),
	LB("LB", "LB", GamepadAction.GROUP_LAYER),
	RB("RB", "RB", GamepadAction.CARD_LAYER),
	LT("LT", "LT", GamepadAction.RIGHT_CLICK),
	RT("RT", "RT", GamepadAction.LEFT_CLICK),
	L3("L3", "L3", GamepadAction.LAST_ALERT),
	R3("R3", "R3", GamepadAction.SAME_TYPE),
	SELECT("Select", null, GamepadAction.QUESTS),
	START("Start", null, GamepadAction.GAME_MENU);

	/** The key of the button in the [Gamepad] section of warsmash.ini. */
	public final String iniKey;
	/** What is printed on the button, or null for one that is named in words (the D-pad, Select, Start). */
	public final String print;
	public final GamepadAction usual;

	GamepadButton(final String iniKey, final String print, final GamepadAction usual) {
		this.iniKey = iniKey;
		this.print = print;
		this.usual = usual;
	}

	/** The name of the launcher's text for a button without a print. */
	public String textKey() {
		return "gamepad_button_" + name().toLowerCase(java.util.Locale.ROOT);
	}
}
