package com.teleportmaster;

import java.util.Locale;
import java.util.function.Predicate;
import net.runelite.api.Client;
import net.runelite.api.FontTypeFace;
import net.runelite.api.ScriptEvent;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.util.Text;

/** The jewellery box in the player's house. */
class JewelleryBoxMenu extends TeleportMenu
{
	/** [clientscript,poh_jewellery_box_init], which builds the whole menu. */
	static final int SCRIPT_BUILD = 1685;

	/** [clientscript,poh_jewellery_box_keypress] and its arguments. */
	private static final int SCRIPT_KEY_LISTENER = 1689;
	private static final int KEY_LISTENER_LENGTH = 8;
	private static final int KEY_ARG_PRESSED = 1;
	private static final int KEY_ARG_CHARACTERS = 6;
	private static final int KEY_ARG_MORE_CHARACTERS = 7;

	/** [clientscript,poh_jewellery_box_op], which runs when a teleport is clicked, and its arguments. */
	private static final int SCRIPT_CLICK = 1690;
	private static final int CLICK_LISTENER_LENGTH = 8;
	private static final int CLICK_ARG_INDEX = 2;
	private static final int CLICK_ARG_TEXT = 5;

	private static final int[] PANELS = {
		InterfaceID.PohJewelleryBox.DUELING,
		InterfaceID.PohJewelleryBox.GAMING,
		InterfaceID.PohJewelleryBox.COMBAT,
		InterfaceID.PohJewelleryBox.SKILLS,
		InterfaceID.PohJewelleryBox.WEALTH,
		InterfaceID.PohJewelleryBox.GLORY,
	};

	/** The search bar goes in the title bar, to the left of the title. */
	private static final int BAR_X = 10;
	private static final int BAR_Y = 8;
	private static final int BAR_WIDTH = 150;
	private static final int BAR_OPACITY = 170;
	private static final int TITLE_INDEX = 1;

	private final TeleportMasterConfig config;
	private final Runnable onSearch;
	private final Runnable onClear;

	private SearchBar searchBar;

	JewelleryBoxMenu(Client client, TeleportSettings settings, TeleportMasterConfig config, Runnable onSearch, Runnable onClear)
	{
		super(client, settings);
		this.config = config;
		this.onSearch = onSearch;
		this.onClear = onClear;
	}

	/** To be called when the game has built the menu. */
	void open()
	{
		forget();
		for (int panel : PANELS)
		{
			final Widget widget = client.getWidget(panel);
			final Widget[] children = widget == null ? null : widget.getDynamicChildren();
			if (children == null)
			{
				continue;
			}
			for (Widget child : children)
			{
				if (child != null)
				{
					addRow(child);
				}
			}
		}

		final Widget frame = client.getWidget(InterfaceID.PohJewelleryBox.FRAME);
		if (frame != null && !getRows().isEmpty())
		{
			searchBar = new SearchBar(frame, BAR_OPACITY, onSearch, onClear);
			searchBar.place(BAR_X, BAR_Y, barWidth(frame));
			searchBar.hide();
		}
	}

	private void addRow(Widget text)
	{
		// The rest of the panel is its border, title and icon
		final Object[] listener = text.getOnOpListener();
		if (listener == null || listener.length != CLICK_LISTENER_LENGTH || !listener[0].equals(SCRIPT_CLICK))
		{
			return;
		}

		final Widget keyListener = child(InterfaceID.PohJewelleryBox.UNIVERSE, (int) listener[CLICK_ARG_INDEX]);
		final String name = Text.removeTags(RowFormat.JEWELLERY_BOX.removeHotkey((String) listener[CLICK_ARG_TEXT])).trim();
		if (keyListener != null)
		{
			getRows().add(new TeleportRow("box-" + name.toLowerCase(Locale.ROOT).replaceAll("[^a-z]+", "-"),
				JewelleryBoxDestination.nameKeyOf(name), 0, RowFormat.JEWELLERY_BOX, name, text, null, null, keyListener));
		}
	}

	private static int barWidth(Widget frame)
	{
		final Widget title = frame.getChild(TITLE_INDEX);
		final FontTypeFace font = title == null ? null : title.getFont();
		if (font == null || title.getText() == null)
		{
			return BAR_WIDTH;
		}
		final int titleX = (frame.getWidth() - font.getTextWidth(title.getText())) / 2;
		return Math.min(BAR_WIDTH, titleX - 2 * BAR_X);
	}

	@Override
	String getName()
	{
		return "jewellery box";
	}

	@Override
	boolean isOpen()
	{
		return client.getWidget(InterfaceID.PohJewelleryBox.UNIVERSE) != null;
	}

	@Override
	boolean isShown()
	{
		final Widget universe = client.getWidget(InterfaceID.PohJewelleryBox.UNIVERSE);
		return universe != null && !universe.isHidden();
	}

	@Override
	SearchBar getSearchBar()
	{
		return isSearchEnabled() ? searchBar : null;
	}

	@Override
	boolean isSearchEnabled()
	{
		return config.jewelleryBoxSearch();
	}

	@Override
	void updateSearchBar()
	{
		// It is drawn again every tick while it is turned on
		if (searchBar != null)
		{
			searchBar.hide();
		}
	}

	@Override
	boolean isGameListener(Object[] listener)
	{
		return listener != null && listener.length == KEY_LISTENER_LENGTH && listener[0].equals(SCRIPT_KEY_LISTENER);
	}

	@Override
	Object[] createListener(TeleportRow row, Hotkey hotkey)
	{
		if (!isGameListener(row.getOriginalListener()))
		{
			return null;
		}
		// The script looks for the typed character in a string. It does the same for the code of the key, which makes
		// it work for keys that don't type anything.
		final Object[] listener = row.getOriginalListener().clone();
		listener[KEY_ARG_PRESSED] = ScriptEvent.KEY_CODE;
		listener[KEY_ARG_CHARACTERS] = String.valueOf((char) hotkey.gameKeyCode());
		listener[KEY_ARG_MORE_CHARACTERS] = "";
		return listener;
	}

	/** The teleports stay where they are, as each has its place under its piece of jewellery. */
	@Override
	protected void arrange(Predicate<TeleportRow> filter)
	{
		for (TeleportRow row : getRows())
		{
			if (!row.isAvailable())
			{
				continue;
			}
			if (filter.test(row))
			{
				row.show();
			}
			else
			{
				row.filterOut();
			}
		}
	}

	@Override
	void forget()
	{
		super.forget();
		searchBar = null;
	}

	@Override
	void restore()
	{
		super.restore();
		if (searchBar != null)
		{
			searchBar.hide();
		}
	}
}
