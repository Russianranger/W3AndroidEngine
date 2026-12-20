package com.etheller.warsmash.viewer5.handlers.w3x.ui;

/**
 * Tells a tap on the learn plus of a round skill button from a tap on the button itself. What a tap does is settled when
 * the finger comes down, so one that slides between the two, or under which the plus goes away, never does the other;
 * and for a moment after a skill was learned the buttons that had a plus take no tap there, so a tap too many casts
 * nothing.
 */
final class ArenaLearnTap {
	/** What the tap that began will do when it ends. */
	enum Intent {
		NONE, LEARN, CAST
	}

	/** How long after a learning tap, or a swallowed one, the next stray tap is still taken for one. */
	static final long GUARD_MILLIS = 600;
	/** The distance of the plus's middle from the button's along both axes, in radii of the button. */
	static final float PLUS_CENTER = 0.74f;
	/** How far round its middle the plus is tapped: past its picture, as it is small under a thumb. */
	private static final float PLUS_REACH = 0.62f;
	/** This near its middle the plus is tapped even where a neighbouring button lies under it. */
	private static final float PLUS_CORE = 0.36f;

	private final boolean[] hadPlus;
	private int learned = -1;
	private long guardUntil = Long.MIN_VALUE;
	private Intent intent = Intent.NONE;

	ArenaLearnTap(final int buttons) {
		this.hadPlus = new boolean[buttons];
	}

	/** Whether the point is on the plus at the top right of a button, with a thumb's margin round it. */
	static boolean onPlus(final float[] circle, final float x, final float y) {
		return plusDistance(circle, x, y) <= (circle[2] * PLUS_REACH);
	}

	/** Whether the point is on the picture of the plus itself, which is drawn over a neighbouring button. */
	static boolean onPlusCore(final float[] circle, final float x, final float y) {
		return plusDistance(circle, x, y) <= (circle[2] * PLUS_CORE);
	}

	private static float plusDistance(final float[] circle, final float x, final float y) {
		final float dx = x - (circle[0] + (circle[2] * PLUS_CENTER));
		final float dy = y - (circle[1] + (circle[2] * PLUS_CENTER));
		return (float) Math.sqrt((dx * dx) + (dy * dy));
	}

	/** Whether the button's plus takes a tap: it is shown, or it was until the tap that learned a moment ago. */
	boolean plusTakes(final int button, final boolean learnable, final long now) {
		return learnable || ((now < this.guardUntil) && this.hadPlus[button]);
	}

	/**
	 * A finger came down on the button.
	 *
	 * @param usable whether the button itself does something: a skill that is not learned has only its plus
	 */
	Intent down(final int button, final boolean learnable, final boolean usable, final boolean onPlus,
			final long now) {
		if (learnable && (onPlus || !usable)) {
			this.intent = Intent.LEARN;
		}
		else if ((now < this.guardUntil) && ((onPlus && this.hadPlus[button]) || (button == this.learned))) {
			this.intent = Intent.NONE;
			if (onPlus) {
				this.guardUntil = now + GUARD_MILLIS;
			}
		}
		else {
			this.intent = Intent.CAST;
		}
		return this.intent;
	}

	/** What the finger that is down would do. */
	Intent pressed() {
		return this.intent;
	}

	/** What the tap that ends now does; a plus that went away under the finger leaves nothing to do. */
	Intent up(final boolean learnable) {
		final Intent result = (this.intent == Intent.LEARN) && !learnable ? Intent.NONE : this.intent;
		this.intent = Intent.NONE;
		return result;
	}

	/** A skill is being learned through the button; {@link #noteLearnable} then tells which buttons have a plus. */
	void learned(final int button, final long now) {
		this.learned = button;
		this.guardUntil = now + GUARD_MILLIS;
	}

	void noteLearnable(final int button, final boolean learnable) {
		this.hadPlus[button] = learnable;
	}

	void reset() {
		this.learned = -1;
		this.guardUntil = Long.MIN_VALUE;
		this.intent = Intent.NONE;
	}
}
