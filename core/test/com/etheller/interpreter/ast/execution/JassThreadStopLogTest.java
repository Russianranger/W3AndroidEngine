package com.etheller.interpreter.ast.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.Collections;

import org.junit.jupiter.api.Test;

import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.util.JassProgram;

import net.warsmash.parsers.jass.SmashJassParser;

/**
 * A script that stops its own thread at the same place over and over (the DotA AI map does it on every attack) writes
 * the first stop of a place and every tenfold count after it, not one line each; the thread stops every time.
 */
class JassThreadStopLogTest {
	private static final String SCRIPT = String.join("\n", //
			"globals", //
			"    integer zero = 0", //
			"    integer sink = 0", //
			"endglobals", //
			"function Unset takes nothing returns nothing", //
			"    local integer i", //
			"    set sink = i + 1", //
			"endfunction", //
			"function Divide takes nothing returns nothing", //
			"    set sink = 7 / zero", //
			"endfunction", //
			"");

	private static int count(final String text, final String needle) {
		int found = 0;
		for (int at = text.indexOf(needle); at >= 0; at = text.indexOf(needle, at + 1)) {
			found++;
		}
		return found;
	}

	@Test
	void repeatedStopsAtOnePlaceLogOnceAndAtTenfoldCounts() throws Exception {
		final JassProgram program = new JassProgram();
		new SmashJassParser(new StringReader(SCRIPT)).scanAndParse("test.j", program);
		program.initialize();
		final PrintStream previous = System.err;
		final ByteArrayOutputStream captured = new ByteArrayOutputStream();
		System.setErr(new PrintStream(captured, true));
		int halted = 0;
		try {
			for (int run = 0; run < 120; run++) {
				for (final String function : new String[] { "Unset", "Divide" }) {
					final JassThread thread = program.getGlobalScope().createThread(function,
							Collections.emptyList(), TriggerExecutionScope.EMPTY);
					program.getGlobalScope().runThreadUntilCompletion(thread);
					if (thread.isHalted()) {
						halted++;
					}
				}
			}
		}
		finally {
			System.setErr(previous);
		}
		final String log = captured.toString();
		assertEquals(240, halted);
		assertEquals(3, count(log, "read of a local that was never set"), log);
		assertEquals(3, count(log, "division by zero"), log);
		assertTrue(log.contains("(stop number 100 at this place)"), log);
		assertTrue(log.contains("(stop number 10 at this place)"), log);
		assertEquals(0, count(log, "(stop number 11 "), log);
	}
}
