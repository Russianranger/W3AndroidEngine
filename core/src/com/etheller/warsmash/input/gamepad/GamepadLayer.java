package com.etheller.warsmash.input.gamepad;

/**
 * What the D-pad, the face buttons and the stick buttons mean while a shoulder button is held. A row of four always
 * reads the same way: the D-pad's left, up, down, right, and the face buttons from left to right.
 * <ul>
 * <li>{@link #GROUPS}: control groups 1 to 4 on the D-pad, 5 to 8 on the face buttons; clicks are made with Shift</li>
 * <li>{@link #CARD}: the command card's top row on the D-pad, its bottom row on the face buttons</li>
 * <li>{@link #MORE}, both held: the card's middle row on the face buttons, the six items on the D-pad and the stick
 * buttons</li>
 * </ul>
 */
public enum GamepadLayer {
	NONE, GROUPS, CARD, MORE;

	public static final int CARD_COLUMNS = 4;
	public static final int ITEM_COLUMNS = 2;
	private static final int TOP_ROW = 0;
	private static final int MIDDLE_ROW = 1;
	private static final int BOTTOM_ROW = 2;

	static GamepadLayer of(final boolean groups, final boolean card) {
		return groups ? (card ? MORE : GROUPS) : card ? CARD : NONE;
	}

	private static int dpadColumn(final GamepadButton button) {
		switch (button) {
		case DPAD_LEFT:
			return 0;
		case DPAD_UP:
			return 1;
		case DPAD_DOWN:
			return 2;
		case DPAD_RIGHT:
			return 3;
		default:
			return -1;
		}
	}

	/** Whether the button has the layer's meaning, and not its own, while the layer is held. */
	public boolean takes(final GamepadButton button, final GamepadFaces faces) {
		return (groupSlot(button, faces) >= 0) || (cardIndex(button, faces) >= 0) || (itemIndex(button) >= 0);
	}

	/** @return the control group's slot, 0 for group 1; -1 when the button is no control group now */
	public int groupSlot(final GamepadButton button, final GamepadFaces faces) {
		if (this != GROUPS) {
			return -1;
		}
		final int dpad = dpadColumn(button);
		if (dpad >= 0) {
			return dpad;
		}
		final int face = faces.column(button);
		return face >= 0 ? 4 + face : -1;
	}

	/** @return the command card button, counted from the top left by rows; -1 when the button presses none now */
	public int cardIndex(final GamepadButton button, final GamepadFaces faces) {
		final int face = faces.column(button);
		if (this == CARD) {
			final int dpad = dpadColumn(button);
			if (dpad >= 0) {
				return (TOP_ROW * CARD_COLUMNS) + dpad;
			}
			return face >= 0 ? (BOTTOM_ROW * CARD_COLUMNS) + face : -1;
		}
		return (this == MORE) && (face >= 0) ? (MIDDLE_ROW * CARD_COLUMNS) + face : -1;
	}

	/** @return the item, counted from the top left by rows of two; -1 when the button uses none now */
	public int itemIndex(final GamepadButton button) {
		if (this != MORE) {
			return -1;
		}
		switch (button) {
		case L3:
			return 4;
		case R3:
			return 5;
		default:
			return dpadColumn(button);
		}
	}

	/** @return the button that presses a command card button now, or null */
	public GamepadButton buttonOfCard(final int index, final GamepadFaces faces) {
		for (final GamepadButton button : GamepadButton.values()) {
			if (cardIndex(button, faces) == index) {
				return button;
			}
		}
		return null;
	}

	/** @return the button that uses an item now, or null */
	public GamepadButton buttonOfItem(final int index) {
		for (final GamepadButton button : GamepadButton.values()) {
			if (itemIndex(button) == index) {
				return button;
			}
		}
		return null;
	}

	/** @return the button that calls a control group now, or null */
	public GamepadButton buttonOfGroup(final int slot, final GamepadFaces faces) {
		for (final GamepadButton button : GamepadButton.values()) {
			if (groupSlot(button, faces) == slot) {
				return button;
			}
		}
		return null;
	}
}
