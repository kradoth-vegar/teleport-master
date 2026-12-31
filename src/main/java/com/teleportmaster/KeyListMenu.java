package com.teleportmaster;

import java.util.Locale;
import net.runelite.api.Client;

/** A menu where the hotkeys work the same way as in the game's dialogues. */
abstract class KeyListMenu extends TeleportMenu
{
	/** [clientscript,chatbox_keyinput_listener] and its arguments. */
	private static final int SCRIPT_KEY_LISTENER = 57;
	private static final int KEY_LISTENER_LENGTH = 11;
	private static final int KEY_ARG_COMPONENT = 3;
	private static final int KEY_ARG_INDEX = 4;
	private static final int KEY_ARG_KEY_CODE = 6;
	protected static final int KEY_ARG_CHARACTERS = 7;
	private static final int KEY_ARG_MORE_CHARACTERS = 8;

	/** Not a teleport, but in the list with them. */
	private static final String CANCEL = "Cancel";

	/**
	 * For the teleports in menus that have no settings of their own. They don't depend on the menu, as several items go
	 * to the same places, and the titles of the menus can have things like the number of charges in them.
	 */
	protected static final String OTHER = "other";

	KeyListMenu(Client client, TeleportSettings settings)
	{
		super(client, settings);
	}

	/** Without what is between brackets at the end, such as the place in "Your house (Rimmington)", as that can change. */
	protected static String idOf(String name)
	{
		return name.replaceAll("\\s*\\([^)]*\\)$", "")
			.toLowerCase(Locale.ROOT)
			.replaceAll("[^a-z0-9]+", "-")
			.replaceAll("^-|-$", "");
	}

	/** @return a prefix with the name, and a number if there is already a row with that */
	protected String uniqueId(String prefix, String name)
	{
		final String id = prefix + "-" + idOf(name);
		String unique = id;
		for (int i = 2; hasRow(unique); i++)
		{
			unique = id + "-" + i;
		}
		return unique;
	}

	private boolean hasRow(String id)
	{
		return getRows().stream().anyMatch(row -> row.getId().equals(id));
	}

	protected static String nameKeyOf(String id, String name)
	{
		return CANCEL.equals(name) ? null : "name." + id;
	}

	@Override
	boolean isGameListener(Object[] listener)
	{
		return listener != null && listener.length == KEY_LISTENER_LENGTH && listener[0].equals(SCRIPT_KEY_LISTENER);
	}

	@Override
	Object[] createListener(TeleportRow row, Hotkey hotkey)
	{
		// The rows at the end of a long menu have no hotkey from the game, so use one from another row
		for (TeleportRow other : getRows())
		{
			if (isGameListener(other.getOriginalListener()))
			{
				final Object[] listener = other.getOriginalListener().clone();
				listener[KEY_ARG_COMPONENT] = row.getText().getId();
				listener[KEY_ARG_INDEX] = row.getText().getIndex();
				listener[KEY_ARG_KEY_CODE] = hotkey.gameKeyCode();
				listener[KEY_ARG_CHARACTERS] = "";
				listener[KEY_ARG_MORE_CHARACTERS] = "";
				return listener;
			}
		}
		return null;
	}
}
