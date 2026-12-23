package com.etheller.warsmash.input.gamepad;

import java.util.List;

/** Where the D-pad takes the pointer among the buttons of a page: to the nearest one that lies in its direction. */
public final class GamepadHop {
	/** A button off to the side counts as this much farther away than one straight ahead. */
	private static final float ASIDE = 2.5f;
	/** Of two that are as near, the one whose middle is nearer is taken. */
	private static final float MIDDLE = 0.01f;

	private GamepadHop() {
	}

	/**
	 * @param x         where the pointer is, with y down
	 * @param direction a button of the D-pad
	 * @param boxes     the left, top, right and bottom of every button
	 * @return the index of the button to go to, -1 when none lies there
	 */
	public static int next(final float x, final float y, final GamepadButton direction, final List<float[]> boxes) {
		int best = -1;
		float bestWay = Float.MAX_VALUE;
		for (int i = 0; i < boxes.size(); i++) {
			final float[] box = boxes.get(i);
			if ((x >= box[0]) && (x <= box[2]) && (y >= box[1]) && (y <= box[3])) {
				continue;
			}
			final float middleX = (box[0] + box[2]) / 2;
			final float middleY = (box[1] + box[3]) / 2;
			final float ahead;
			final float edge;
			final float aside;
			switch (direction) {
			case DPAD_LEFT:
				ahead = x - middleX;
				edge = x - box[2];
				aside = outside(y, box[1], box[3]);
				break;
			case DPAD_RIGHT:
				ahead = middleX - x;
				edge = box[0] - x;
				aside = outside(y, box[1], box[3]);
				break;
			case DPAD_UP:
				ahead = y - middleY;
				edge = y - box[3];
				aside = outside(x, box[0], box[2]);
				break;
			case DPAD_DOWN:
				ahead = middleY - y;
				edge = box[1] - y;
				aside = outside(x, box[0], box[2]);
				break;
			default:
				return -1;
			}
			if (ahead <= 0) {
				continue;
			}
			final float way = Math.max(0, edge) + (ASIDE * aside)
					+ (MIDDLE * (Math.abs(middleX - x) + Math.abs(middleY - y)));
			if (way < bestWay) {
				bestWay = way;
				best = i;
			}
		}
		return best;
	}

	private static float outside(final float at, final float from, final float to) {
		return Math.max(0, Math.max(from - at, at - to));
	}
}
