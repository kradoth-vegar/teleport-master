package com.teleportmaster;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(TeleportMasterConfig.GROUP)
public interface TeleportMasterConfig extends Config
{
	String GROUP = "teleport-master";
	String WINDOW_HEIGHT = "windowHeight";

	@Range(min = NexusWindow.DEFAULT_HEIGHT, max = 3000)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = WINDOW_HEIGHT,
		name = "Window height",
		description = "Height of the portal nexus window, as far as there is room for it. You can also drag its bottom edge",
		position = 0
	)
	default int windowHeight()
	{
		return 500;
	}

	@ConfigItem(
		keyName = "showWildernessLevel",
		name = "Show Wilderness level",
		description = "Show a skull and the Wilderness level behind the teleports that go to the Wilderness",
		position = 1
	)
	default boolean showWildernessLevel()
	{
		return true;
	}

	@ConfigSection(
		name = "Search",
		description = "The search hotkey, and which menus have the search bar and search words",
		position = 3
	)
	String SEARCH_SECTION = "search";

	@ConfigItem(
		keyName = "searchHotkey",
		name = "Search hotkey",
		description = "Jumps to the search bar of the open teleport menu. Press it again to clear the search",
		position = 0,
		section = SEARCH_SECTION
	)
	default Keybind searchHotkey()
	{
		return new Keybind(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK);
	}

	@ConfigItem(
		keyName = "nexusSearch",
		name = "Portal nexus",
		description = "Add the search bar and search words to the portal nexus",
		position = 1,
		section = SEARCH_SECTION
	)
	default boolean nexusSearch()
	{
		return true;
	}

	@ConfigItem(
		keyName = "jewelleryBoxSearch",
		name = "Jewellery box",
		description = "Add the search bar and search words to the jewellery box",
		position = 2,
		section = SEARCH_SECTION
	)
	default boolean jewelleryBoxSearch()
	{
		return true;
	}

	@ConfigItem(
		keyName = "spiritTreeSearch",
		name = "Spirit trees",
		description = "Add the search bar and search words to the menu of spirit trees",
		position = 3,
		section = SEARCH_SECTION
	)
	default boolean spiritTreeSearch()
	{
		return true;
	}

	@ConfigItem(
		keyName = "diaryCapeSearch",
		name = "Achievement diary cape",
		description = "Add the search bar and search words to the teleport menu of the Achievement diary cape",
		position = 4,
		section = SEARCH_SECTION
	)
	default boolean diaryCapeSearch()
	{
		return true;
	}

	@ConfigItem(
		keyName = "constructionCapeSearch",
		name = "Construction cape",
		description = "Add the search bar and search words to the teleport menu of the Construction cape",
		position = 5,
		section = SEARCH_SECTION
	)
	default boolean constructionCapeSearch()
	{
		return true;
	}

	@ConfigSection(
		name = "Nexus: standard spellbook",
		description = "Your own names for these teleports. Leave a name empty to use the game's name",
		position = 4,
		closedByDefault = true
	)
	String STANDARD_SECTION = "standard";

	@ConfigItem(
		keyName = "nameVarrock",
		name = "Varrock",
		description = "Your name for Varrock. Leave empty to use the game's name",
		position = 0,
		section = STANDARD_SECTION
	)
	default String nameVarrock()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameGrandExchange",
		name = "Grand Exchange",
		description = "Your name for Grand Exchange. Leave empty to use the game's name",
		position = 1,
		section = STANDARD_SECTION
	)
	default String nameGrandExchange()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameLumbridge",
		name = "Lumbridge",
		description = "Your name for Lumbridge. Leave empty to use the game's name",
		position = 2,
		section = STANDARD_SECTION
	)
	default String nameLumbridge()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameFalador",
		name = "Falador",
		description = "Your name for Falador. Leave empty to use the game's name",
		position = 3,
		section = STANDARD_SECTION
	)
	default String nameFalador()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameCamelot",
		name = "Camelot",
		description = "Your name for Camelot. Leave empty to use the game's name",
		position = 4,
		section = STANDARD_SECTION
	)
	default String nameCamelot()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameSeersVillage",
		name = "Seers' Village",
		description = "Your name for Seers' Village. Leave empty to use the game's name",
		position = 5,
		section = STANDARD_SECTION
	)
	default String nameSeersVillage()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameKourendCastle",
		name = "Kourend Castle",
		description = "Your name for Kourend Castle. Leave empty to use the game's name",
		position = 6,
		section = STANDARD_SECTION
	)
	default String nameKourendCastle()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameArdougne",
		name = "Ardougne",
		description = "Your name for Ardougne. Leave empty to use the game's name",
		position = 7,
		section = STANDARD_SECTION
	)
	default String nameArdougne()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameCivitasIllaFortis",
		name = "Civitas illa Fortis",
		description = "Your name for Civitas illa Fortis. Leave empty to use the game's name",
		position = 8,
		section = STANDARD_SECTION
	)
	default String nameCivitasIllaFortis()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameWatchtower",
		name = "Watchtower",
		description = "Your name for Watchtower. Leave empty to use the game's name",
		position = 9,
		section = STANDARD_SECTION
	)
	default String nameWatchtower()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameYanille",
		name = "Yanille",
		description = "Your name for Yanille. Leave empty to use the game's name",
		position = 10,
		section = STANDARD_SECTION
	)
	default String nameYanille()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameTrollheim",
		name = "Trollheim",
		description = "Your name for Trollheim. Leave empty to use the game's name",
		position = 11,
		section = STANDARD_SECTION
	)
	default String nameTrollheim()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameMarim",
		name = "Marim",
		description = "Your name for Marim (Ape Atoll). Leave empty to use the game's name",
		position = 12,
		section = STANDARD_SECTION
	)
	default String nameMarim()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameBoat",
		name = "Boat",
		description = "Your name for Boat. Leave empty to use the game's name",
		position = 13,
		section = STANDARD_SECTION
	)
	default String nameBoat()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameLastBoat",
		name = "Last Boat",
		description = "Your name for Last Boat. Leave empty to use the game's name",
		position = 14,
		section = STANDARD_SECTION
	)
	default String nameLastBoat()
	{
		return "";
	}

	@ConfigSection(
		name = "Nexus: Ancient Magicks",
		description = "Your own names for these teleports. Leave a name empty to use the game's name",
		position = 5,
		closedByDefault = true
	)
	String ANCIENT_SECTION = "ancient";

	@ConfigItem(
		keyName = "namePaddewwa",
		name = "Paddewwa",
		description = "Your name for Paddewwa (Edgeville Dungeon). Leave empty to use the game's name",
		position = 0,
		section = ANCIENT_SECTION
	)
	default String namePaddewwa()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameSenntisten",
		name = "Senntisten",
		description = "Your name for Senntisten (Exam Centre). Leave empty to use the game's name",
		position = 1,
		section = ANCIENT_SECTION
	)
	default String nameSenntisten()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameKharyrll",
		name = "Kharyrll",
		description = "Your name for Kharyrll (Canifis). Leave empty to use the game's name",
		position = 2,
		section = ANCIENT_SECTION
	)
	default String nameKharyrll()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameLassar",
		name = "Lassar",
		description = "Your name for Lassar (Ice Mountain). Leave empty to use the game's name",
		position = 3,
		section = ANCIENT_SECTION
	)
	default String nameLassar()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameDareeyak",
		name = "Dareeyak",
		description = "Your name for Dareeyak (Crazy Archaeologist). Leave empty to use the game's name",
		position = 4,
		section = ANCIENT_SECTION
	)
	default String nameDareeyak()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameCarrallanger",
		name = "Carrallanger",
		description = "Your name for Carrallanger (Graveyard of Shadows). Leave empty to use the game's name",
		position = 5,
		section = ANCIENT_SECTION
	)
	default String nameCarrallanger()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameAnnakarl",
		name = "Annakarl",
		description = "Your name for Annakarl (Demonic Ruins). Leave empty to use the game's name",
		position = 6,
		section = ANCIENT_SECTION
	)
	default String nameAnnakarl()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameGhorrock",
		name = "Ghorrock",
		description = "Your name for Ghorrock (Frozen Waste Plateau). Leave empty to use the game's name",
		position = 7,
		section = ANCIENT_SECTION
	)
	default String nameGhorrock()
	{
		return "";
	}

	@ConfigSection(
		name = "Nexus: Lunar spellbook",
		description = "Your own names for these teleports. Leave a name empty to use the game's name",
		position = 6,
		closedByDefault = true
	)
	String LUNAR_SECTION = "lunar";

	@ConfigItem(
		keyName = "nameLunarIsle",
		name = "Lunar Isle",
		description = "Your name for Lunar Isle. Leave empty to use the game's name",
		position = 0,
		section = LUNAR_SECTION
	)
	default String nameLunarIsle()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameOurania",
		name = "Ourania",
		description = "Your name for Ourania. Leave empty to use the game's name",
		position = 1,
		section = LUNAR_SECTION
	)
	default String nameOurania()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameWaterbirthIsland",
		name = "Waterbirth Island",
		description = "Your name for Waterbirth Island. Leave empty to use the game's name",
		position = 2,
		section = LUNAR_SECTION
	)
	default String nameWaterbirthIsland()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameBarbarianOutpost",
		name = "Barbarian Outpost",
		description = "Your name for Barbarian Outpost. Leave empty to use the game's name",
		position = 3,
		section = LUNAR_SECTION
	)
	default String nameBarbarianOutpost()
	{
		return "";
	}

	@ConfigItem(
		keyName = "namePortKhazard",
		name = "Port Khazard",
		description = "Your name for Port Khazard. Leave empty to use the game's name",
		position = 4,
		section = LUNAR_SECTION
	)
	default String namePortKhazard()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameFishingGuild",
		name = "Fishing Guild",
		description = "Your name for Fishing Guild. Leave empty to use the game's name",
		position = 5,
		section = LUNAR_SECTION
	)
	default String nameFishingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameCatherby",
		name = "Catherby",
		description = "Your name for Catherby. Leave empty to use the game's name",
		position = 6,
		section = LUNAR_SECTION
	)
	default String nameCatherby()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameIcePlateau",
		name = "Ice Plateau",
		description = "Your name for Ice Plateau. Leave empty to use the game's name",
		position = 7,
		section = LUNAR_SECTION
	)
	default String nameIcePlateau()
	{
		return "";
	}

	@ConfigSection(
		name = "Nexus: Arceuus spellbook",
		description = "Your own names for these teleports. Leave a name empty to use the game's name",
		position = 7,
		closedByDefault = true
	)
	String ARCEUUS_SECTION = "arceuus";

	@ConfigItem(
		keyName = "nameArceuusLibrary",
		name = "Arceuus Library",
		description = "Your name for Arceuus Library. Leave empty to use the game's name",
		position = 0,
		section = ARCEUUS_SECTION
	)
	default String nameArceuusLibrary()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameDraynorManor",
		name = "Draynor Manor",
		description = "Your name for Draynor Manor. Leave empty to use the game's name",
		position = 1,
		section = ARCEUUS_SECTION
	)
	default String nameDraynorManor()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameBattlefront",
		name = "Battlefront",
		description = "Your name for Battlefront. Leave empty to use the game's name",
		position = 2,
		section = ARCEUUS_SECTION
	)
	default String nameBattlefront()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameMindAltar",
		name = "Mind Altar",
		description = "Your name for Mind Altar. Leave empty to use the game's name",
		position = 3,
		section = ARCEUUS_SECTION
	)
	default String nameMindAltar()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameRespawn",
		name = "Respawn",
		description = "Your name for Respawn. Leave empty to use the game's name",
		position = 4,
		section = ARCEUUS_SECTION
	)
	default String nameRespawn()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameSalveGraveyard",
		name = "Salve Graveyard",
		description = "Your name for Salve Graveyard. Leave empty to use the game's name",
		position = 5,
		section = ARCEUUS_SECTION
	)
	default String nameSalveGraveyard()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameFenkenCastle",
		name = "Fenken' Castle",
		description = "Your name for Fenken' Castle (Fenkenstrain's Castle). Leave empty to use the game's name",
		position = 6,
		section = ARCEUUS_SECTION
	)
	default String nameFenkenCastle()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameWestArdougne",
		name = "West Ardougne",
		description = "Your name for West Ardougne. Leave empty to use the game's name",
		position = 7,
		section = ARCEUUS_SECTION
	)
	default String nameWestArdougne()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameHarmonyIsland",
		name = "Harmony Island",
		description = "Your name for Harmony Island. Leave empty to use the game's name",
		position = 8,
		section = ARCEUUS_SECTION
	)
	default String nameHarmonyIsland()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameCemetery",
		name = "Cemetery",
		description = "Your name for Cemetery. Leave empty to use the game's name",
		position = 9,
		section = ARCEUUS_SECTION
	)
	default String nameCemetery()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameBarrows",
		name = "Barrows",
		description = "Your name for Barrows. Leave empty to use the game's name",
		position = 10,
		section = ARCEUUS_SECTION
	)
	default String nameBarrows()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameApeAtollDungeon",
		name = "Ape Atoll Dungeon",
		description = "Your name for Ape Atoll Dungeon. Leave empty to use the game's name",
		position = 11,
		section = ARCEUUS_SECTION
	)
	default String nameApeAtollDungeon()
	{
		return "";
	}

	@ConfigSection(
		name = "Nexus: other teleports",
		description = "Your own names for these teleports. Leave a name empty to use the game's name",
		position = 8,
		closedByDefault = true
	)
	String OTHER_SECTION = "other";

	@ConfigItem(
		keyName = "nameTrollStronghold",
		name = "Troll Stronghold",
		description = "Your name for Troll Stronghold. Leave empty to use the game's name",
		position = 0,
		section = OTHER_SECTION
	)
	default String nameTrollStronghold()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nameWeiss",
		name = "Weiss",
		description = "Your name for Weiss. Leave empty to use the game's name",
		position = 1,
		section = OTHER_SECTION
	)
	default String nameWeiss()
	{
		return "";
	}

	@ConfigSection(
		name = "Jewellery box",
		description = "Your own names for the teleports in the jewellery box. Leave a name empty to use the game's name",
		position = 9,
		closedByDefault = true
	)
	String JEWELLERY_BOX_SECTION = "jewelleryBox";

	@ConfigItem(
		keyName = "boxNameEmirsArena",
		name = "Emir's Arena",
		description = "Your name for Emir's Arena (Ring of dueling). Leave empty to use the game's name",
		position = 0,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameEmirsArena()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameCastleWars",
		name = "Castle Wars",
		description = "Your name for Castle Wars (Ring of dueling). Leave empty to use the game's name",
		position = 1,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameCastleWars()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameFeroxEnclave",
		name = "Ferox Enclave",
		description = "Your name for Ferox Enclave (Ring of dueling). Leave empty to use the game's name",
		position = 2,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameFeroxEnclave()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameFortisColosseum",
		name = "Fortis Colosseum",
		description = "Your name for Fortis Colosseum (Ring of dueling). Leave empty to use the game's name",
		position = 3,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameFortisColosseum()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameBurthorpe",
		name = "Burthorpe",
		description = "Your name for Burthorpe (Games necklace). Leave empty to use the game's name",
		position = 4,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameBurthorpe()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameBarbarianOutpost",
		name = "Barbarian Outpost",
		description = "Your name for Barbarian Outpost (Games necklace). Leave empty to use the game's name",
		position = 5,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameBarbarianOutpost()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameCorporealBeast",
		name = "Corporeal Beast",
		description = "Your name for Corporeal Beast (Games necklace). Leave empty to use the game's name",
		position = 6,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameCorporealBeast()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameTearsOfGuthix",
		name = "Tears of Guthix",
		description = "Your name for Tears of Guthix (Games necklace). Leave empty to use the game's name",
		position = 7,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameTearsOfGuthix()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameWintertodtCamp",
		name = "Wintertodt Camp",
		description = "Your name for Wintertodt Camp (Games necklace). Leave empty to use the game's name",
		position = 8,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameWintertodtCamp()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameWarriorsGuild",
		name = "Warriors' Guild",
		description = "Your name for Warriors' Guild (Combat bracelet). Leave empty to use the game's name",
		position = 9,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameWarriorsGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameChampionsGuild",
		name = "Champions' Guild",
		description = "Your name for Champions' Guild (Combat bracelet). Leave empty to use the game's name",
		position = 10,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameChampionsGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameMonastery",
		name = "Monastery",
		description = "Your name for Monastery (Combat bracelet). Leave empty to use the game's name",
		position = 11,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameMonastery()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameRangingGuild",
		name = "Ranging Guild",
		description = "Your name for Ranging Guild (Combat bracelet). Leave empty to use the game's name",
		position = 12,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameRangingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameFishingGuild",
		name = "Fishing Guild",
		description = "Your name for Fishing Guild (Skills necklace). Leave empty to use the game's name",
		position = 13,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameFishingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameMiningGuild",
		name = "Mining Guild",
		description = "Your name for Mining Guild (Skills necklace). Leave empty to use the game's name",
		position = 14,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameMiningGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameCraftingGuild",
		name = "Crafting Guild",
		description = "Your name for Crafting Guild (Skills necklace). Leave empty to use the game's name",
		position = 15,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameCraftingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameCookingGuild",
		name = "Cooking Guild",
		description = "Your name for Cooking Guild (Skills necklace). Leave empty to use the game's name",
		position = 16,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameCookingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameWoodcuttingGuild",
		name = "Woodcutting Guild",
		description = "Your name for Woodcutting Guild (Skills necklace). Leave empty to use the game's name",
		position = 17,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameWoodcuttingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameFarmingGuild",
		name = "Farming Guild",
		description = "Your name for Farming Guild (Skills necklace). Leave empty to use the game's name",
		position = 18,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameFarmingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameMiscellania",
		name = "Miscellania",
		description = "Your name for Miscellania (Ring of wealth). Leave empty to use the game's name",
		position = 19,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameMiscellania()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameGrandExchange",
		name = "Grand Exchange",
		description = "Your name for Grand Exchange (Ring of wealth). Leave empty to use the game's name",
		position = 20,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameGrandExchange()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameFaladorPark",
		name = "Falador Park",
		description = "Your name for Falador Park (Ring of wealth). Leave empty to use the game's name",
		position = 21,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameFaladorPark()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameDondakansRock",
		name = "Dondakan's Rock",
		description = "Your name for Dondakan's Rock (Ring of wealth). Leave empty to use the game's name",
		position = 22,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameDondakansRock()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameEdgeville",
		name = "Edgeville",
		description = "Your name for Edgeville (Amulet of glory). Leave empty to use the game's name",
		position = 23,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameEdgeville()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameKaramja",
		name = "Karamja",
		description = "Your name for Karamja (Amulet of glory). Leave empty to use the game's name",
		position = 24,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameKaramja()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameDraynorVillage",
		name = "Draynor Village",
		description = "Your name for Draynor Village (Amulet of glory). Leave empty to use the game's name",
		position = 25,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameDraynorVillage()
	{
		return "";
	}

	@ConfigItem(
		keyName = "boxNameAlKharid",
		name = "Al Kharid",
		description = "Your name for Al Kharid (Amulet of glory). Leave empty to use the game's name",
		position = 26,
		section = JEWELLERY_BOX_SECTION
	)
	default String boxNameAlKharid()
	{
		return "";
	}

	@ConfigSection(
		name = "Spirit trees",
		description = "Your own names for the teleports of the spirit trees. Leave a name empty to use the game's name",
		position = 10,
		closedByDefault = true
	)
	String SPIRIT_TREES_SECTION = "spiritTrees";

	@ConfigItem(
		keyName = "name.spirit-tree-tree-gnome-village",
		name = "Tree Gnome Village",
		description = "Your name for Tree Gnome Village. Leave empty to use the game's name",
		position = 0,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeTreeGnomeVillage()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-gnome-stronghold",
		name = "Gnome Stronghold",
		description = "Your name for Gnome Stronghold. Leave empty to use the game's name",
		position = 1,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeGnomeStronghold()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-battlefield-of-khazard",
		name = "Battlefield of Khazard",
		description = "Your name for Battlefield of Khazard. Leave empty to use the game's name",
		position = 2,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeBattlefieldOfKhazard()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-grand-exchange",
		name = "Grand Exchange",
		description = "Your name for Grand Exchange. Leave empty to use the game's name",
		position = 3,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeGrandExchange()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-feldip-hills",
		name = "Feldip Hills",
		description = "Your name for Feldip Hills. Leave empty to use the game's name",
		position = 4,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeFeldipHills()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-prifddinas",
		name = "Prifddinas",
		description = "Your name for Prifddinas. Leave empty to use the game's name",
		position = 5,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreePrifddinas()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-port-sarim",
		name = "Port Sarim",
		description = "Your name for Port Sarim. Leave empty to use the game's name",
		position = 6,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreePortSarim()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-etceteria",
		name = "Etceteria",
		description = "Your name for Etceteria. Leave empty to use the game's name",
		position = 7,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeEtceteria()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-brimhaven",
		name = "Brimhaven",
		description = "Your name for Brimhaven. Leave empty to use the game's name",
		position = 8,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeBrimhaven()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-hosidius",
		name = "Hosidius",
		description = "Your name for Hosidius. Leave empty to use the game's name",
		position = 9,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeHosidius()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-farming-guild",
		name = "Farming Guild",
		description = "Your name for Farming Guild. Leave empty to use the game's name",
		position = 10,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeFarmingGuild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-your-house",
		name = "Your house",
		description = "Your name for Your house. Leave empty to use the game's name",
		position = 11,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeYourHouse()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-poison-waste",
		name = "Poison Waste",
		description = "Your name for Poison Waste. Leave empty to use the game's name",
		position = 12,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreePoisonWaste()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.spirit-tree-laguna-aurorae",
		name = "Laguna Aurorae",
		description = "Your name for Laguna Aurorae. Leave empty to use the game's name",
		position = 13,
		section = SPIRIT_TREES_SECTION
	)
	default String spiritTreeLagunaAurorae()
	{
		return "";
	}

	@ConfigSection(
		name = "Achievement diary cape",
		description = "Your own names for the teleports of the Achievement diary cape. Leave a name empty to use the game's name",
		position = 11,
		closedByDefault = true
	)
	String DIARY_CAPE_SECTION = "diaryCape";

	@ConfigItem(
		keyName = "name.diary-cape-ardougne-two-pints",
		name = "Ardougne: Two-pints",
		description = "Your name for Ardougne: Two-pints. Leave empty to use the game's name",
		position = 0,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeArdougneTwoPints()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-desert-jarr",
		name = "Desert: Jarr",
		description = "Your name for Desert: Jarr. Leave empty to use the game's name",
		position = 1,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeDesertJarr()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-falador-sir-rebral",
		name = "Falador: Sir Rebral",
		description = "Your name for Falador: Sir Rebral. Leave empty to use the game's name",
		position = 2,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeFaladorSirRebral()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-fremennik-thorodin",
		name = "Fremennik: Thorodin",
		description = "Your name for Fremennik: Thorodin. Leave empty to use the game's name",
		position = 3,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeFremennikThorodin()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-kandarin-flax-keeper",
		name = "Kandarin: Flax keeper",
		description = "Your name for Kandarin: Flax keeper. Leave empty to use the game's name",
		position = 4,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeKandarinFlaxKeeper()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-karamja-pirate-jackie-the-fruit",
		name = "Karamja: Pirate Jackie the Fruit",
		description = "Your name for Karamja: Pirate Jackie the Fruit. Leave empty to use the game's name",
		position = 5,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeKaramjaPirateJackieTheFruit()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-karamja-kaleb-paramaya",
		name = "Karamja: Kaleb Paramaya",
		description = "Your name for Karamja: Kaleb Paramaya. Leave empty to use the game's name",
		position = 6,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeKaramjaKalebParamaya()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-karamja-jungle-forester",
		name = "Karamja: Jungle forester",
		description = "Your name for Karamja: Jungle forester. Leave empty to use the game's name",
		position = 7,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeKaramjaJungleForester()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-karamja-tzhaar-mej",
		name = "Karamja: TzHaar-Mej",
		description = "Your name for Karamja: TzHaar-Mej. Leave empty to use the game's name",
		position = 8,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeKaramjaTzhaarMej()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-kourend-kebos-elise",
		name = "Kourend & Kebos: Elise",
		description = "Your name for Kourend & Kebos: Elise. Leave empty to use the game's name",
		position = 9,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeKourendKebosElise()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-lumbridge-draynor-mikasi",
		name = "Lumbridge & Draynor: Mikasi",
		description = "Your name for Lumbridge & Draynor: Mikasi. Leave empty to use the game's name",
		position = 10,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeLumbridgeDraynorMikasi()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-morytania-le-sabr",
		name = "Morytania: Le-sabr\u00e8",
		description = "Your name for Morytania: Le-sabr\u00e8. Leave empty to use the game's name",
		position = 11,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeMorytaniaLeSabr()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-varrock-toby",
		name = "Varrock: Toby",
		description = "Your name for Varrock: Toby. Leave empty to use the game's name",
		position = 12,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeVarrockToby()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-wilderness-lesser-fanatic",
		name = "Wilderness: Lesser Fanatic",
		description = "Your name for Wilderness: Lesser Fanatic. Leave empty to use the game's name",
		position = 13,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeWildernessLesserFanatic()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-western-provinces-elder-gnome-child",
		name = "Western Provinces: Elder Gnome child",
		description = "Your name for Western Provinces: Elder Gnome child. Leave empty to use the game's name",
		position = 14,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeWesternProvincesElderGnomeChild()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.diary-cape-twiggy-o-korn",
		name = "Twiggy O'Korn",
		description = "Your name for Twiggy O'Korn. Leave empty to use the game's name",
		position = 15,
		section = DIARY_CAPE_SECTION
	)
	default String diaryCapeTwiggyOKorn()
	{
		return "";
	}

	@ConfigSection(
		name = "Construction cape",
		description = "Your own names for the teleports of the Construction cape. Leave a name empty to use the game's name",
		position = 12,
		closedByDefault = true
	)
	String CONSTRUCTION_CAPE_SECTION = "constructionCape";

	@ConfigItem(
		keyName = "name.construction-cape-home",
		name = "Home",
		description = "Your name for Home. Leave empty to use the game's name",
		position = 0,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeHome()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-rimmington",
		name = "Rimmington",
		description = "Your name for Rimmington. Leave empty to use the game's name",
		position = 1,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeRimmington()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-taverley",
		name = "Taverley",
		description = "Your name for Taverley. Leave empty to use the game's name",
		position = 2,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeTaverley()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-pollnivneach",
		name = "Pollnivneach",
		description = "Your name for Pollnivneach. Leave empty to use the game's name",
		position = 3,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapePollnivneach()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-hosidius",
		name = "Hosidius",
		description = "Your name for Hosidius. Leave empty to use the game's name",
		position = 4,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeHosidius()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-aldarin",
		name = "Aldarin",
		description = "Your name for Aldarin. Leave empty to use the game's name",
		position = 5,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeAldarin()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-rellekka",
		name = "Rellekka",
		description = "Your name for Rellekka. Leave empty to use the game's name",
		position = 6,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeRellekka()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-brimhaven",
		name = "Brimhaven",
		description = "Your name for Brimhaven. Leave empty to use the game's name",
		position = 7,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeBrimhaven()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-yanille",
		name = "Yanille",
		description = "Your name for Yanille. Leave empty to use the game's name",
		position = 8,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapeYanille()
	{
		return "";
	}

	@ConfigItem(
		keyName = "name.construction-cape-prifddinas",
		name = "Prifddinas",
		description = "Your name for Prifddinas. Leave empty to use the game's name",
		position = 9,
		section = CONSTRUCTION_CAPE_SECTION
	)
	default String constructionCapePrifddinas()
	{
		return "";
	}
}
