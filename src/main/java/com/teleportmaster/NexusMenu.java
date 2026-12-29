package com.teleportmaster;

import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.ScriptID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.input.MouseAdapter;

/** The portal nexus in the player's house. */
class NexusMenu extends TeleportMenu
{
	/** [proc,nexus_populate_teleports], which builds the whole list. */
	static final int SCRIPT_BUILD = 2674;

	/** [proc,teleneuxs_teleport_create_entry], which the script above calls once per row. */
	static final int SCRIPT_CREATE_ROW = 2675;
	private static final int ROW_ARGS = 12;
	private static final int ARG_KEY_LAYER = 0;
	private static final int ARG_TEXT_LAYER = 1;
	private static final int ARG_ICON_LAYER = 2;
	private static final int ARG_INDEX = 4;
	private static final int ARG_STRUCT = 7;
	private static final int ARG_BACKGROUND_LAYER = 11;

	/** Struct param with the name of the teleport. */
	private static final int PARAM_NAME = 660;

	/** [clientscript,telenexus_keyinput_listener] and its arguments. */
	private static final int SCRIPT_KEY_LISTENER = 2685;
	private static final int KEY_LISTENER_LENGTH = 10;
	private static final int KEY_ARG_COMPONENT = 3;
	private static final int KEY_ARG_INDEX = 4;
	private static final int KEY_ARG_KEY_CODE = 5;
	private static final int KEY_ARG_CHARACTERS = 6;
	private static final int KEY_ARG_MORE_CHARACTERS = 7;

	/**
	 * The backgrounds of the rows. The game draws them on top of the text, and has a dark one on every other row, which
	 * makes the text there darker too. These are too light to make a visible difference. 255 is fully see-through.
	 */
	private static final int STRIPE_COLOR = 0xffffff;
	private static final int STRIPE_OPACITY = 247;
	private static final int NO_STRIPE_OPACITY = 255;
	private static final int PINNED_COLOR = 0xff981f;
	private static final int PINNED_OPACITY = 228;

	private final ClientThread clientThread;
	private final ConfigManager configManager;
	private final TeleportMasterConfig config;
	private final Runnable onSearch;
	private final Runnable onClear;

	/** Arguments of the row that is being created. */
	private int[] pendingRow;

	private boolean wasFiltering;
	private int originalScrollY;

	private NexusWindow window;
	/** Where the bottom edge can be dragged, or null if it can't. */
	private volatile Rectangle gripArea;
	private volatile boolean gripHovered;
	/** The height the window has now. */
	private volatile int currentHeight;
	/** The height while the player is dragging the edge, or 0. */
	private volatile int draggedHeight;

	/** Lets the player drag the bottom edge of the window. */
	private final MouseAdapter resizer = new MouseAdapter()
	{
		private int startY;
		private int startHeight;

		@Override
		public MouseEvent mouseMoved(MouseEvent e)
		{
			gripHovered = isOnGrip(e);
			return e;
		}

		@Override
		public MouseEvent mousePressed(MouseEvent e)
		{
			if (SwingUtilities.isLeftMouseButton(e) && isOnGrip(e))
			{
				startY = e.getY();
				startHeight = currentHeight;
				draggedHeight = startHeight;
				e.consume();
			}
			return e;
		}

		@Override
		public MouseEvent mouseDragged(MouseEvent e)
		{
			if (draggedHeight != 0)
			{
				// The window is centered, so it grows by the same amount at the top
				draggedHeight = Math.max(NexusWindow.DEFAULT_HEIGHT, startHeight + 2 * (e.getY() - startY));
				e.consume();
			}
			return e;
		}

		@Override
		public MouseEvent mouseReleased(MouseEvent e)
		{
			if (draggedHeight != 0)
			{
				if (draggedHeight != startHeight)
				{
					configManager.setConfiguration(TeleportMasterConfig.GROUP, TeleportMasterConfig.WINDOW_HEIGHT, currentHeight);
				}
				draggedHeight = 0;
				gripHovered = isOnGrip(e);
				e.consume();
			}
			return e;
		}

		private boolean isOnGrip(MouseEvent e)
		{
			final Rectangle area = gripArea;
			return area != null && area.contains(e.getPoint());
		}
	};

	NexusMenu(Client client, ClientThread clientThread, ConfigManager configManager, TeleportMasterConfig config,
		TeleportSettings settings, Runnable onSearch, Runnable onClear)
	{
		super(client, settings);
		this.clientThread = clientThread;
		this.configManager = configManager;
		this.config = config;
		this.onSearch = onSearch;
		this.onClear = onClear;
	}

	MouseAdapter getResizer()
	{
		return resizer;
	}

	/** To be called before the game builds the list, so that it is built for the right height. */
	void open()
	{
		forget();
		if (window == null || !window.isCurrent())
		{
			window = NexusWindow.create(client, onSearch, onClear);
		}
		layout();
	}

	/** To be called before the game creates a row. */
	void beforeRow()
	{
		pendingRow = null;
		final int base = client.getIntStackSize() - ROW_ARGS;
		if (base < 0)
		{
			return;
		}

		final int[] args = new int[ROW_ARGS];
		System.arraycopy(client.getIntStack(), base, args, 0, ROW_ARGS);

		// Do nothing if a game update has changed the script
		final boolean main = args[ARG_KEY_LAYER] == InterfaceID.TelenexusTeleport.KEY_LISTENERS
			&& args[ARG_TEXT_LAYER] == InterfaceID.TelenexusTeleport.TEXT1
			&& args[ARG_BACKGROUND_LAYER] == InterfaceID.TelenexusTeleport.ROWS1;
		final boolean alternative = args[ARG_KEY_LAYER] == InterfaceID.TelenexusTeleport.EXTRA_KEY_LISTENERS
			&& args[ARG_TEXT_LAYER] == InterfaceID.TelenexusTeleport.EXTRAS
			&& args[ARG_BACKGROUND_LAYER] == InterfaceID.TelenexusTeleport.ROWS2;
		if (main || alternative)
		{
			pendingRow = args;
		}
	}

	/** To be called after the game has created a row. */
	void afterRow()
	{
		if (pendingRow == null)
		{
			return;
		}
		final int[] args = pendingRow;
		pendingRow = null;

		final String name = client.getStructComposition(args[ARG_STRUCT]).getStringValue(PARAM_NAME);
		final int index = args[ARG_INDEX];
		final Widget text = child(args[ARG_TEXT_LAYER], index);
		final Widget icon = child(args[ARG_ICON_LAYER], index);
		final Widget background = child(args[ARG_BACKGROUND_LAYER], index);
		final Widget keyListener = child(args[ARG_KEY_LAYER], index);
		if (name == null || text == null || icon == null || background == null || keyListener == null)
		{
			return;
		}

		final NexusDestination destination = NexusDestination.byStruct(args[ARG_STRUCT]);
		getRows().add(new TeleportRow(String.valueOf(args[ARG_STRUCT]), destination == null ? null : destination.getNameKey(),
			destination == null ? 0 : destination.getWildernessLevel(), RowFormat.PORTAL_NEXUS, name, text, icon, background,
			keyListener));
	}

	/** To be called every tick while the menu is open. */
	void updateWindow()
	{
		if (window == null || !window.isCurrent())
		{
			return;
		}
		if (window.needsLayout(wantedHeight()))
		{
			layout();
		}
		gripArea = isShown() ? window.getGripArea() : null;
		window.drawGrip(isShown(), gripHovered || draggedHeight != 0);
	}

	private int wantedHeight()
	{
		return draggedHeight != 0 ? draggedHeight : config.windowHeight();
	}

	/** To be called when the game has changed the size of its windows. */
	void layout()
	{
		if (window != null && window.isCurrent())
		{
			currentHeight = window.limitHeight(wantedHeight());
			window.layout(currentHeight, isSearchEnabled());
			// Later, as this can be called while the game is running a script
			clientThread.invokeLater(this::updateScroll);
		}
	}

	@Override
	String getName()
	{
		return "portal nexus";
	}

	@Override
	boolean isOpen()
	{
		return client.getWidget(InterfaceID.TelenexusTeleport.SCROLLING1) != null;
	}

	@Override
	boolean isShown()
	{
		final Widget list = client.getWidget(InterfaceID.TelenexusTeleport.SCROLLING1);
		return list != null && !list.isHidden();
	}

	@Override
	SearchBar getSearchBar()
	{
		return window == null || !isSearchEnabled() ? null : window.getSearchBar();
	}

	@Override
	boolean isSearchEnabled()
	{
		return config.nexusSearch();
	}

	@Override
	void updateSearchBar()
	{
		layout();
	}

	@Override
	boolean hasPins()
	{
		return true;
	}

	@Override
	boolean isGameListener(Object[] listener)
	{
		return listener != null && listener.length == KEY_LISTENER_LENGTH && listener[0].equals(SCRIPT_KEY_LISTENER);
	}

	@Override
	Object[] createListener(TeleportRow row, Hotkey hotkey)
	{
		// The rows at the end of a long list have no hotkey from the game, so use one from another row
		for (TeleportRow other : getRows())
		{
			if (isGameListener(other.getOriginalListener()))
			{
				final Object[] listener = other.getOriginalListener().clone();
				listener[KEY_ARG_COMPONENT] = row.getKeyListener().getId();
				listener[KEY_ARG_INDEX] = row.getKeyListener().getIndex();
				listener[KEY_ARG_KEY_CODE] = hotkey.gameKeyCode();
				listener[KEY_ARG_CHARACTERS] = "";
				listener[KEY_ARG_MORE_CHARACTERS] = "";
				return listener;
			}
		}
		return null;
	}

	@Override
	void search(String newQuery)
	{
		final Widget list = client.getWidget(InterfaceID.TelenexusTeleport.SCROLLING1);
		final int scrollY = list == null ? 0 : list.getScrollY();
		super.search(newQuery);
		if (list == null || !isFiltering() && !wasFiltering)
		{
			return;
		}

		if (!wasFiltering)
		{
			originalScrollY = scrollY;
		}
		wasFiltering = isFiltering();
		list.setScrollY(wasFiltering ? 0 : originalScrollY);
		updateScroll();
	}

	/** Puts the pinned teleports first. */
	@Override
	protected void arrange(Predicate<TeleportRow> filter)
	{
		final List<String> pinned = settings.getPinned();
		final List<TeleportRow> ordered = getRows().stream()
			.filter(TeleportRow::isAvailable)
			.sorted(Comparator.comparingInt((TeleportRow row) -> pinnedPosition(pinned, row))
				.thenComparingInt(TeleportRow::getOriginalY))
			.collect(Collectors.toList());

		int shown = 0;
		int y = 0;
		for (TeleportRow row : ordered)
		{
			if (!filter.test(row))
			{
				row.filterOut();
				continue;
			}

			final boolean striped = shown++ % 2 == 0;
			if (pinnedPosition(pinned, row) < pinned.size())
			{
				row.showAt(y, PINNED_COLOR, PINNED_OPACITY);
			}
			else
			{
				row.showAt(y, STRIPE_COLOR, striped ? STRIPE_OPACITY : NO_STRIPE_OPACITY);
			}
			y += row.getText().getOriginalHeight();
		}
	}

	private static int pinnedPosition(List<String> pinned, TeleportRow row)
	{
		final int index = pinned.indexOf(row.getId());
		return index == -1 ? pinned.size() : index;
	}

	/** Fits the scrollbar to the rows that are shown. */
	@Override
	void updateScroll()
	{
		final Widget list = client.getWidget(InterfaceID.TelenexusTeleport.SCROLLING1);
		if (list == null || getRows().isEmpty())
		{
			return;
		}

		int height = 0;
		for (TeleportRow row : getRows())
		{
			if (!row.getText().isSelfHidden())
			{
				height = Math.max(height, row.getText().getOriginalY() + row.getText().getOriginalHeight());
			}
		}

		final int hiddenHeight = Math.max(0, height - list.getHeight());
		final int y = Math.min(list.getScrollY(), hiddenHeight);
		list.setScrollHeight(hiddenHeight > 0 ? height : 0);
		list.setScrollY(y);
		client.runScript(ScriptID.UPDATE_SCROLLBAR,
			InterfaceID.TelenexusTeleport.SCROLLBAR1, InterfaceID.TelenexusTeleport.SCROLLING1, y);
	}

	@Override
	void forget()
	{
		super.forget();
		pendingRow = null;
		wasFiltering = false;
	}

	/** To be called when the menu has closed. */
	void close()
	{
		forget();
		if (window != null)
		{
			window.releaseContainer();
			window = null;
		}
		stopResizing();
	}

	private void stopResizing()
	{
		gripArea = null;
		gripHovered = false;
		draggedHeight = 0;
	}

	@Override
	void restore()
	{
		super.restore();
		stopResizing();
		if (window != null)
		{
			window.restore();
			window = null;
			updateScroll();
		}
	}
}
