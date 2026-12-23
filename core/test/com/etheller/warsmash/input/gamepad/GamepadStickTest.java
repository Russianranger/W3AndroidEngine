package com.etheller.warsmash.input.gamepad;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GamepadStickTest {
	private final GamepadStick stick = new GamepadStick();

	@Test
	void aSmallLeanCountsForNothingInAnyDirection() {
		this.stick.set(0.1f, 0.1f, 0.15f, 1);
		assertFalse(this.stick.isPushed());
		assertEquals(0, this.stick.x());
		// Neither axis is past the dead zone alone, but the stick is.
		this.stick.set(0.12f, 0.12f, 0.15f, 1);
		assertTrue(this.stick.isPushed());
	}

	@Test
	void thePushStartsFromZeroPastTheDeadZone() {
		this.stick.set(0.16f, 0, 0.15f, 1);
		assertTrue(this.stick.x() > 0);
		assertTrue(this.stick.x() < 0.03f);
	}

	@Test
	void theWholePushIsReachedBeforeTheRimAndNeverPassed() {
		this.stick.set(0.95f, 0, 0.15f, 1.8f);
		assertEquals(1, this.stick.x(), 1e-4f);
		// The corner of a stick that reports a square.
		this.stick.set(1, -1, 0.15f, 1.8f);
		assertEquals(1, this.stick.strength(), 1e-4f);
		assertEquals(-this.stick.x(), this.stick.y(), 1e-6f);
	}

	@Test
	void aCurveMakesTheStartGentler() {
		this.stick.set(0, 0.5f, 0.15f, 1);
		final float straight = this.stick.y();
		this.stick.set(0, 0.5f, 0.15f, 1.8f);
		assertTrue(this.stick.y() < straight);
		assertTrue(this.stick.y() > 0);
	}

	@Test
	void anAxisThatReportsNoNumberIsNoPush() {
		this.stick.set(Float.NaN, 0.5f, 0.15f, 1);
		assertFalse(this.stick.isPushed());
	}
}
