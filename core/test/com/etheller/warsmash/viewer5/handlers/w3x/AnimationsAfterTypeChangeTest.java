package com.etheller.warsmash.viewer5.handlers.w3x;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.IdentityHashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.utils.IntMap;
import com.etheller.warsmash.testing.TestObjects;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderWidget.UnitAnimationListenerImpl;
import com.etheller.warsmash.viewer5.handlers.w3x.simthread.BufferedAnimationListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simthread.FrameEventSink;
import com.etheller.warsmash.viewer5.handlers.w3x.simthread.RenderEventPool;
import com.etheller.warsmash.viewer5.handlers.w3x.simthread.SimFrameRing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

/**
 * Whose model a unit's animations reach. A unit that changes its type gets a new model: without a sequence a model
 * never works out its bones again, so it would stay where it was made while the unit walks on.
 */
class AnimationsAfterTypeChangeTest {
	private static final int HANDLE = 0x100010;

	private FrameEventSink sink;
	private MapViewerSimThread thread;
	private IntMap<Object> listeners;

	@BeforeEach
	void makeThread() {
		this.thread = TestObjects.allocate(MapViewerSimThread.class);
		this.listeners = new IntMap<>();
		final RenderEventPool pool = new RenderEventPool();
		this.sink = new FrameEventSink(new SimFrameRing(4, pool), pool, () -> 0);
		TestObjects.set(this.thread, "sink", this.sink);
		TestObjects.set(this.thread, "units", new IntMap<>());
		TestObjects.set(this.thread, "listeners", this.listeners);
		TestObjects.set(this.thread, "madeAhead", new IdentityHashMap<>());
		TestObjects.set(this.thread, "unseeded", new HashSet<>());
	}

	private static CUnit unit() {
		final CUnit unit = TestObjects.allocate(CUnit.class);
		TestObjects.set(unit, "handleId", HANDLE);
		return unit;
	}

	private static UnitAnimationListenerImpl model() {
		return TestObjects.allocate(UnitAnimationListenerImpl.class);
	}

	@Test
	void unitOfTheMapPlaysOnItsNewModel() {
		final CUnit unit = unit();
		this.thread.attachAnimationListener(unit, model());
		final UnitAnimationListenerImpl changed = model();
		this.thread.attachAnimationListener(unit, changed);
		assertSame(changed, this.listeners.get(HANDLE));
		assertFalse(this.thread.isAwaitingCreationEvents(unit));
		final UnitAnimationListenerImpl changedBack = model();
		this.thread.attachAnimationListener(unit, changedBack);
		assertSame(changedBack, this.listeners.get(HANDLE));
	}

	@Test
	void unitMadeInTheGamePlaysOnItsNewModel() {
		final CUnit unit = unit();
		unit.setUnitAnimationListener(new BufferedAnimationListener(this.sink, HANDLE));
		final UnitAnimationListenerImpl first = model();
		this.thread.attachAnimationListener(unit, first);
		assertNull(this.listeners.get(HANDLE));
		assertTrue(this.thread.isAwaitingCreationEvents(unit));
		this.thread.unitMade(HANDLE, unit);
		assertSame(first, this.listeners.get(HANDLE));
		final UnitAnimationListenerImpl changed = model();
		this.thread.attachAnimationListener(unit, changed);
		assertSame(changed, this.listeners.get(HANDLE));
		assertFalse(this.thread.isAwaitingCreationEvents(unit));
	}

	@Test
	void unitWithAHandleGivenOutAgainWaitsForItsCreation() {
		final CUnit before = unit();
		final UnitAnimationListenerImpl old = model();
		this.thread.attachAnimationListener(before, old);
		final CUnit after = unit();
		after.setUnitAnimationListener(new BufferedAnimationListener(this.sink, HANDLE));
		this.thread.attachAnimationListener(after, model());
		assertSame(old, this.listeners.get(HANDLE));
		assertTrue(this.thread.isAwaitingCreationEvents(after));
	}
}
