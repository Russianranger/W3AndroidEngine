package com.etheller.warsmash.input.gamepad;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** A face button does what its print says, however the system names it. */
class GamepadFacesTest {
	private static final int AYN = 0x2020;
	private static final int STANDARD_STYLE = 0x0111;
	private static final int XBOX_STYLE = 0x0112;

	private static GamepadFaces of(final int vendorId, final int productId) {
		return GamepadFaces.of(vendorId, productId, null, false);
	}

	private static void assertPrinted(final GamepadFaces faces, final GamepadButton a, final GamepadButton b,
			final GamepadButton x, final GamepadButton y) {
		assertEquals(a, faces.printed(GamepadButton.A));
		assertEquals(b, faces.printed(GamepadButton.B));
		assertEquals(x, faces.printed(GamepadButton.X));
		assertEquals(y, faces.printed(GamepadButton.Y));
	}

	private static void assertLeftToRight(final GamepadFaces faces, final GamepadButton... buttons) {
		for (int i = 0; i < buttons.length; i++) {
			assertEquals(i, faces.column(buttons[i]), buttons[i].name());
		}
	}

	@Test
	void anUnknownPadIsTakenForAnXboxOne() {
		final GamepadFaces faces = of(0x045e, 0x0b13);
		assertPrinted(faces, GamepadButton.A, GamepadButton.B, GamepadButton.X, GamepadButton.Y);
		assertLeftToRight(faces, GamepadButton.X, GamepadButton.Y, GamepadButton.A, GamepadButton.B);
		assertEquals(GamepadFaces.XBOX, faces);
	}

	@Test
	void theThorIsReadByItsPrintInBothControllerStyles() {
		final GamepadFaces standard = of(AYN, STANDARD_STYLE);
		assertPrinted(standard, GamepadButton.A, GamepadButton.B, GamepadButton.X, GamepadButton.Y);
		final GamepadFaces xbox = of(AYN, XBOX_STYLE);
		// The right button is printed A and comes in as B, the one an Xbox pad has there.
		assertPrinted(xbox, GamepadButton.B, GamepadButton.A, GamepadButton.Y, GamepadButton.X);
		for (final GamepadFaces faces : new GamepadFaces[] { standard, xbox }) {
			assertLeftToRight(faces, GamepadButton.Y, GamepadButton.X, GamepadButton.B, GamepadButton.A);
		}
	}

	@Test
	void swappingMakesAAndBAndXAndYChangePlaces() {
		assertPrinted(GamepadFaces.of(0, 0, null, true), GamepadButton.B, GamepadButton.A, GamepadButton.Y,
				GamepadButton.X);
		assertPrinted(GamepadFaces.of(AYN, XBOX_STYLE, null, true), GamepadButton.A, GamepadButton.B, GamepadButton.X,
				GamepadButton.Y);
	}

	@Test
	void aThorWithXboxCapsIsReadByThem() {
		final GamepadFaces faces = GamepadFaces.of(AYN, XBOX_STYLE, GamepadFaces.Layout.XBOX, false);
		assertPrinted(faces, GamepadButton.A, GamepadButton.B, GamepadButton.X, GamepadButton.Y);
		assertLeftToRight(faces, GamepadButton.X, GamepadButton.Y, GamepadButton.A, GamepadButton.B);
		// In the Standard style the lower button, now an A, still comes in as the B it was printed with.
		assertPrinted(GamepadFaces.of(AYN, STANDARD_STYLE, GamepadFaces.Layout.XBOX, false), GamepadButton.B,
				GamepadButton.A, GamepadButton.Y, GamepadButton.X);
	}

	@Test
	void anotherPadWithNintendosLettersKeepsItsNames() {
		final GamepadFaces faces = GamepadFaces.of(0, 0, GamepadFaces.Layout.NINTENDO, false);
		assertPrinted(faces, GamepadButton.A, GamepadButton.B, GamepadButton.X, GamepadButton.Y);
		assertLeftToRight(faces, GamepadButton.Y, GamepadButton.X, GamepadButton.B, GamepadButton.A);
	}

	@Test
	void theOtherButtonsHaveNoPlaceAndKeepTheirName() {
		final GamepadFaces faces = of(AYN, XBOX_STYLE);
		assertEquals(-1, faces.column(GamepadButton.LB));
		assertEquals(GamepadButton.START, faces.printed(GamepadButton.START));
	}

	@Test
	void theLayoutIsReadBackFromTheConfiguration() {
		for (final GamepadFaces.Layout layout : GamepadFaces.Layout.values()) {
			assertEquals(layout, GamepadFaces.Layout.parse(layout.iniValue()));
		}
		assertNull(GamepadFaces.Layout.parse("Auto"));
		assertNull(GamepadFaces.Layout.parse(""));
		assertNull(GamepadFaces.Layout.parse(null));
	}
}
