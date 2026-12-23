package com.etheller.warsmash.input.gamepad;

import java.util.Locale;

/**
 * Where a pad has its four face buttons, and how the system names them. The two can differ: AYN's handhelds print
 * Nintendo's letters and give each button the name of the Xbox button in its place while their Controller style is
 * Xbox. A button always does what is chosen for the letter printed on it, and the letter the screen shows for a place
 * is the one the player finds there.
 */
public final class GamepadFaces {
	/** The places of the four letters, from left to right. */
	public enum Layout {
		/** X left, Y top, A bottom, B right. */
		XBOX(GamepadButton.X, GamepadButton.Y, GamepadButton.A, GamepadButton.B),
		/** Y left, X top, B bottom, A right. */
		NINTENDO(GamepadButton.Y, GamepadButton.X, GamepadButton.B, GamepadButton.A);

		private final GamepadButton[] leftToRight;

		Layout(final GamepadButton... leftToRight) {
			this.leftToRight = leftToRight;
		}

		private int column(final GamepadButton button) {
			for (int i = 0; i < this.leftToRight.length; i++) {
				if (this.leftToRight[i] == button) {
					return i;
				}
			}
			return -1;
		}

		/** The value of the layout in the [Gamepad] section of warsmash.ini. */
		public String iniValue() {
			return this == XBOX ? "Xbox" : "Nintendo";
		}

		/** @return the layout the text names, or null, which leaves it to the pad */
		public static Layout parse(final String value) {
			final String name = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
			for (final Layout layout : values()) {
				if (layout.name().equals(name)) {
					return layout;
				}
			}
			return null;
		}
	}

	/** The built-in pads of AYN's handhelds (Odin, Thor). */
	private static final int VENDOR_AYN = 0x2020;
	/** Their product id while Controller style is Xbox; the Standard style has another. */
	private static final int PRODUCT_AYN_XBOX_STYLE = 0x0112;

	public static final GamepadFaces XBOX = new GamepadFaces(Layout.XBOX, Layout.XBOX);
	/** The value in the [Gamepad] section of warsmash.ini that leaves the layout to the pad. */
	public static final String AUTO = "Auto";

	private final Layout printed;
	private final Layout named;

	/**
	 * @param printed where the pad has its letters
	 * @param named   the places the system takes the letters to be in
	 */
	GamepadFaces(final Layout printed, final Layout named) {
		this.printed = printed;
		this.named = named;
	}

	/**
	 * The face buttons of a pad by its ids; one that is not known is taken for an Xbox pad, as Android itself does.
	 *
	 * @param chosen where the player says the letters are, null to leave it to the ids
	 * @param swap   whether the player says that A does what B should
	 */
	public static GamepadFaces of(final int vendorId, final int productId, final Layout chosen, final boolean swap) {
		final boolean ayn = vendorId == VENDOR_AYN;
		final Layout printed = chosen != null ? chosen : ayn ? Layout.NINTENDO : Layout.XBOX;
		// Only for AYN's pads do the ids tell the system's names; elsewhere they are taken to be the printed letters.
		final Layout named = !ayn ? printed : productId == PRODUCT_AYN_XBOX_STYLE ? Layout.XBOX : Layout.NINTENDO;
		return new GamepadFaces(printed, swap ? other(named) : named);
	}

	private static Layout other(final Layout layout) {
		return layout == Layout.XBOX ? Layout.NINTENDO : Layout.XBOX;
	}

	/** @return the button by its print, from the one the system named */
	public GamepadButton printed(final GamepadButton systemName) {
		final int column = this.named.column(systemName);
		return column < 0 ? systemName : this.printed.leftToRight[column];
	}

	/** @return the place of a face button from left (0) to right (3), -1 for any other button */
	public int column(final GamepadButton button) {
		return this.printed.column(button);
	}

	@Override
	public boolean equals(final Object other) {
		return (other instanceof GamepadFaces) && (((GamepadFaces) other).printed == this.printed)
				&& (((GamepadFaces) other).named == this.named);
	}

	@Override
	public int hashCode() {
		return (this.printed.ordinal() * 2) + this.named.ordinal();
	}
}
