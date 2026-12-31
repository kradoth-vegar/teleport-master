package com.teleportmaster;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.List;
import org.junit.Test;

public class TeleportFinderTest
{
	@Test
	public void recognizesTeleports()
	{
		assertTrue(TeleportFinder.isAboutTeleports("Where would you like to teleport to?", List.of("Edgeville", "Nowhere.")));
		assertTrue(TeleportFinder.isAboutTeleports("Digsite Pendant teleport", List.of("Digsite", "Fossil Island", "Lithkren", "Nowhere")));
		assertTrue(TeleportFinder.isAboutTeleports("The talisman has 1 charge.", List.of("Xeric's Lookout", "Cancel")));
		assertTrue(TeleportFinder.isAboutTeleports("Minecart rides: 20 coins", List.of("Arceuus")));
		assertTrue(TeleportFinder.isAboutTeleports("Select Obelisk destination", List.of("Level 13 Wilderness")));
		assertTrue(TeleportFinder.isAboutTeleports("Select an option", List.of("Wizards' Tower", "The Outpost", "Eagle's Eyrie")));
		assertTrue(TeleportFinder.isAboutTeleports("Select an option", List.of("Teleport to the Slayer Tower", "Teleport to Tarn's Lair")));
	}

	@Test
	public void leavesOtherMenusAlone()
	{
		assertFalse(TeleportFinder.isAboutTeleports("Select an option", List.of("Tell me about Falador.", "Who are you?")));
		assertFalse(TeleportFinder.isAboutTeleports("Adventure Log", List.of("Achievements", "Boss Kill Log", "Counters")));
		assertFalse(TeleportFinder.isAboutTeleports("Teleport into the Wilderness?", List.of("Yes.", "No.")));
		assertFalse(TeleportFinder.isAboutTeleports("Select an option", List.of("Can you teleport me?", "Goodbye.")));
	}
}
