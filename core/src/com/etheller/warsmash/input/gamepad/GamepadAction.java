package com.etheller.warsmash.input.gamepad;

import com.badlogic.gdx.Input;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

/**
 * What a gamepad button can do. Most actions are a key of the original game, some press a button of the command card,
 * and two are held: they give the other buttons a second meaning (see {@link GamepadLayer}).
 */
public enum GamepadAction {
	NONE("None"),
	LEFT_CLICK("LeftClick"),
	RIGHT_CLICK("RightClick"),
	/** Sends the selection to attack-move to the pointer; over a button, or with a command waiting for its target, a click. */
	ATTACK_MOVE("AttackMove"),
	/** Attack as its key gives it: the command then waits for a click on its target. */
	ATTACK_AIM("AttackAim", OrderIds.attack, 0),
	STOP("Stop", OrderIds.stop, 0),
	HOLD_POSITION("HoldPosition", OrderIds.holdposition, 0),
	PATROL("Patrol", OrderIds.patrol, 0),
	CANCEL("Cancel", 0, Input.Keys.ESCAPE),
	/** Back opens the game menu and steps back out of it, and out of the pages it leads to. */
	GAME_MENU("GameMenu", 0, Input.Keys.BACK),
	IDLE_WORKER("IdleWorker", 0, Input.Keys.F8),
	NEXT_SUBGROUP("NextSubgroup", 0, Input.Keys.TAB),
	HERO_1("Hero1", 0, Input.Keys.F1),
	HERO_2("Hero2", 0, Input.Keys.F2),
	HERO_3("Hero3", 0, Input.Keys.F3),
	TOWN_HALL("TownHall", 0, Input.Keys.BACKSPACE),
	LAST_ALERT("LastAlert", 0, Input.Keys.SPACE),
	/** A click with Ctrl: every unit in view of the type under the pointer. */
	SAME_TYPE("SameType"),
	QUESTS("Quests", 0, Input.Keys.F9),
	ALLIES("Allies", 0, Input.Keys.F11),
	MESSAGE_LOG("MessageLog", 0, Input.Keys.F12),
	ZOOM_IN("ZoomIn"),
	ZOOM_OUT("ZoomOut"),
	/** The arrow keys, which some custom maps move a hero with; elsewhere they scroll the camera. */
	ARROW_LEFT("ArrowLeft", 0, Input.Keys.LEFT),
	ARROW_UP("ArrowUp", 0, Input.Keys.UP),
	ARROW_RIGHT("ArrowRight", 0, Input.Keys.RIGHT),
	ARROW_DOWN("ArrowDown", 0, Input.Keys.DOWN),
	/** Held: Shift for clicks, control groups on the other buttons. */
	GROUP_LAYER("GroupLayer"),
	/** Held: the command card on the other buttons. */
	CARD_LAYER("CardLayer");

	/** The value of the action in the [Gamepad] section of warsmash.ini. */
	public final String iniValue;
	/** The order whose button on the command card the action presses, or 0. */
	public final int orderId;
	/** The key the action is, or 0. */
	public final int key;

	GamepadAction(final String iniValue) {
		this(iniValue, 0, 0);
	}

	GamepadAction(final String iniValue, final int orderId, final int key) {
		this.iniValue = iniValue;
		this.orderId = orderId;
		this.key = key;
	}

	/** The name of the launcher's text for the action. */
	public String textKey() {
		return "gamepad_action_" + name().toLowerCase(java.util.Locale.ROOT);
	}

	/** @return the action the text names, or the fallback for a missing or unknown one */
	public static GamepadAction parse(final String value, final GamepadAction fallback) {
		if (value != null) {
			for (final GamepadAction action : values()) {
				if (action.iniValue.equalsIgnoreCase(value.trim())) {
					return action;
				}
			}
		}
		return fallback;
	}
}
