package com.etheller.warsmash.viewer5.handlers.w3x.save;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.etheller.interpreter.ast.util.JassParseCache;
import com.etheller.interpreter.ast.util.JassProgram;

/**
 * A saved game knows a script function by the hash of its instructions. Saves are out there with these, so a change of
 * how the instructions are held must not change them.
 */
class SavedScriptHashTest {
	private static final String SCRIPT = String.join("\n", //
			"type unit extends handle", //
			"globals", //
			"    integer g = 3", //
			"    unit u", //
			"    real array r", //
			"endglobals", //
			"native Make takes integer x, real y returns unit", //
			"function Leaf takes integer x returns integer", //
			"    return x * 2 + g", //
			"endfunction", //
			"function Count takes integer n, real q returns integer", //
			"    local integer i = 0", //
			"    local integer array a", //
			"    local unit w", //
			"    loop", //
			"        exitwhen i >= n and not (q > 2.5 or i == 7)", //
			"        if i == 3 then", //
			"            set a[i] = Leaf(i)", //
			"        elseif i > 4 then", //
			"            set g = g + -a[3]", //
			"        else", //
			"            set r[i] = q", //
			"        endif", //
			"        set i = i + 1", //
			"    endloop", //
			"    set w = Make(i, 1.5)", //
			"    call Leaf(g)", //
			"    return i", //
			"endfunction", //
			"function Same takes integer n, real q returns code", //
			"    return function Leaf", //
			"endfunction", //
			"");

	@Test
	void functionsKeepTheHashesOfEarlierSaves() throws Exception {
		final JassProgram program = new JassProgram();
		JassParseCache.parse("save-hash-test.j", SCRIPT.getBytes(StandardCharsets.UTF_8), program, false);
		program.initialize();
		final SavedScriptPositions.Program positions = new SavedScriptPositions.Program(program.getGlobalScope());
		final List<String> functions = new ArrayList<>();
		for (int i = 0; i < positions.segmentCount(); i++) {
			functions.add(positions.key(i) + " " + positions.start(i) + " " + positions.length(i) + " "
					+ Long.toHexString(positions.hash(i)));
		}
		assertEquals(Arrays.asList("{init-globals} 0 5 6f1a7f52fe5b6563", "Leaf 5 11 3a6c57b0577f7ad",
				"Count 16 87 ab5392878d3725f9", "Same 103 7 156bc4d729e404cd"), functions);
	}
}
