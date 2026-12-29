package com.teleportmaster;

import lombok.RequiredArgsConstructor;

/** The teleports of the jewellery box. */
@RequiredArgsConstructor
enum JewelleryBoxDestination
{
	EMIRS_ARENA("Emir's Arena", "boxNameEmirsArena"),
	CASTLE_WARS("Castle Wars", "boxNameCastleWars"),
	FEROX_ENCLAVE("Ferox Enclave", "boxNameFeroxEnclave"),
	FORTIS_COLOSSEUM("Fortis Colosseum", "boxNameFortisColosseum"),
	BURTHORPE("Burthorpe", "boxNameBurthorpe"),
	BARBARIAN_OUTPOST("Barbarian Outpost", "boxNameBarbarianOutpost"),
	CORPOREAL_BEAST("Corporeal Beast", "boxNameCorporealBeast"),
	TEARS_OF_GUTHIX("Tears of Guthix", "boxNameTearsOfGuthix"),
	WINTERTODT_CAMP("Wintertodt Camp", "boxNameWintertodtCamp"),
	WARRIORS_GUILD("Warriors' Guild", "boxNameWarriorsGuild"),
	CHAMPIONS_GUILD("Champions' Guild", "boxNameChampionsGuild"),
	MONASTERY("Monastery", "boxNameMonastery"),
	RANGING_GUILD("Ranging Guild", "boxNameRangingGuild"),
	FISHING_GUILD("Fishing Guild", "boxNameFishingGuild"),
	MINING_GUILD("Mining Guild", "boxNameMiningGuild"),
	CRAFTING_GUILD("Crafting Guild", "boxNameCraftingGuild"),
	COOKING_GUILD("Cooking Guild", "boxNameCookingGuild"),
	WOODCUTTING_GUILD("Woodcutting Guild", "boxNameWoodcuttingGuild"),
	FARMING_GUILD("Farming Guild", "boxNameFarmingGuild"),
	MISCELLANIA("Miscellania", "boxNameMiscellania"),
	GRAND_EXCHANGE("Grand Exchange", "boxNameGrandExchange"),
	FALADOR_PARK("Falador Park", "boxNameFaladorPark"),
	DONDAKANS_ROCK("Dondakan's Rock", "boxNameDondakansRock"),
	EDGEVILLE("Edgeville", "boxNameEdgeville"),
	KARAMJA("Karamja", "boxNameKaramja"),
	DRAYNOR_VILLAGE("Draynor Village", "boxNameDraynorVillage"),
	AL_KHARID("Al Kharid", "boxNameAlKharid");

	/** The game's name for the teleport. */
	private final String gameName;

	/** Key of the setting that holds the player's own name for this teleport. */
	private final String nameKey;

	/** Null for teleports added to the game after this plugin was last updated. */
	static String nameKeyOf(String gameName)
	{
		for (JewelleryBoxDestination destination : values())
		{
			if (destination.gameName.equals(gameName))
			{
				return destination.nameKey;
			}
		}
		return null;
	}
}
