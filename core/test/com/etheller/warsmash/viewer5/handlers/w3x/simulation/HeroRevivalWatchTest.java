package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HeroRevivalWatchTest {
	private static final class FakeTimer {
		boolean running = true;
		boolean repeats;
		double now;
		double startTime;
		float timeout;
		int startTick;
		Object handler;

		FakeTimer(final Object handler, final int startTick, final double startTime, final float timeout) {
			this.handler = handler;
			this.startTick = startTick;
			this.startTime = startTime;
			this.timeout = timeout;
		}

		void restart(final int tick, final double time, final float length) {
			this.startTick = tick;
			this.startTime = time;
			this.timeout = length;
			this.running = true;
		}
	}

	private static double clock;

	private static final HeroRevivalWatch.Probe PROBE = new HeroRevivalWatch.Probe() {
		@Override
		public boolean running(final Object timer) {
			return ((FakeTimer) timer).running;
		}

		@Override
		public boolean repeats(final Object timer) {
			return ((FakeTimer) timer).repeats;
		}

		@Override
		public float remaining(final Object timer) {
			final FakeTimer t = (FakeTimer) timer;
			return (float) ((t.startTime + t.timeout) - clock);
		}

		@Override
		public int startTick(final Object timer) {
			return ((FakeTimer) timer).startTick;
		}

		@Override
		public double startTime(final Object timer) {
			return ((FakeTimer) timer).startTime;
		}

		@Override
		public float timeout(final Object timer) {
			return ((FakeTimer) timer).timeout;
		}

		@Override
		public Object handlerKey(final Object timer) {
			return ((FakeTimer) timer).handler;
		}
	};

	private static FakeTimer start(final HeroRevivalWatch watch, final Object handler, final int tick,
			final double time, final float length) {
		final FakeTimer timer = new FakeTimer(handler, tick, time, length);
		watch.timerStarted(timer, false, tick, time, length);
		return timer;
	}

	@Test
	void theTimerThatRanOutAtTheRevivalIsTheHeroesAndIsFollowedAtTheNextDeath() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer revival = start(watch, null, 100, 5.0, 30f);
		// The killer's streak timer starts in the same step and runs out earlier.
		start(watch, null, 100, 5.0, 18f);
		watch.revived(7, 100, 35.4, PROBE);
		clock = 400;
		revival.restart(2000, 400.0, 44f);
		clock = 410;
		assertEquals(34f, watch.seconds(7, 2000, clock, PROBE), 0.01);
		// A later restart (a changed time) is followed.
		revival.restart(2000, 400.0, 50f);
		assertEquals(40f, watch.seconds(7, 2000, clock, PROBE), 0.01);
	}

	@Test
	void aRecycledTimerStartedBeforeTheDeathOrStoppedIsNotRead() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer revival = start(watch, null, 100, 5.0, 30f);
		watch.revived(7, 100, 35.0, PROBE);
		clock = 100;
		revival.restart(1500, 90.0, 20f);
		assertTrue(watch.seconds(7, 2000, clock, PROBE) < 0, "started before the death");
		revival.restart(2000, 100.0, 20f);
		revival.running = false;
		assertTrue(watch.seconds(7, 2000, clock, PROBE) < 0, "stopped");
		revival.running = true;
		revival.repeats = true;
		assertTrue(watch.seconds(7, 2000, clock, PROBE) < 0, "periodic");
	}

	@Test
	void aRevivalThatDoesNotFallOnATimerOfTheDeathStepLinksNothing() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		start(watch, null, 100, 5.0, 30f);
		watch.revived(7, 100, 12.0, PROBE);
		assertTrue(!watch.hasLearned(), "revived long before the timer ran out");
		watch.revived(7, 100, 80.0, PROBE);
		assertTrue(!watch.hasLearned(), "revived long after");
		final HeroRevivalWatch periodic = new HeroRevivalWatch();
		final FakeTimer sweep = new FakeTimer(null, 100, 5.0, 30f);
		sweep.repeats = true;
		periodic.timerStarted(sweep, true, 100, 5.0, 30f);
		periodic.revived(7, 100, 35.0, PROBE);
		assertTrue(!periodic.hasLearned());
	}

	@Test
	void aFirstDeathIsReadFromTheOnlyTimerOfAKnownKindThatTheScriptLooksAt() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		start(watch, null, 100, 5.0, 30f);
		watch.revived(3, 100, 35.0, PROBE);
		clock = 300;
		final FakeTimer mine = start(watch, null, 500, 300.0, 42f);
		assertTrue(watch.seconds(9, 500, clock, PROBE) < 0, "nobody looked at it");
		watch.timerSeen(mine);
		assertEquals(42f, watch.seconds(9, 500, clock, PROBE), 0.01);
		assertTrue(watch.seconds(9, 700, clock, PROBE) < 0, "another death");
		final FakeTimer other = start(watch, null, 500, 300.0, 60f);
		watch.timerSeen(other);
		assertTrue(watch.seconds(9, 500, clock, PROBE) < 0, "two in one step");
	}

	@Test
	void aFirstDeathBeforeAnyRevivalWasSeenReadsOnlyADisplayTimerTheScriptLooksAt() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		clock = 10;
		final FakeTimer unread = start(watch, null, 50, 10.0, 30f);
		assertTrue(watch.seconds(9, 50, clock, PROBE) < 0, "nobody looked at it");
		watch.timerSeen(unread);
		assertEquals(30f, watch.seconds(9, 50, clock, PROBE), 0.01, "a display timer, looked at, alone in the death step");
		final FakeTimer second = start(watch, null, 52, 10.1, 20f);
		watch.timerSeen(second);
		assertTrue(watch.seconds(9, 50, clock, PROBE) < 0, "two display timers: nothing");
	}

	@Test
	void aTimerThatRunsAFunctionOfAnUnknownKindIsNotTaken() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		clock = 10;
		final FakeTimer function = start(watch, "streak", 300, 12.0, 20f);
		watch.timerSeen(function);
		assertTrue(watch.seconds(9, 300, clock, PROBE) < 0, "a timer that runs a function may be for anything");
		start(watch, "streak", 40, 1.0, 5f);
		// Once a revival was seen to wait for that function, it is taken.
		final HeroRevivalWatch learned = new HeroRevivalWatch();
		final FakeTimer revival = start(learned, "revive", 100, 5.0, 30f);
		learned.revived(3, 100, 35.0, PROBE);
		clock = 300;
		final FakeTimer next = start(learned, "revive", 500, 300.0, 42f);
		learned.timerSeen(next);
		assertEquals(42f, learned.seconds(9, 500, clock, PROBE), 0.01);
		assertTrue(revival.running);
	}

	@Test
	void twoHeroesDyingTogetherAreToldApartByTheirRevivals() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer a = start(watch, null, 100, 5.0, 30f);
		final FakeTimer b = start(watch, null, 100, 5.0, 50f);
		watch.revived(1, 100, 35.2, PROBE);
		watch.revived(2, 100, 55.1, PROBE);
		clock = 200;
		a.restart(900, 200.0, 40f);
		b.restart(900, 200.0, 60f);
		clock = 210;
		assertEquals(30f, watch.seconds(1, 900, clock, PROBE), 0.01);
		assertEquals(50f, watch.seconds(2, 900, clock, PROBE), 0.01);
	}
	@Test
	void aTimerTheScriptReadsRegularlyShowsTheWholeNumberItGotAtItsLastRead() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer revival = start(watch, null, 100, 5.0, 60f);
		watch.revived(7, 100, 65.0, PROBE);
		clock = 500;
		revival.restart(2000, 500.0, 60f);
		// The script reads 31.6 at 528.4 and shows 31; the console shows 31 although the live time says 31.6 or 30.9.
		clock = 528.4;
		watch.timerRead(revival, 31.6f, 528.4);
		assertEquals(31f, watch.seconds(7, 2000, 528.4, PROBE));
		clock = 529.0;
		assertEquals(31f, watch.seconds(7, 2000, 529.0, PROBE), "unchanged until the script reads again");
		watch.timerRead(revival, 30.6f, 529.4);
		clock = 529.4;
		assertEquals(30f, watch.seconds(7, 2000, 529.4, PROBE));
		// The last whole second: the board shows 0 for 0.x, so does the console, until the hero is revived.
		watch.timerRead(revival, 0.6f, 559.4);
		clock = 559.5;
		assertEquals(0f, watch.seconds(7, 2000, 559.5, PROBE));
	}

	@Test
	void aTimerNoLongerReadFallsBackToTheLiveTime() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer revival = start(watch, null, 100, 5.0, 60f);
		watch.revived(7, 100, 65.0, PROBE);
		clock = 500;
		revival.restart(2000, 500.0, 60f);
		watch.timerRead(revival, 40.2f, 519.8);
		clock = 521.0;
		assertEquals(40f, watch.seconds(7, 2000, 521.0, PROBE));
		clock = 530.0;
		assertEquals(30f, watch.seconds(7, 2000, 530.0, PROBE), 0.01, "the read is older than 1.5 s: the live time");
		clock = 530.7;
		assertEquals(29f, watch.seconds(7, 2000, 530.7, PROBE), "the live time is cut to whole seconds, as the timer window does");
	}

	@Test
	void theLinkedTimerIsFoundWhenItIsNoLongerAmongTheRecentStarts() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer revival = start(watch, null, 100, 5.0, 60f);
		watch.revived(7, 100, 65.0, PROBE);
		clock = 500;
		revival.restart(2000, 500.0, 60f);
		for (int i = 0; i < 400; i++) {
			start(watch, "other", 2001 + i, 500.0, 10f);
		}
		clock = 510;
		watch.timerRead(revival, 49.5f, 510.0);
		assertEquals(49f, watch.seconds(7, 2000, 510.0, PROBE));
	}
	@Test
	void theConsoleFollowsTheNumberTheScriptPutOnItsBoardNotEveryRead() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer revival = start(watch, null, 100, 5.0, 60f);
		watch.revived(7, 100, 65.0, PROBE);
		clock = 500;
		revival.restart(2000, 500.0, 60f);
		// One reader reads 30.6 at 530.0 and its board text comes 0.2 s later.
		watch.timerRead(revival, 30.6f, 530.0);
		clock = 530.1;
		assertEquals(30f, watch.seconds(7, 2000, 530.1, PROBE), "no board text yet: the read value");
		watch.textShown("Name (30) 3/4/5", 530.2);
		assertEquals(30f, watch.seconds(7, 2000, 530.2, PROBE));
		// Another reader gets 29.8 at 530.9, the board still says 30 until its own text comes.
		watch.timerRead(revival, 29.8f, 530.9);
		assertEquals(30f, watch.seconds(7, 2000, 531.0, PROBE));
		watch.textShown("Name (29) 3/4/5", 531.2);
		assertEquals(29f, watch.seconds(7, 2000, 531.2, PROBE));
	}

	@Test
	void aTextHoldsANumberOnlyAsAWholeRunOfDigits() {
		assertTrue(HeroRevivalWatch.mentions("[Allied: 45 ]", 45));
		assertTrue(HeroRevivalWatch.mentions("(0/1/0 - 0/0 - 0)", 1));
		assertTrue(!HeroRevivalWatch.mentions("[Allied: 145 ]", 45));
		assertTrue(!HeroRevivalWatch.mentions("no digits", 0));
		assertTrue(HeroRevivalWatch.mentions("x 0", 0));
	}
	@Test
	void aTimerThatRanOutKeepsItsLastNumberUntilTheHeroIsRevived() {
		final HeroRevivalWatch watch = new HeroRevivalWatch();
		final FakeTimer revival = start(watch, null, 100, 5.0, 60f);
		watch.revived(7, 100, 65.0, PROBE);
		clock = 500;
		revival.restart(2000, 500.0, 60f);
		watch.timerRead(revival, 0.4f, 559.8);
		watch.textShown("Name (0)", 559.9);
		revival.running = false;
		clock = 560.3;
		assertEquals(0f, watch.seconds(7, 2000, 560.3, PROBE), "the board still says 0 until the hero is revived");
		clock = 575.0;
		assertEquals(0f, watch.seconds(7, 2000, 575.0, PROBE), "the board keeps showing 0 until the hero is revived");
		final HeroRevivalWatch unread = new HeroRevivalWatch();
		final FakeTimer plain = start(unread, null, 100, 5.0, 60f);
		unread.revived(7, 100, 65.0, PROBE);
		plain.restart(2000, 500.0, 60f);
		plain.running = false;
		assertTrue(unread.seconds(7, 2000, 575.0, PROBE) < 0, "nothing was ever read in this life");
	}
}
