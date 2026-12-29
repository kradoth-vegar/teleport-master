package com.teleportmaster;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;

/** The teleports of the portal nexus, by the id of the struct the game stores each one in. */
@Getter
enum NexusDestination
{
	VARROCK(450, "nameVarrock"),
	GRAND_EXCHANGE(451, "nameGrandExchange"),
	LUMBRIDGE(452, "nameLumbridge"),
	FALADOR(453, "nameFalador"),
	CAMELOT(454, "nameCamelot"),
	SEERS_VILLAGE(455, "nameSeersVillage"),
	KOUREND_CASTLE(463, "nameKourendCastle"),
	ARDOUGNE(456, "nameArdougne"),
	CIVITAS_ILLA_FORTIS(855, "nameCivitasIllaFortis"),
	WATCHTOWER(457, "nameWatchtower"),
	YANILLE(458, "nameYanille"),
	TROLLHEIM(6414, "nameTrollheim"),
	MARIM(460, "nameMarim"),
	BOAT(6423, "nameBoat"),
	LAST_BOAT(1187, "nameLastBoat"),
	PADDEWWA(6415, "namePaddewwa"),
	SENNTISTEN(459, "nameSenntisten"),
	KHARYRLL(461, "nameKharyrll"),
	LASSAR(6416, "nameLassar"),
	DAREEYAK(6417, "nameDareeyak", 23),
	CARRALLANGER(470, "nameCarrallanger", 19),
	ANNAKARL(466, "nameAnnakarl", 47),
	GHORROCK(469, "nameGhorrock", 45),
	LUNAR_ISLE(462, "nameLunarIsle"),
	OURANIA(6418, "nameOurania"),
	WATERBIRTH_ISLAND(464, "nameWaterbirthIsland"),
	BARBARIAN_OUTPOST(6419, "nameBarbarianOutpost"),
	PORT_KHAZARD(6420, "namePortKhazard"),
	FISHING_GUILD(465, "nameFishingGuild"),
	CATHERBY(468, "nameCatherby"),
	ICE_PLATEAU(6421, "nameIcePlateau", 53),
	ARCEUUS_LIBRARY(2887, "nameArceuusLibrary"),
	DRAYNOR_MANOR(1246, "nameDraynorManor"),
	BATTLEFRONT(1247, "nameBattlefront"),
	MIND_ALTAR(1248, "nameMindAltar"),
	RESPAWN(6422, "nameRespawn"),
	SALVE_GRAVEYARD(1249, "nameSalveGraveyard"),
	FENKEN_CASTLE(1250, "nameFenkenCastle"),
	WEST_ARDOUGNE(1251, "nameWestArdougne"),
	HARMONY_ISLAND(1252, "nameHarmonyIsland"),
	CEMETERY(1253, "nameCemetery", 31),
	BARROWS(1254, "nameBarrows"),
	APE_ATOLL_DUNGEON(1255, "nameApeAtollDungeon"),
	TROLL_STRONGHOLD(467, "nameTrollStronghold"),
	WEISS(592, "nameWeiss");

	private static final Map<Integer, NexusDestination> BY_STRUCT = new HashMap<>();

	static
	{
		for (NexusDestination destination : values())
		{
			BY_STRUCT.put(destination.structId, destination);
		}
	}

	private final int structId;

	/** Key of the setting that holds the player's own name for this teleport. */
	private final String nameKey;

	/** The Wilderness level it goes to, or 0. */
	private final int wildernessLevel;

	NexusDestination(int structId, String nameKey)
	{
		this(structId, nameKey, 0);
	}

	NexusDestination(int structId, String nameKey, int wildernessLevel)
	{
		this.structId = structId;
		this.nameKey = nameKey;
		this.wildernessLevel = wildernessLevel;
	}

	/** Null for teleports added to the game after this plugin was last updated. */
	static NexusDestination byStruct(int structId)
	{
		return BY_STRUCT.get(structId);
	}
}
