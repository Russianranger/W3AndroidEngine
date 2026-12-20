package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tells how long a dead hero still stays dead when a map counts the time itself. Maps start a one-shot timer in the
 * step a hero dies, with the length of the revival, and read it for their own display (a multiboard or a timer
 * window); a script revives the hero when the time has run out, by a timer function, an event trigger, a wait or a
 * periodic check. Nothing here knows how: a timer is tied to a hero by what happened, never by name. When a hero is
 * revived, the one-shot timer started in its death step that ran out at that moment is the hero's revival timer, and
 * its kind (the function it runs, none included) becomes one that revivals were seen to use. The hero's next death is
 * then read from that timer again when it was restarted for this death; the first death of a hero whose timer was
 * never seen to revive it is read from the only timer started in its death step that the script has looked at
 * (TimerGetRemaining and its kin) and that either runs no function or runs one of a kind seen reviving. Anything less
 * certain gives no number.
 * <p>
 * Only for the interface: nothing here changes the game, and a loaded game starts without it.
 */
public final class HeroRevivalWatch {
	/** What the watch asks of a script timer. */
	public interface Probe {
		boolean running(Object timer);

		boolean repeats(Object timer);

		float remaining(Object timer);

		/** The game step the timer was started in. */
		int startTick(Object timer);

		/** The game time, in seconds, the timer was started at, and the length it was started with. */
		double startTime(Object timer);

		float timeout(Object timer);

		/** What names the function the timer runs when it expires, null for none. */
		Object handlerKey(Object timer);
	}

	private static final int RECENT = 128;
	/** Revival times shorter than this are no revival timer of a map (cooldowns, ticks). */
	private static final float MIN_SECONDS = 3f;
	private static final float MAX_SECONDS = 600f;
	/** A revival comes at most this long after the timer ran out (a periodic check) and never earlier than this. */
	private static final double LATE_SECONDS = 2.0;
	private static final double EARLY_SECONDS = 1.0;
	/** The kind of timer that runs no function. */
	private static final Object NO_FUNCTION = new Object();
	/** A timer of a hero's death is started by the script's death event: in the step the hero was killed, or just after. */
	private static final int STEPS_BEFORE_DEATH = 3;
	private static final int STEPS_AFTER_DEATH = 12;

	private static final class Start {
		Object timer;
		int tick;
		double time;
		float timeout;
		boolean read;
		/** The game time the script last read the remaining time at, and the value it got. */
		double readAt;
		float readValue;
		/** The game time a text the script put on a board named the whole number read, and that number. */
		double shownAt;
		int shownValue;
	}

	/** The timer of a hero's last revival, with what the script last read of it. */
	private static final class Link {
		int hero;
		Object timer;
		double readAt;
		float readValue;
		double shownAt = Double.NEGATIVE_INFINITY;
		int shownValue;
	}

	private final Start[] recent = new Start[RECENT];
	private int next;
	/** Functions (or none) of the timers revivals were seen to wait for. */
	private final Set<Object> kinds = new HashSet<>();
	private static final int MAX_LINKS = 64;
	private final Link[] links = new Link[MAX_LINKS];
	private int linkCount;
	/** The script's read of a timer counts as its display for this long (a board refreshes about once a second). */
	private static final double READ_FRESH_SECONDS = 1.5;
	/** A board's text counts as the display of a read when it is set within this long after it. */
	private static final double SHOW_WINDOW_SECONDS = 1.0;
	/** When each hero was last revived: a timer started before that belongs to an earlier life. */
	private final Map<Integer, Double> lastRevived = new HashMap<>();

	public HeroRevivalWatch() {
		for (int i = 0; i < RECENT; i++) {
			this.recent[i] = new Start();
		}
	}

	/** A script started the timer: kept for a while when it can be a revival timer (one shot, a revival's length). */
	public void timerStarted(final Object timer, final boolean periodic, final int tick, final double time,
			final float timeout) {
		if (periodic || (timeout < MIN_SECONDS) || (timeout > MAX_SECONDS)) {
			return;
		}
		final Start start = this.recent[this.next];
		this.next = (this.next + 1) % RECENT;
		start.timer = timer;
		start.tick = tick;
		start.time = time;
		start.timeout = timeout;
		start.read = false;
		start.readAt = Double.NEGATIVE_INFINITY;
		start.shownAt = Double.NEGATIVE_INFINITY;
	}

	/** The script looked at the timer (its elapsed time or length): it is shown somewhere. */
	public void timerSeen(final Object timer) {
		for (final Start start : this.recent) {
			if (start.timer == timer) {
				start.read = true;
			}
		}
	}

	/**
	 * The script read the timer's remaining time and got {@code value} at game time {@code now}: it is shown somewhere,
	 * and the number the script shows is that value cut to whole seconds. The timers of heroes' revivals are found
	 * even when they are no longer among the recent starts.
	 */
	public void timerRead(final Object timer, final float value, final double now) {
		for (final Start start : this.recent) {
			if (start.timer == timer) {
				start.read = true;
				start.readAt = now;
				start.readValue = value;
			}
		}
		for (int i = 0; i < this.linkCount; i++) {
			final Link link = this.links[i];
			if (link.timer == timer) {
				link.readAt = now;
				link.readValue = value;
			}
		}
	}

	/**
	 * A script put text on a board or a label: when it names the whole number the script read from a timer a moment
	 * ago, that is the number the map shows for it, and the console shows it from this moment on, as the board does.
	 */
	public void textShown(final String text, final double now) {
		if (text == null) {
			return;
		}
		for (final Start start : this.recent) {
			if ((start.timer != null) && ((now - start.readAt) <= SHOW_WINDOW_SECONDS)
					&& mentions(text, (int) start.readValue)) {
				start.shownAt = now;
				start.shownValue = (int) start.readValue;
			}
		}
		for (int i = 0; i < this.linkCount; i++) {
			final Link link = this.links[i];
			if (((now - link.readAt) <= SHOW_WINDOW_SECONDS) && mentions(text, (int) link.readValue)) {
				link.shownAt = now;
				link.shownValue = (int) link.readValue;
			}
		}
	}

	/** Whether the text holds the number as a whole run of digits. */
	static boolean mentions(final String text, final int value) {
		final int length = text.length();
		int i = 0;
		while (i < length) {
			if (Character.isDigit(text.charAt(i))) {
				long number = 0;
				int digits = 0;
				while ((i < length) && Character.isDigit(text.charAt(i))) {
					if (digits++ < 9) {
						number = (number * 10) + (text.charAt(i) - '0');
					}
					i++;
				}
				if ((digits < 9) && (number == value)) {
					return true;
				}
			}
			else {
				i++;
			}
		}
		return false;
	}

	/** A hero was revived at game time {@code now}; its death was in step {@code deathTick}. */
	public void revived(final int hero, final int deathTick, final double now, final Probe probe) {
		forget(hero);
		final double previous = this.lastRevived.getOrDefault(hero, Double.NEGATIVE_INFINITY);
		this.lastRevived.put(hero, now);
		Start found = null;
		int count = 0;
		for (final Start start : this.recent) {
			if ((start.timer == null) || !ofDeath(start.tick, deathTick) || (start.time < previous)) {
				continue;
			}
			final double due = start.time + start.timeout;
			if (((due - now) > EARLY_SECONDS) || ((now - due) > LATE_SECONDS) || probe.repeats(start.timer)) {
				continue;
			}
			if ((found == null) || (start.timer != found.timer)) {
				found = start;
				count++;
			}
		}
		if ((count == 1) && (this.linkCount < MAX_LINKS)) {
			final Link link = new Link();
			link.hero = hero;
			link.timer = found.timer;
			link.readAt = found.readAt;
			link.readValue = found.readValue;
			link.shownAt = found.shownAt;
			link.shownValue = found.shownValue;
			this.links[this.linkCount++] = link;
			final Object key = probe.handlerKey(found.timer);
			this.kinds.add(key == null ? NO_FUNCTION : key);
		}
	}

	/** The hero came to life by other means (or left): what was known of its timer is dropped. */
	public void forget(final int hero) {
		for (int i = 0; i < this.linkCount; i++) {
			if (this.links[i].hero == hero) {
				this.links[i] = this.links[--this.linkCount];
				this.links[this.linkCount] = null;
				return;
			}
		}
	}

	private Link linkOf(final int hero) {
		for (int i = 0; i < this.linkCount; i++) {
			if (this.links[i].hero == hero) {
				return this.links[i];
			}
		}
		return null;
	}

	/**
	 * The seconds the dead hero still waits, or a negative number when it cannot be said: the timer its last revival
	 * waited for when that was restarted for this death, else the only timer started in the death step that the script
	 * has looked at. When the script reads that timer regularly (a read not older than {@link #READ_FRESH_SECONDS}) the
	 * answer is the whole number it got at its last read, cut like the script cuts it, so that the console and the
	 * map's own board change together (the board shows 0 for the last second, so does the console); else the live
	 * remaining time.
	 */
	public float seconds(final int hero, final int deathTick, final double now, final Probe probe) {
		final Link link = linkOf(hero);
		final double since = this.lastRevived.getOrDefault(hero, Double.NEGATIVE_INFINITY);
		if ((link != null) && ofDeath(probe.startTick(link.timer), deathTick) && (probe.startTime(link.timer) >= since)) {
			if (usable(link.timer, deathTick, probe, false) && !probe.running(link.timer)) {
				// Ran out: the board keeps the last number the script put on it until the hero is revived.
				final double started = probe.startTime(link.timer);
				if (link.shownAt >= started) {
					return link.shownValue;
				}
				return link.readAt >= started ? (int) link.readValue : -1;
			}
			if (usable(link.timer, deathTick, probe, true)) {
				return shown(link.timer, link.readAt, link.readValue, link.shownAt, link.shownValue, now, probe);
			}
		}
		Start found = null;
		int count = 0;
		for (final Start start : this.recent) {
			if ((start.timer == null) || !ofDeath(start.tick, deathTick) || (start.time < since) || !start.read
					|| !usableFirst(start.timer, probe)) {
				continue;
			}
			if ((found == null) || (start.timer != found.timer)) {
				found = start;
				count++;
			}
		}
		return count == 1 ? shown(found.timer, found.readAt, found.readValue, found.shownAt, found.shownValue, now, probe)
				: -1;
	}

	private static float shown(final Object timer, final double readAt, final float readValue, final double shownAt,
			final int shownValue, final double now, final Probe probe) {
		if ((now - shownAt) <= READ_FRESH_SECONDS) {
			return shownValue;
		}
		if ((now - readAt) <= READ_FRESH_SECONDS) {
			return (int) readValue;
		}
		// Whole seconds cut off, as the game's own timer window shows them (and as the scripts' R2I does).
		return (int) Math.max(0, probe.remaining(timer));
	}

	private static boolean ofDeath(final int startTick, final int deathTick) {
		return (startTick >= (deathTick - STEPS_BEFORE_DEATH)) && (startTick <= (deathTick + STEPS_AFTER_DEATH));
	}

	/**
	 * A timer for a hero whose revival was never seen: of a known kind, or one that runs no function at all and is
	 * only there to be read (a display timer); a timer that runs a function of a kind not seen reviving may be for
	 * anything.
	 */
	private boolean usableFirst(final Object timer, final Probe probe) {
		if (!probe.running(timer) || probe.repeats(timer)) {
			return false;
		}
		final Object key = probe.handlerKey(timer);
		return (key == null) || this.kinds.contains(key);
	}

	/**
	 * A timer of a kind seen reviving that is one-shot; running, unless the script still shows it (a timer that ran out
	 * keeps its last number on the board until the hero is revived).
	 */
	private boolean usable(final Object timer, final int deathTick, final Probe probe, final boolean needRunning) {
		if ((needRunning && !probe.running(timer)) || probe.repeats(timer)) {
			return false;
		}
		final Object key = probe.handlerKey(timer);
		return this.kinds.contains(key == null ? NO_FUNCTION : key);
	}

	public boolean hasLearned() {
		return !this.kinds.isEmpty();
	}
}
