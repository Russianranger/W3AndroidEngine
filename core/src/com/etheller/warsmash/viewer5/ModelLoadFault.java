package com.etheller.warsmash.viewer5;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Test hook for a phone whose heap runs out while a model is read: {@code -Dwarsmash.test.modelfail=<part>[,<part>]}
 * fails the first {@code -Dwarsmash.test.modelfailcount} (default 2) readings of every model file whose path holds one
 * of the parts, as an out of memory error would. Without the property nothing happens.
 */
public final class ModelLoadFault {
	private static final String[] PARTS = parts(System.getProperty("warsmash.test.modelfail"));
	private static final String[] BUILD_PARTS = parts(System.getProperty("warsmash.test.modelfailbuild"));
	private static final int COUNT = Integer.getInteger("warsmash.test.modelfailcount", 2);
	private static final Map<String, Integer> FAILED = new HashMap<>();

	private ModelLoadFault() {
	}

	private static String[] parts(final String value) {
		if ((value == null) || value.isEmpty()) {
			return null;
		}
		final String[] parts = value.toLowerCase(Locale.ROOT).split(",");
		for (int i = 0; i < parts.length; i++) {
			parts[i] = parts[i].trim().replace('/', '\\');
		}
		return parts;
	}

	/** Throws for a reading that is to fail; called where a model's file is read and parsed. */
	public static void check(final String path) {
		check(PARTS, path);
	}

	/** The same for the build on the game thread, with {@code -Dwarsmash.test.modelfailbuild=<part>[,<part>]}. */
	public static void checkBuild(final String path) {
		check(BUILD_PARTS, "build:" + path);
	}

	private static void check(final String[] parts, final String path) {
		if ((parts == null) || (path == null)) {
			return;
		}
		final String key = path.toLowerCase(Locale.ROOT).replace('/', '\\');
		for (final String part : parts) {
			if (key.contains(part)) {
				synchronized (FAILED) {
					final int failed = FAILED.getOrDefault(key, 0);
					if (failed >= COUNT) {
						return;
					}
					FAILED.put(key, failed + 1);
				}
				throw new OutOfMemoryError("test hook: model reading failed: " + path);
			}
		}
	}
}
