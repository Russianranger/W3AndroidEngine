package com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers;

/**
 * The 0.03 s unit tick, counted like the game counts it: a float length added to the float time of the tick before,
 * each sum dropped to the float below it, so the ticks run a little ahead of whole multiples of 0.03 and the gap grows
 * through a span. A timer counted the same way meets them where the original game does.
 */
public final class CUnitClock {
	public static final float PERIOD = 0.03f;
	/** Beyond this the ticks are taken as whole multiples; no game lasts so long. */
	private static final double LAST_COUNTED_TIME = 4 * 3600;

	private double[] ticks = new double[4096];
	private int count = 1;

	/** The index of the last tick at or before the given game time (tick 0 is the start of the game). */
	public int indexAt(final double time) {
		if (!(time < LAST_COUNTED_TIME)) {
			return (int) (time / PERIOD);
		}
		extendPast(time);
		int low = 0;
		int high = this.count - 1;
		while (low < high) {
			final int middle = (low + high + 1) >>> 1;
			if (this.ticks[middle] <= time) {
				low = middle;
			}
			else {
				high = middle - 1;
			}
		}
		return low;
	}

	/** The time of the first tick after the given game time. */
	public double nextTickAfter(final double time) {
		if (!(time < LAST_COUNTED_TIME)) {
			return (Math.floor(time / PERIOD) + 1) * PERIOD;
		}
		final int index = indexAt(time);
		return this.ticks[index + 1];
	}

	private void extendPast(final double time) {
		while (this.ticks[this.count - 1] <= time) {
			if (this.count == this.ticks.length) {
				this.ticks = java.util.Arrays.copyOf(this.ticks, this.count * 2);
			}
			this.ticks[this.count] = CTimer.timeAfter(this.ticks[this.count - 1], PERIOD);
			this.count++;
		}
	}
}
