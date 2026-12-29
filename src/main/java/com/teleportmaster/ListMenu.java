package com.teleportmaster;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.ScriptID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.util.Text;

/**
 * The game's general menu, which it uses for spirit trees and the teleports of some capes. It is also used for things
 * that are not teleports, so only the menus that are listed here are changed. It looks different with the "Modern menu
 * interface" setting of the game.
 */
@Slf4j
class ListMenu extends TeleportMenu
{
	/** [clientscript,menu], [clientscript,menu_indexed] and [clientscript,menu_new], which build the whole menu. */
	static final int SCRIPT_BUILD_CLASSIC = 217;
	static final int SCRIPT_BUILD_INDEXED = 378;
	static final int SCRIPT_BUILD_MODERN = 9142;

	/** [clientscript,chatbox_keyinput_listener] and its arguments. */
	private static final int SCRIPT_KEY_LISTENER = 57;
	private static final int KEY_LISTENER_LENGTH = 11;
	private static final int KEY_ARG_COMPONENT = 3;
	private static final int KEY_ARG_INDEX = 4;
	private static final int KEY_ARG_KEY_CODE = 6;
	private static final int KEY_ARG_CHARACTERS = 7;
	private static final int KEY_ARG_MORE_CHARACTERS = 8;

	/** Not a teleport, but in the list of spirit trees. */
	private static final String CANCEL = "Cancel";

	private static final int BAR_SPACE = SearchBar.HEIGHT + 4;
	private static final int CLASSIC_BAR_INSET = 8;
	private static final int CLASSIC_BAR_OPACITY = 80;
	private static final int MODERN_BAR_X = 8;
	private static final int MODERN_BAR_Y = 52;
	private static final int MODERN_BAR_OPACITY = 170;

	/** The menus this plugin changes. */
	@RequiredArgsConstructor
	enum Kind
	{
		SPIRIT_TREE("spirit-tree", "spirit trees", "Spirit Tree Locations", List.of()),
		DIARY_CAPE("diary-cape", "Achievement diary cape", null,
			List.of("Ardougne:", "Desert:", "Falador:", "Fremennik:", "Kandarin:", "Morytania:", "Varrock:")),
		CONSTRUCTION_CAPE("construction-cape", "Construction cape", null,
			List.of("Rimmington", "Taverley", "Pollnivneach", "Rellekka", "Brimhaven", "Yanille", "Hosidius"));

		private static final int ENOUGH_NAMES = 4;

		private final String id;
		private final String name;
		/** The title of the menu, or null to recognize it by what is in it. */
		private final String title;
		/** What the names of some of the teleports in it start with. */
		private final List<String> names;

		/** Null if it is another menu. */
		static Kind of(String title, List<String> teleports)
		{
			return Stream.of(values())
				.filter(kind -> kind.title != null ? kind.title.equalsIgnoreCase(title)
					: kind.names.stream().filter(name -> teleports.stream().anyMatch(t -> t.startsWith(name))).count() >= ENOUGH_NAMES)
				.findFirst()
				.orElse(null);
		}
	}

	/** A widget that was moved to make room for the search bar. */
	@RequiredArgsConstructor
	private static class Moved
	{
		private final Widget widget;
		private final int y;
		private final int height;
	}

	private final TeleportMasterConfig config;
	private final Runnable onSearch;
	private final Runnable onClear;

	private Kind kind;
	private boolean modern;
	private SearchBar searchBar;
	private final List<Moved> moved = new ArrayList<>();

	private boolean wasFiltering;
	private int originalScrollX;
	private int originalScrollY;

	ListMenu(Client client, TeleportSettings settings, TeleportMasterConfig config, Runnable onSearch, Runnable onClear)
	{
		super(client, settings);
		this.config = config;
		this.onSearch = onSearch;
		this.onClear = onClear;
	}

	/**
	 * To be called when the game has built the menu.
	 *
	 * @return false if it is not one of the menus with teleports
	 */
	boolean open(boolean modern)
	{
		forget();
		this.modern = modern;

		final RowFormat format = modern ? RowFormat.MODERN_LIST : RowFormat.CLASSIC_LIST;
		final List<Widget> texts = children(textLayer()).stream()
			.filter(widget -> widget.getType() == WidgetType.TEXT && widget.getText() != null && !widget.getText().isEmpty())
			.collect(Collectors.toList());
		final List<String> names = texts.stream()
			.map(widget -> Text.removeTags(format.removeHotkey(widget.getText())).trim())
			.collect(Collectors.toList());

		final Widget title = title();
		final String titleText = title == null ? "" : Text.removeTags(title.getText()).trim();
		kind = Kind.of(titleText, names);
		if (kind == null)
		{
			log.debug("Not a menu with teleports: {} {}", titleText, names);
			return false;
		}
		log.debug("Opened {}: {} {}", kind, titleText, names);

		for (int i = 0; i < texts.size(); i++)
		{
			final Widget text = texts.get(i);
			final Widget keyListener = child(modern ? InterfaceID.MenuNew.KEYLISTENERS : InterfaceID.Menu.KEYLISTENERS, text.getIndex());
			final Widget background = modern ? child(InterfaceID.MenuNew.GRAPHICS, text.getIndex()) : null;
			if (keyListener != null)
			{
				final String id = kind.id + "-" + idOf(names.get(i));
				getRows().add(new TeleportRow(id, CANCEL.equals(names.get(i)) ? null : "name." + id, 0, format, names.get(i), text, background, null, keyListener));
			}
		}
		if (isSearchEnabled())
		{
			addSearchBar(title);
		}
		return true;
	}

	/** Without what is between brackets at the end, such as the place in "Your house (Rimmington)", as that can change. */
	private static String idOf(String name)
	{
		return name.replaceAll("\\s*\\([^)]*\\)$", "")
			.toLowerCase(Locale.ROOT)
			.replaceAll("[^a-z0-9]+", "-")
			.replaceAll("^-|-$", "");
	}

	private Widget title()
	{
		return children(modern ? InterfaceID.MenuNew.TITLE : InterfaceID.Menu.LJ_LAYER2).stream()
			.filter(widget -> widget.getType() == WidgetType.TEXT && widget.getText() != null)
			.findFirst()
			.orElse(null);
	}

	/** Makes room for the search bar between the title and the teleports. There is no bar if that is not possible. */
	private void addSearchBar(Widget title)
	{
		if (title == null || getRows().isEmpty())
		{
			return;
		}

		if (modern)
		{
			final Widget window = client.getWidget(InterfaceID.MenuNew.UNIVERSE);
			final Widget content = client.getWidget(InterfaceID.MenuNew.CONTENT_FRAME);
			if (window == null || content == null || window.getParent() == null
				|| window.getHeight() + BAR_SPACE > window.getParent().getHeight())
			{
				return;
			}
			move(window, window.getOriginalY(), window.getOriginalHeight() + BAR_SPACE);
			// The height is what is left of the window, so this keeps its size
			move(content, content.getOriginalY(), content.getOriginalHeight() + BAR_SPACE);
			revalidateWindow();
			searchBar = new SearchBar(window, MODERN_BAR_OPACITY, onSearch, onClear);
			searchBar.place(MODERN_BAR_X, MODERN_BAR_Y, window.getWidth() - 2 * MODERN_BAR_X);
			return;
		}

		final Widget window = client.getWidget(InterfaceID.Menu.LJ_LAYER2);
		final Widget list = client.getWidget(InterfaceID.Menu.LJ_LAYER1);
		final Widget scrollbar = client.getWidget(InterfaceID.Menu.LJ_SCROLL_BAR);
		if (window == null || list == null || scrollbar == null
			|| !hasScrollbar() && rowsHeight() > list.getHeight() - BAR_SPACE)
		{
			return;
		}
		final int y = list.getOriginalY();
		move(list, y + BAR_SPACE, list.getOriginalHeight() - BAR_SPACE);
		move(scrollbar, scrollbar.getOriginalY() + BAR_SPACE, scrollbar.getOriginalHeight() - BAR_SPACE);
		revalidateWindow();
		searchBar = new SearchBar(window, CLASSIC_BAR_OPACITY, onSearch, onClear);
		searchBar.place(list.getOriginalX() + CLASSIC_BAR_INSET, y, list.getWidth() - 2 * CLASSIC_BAR_INSET);
	}

	private void move(Widget widget, int y, int height)
	{
		moved.add(new Moved(widget, widget.getOriginalY(), widget.getOriginalHeight()));
		widget.setOriginalY(y);
		widget.setOriginalHeight(height);
		widget.revalidate();
	}

	/** Fits everything inside the widgets that were moved to their new size. */
	private void revalidateWindow()
	{
		final int[] layers = modern
			? new int[]{InterfaceID.MenuNew.FRAME, InterfaceID.MenuNew.TITLE, InterfaceID.MenuNew.CONTENT_FRAME,
				InterfaceID.MenuNew.CONTENT, InterfaceID.MenuNew.CONTENT_SCROLL, InterfaceID.MenuNew.SCROLLBAR}
			: new int[]{InterfaceID.Menu.LJ_SCROLL_BAR};
		for (int layer : layers)
		{
			final Widget widget = client.getWidget(layer);
			if (widget != null)
			{
				widget.revalidate();
				children(layer).forEach(Widget::revalidate);
			}
		}
	}

	private int textLayer()
	{
		return modern ? InterfaceID.MenuNew.TEXT : InterfaceID.Menu.LJ_LAYER1;
	}

	/** The layer that scrolls: sideways in the modern menu, and down in the classic one. */
	private Widget scrollLayer()
	{
		return client.getWidget(modern ? InterfaceID.MenuNew.CONTENT_SCROLL : InterfaceID.Menu.LJ_LAYER1);
	}

	private boolean hasScrollbar()
	{
		return !children(InterfaceID.Menu.LJ_SCROLL_BAR).isEmpty();
	}

	private int rowsHeight()
	{
		return getRows().stream()
			.map(TeleportRow::getText)
			.filter(text -> !text.isSelfHidden())
			.mapToInt(text -> text.getOriginalY() + text.getOriginalHeight())
			.max()
			.orElse(0);
	}

	private List<Widget> children(int layer)
	{
		final Widget widget = client.getWidget(layer);
		final Widget[] children = widget == null ? null : widget.getDynamicChildren();
		return children == null ? List.of() : Stream.of(children).filter(child -> child != null).collect(Collectors.toList());
	}

	@Override
	String getName()
	{
		return kind == null ? "" : kind.name;
	}

	@Override
	boolean isOpen()
	{
		return client.getWidget(textLayer()) != null;
	}

	@Override
	boolean isShown()
	{
		final Widget layer = client.getWidget(textLayer());
		return layer != null && !layer.isHidden();
	}

	@Override
	SearchBar getSearchBar()
	{
		return searchBar;
	}

	@Override
	boolean isSearchEnabled()
	{
		if (kind == null)
		{
			return false;
		}
		switch (kind)
		{
			case SPIRIT_TREE:
				return config.spiritTreeSearch();
			case DIARY_CAPE:
				return config.diaryCapeSearch();
			default:
				return config.constructionCapeSearch();
		}
	}

	@Override
	void updateSearchBar()
	{
		if (kind == null || isSearchEnabled() == (searchBar != null))
		{
			return;
		}
		if (searchBar == null)
		{
			addSearchBar(title());
		}
		else
		{
			removeSearchBar();
		}
		updateScroll();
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

	/** Moves the matches together at the start of the menu. */
	@Override
	protected void arrange(Predicate<TeleportRow> filter)
	{
		final List<TeleportRow> available = getRows().stream().filter(TeleportRow::isAvailable).collect(Collectors.toList());
		final List<TeleportRow> matches = available.stream().filter(filter).collect(Collectors.toList());
		available.stream().filter(row -> !matches.contains(row)).forEach(TeleportRow::filterOut);

		int y = 0;
		for (int i = 0; i < matches.size(); i++)
		{
			final TeleportRow row = matches.get(i);
			// The modern menu can have several columns, so take the place of the row that was there
			final TeleportRow place = isFiltering() ? available.get(i) : row;
			row.show();
			row.moveTo(place.getOriginalX(), isFiltering() && !modern ? y : place.getOriginalY());
			y += row.getText().getOriginalHeight();
		}
	}

	@Override
	void search(String newQuery)
	{
		super.search(newQuery);
		final Widget layer = scrollLayer();
		if (layer == null || !isFiltering() && !wasFiltering)
		{
			return;
		}

		if (!wasFiltering)
		{
			originalScrollX = layer.getScrollX();
			originalScrollY = layer.getScrollY();
		}
		wasFiltering = isFiltering();
		layer.setScrollX(wasFiltering ? 0 : originalScrollX);
		layer.setScrollY(wasFiltering ? 0 : originalScrollY);
		updateScroll();
	}

	/** Fits the scrollbar to the rows that are shown. */
	@Override
	void updateScroll()
	{
		final Widget layer = scrollLayer();
		if (modern || layer == null || getRows().isEmpty() || !hasScrollbar())
		{
			return;
		}

		final int height = rowsHeight();
		final int hiddenHeight = Math.max(0, height - layer.getHeight());
		final int y = Math.min(layer.getScrollY(), hiddenHeight);
		layer.setScrollHeight(hiddenHeight > 0 ? height : 0);
		layer.setScrollY(y);
		client.runScript(ScriptID.UPDATE_SCROLLBAR, InterfaceID.Menu.LJ_SCROLL_BAR, InterfaceID.Menu.LJ_LAYER1, y);
	}

	@Override
	void forget()
	{
		super.forget();
		kind = null;
		searchBar = null;
		moved.clear();
		wasFiltering = false;
	}

	@Override
	void restore()
	{
		super.restore();
		if (searchBar != null)
		{
			removeSearchBar();
			updateScroll();
		}
	}

	private void removeSearchBar()
	{
		searchBar.hide();
		searchBar = null;
		for (Moved change : moved)
		{
			change.widget.setOriginalY(change.y);
			change.widget.setOriginalHeight(change.height);
			change.widget.revalidate();
		}
		moved.clear();
		revalidateWindow();
	}
}
