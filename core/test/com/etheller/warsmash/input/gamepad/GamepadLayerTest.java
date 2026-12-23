package com.etheller.warsmash.input.gamepad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** What the buttons mean while a shoulder button is held, in the order they lie on the pad. */
class GamepadLayerTest {
	private static final GamepadButton[] DPAD = { GamepadButton.DPAD_LEFT, GamepadButton.DPAD_UP,
		GamepadButton.DPAD_DOWN, GamepadButton.DPAD_RIGHT };
	private static final GamepadButton[] XBOX_FACES = { GamepadButton.X, GamepadButton.Y, GamepadButton.A,
		GamepadButton.B };
	private static final GamepadFaces THOR = GamepadFaces.of(0x2020, 0x0111, null, false);

	@Test
	void theHeldShoulderButtonsMakeTheLayer() {
		assertEquals(GamepadLayer.NONE, GamepadLayer.of(false, false));
		assertEquals(GamepadLayer.GROUPS, GamepadLayer.of(true, false));
		assertEquals(GamepadLayer.CARD, GamepadLayer.of(false, true));
		assertEquals(GamepadLayer.MORE, GamepadLayer.of(true, true));
	}

	@Test
	void groupsOneToEightLieOnTheDpadAndTheFaceButtons() {
		for (int i = 0; i < 4; i++) {
			assertEquals(i, GamepadLayer.GROUPS.groupSlot(DPAD[i], GamepadFaces.XBOX));
			assertEquals(4 + i, GamepadLayer.GROUPS.groupSlot(XBOX_FACES[i], GamepadFaces.XBOX));
		}
	}

	@Test
	void theCommandCardIsReachedRowByRow() {
		for (int i = 0; i < 4; i++) {
			assertEquals(i, GamepadLayer.CARD.cardIndex(DPAD[i], GamepadFaces.XBOX));
			assertEquals(8 + i, GamepadLayer.CARD.cardIndex(XBOX_FACES[i], GamepadFaces.XBOX));
			assertEquals(4 + i, GamepadLayer.MORE.cardIndex(XBOX_FACES[i], GamepadFaces.XBOX));
			assertEquals(-1, GamepadLayer.MORE.cardIndex(DPAD[i], GamepadFaces.XBOX));
		}
	}

	@Test
	void everyCommandCardButtonAndItemHasOneButton() {
		final Set<Integer> reached = new HashSet<>();
		for (final GamepadLayer layer : GamepadLayer.values()) {
			for (int i = 0; i < 12; i++) {
				final GamepadButton button = layer.buttonOfCard(i, THOR);
				if (button != null) {
					assertEquals(i, layer.cardIndex(button, THOR));
					assertTrue(reached.add(i));
				}
			}
		}
		assertEquals(12, reached.size());
		final GamepadButton[] items = { GamepadButton.DPAD_LEFT, GamepadButton.DPAD_UP, GamepadButton.DPAD_DOWN,
			GamepadButton.DPAD_RIGHT, GamepadButton.L3, GamepadButton.R3 };
		for (int i = 0; i < items.length; i++) {
			assertEquals(items[i], GamepadLayer.MORE.buttonOfItem(i));
		}
	}

	@Test
	void theFaceButtonsFollowTheirPlacesOnThePad() {
		// On the Thor Y is the left button, so it presses the left column.
		assertEquals(GamepadButton.Y, GamepadLayer.CARD.buttonOfCard(8, THOR));
		assertEquals(GamepadButton.X, GamepadLayer.CARD.buttonOfCard(8, GamepadFaces.XBOX));
		assertEquals(GamepadButton.A, GamepadLayer.GROUPS.buttonOfGroup(7, THOR));
		assertEquals(GamepadButton.B, GamepadLayer.GROUPS.buttonOfGroup(7, GamepadFaces.XBOX));
	}

	@Test
	void theButtonsALayerDoesNotTakeKeepTheirOwnMeaning() {
		for (final GamepadButton button : GamepadButton.values()) {
			assertFalse(GamepadLayer.NONE.takes(button, THOR), button.name());
		}
		for (final GamepadLayer layer : GamepadLayer.values()) {
			for (final GamepadButton button : new GamepadButton[] { GamepadButton.LT, GamepadButton.RT,
				GamepadButton.LB, GamepadButton.RB, GamepadButton.SELECT, GamepadButton.START }) {
				assertFalse(layer.takes(button, THOR), layer + " " + button);
			}
		}
		assertFalse(GamepadLayer.GROUPS.takes(GamepadButton.R3, THOR));
		assertFalse(GamepadLayer.CARD.takes(GamepadButton.L3, THOR));
		assertTrue(GamepadLayer.MORE.takes(GamepadButton.L3, THOR));
	}
}
