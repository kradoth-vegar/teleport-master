package com.teleportmaster;

import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class TeleportTextTest
{
	private static final String KEY = "<col=ffffff>1</col> :  ";

	@Test
	public void renames()
	{
		assertEquals(KEY + "Home", TeleportText.replaceName(KEY + "Varrock", "Varrock", "Varrock", "Home"));
		assertEquals("Home", TeleportText.replaceName("Varrock", "Varrock", "Varrock", "Home"));
		assertEquals("<str>1 : Home</str>", TeleportText.replaceName("<str>1 : Varrock</str>", "Varrock", "Varrock", "Home"));
		assertNull(TeleportText.replaceName("Please wait...", "Home", "Varrock", "Home"));
	}

	@Test
	public void renamesWhenOneNameEndsWithTheOther()
	{
		assertEquals(KEY + "Varrock", TeleportText.replaceName(KEY + "My Varrock", "My Varrock", "Varrock", "Varrock"));
		assertEquals(KEY + "Castle", TeleportText.replaceName(KEY + "Kourend Castle", "Castle", "Kourend Castle", "Castle"));
	}

	@Test
	public void replacesHotkeys()
	{
		assertEquals("1", RowFormat.PORTAL_NEXUS.hotkeyOf(KEY + "Varrock"));
		assertEquals("<col=ffffff>Ctrl+G</col> :  Varrock", RowFormat.PORTAL_NEXUS.replaceHotkey(KEY + "Varrock", "Ctrl+G"));
		assertEquals("Varrock", RowFormat.PORTAL_NEXUS.replaceHotkey(KEY + "Varrock", ""));
		assertEquals(KEY + "Varrock", RowFormat.PORTAL_NEXUS.replaceHotkey("Varrock", "1"));

		assertEquals("A", RowFormat.JEWELLERY_BOX.hotkeyOf("<col=ccccff>A:</col> Monastery"));
		assertEquals("<col=ccccff>F1:</col> <str>Miscellania</str>",
			RowFormat.JEWELLERY_BOX.replaceHotkey("<str>Miscellania</str>", "F1"));
	}

	@Test
	public void findsColorUnderRectangle()
	{
		assertEquals(0xff4040, TeleportText.colorUnder(0xff4040, 0xffffff, 255));
		assertEquals(0xff3a3a, TeleportText.colorUnder(0xff4040, 0xffffff, 247));
	}

	@Test
	public void addsKeywords()
	{
		assertEquals(List.of("ge", "bank", "herb run"), TeleportText.addKeywords(List.of("ge"), " GE, bank,, <herb run> "));
	}

	@Test
	public void searchesAllTerms()
	{
		final List<String> terms = List.of("herb run", "Catherby", "Farming");
		assertTrue(TeleportText.matches("", terms));
		assertTrue(TeleportText.matches("cath", terms));
		assertTrue(TeleportText.matches("FARM herb", terms));
		assertFalse(TeleportText.matches("cath varrock", terms));
	}
}
