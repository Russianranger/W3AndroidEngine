package com.etheller.warsmash.parsers.w3x.objectdata;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.etheller.warsmash.datasources.FolderDataSource;
import com.etheller.warsmash.units.StandardObjectData.WarcraftData;
import com.etheller.warsmash.units.custom.Change;
import com.etheller.warsmash.util.War3ID;

/** The object editor files of a map, also when a map protector left a table that does not read. */
class MapObjectChangesetsTest {
	/** A custom object whose first change has no field id, as a protected map's doodad table has. */
	private static byte[] scrambledTable() {
		final ByteBuffer buffer = ByteBuffer.allocate(64).order(ByteOrder.LITTLE_ENDIAN);
		buffer.putInt(2).putInt(0).putInt(1);
		buffer.put("IRcy".getBytes(StandardCharsets.US_ASCII)).put("D000".getBytes(StandardCharsets.US_ASCII));
		buffer.putInt(1).putInt(0).putInt(3).putInt(0).putInt(0);
		return java.util.Arrays.copyOf(buffer.array(), buffer.position());
	}

	private static MapObjectChangesets read(final Path folder) throws IOException {
		return MapObjectChangesets.read(new FolderDataSource(folder), false, null, null, new WarcraftData(null),
				new WarcraftData(null));
	}

	@Test
	void unreadableDoodadTableIsLeftOut(@TempDir final Path folder) throws IOException {
		Files.write(folder.resolve("war3map.w3d"), scrambledTable());
		final MapObjectChangesets changesets = read(folder);
		assertFalse(changesets.doodads.getCustom().iterator().hasNext());
	}

	@Test
	void unreadableUnitTableStopsTheLoad(@TempDir final Path folder) throws IOException {
		Files.write(folder.resolve("war3map.w3u"), scrambledTable());
		assertThrows(IOException.class, () -> read(folder));
	}

	/** A unit table that changes the model of a standard unit, as the object editor writes it. */
	private static byte[] modelOf(final String unitId, final String model) {
		final ByteBuffer buffer = ByteBuffer.allocate(128).order(ByteOrder.LITTLE_ENDIAN);
		buffer.putInt(1).putInt(1);
		buffer.put(unitId.getBytes(StandardCharsets.US_ASCII)).putInt(0);
		buffer.putInt(1);
		buffer.put("umdl".getBytes(StandardCharsets.US_ASCII)).putInt(3);
		buffer.put(model.getBytes(StandardCharsets.US_ASCII)).put((byte) 0);
		buffer.putInt(0);
		buffer.putInt(0);
		return java.util.Arrays.copyOf(buffer.array(), buffer.position());
	}

	private static String modelChange(final MapObjectChangesets changesets, final String unitId) {
		final Change change = changesets.units.getOriginal().get(War3ID.fromString(unitId)).getChanges()
				.get(War3ID.fromString("umdl")).get(0);
		return change.getStrval();
	}

	@Test
	void campaignSkinTableCarriesTheModelsOfTheCampaign(@TempDir final Path folder) throws IOException {
		Files.write(folder.resolve("war3campaignSkin.w3u"), modelOf("hfoo", "war3campImported\\Footman.mdl"));
		assertEquals("war3campImported\\Footman.mdl", modelChange(read(folder), "hfoo"));
	}

	@Test
	void artOfTheMapIsOverTheArtOfItsCampaign(@TempDir final Path folder) throws IOException {
		Files.write(folder.resolve("war3campaignSkin.w3u"), modelOf("hfoo", "war3campImported\\Campaign.mdl"));
		Files.write(folder.resolve("war3mapSkin.w3u"), modelOf("hfoo", "war3mapImported\\Mission.mdl"));
		assertEquals("war3mapImported\\Mission.mdl", modelChange(read(folder), "hfoo"));
	}

	@Test
	void tablesOfTheMapAreOverTheTablesOfItsCampaign(@TempDir final Path folder) throws IOException {
		Files.write(folder.resolve("war3campaign.w3u"), modelOf("hfoo", "war3campImported\\Campaign.mdl"));
		Files.write(folder.resolve("war3map.w3u"), modelOf("hfoo", "war3mapImported\\Mission.mdl"));
		assertEquals("war3mapImported\\Mission.mdl", modelChange(read(folder), "hfoo"));
	}

	@Test
	void campaignTableStaysWhereTheMapSaysNothing(@TempDir final Path folder) throws IOException {
		Files.write(folder.resolve("war3campaign.w3u"), modelOf("hfoo", "war3campImported\\Campaign.mdl"));
		Files.write(folder.resolve("war3map.w3u"), modelOf("hrif", "war3mapImported\\Mission.mdl"));
		final MapObjectChangesets changesets = read(folder);
		assertEquals("war3campImported\\Campaign.mdl", modelChange(changesets, "hfoo"));
		assertEquals("war3mapImported\\Mission.mdl", modelChange(changesets, "hrif"));
	}

	/** A custom unit table with one entry on the given base unit and one model change. */
	private static byte[] customOn(final String baseId, final String customId, final String model) {
		final ByteBuffer buffer = ByteBuffer.allocate(128).order(ByteOrder.LITTLE_ENDIAN);
		buffer.putInt(2).putInt(0).putInt(1);
		buffer.put(baseId.getBytes(StandardCharsets.US_ASCII)).put(customId.getBytes(StandardCharsets.US_ASCII));
		buffer.putInt(1);
		buffer.put("umdl".getBytes(StandardCharsets.US_ASCII)).putInt(3);
		buffer.put(model.getBytes(StandardCharsets.US_ASCII)).put((byte) 0);
		buffer.putInt(0);
		return java.util.Arrays.copyOf(buffer.array(), buffer.position());
	}

	@Test
	void customObjectOfTheMapKeepsTheBaseObjectOfTheMap(@TempDir final Path folder) throws IOException {
		Files.write(folder.resolve("war3campaign.w3u"), customOn("hfoo", "u000", "a.mdl"));
		Files.write(folder.resolve("war3map.w3u"), customOn("hkni", "u000", "b.mdl"));
		final MapObjectChangesets changesets = read(folder);
		assertEquals("hkni", changesets.units.getCustom().get(War3ID.fromString("u000")).getOldId().toString());
	}
}
