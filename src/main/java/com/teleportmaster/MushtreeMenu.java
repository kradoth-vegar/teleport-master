package com.teleportmaster;

import net.runelite.api.Client;
import net.runelite.api.ScriptEvent;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.util.Text;

/** The Magic Mushtrees on Fossil Island. */
class MushtreeMenu extends TeleportMenu
{
	/** [clientscript,fossil_mushtree_init], which gives the teleports their hotkeys. */
	static final int SCRIPT_BUILD = 2159;
	/** [clientscript,fossil_mushtree_button_reset], which does it again a moment after one was used. */
	static final int SCRIPT_RESET = 2162;

	/** [clientscript,fossil_mushtree_button_keypress] and its arguments. */
	private static final int SCRIPT_KEY_LISTENER = 2161;
	private static final int KEY_LISTENER_LENGTH = 4;
	private static final int KEY_ARG_PRESSED = 1;
	private static final int KEY_ARG_CHARACTERS = 3;

	private static final int[] BUTTONS = {
		InterfaceID.FossilMushtrees.BUTTON1,
		InterfaceID.FossilMushtrees.BUTTON2,
		InterfaceID.FossilMushtrees.BUTTON3,
		InterfaceID.FossilMushtrees.BUTTON4,
	};
	private static final int[] TEXTS = {
		InterfaceID.FossilMushtrees.TREE1,
		InterfaceID.FossilMushtrees.TREE2,
		InterfaceID.FossilMushtrees.TREE3,
		InterfaceID.FossilMushtrees.TREE4,
	};
	private static final String NOT_FOUND = "Not yet found";

	MushtreeMenu(Client client, TeleportSettings settings)
	{
		super(client, settings);
	}

	/** The names come from the server, and that can be after the game has built the menu. */
	@Override
	boolean addNewRows()
	{
		boolean added = false;
		for (int i = 0; i < BUTTONS.length; i++)
		{
			final Widget button = client.getWidget(BUTTONS[i]);
			final Widget text = client.getWidget(TEXTS[i]);
			if (button == null || text == null || text.getText() == null || !isGameListener(button.getOnKeyListener())
				|| getRows().stream().anyMatch(row -> row.getButton() == button))
			{
				continue;
			}

			final String name = Text.removeTags(RowFormat.MUSHTREE.removeHotkey(text.getText())).trim();
			if (name.isEmpty() || name.contains(NOT_FOUND) || TeleportText.replaceName(text.getText(), name, name, name) == null)
			{
				continue;
			}
			final String id = "mushtree-" + KeyListMenu.idOf(name);
			final TeleportRow row = new TeleportRow(id, "name." + id, 0, RowFormat.MUSHTREE, name, text, null, null, button);
			row.setButton(button);
			getRows().add(row);
			added = true;
		}
		return added;
	}

	/** To be called when the game may have given a teleport that was used its hotkey back. */
	void afterReset()
	{
		if (getRows().stream().allMatch(row -> isGameListener(row.getKeyListener().getOnKeyListener())))
		{
			getHotkeys().setChanged();
		}
	}

	@Override
	String getName()
	{
		return "Magic Mushtrees";
	}

	@Override
	boolean isOpen()
	{
		return client.getWidget(InterfaceID.FossilMushtrees.UNIVERSE) != null;
	}

	@Override
	boolean isShown()
	{
		final Widget universe = client.getWidget(InterfaceID.FossilMushtrees.UNIVERSE);
		return universe != null && !universe.isHidden();
	}

	@Override
	boolean isGameListener(Object[] listener)
	{
		return listener != null && listener.length == KEY_LISTENER_LENGTH && listener[0].equals(SCRIPT_KEY_LISTENER);
	}

	@Override
	Object[] createListener(TeleportRow row, Hotkey hotkey)
	{
		// Works the same way as in the jewellery box
		final Object[] listener = row.getOriginalListener().clone();
		listener[KEY_ARG_PRESSED] = ScriptEvent.KEY_CODE;
		listener[KEY_ARG_CHARACTERS] = String.valueOf((char) hotkey.gameKeyCode());
		return listener;
	}
}
