package com.etheller.warsmash.parsers.jass;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;

import org.junit.jupiter.api.Test;

import com.etheller.interpreter.ast.util.JassProgram;

import net.warsmash.parsers.jass.SmashJassParser;

/**
 * Game data of an older version does not declare the natives a newer editor's scripts call; what the engine has code
 * for is declared after common.j, so those scripts compile.
 */
class CommonSupplementTest {
	private static final String OLD_COMMON = String.join("\n", //
			"type agent extends handle", //
			"type widget extends agent", //
			"type unit extends widget", //
			"type destructable extends widget", //
			"type player extends agent", //
			"type playercolor extends handle", //
			"native GetTriggerUnit takes nothing returns unit", //
			"");

	private static final String SCRIPT = String.join("\n", //
			"function Make takes player p returns unit", //
			"    local destructable d = BlzCreateDestructableZWithSkinPitchRollColor('LTlt', 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0, 'LTlt', null)", //
			"    return BlzCreateUnitWithSkin(p, 'hfoo', 0.0, 0.0, 0.0, 'hfoo')", //
			"endfunction", //
			"");

	private static JassProgram load(final String common, final String script) throws Exception {
		final JassProgram program = new JassProgram();
		new SmashJassParser(new StringReader(common)).scanAndParse("common.j", program);
		final String missing = CommonSupplement.missingFrom(common);
		new SmashJassParser(new StringReader(missing)).scanAndParse("supplement", program);
		new SmashJassParser(new StringReader(script)).scanAndParse("war3map.j", program);
		return program;
	}

	/** The old common.j of the test declares few types: the others the natives name are added as the program asks. */
	private static void initializeAddingTypes(final String script) throws Exception {
		String common = OLD_COMMON;
		for (int attempt = 0;; attempt++) {
			try {
				load(common, script).initialize();
				return;
			}
			catch (final RuntimeException exc) {
				final String message = String.valueOf(exc.getMessage());
				if (!message.startsWith("Unknown type: ") || (attempt > 100)) {
					throw exc;
				}
				common += "type " + message.substring("Unknown type: ".length()) + " extends handle\n";
			}
		}
	}

	@Test
	void whatTheFileLacksIsDeclared() {
		final String missing = CommonSupplement.missingFrom(OLD_COMMON);
		assertTrue(missing.contains("native BlzCreateUnitWithSkin takes player p0, integer p1, real p2, real p3, real p4, integer p5 returns unit"));
		assertTrue(missing.contains("native BlzCreateDestructableZWithSkinPitchRollColor takes"));
		assertTrue(missing.contains("type framehandle extends agent"));
		assertFalse(missing.contains("native GetTriggerUnit"));
	}

	@Test
	void whatTheFileDeclaresIsNotDeclaredAgain() {
		final String common = OLD_COMMON + "native BlzCreateUnitWithSkin takes player id, integer unitid, real x, real y, real face, integer skinId returns unit\n"
				+ "// native BlzBitAnd takes integer a, integer b returns integer\n";
		final String missing = CommonSupplement.missingFrom(common);
		assertFalse(missing.contains("BlzCreateUnitWithSkin"));
		assertTrue(missing.contains("native BlzBitAnd takes"));
	}

	@Test
	void typesTheDataLacksAreDeclaredBeforeTheDeclarationsThatNameThem() {
		final String missing = CommonSupplement.missingFrom("type widget extends handle\n");
		assertTrue(missing.contains("type mousebuttontype extends handle\n"));
		final int agent = missing.indexOf("type agent extends handle\n");
		assertTrue(agent >= 0);
		assertTrue(agent < missing.indexOf("type framehandle extends agent"));
		assertTrue(missing.indexOf("type mousebuttontype extends handle") < missing.indexOf("native BlzIsMouseButtonPressed"));
		assertFalse(CommonSupplement.missingFrom(OLD_COMMON).contains("type agent extends handle"));
	}

	@Test
	void aScriptThatCallsTheNewNativesCompiles() throws Exception {
		assertDoesNotThrow(() -> initializeAddingTypes(SCRIPT));
	}

	@Test
	void theNamesAreWhatTheLauncherCountsAsDeclared() {
		assertTrue(CommonSupplement.names().contains("BlzCreateUnitWithSkin"));
		assertTrue(CommonSupplement.names().contains("framehandle"));
	}
}
