package com.teleportmaster;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.List;
import org.junit.Test;

public class DialogueMenuTest
{
	@Test
	public void recognizesTeleports()
	{
		assertTrue(DialogueMenu.isAboutTeleports("Where would you like to teleport to?", List.of("Edgeville", "Nowhere.")));
		assertTrue(DialogueMenu.isAboutTeleports("Select an option", List.of("Wizards' Tower", "The Outpost", "Eagle's Eyrie")));
		assertTrue(DialogueMenu.isAboutTeleports("Select an option", List.of("Teleport to the Slayer Tower", "Teleport to Tarn's Lair")));
	}

	@Test
	public void leavesOtherDialoguesAlone()
	{
		assertFalse(DialogueMenu.isAboutTeleports("Select an option", List.of("Tell me about Falador.", "Who are you?")));
		assertFalse(DialogueMenu.isAboutTeleports("Teleport into the Wilderness?", List.of("Yes.", "No.")));
		assertFalse(DialogueMenu.isAboutTeleports("Select an option", List.of("Can you teleport me?", "Goodbye.")));
	}
}
