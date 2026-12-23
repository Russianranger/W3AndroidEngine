package com.etheller.warsmash.input.gamepad;

import com.badlogic.gdx.InputProcessor;

/**
 * What a gamepad asks of a running game beyond its keys and clicks. Screens that are none (the menus) get only those.
 * While the game takes no orders (a menu, a cinematic, a window that has the keys) nothing here does anything.
 */
public interface GamepadTarget {
	/** The gamepad target that a screen is, or null for one that takes keys and clicks only. */
	static GamepadTarget of(final InputProcessor screen) {
		return screen instanceof GamepadTarget ? (GamepadTarget) screen : null;
	}

	/** Presses a button of the command card, counted from the top left by rows of {@link GamepadLayer#CARD_COLUMNS}. */
	void pressCommandCard(int index);

	/** Presses the button of the command card that gives the order, wherever it is; does nothing without one. */
	void pressOrder(int orderId);

	/**
	 * Sends the selection to attack-move to the point; on an enemy it attacks that enemy. Over a button of the
	 * interface, while a command waits for its target or with a selection that cannot attack, a click is what the
	 * player means instead.
	 *
	 * @return false when nothing was done and the press is to be a left click
	 */
	boolean attackMove(int screenX, int screenY);

	/** Whether a click at the point selects something in the world: no interface is there and no command waits for it. */
	boolean isSelectingAt(int screenX, int screenY);

	/** Selects a control group, 0 for group 1; the second time soon after centers the camera on it. */
	void selectGroup(int slot);

	/** Makes the selection a control group, 0 for group 1; a selection without a unit of the player's changes nothing. */
	void assignGroup(int slot);

	/**
	 * Scrolls the camera on the coming frame, -1 to 1 of its speed; asked on every frame a stick is pushed.
	 *
	 * @return whether the camera is the player's to move now
	 */
	boolean scrollCamera(float right, float up);

	/** Opens the game menu, or steps back in it and in the end out of it. */
	void pressMenu();

	/**
	 * Ends what Escape leaves as it is: puts a carried item back, or closes the quest log.
	 *
	 * @return false when there is nothing of the kind and the press is to be Escape
	 */
	boolean cancel();
}
