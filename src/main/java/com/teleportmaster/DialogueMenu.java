package com.teleportmaster;

import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.util.Text;

/**
 * The options in the chatbox, which is where most jewellery asks where to go. All dialogues have their options here, so
 * only the ones that are about teleports are changed.
 */
@Slf4j
class DialogueMenu extends KeyListMenu
{
	/** [clientscript,chatbox_multi_init], which builds the whole menu. */
	static final int SCRIPT_BUILD = 58;

	DialogueMenu(Client client, TeleportSettings settings)
	{
		super(client, settings);
	}

	/**
	 * To be called when the game has built the menu.
	 *
	 * @return false if it is not about teleports
	 */
	boolean open()
	{
		forget();
		final Widget layer = client.getWidget(InterfaceID.Chatmenu.OPTIONS);
		final Widget[] children = layer == null ? null : layer.getDynamicChildren();
		if (children == null)
		{
			return false;
		}

		String title = "";
		final List<Widget> options = new ArrayList<>();
		final List<String> names = new ArrayList<>();
		for (Widget child : children)
		{
			if (child == null || child.getText() == null || child.getText().isEmpty())
			{
				continue;
			}
			final String text = Text.removeTags(child.getText()).trim();
			if (isGameListener(child.getOnKeyListener()))
			{
				options.add(child);
				names.add(text);
			}
			else if (child.getIndex() == 0)
			{
				title = text;
			}
		}
		if (!TeleportFinder.isAboutTeleports(title, names))
		{
			return false;
		}
		log.debug("Opened dialogue: {} {}", title, names);

		for (int i = 0; i < options.size(); i++)
		{
			final Widget option = options.get(i);
			final String name = names.get(i);
			if (idOf(name).isEmpty() || TeleportText.replaceName(option.getText(), name, name, name) == null)
			{
				continue;
			}
			final String id = uniqueId(OTHER, name);
			final TeleportRow row = new TeleportRow(id, nameKeyOf(id, name), 0, RowFormat.DIALOGUE, name, option, null, null, option);
			row.setOriginalHotkey(Hotkey.ofLabel(String.valueOf(row.getOriginalListener()[KEY_ARG_CHARACTERS])));
			getRows().add(row);
		}
		return !getRows().isEmpty();
	}

	@Override
	String getName()
	{
		return "teleports";
	}

	@Override
	boolean isOpen()
	{
		return client.getWidget(InterfaceID.Chatmenu.OPTIONS) != null;
	}

	@Override
	boolean isShown()
	{
		final Widget layer = client.getWidget(InterfaceID.Chatmenu.OPTIONS);
		return layer != null && !layer.isHidden();
	}
}
