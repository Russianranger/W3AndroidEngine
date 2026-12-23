package com.etheller.warsmash.input.gamepad;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** The D-pad among the buttons of a launcher page. */
class GamepadHopTest {
	private final List<float[]> boxes = new ArrayList<>();

	private int box(final float left, final float top, final float width, final float height) {
		this.boxes.add(new float[] { left, top, left + width, top + height });
		return this.boxes.size() - 1;
	}

	private int next(final int from, final GamepadButton direction) {
		final float[] box = this.boxes.get(from);
		return GamepadHop.next((box[0] + box[2]) / 2, (box[1] + box[3]) / 2, direction, this.boxes);
	}

	@Test
	void aListIsWalkedLineByLine() {
		final int first = box(100, 100, 400, 80);
		final int second = box(100, 190, 400, 80);
		final int third = box(100, 280, 400, 80);
		assertEquals(second, next(first, GamepadButton.DPAD_DOWN));
		assertEquals(third, next(second, GamepadButton.DPAD_DOWN));
		assertEquals(-1, next(third, GamepadButton.DPAD_DOWN));
		assertEquals(first, next(second, GamepadButton.DPAD_UP));
		assertEquals(-1, next(first, GamepadButton.DPAD_LEFT));
	}

	@Test
	void theWayFromARailToThePageBesideItTakesTheButtonAtThatHeight() {
		final int rail = box(0, 400, 200, 80);
		box(300, 100, 600, 80);
		final int beside = box(300, 380, 600, 80);
		box(300, 700, 600, 80);
		assertEquals(beside, next(rail, GamepadButton.DPAD_RIGHT));
		assertEquals(rail, next(beside, GamepadButton.DPAD_LEFT));
	}

	@Test
	void aButtonStraightAheadIsTakenBeforeANearerOneAside() {
		final int from = box(100, 100, 100, 100);
		box(350, 220, 100, 100);
		final int ahead = box(320, 100, 100, 100);
		assertEquals(ahead, next(from, GamepadButton.DPAD_RIGHT));
	}

	@Test
	void theFirstStepFromAnEmptyPlaceFindsTheNearestInThatDirection() {
		final int left = box(100, 480, 100, 40);
		final int right = box(900, 480, 100, 40);
		assertEquals(left, GamepadHop.next(500, 500, GamepadButton.DPAD_LEFT, this.boxes));
		assertEquals(right, GamepadHop.next(500, 500, GamepadButton.DPAD_RIGHT, this.boxes));
		assertEquals(-1, GamepadHop.next(500, 500, GamepadButton.DPAD_UP, List.of()));
		assertEquals(-1, GamepadHop.next(500, 500, GamepadButton.A, this.boxes));
	}
}
