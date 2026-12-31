package com.teleportmaster;

import net.runelite.api.Client;
import net.runelite.api.ScriptEvent;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

/** The map of the pendant of ates. */
class PendantMenu extends TeleportMenu
{
	/** [clientscript,pendant_of_ates_init], which builds the whole menu. */
	static final int SCRIPT_BUILD = 6561;
	/** [proc,pendant_of_ates_draw_teleport], which makes a teleport again when the mouse moves over it. */
	static final int SCRIPT_DRAW = 6646;

	/** [clientscript,pendant_of_ates_keypress] and its arguments. */
	private static final int SCRIPT_KEY_LISTENER = 6787;
	private static final int KEY_LISTENER_LENGTH = 7;
	private static final int KEY_ARG_PRESSED = 1;
	private static final int KEY_ARG_COMPONENT = 2;
	private static final int KEY_ARG_NAME = 4;
	private static final int KEY_ARG_CHARACTERS = 5;
	private static final int KEY_ARG_MORE_CHARACTERS = 6;

	PendantMenu(Client client, TeleportSettings settings)
	{
		super(client, settings);
	}

	/** To be called when the game has built the menu. */
	void open()
	{
		forget();
		final Widget universe = client.getWidget(InterfaceID.PendantOfAtes.UNIVERSE);
		final Widget[] keyListeners = universe == null ? null : universe.getDynamicChildren();
		if (keyListeners == null)
		{
			return;
		}
		for (Widget keyListener : keyListeners)
		{
			// The teleports that are not unlocked have none
			final Object[] listener = keyListener == null ? null : keyListener.getOnKeyListener();
			if (!isGameListener(listener))
			{
				continue;
			}
			final Widget button = client.getWidget((int) listener[KEY_ARG_COMPONENT]);
			final Widget text = button == null ? null : button.getChild(0);
			final String name = (String) listener[KEY_ARG_NAME];
			if (text != null && text.getText() != null)
			{
				final String id = "pendant-of-ates-" + KeyListMenu.idOf(name);
				final TeleportRow row = new TeleportRow(id, "name." + id, 0, RowFormat.PENDANT_OF_ATES, name, text, null, null, keyListener);
				row.setButton(button);
				getRows().add(row);
			}
		}
	}

	/** To be called when the game has made a teleport again. */
	void updateTexts()
	{
		getRows().forEach(row -> row.setText(row.getButton().getChild(0)));
	}

	@Override
	String getName()
	{
		return "pendant of ates";
	}

	@Override
	boolean isOpen()
	{
		return client.getWidget(InterfaceID.PendantOfAtes.UNIVERSE) != null;
	}

	@Override
	boolean isShown()
	{
		final Widget universe = client.getWidget(InterfaceID.PendantOfAtes.UNIVERSE);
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
		listener[KEY_ARG_MORE_CHARACTERS] = "";
		return listener;
	}
}
