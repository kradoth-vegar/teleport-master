package com.teleportmaster;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.widgets.Widget;

/** One of the game's menus with teleports. Only one can be open at a time. */
@Getter
abstract class TeleportMenu
{
	protected final Client client;
	protected final TeleportSettings settings;

	private final List<TeleportRow> rows = new ArrayList<>();
	private final TeleportHotkeys hotkeys;

	/** The text in the search bar. It keeps filtering the teleports after the player is done typing. */
	private String query = "";

	TeleportMenu(Client client, TeleportSettings settings)
	{
		this.client = client;
		this.settings = settings;
		hotkeys = new TeleportHotkeys(client, this);
	}

	/** What to call the menu in a sentence. */
	abstract String getName();

	/** Whether the game has the menu open. */
	abstract boolean isOpen();

	/** Whether the game's own version of the menu is showing, and not hidden by another plugin. */
	abstract boolean isShown();

	/** Whether the player wants to be able to search this menu. */
	boolean isSearchEnabled()
	{
		return false;
	}

	/** Null if there is none now. There may be no room for it. */
	SearchBar getSearchBar()
	{
		return null;
	}

	/** Shows or hides the search bar after its setting has changed. Not while the game is running a script. */
	void updateSearchBar()
	{
	}

	/** Whether these are the arguments of the script that handles the game's hotkeys in this menu. */
	abstract boolean isGameListener(Object[] listener);

	/** Makes the game's script listen for another key. It doesn't look at Ctrl, Shift and Alt. */
	abstract Object[] createListener(TeleportRow row, Hotkey hotkey);

	/** Shows the rows that match the filter, in the right place. Can be called while the game is running a script. */
	protected void arrange(Predicate<TeleportRow> filter)
	{
	}

	/** Whether the player can pin teleports to the top. */
	boolean hasPins()
	{
		return false;
	}

	/** Adds the rows that were not ready yet when the menu was built. To be called every tick. */
	boolean addNewRows()
	{
		return false;
	}

	/** To be called after the rows have been arranged, but not while the game is running a script. */
	void updateScroll()
	{
	}

	void search(String newQuery)
	{
		query = newQuery;
		arrange();
		updateScroll();
	}

	boolean isFiltering()
	{
		return !query.trim().isEmpty();
	}

	void arrange()
	{
		arrange(row -> !isFiltering() || TeleportText.matches(query, termsOf(row)));
	}

	private List<String> termsOf(TeleportRow row)
	{
		final List<String> terms = new ArrayList<>(settings.getSearchWords(row));
		terms.add(row.getOriginalName());
		terms.add(settings.getName(row));
		return terms;
	}

	/** Reads the hotkeys from the settings. */
	void loadHotkeys()
	{
		final Set<Hotkey> used = new HashSet<>();
		for (TeleportRow row : rows)
		{
			final Hotkey hotkey = hotkeys.isSupported() ? settings.getHotkey(row) : null;
			// Two teleports can have the same hotkey if it was set in different menus, and only one can use it
			row.setCustomHotkey(used.add(hotkey) ? hotkey : null);
		}
		hotkeys.refresh();
	}

	/** To be called when the menu has closed, or is about to be built again. */
	void forget()
	{
		rows.clear();
		query = "";
	}

	/** Puts everything back the way the game made it. */
	void restore()
	{
		hotkeys.restore();
		rows.forEach(TeleportRow::restore);
	}

	protected Widget child(int layer, int index)
	{
		final Widget widget = client.getWidget(layer);
		return widget == null ? null : widget.getChild(index);
	}
}
