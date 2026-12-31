package com.teleportmaster;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Tells which of the game's general menus are about teleports, as it uses the same ones for other things. */
final class TeleportFinder
{
	private static final Pattern TITLE = Pattern.compile("(?i).*\\b(where (would|do|to)\\b|teleport|travel|destination|talisman|minecart|obelisk|memoirs).*");
	/** Such as "Teleport to the Slayer Tower". */
	private static final Pattern BEFORE_NAME = Pattern.compile("^(teleport |travel |go )?(to )?(the )?");
	private static final Pattern YES_OR_NO = Pattern.compile("(?i)^(yes|no)\\b.*");

	/** Some items have a title that says nothing. What the options start with then tells that they are teleports. */
	private static final Set<String> PLACES = Set.of(
		"edgeville", "karamja", "draynor village", "al kharid",
		"emir's arena", "castle wars", "ferox enclave", "fortis colosseum",
		"burthorpe", "barbarian outpost", "corporeal beast", "tears of guthix", "wintertodt camp",
		"warriors' guild", "champions' guild", "ranging guild", "fishing guild", "mining guild", "crafting guild",
		"cooking guild", "cooks' guild", "woodcutting guild", "farming guild",
		"miscellania", "grand exchange", "falador", "dondakan",
		"chaos temple", "bandit camp", "lava maze",
		"wizards' tower", "outpost", "eagle's eyrie", "eagles' eyrie", "wyrmscraig",
		"digsite", "fossil island", "lithkren",
		"stronghold slayer cave", "slayer tower", "fremennik slayer dungeon", "tarn's lair", "dark beasts",
		"ver sinhaza", "darkmeyer", "slepe",
		"rellekka", "waterbirth island", "neitiznot", "jatizso",
		"lletya", "prifddinas",
		"air altar", "water altar", "earth altar", "fire altar",
		"shantay pass", "uzer", "bedabin camp", "pollnivneach", "north pollnivneach", "south pollnivneach", "nardah",
		"sophanem", "menaphos");
	private static final int ENOUGH_PLACES = 2;

	private TeleportFinder()
	{
	}

	static boolean isAboutTeleports(String title, List<String> options)
	{
		if (options.stream().anyMatch(option -> YES_OR_NO.matcher(option).matches()))
		{
			return false;
		}
		return TITLE.matcher(title).matches() || options.stream().filter(TeleportFinder::isPlace).count() >= ENOUGH_PLACES;
	}

	private static boolean isPlace(String option)
	{
		final String name = BEFORE_NAME.matcher(option.toLowerCase(Locale.ROOT)).replaceFirst("");
		return PLACES.stream().anyMatch(name::startsWith);
	}
}
