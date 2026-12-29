package com.teleportmaster;

import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.util.Text;

/** What the player has set for each teleport. */
@Singleton
class TeleportSettings
{
	private static final String GROUP = TeleportMasterConfig.GROUP;
	private static final String HOTKEY_PREFIX = "hotkey.";
	private static final String SEARCH_WORDS_PREFIX = "keywords.";
	/** The ids of the pinned teleports, from the top. */
	private static final String PINNED = "pinned";

	private final ConfigManager configManager;

	@Inject
	TeleportSettings(ConfigManager configManager)
	{
		this.configManager = configManager;
	}

	/** The player's own name for the teleport, or else the game's. */
	String getName(TeleportRow row)
	{
		final String name = getOwnName(row);
		return name.isEmpty() ? row.getOriginalName() : name;
	}

	/** The player's own name for the teleport, or an empty string. */
	String getOwnName(TeleportRow row)
	{
		return row.getNameKey() == null ? "" : TeleportText.clean(configManager.getConfiguration(GROUP, row.getNameKey()));
	}

	/** @param name empty for the game's name */
	void setName(TeleportRow row, String name)
	{
		configManager.setConfiguration(GROUP, row.getNameKey(), TeleportText.clean(name));
	}

	List<String> getSearchWords(TeleportRow row)
	{
		return getList(SEARCH_WORDS_PREFIX + row.getId());
	}

	/** @param input can be several, separated by commas */
	void addSearchWords(TeleportRow row, String input)
	{
		setList(SEARCH_WORDS_PREFIX + row.getId(), TeleportText.addKeywords(getSearchWords(row), input));
	}

	void removeSearchWord(TeleportRow row, String word)
	{
		final List<String> words = new ArrayList<>(getSearchWords(row));
		words.remove(word);
		setList(SEARCH_WORDS_PREFIX + row.getId(), words);
	}

	/** Null if the teleport has the game's hotkey. */
	Hotkey getHotkey(TeleportRow row)
	{
		return Hotkey.fromConfig(configManager.getConfiguration(GROUP, HOTKEY_PREFIX + row.getId()));
	}

	/** @param hotkey null for the game's hotkey */
	void setHotkey(TeleportRow row, Hotkey hotkey)
	{
		if (hotkey == null)
		{
			configManager.unsetConfiguration(GROUP, HOTKEY_PREFIX + row.getId());
		}
		else
		{
			configManager.setConfiguration(GROUP, HOTKEY_PREFIX + row.getId(), hotkey.toConfig());
		}
	}

	List<String> getPinned()
	{
		return getList(PINNED);
	}

	void setPinned(TeleportRow row, boolean pinned)
	{
		final List<String> ids = new ArrayList<>(getPinned());
		ids.remove(row.getId());
		if (pinned)
		{
			ids.add(row.getId());
		}
		setList(PINNED, ids);
	}

	/** Makes two pinned teleports switch places. */
	void swapPinned(TeleportRow row, TeleportRow other)
	{
		final List<String> ids = new ArrayList<>(getPinned());
		final int index = ids.indexOf(row.getId());
		final int otherIndex = ids.indexOf(other.getId());
		if (index != -1 && otherIndex != -1)
		{
			ids.set(index, other.getId());
			ids.set(otherIndex, row.getId());
			setList(PINNED, ids);
		}
	}

	private List<String> getList(String key)
	{
		final String csv = configManager.getConfiguration(GROUP, key);
		return csv == null ? List.of() : Text.fromCSV(csv);
	}

	private void setList(String key, List<String> values)
	{
		if (values.isEmpty())
		{
			configManager.unsetConfiguration(GROUP, key);
		}
		else
		{
			configManager.setConfiguration(GROUP, key, Text.toCSV(values));
		}
	}
}
