package com.teleportmaster;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.api.widgets.WidgetSizeMode;
import net.runelite.api.widgets.WidgetType;

/** The portal nexus window: its height, and the search bar and resize handle that are added to it. */
class NexusWindow
{
	/** Height of the frame the game shows its windows in. The contents of the nexus overlap if it is any lower. */
	static final int DEFAULT_HEIGHT = 334;

	/** Space between that frame and the nexus window, on each side. */
	private static final int MARGIN = 10;

	/** Between the list and the top of the search bar. */
	private static final int BAR_SPACE = SearchBar.HEIGHT + 4;

	private static final int BAR_OPACITY = 170;

	private static final int GRIP_WIDTH = 40;
	private static final int GRIP_AREA = 12;

	private static final int ORANGE = 0xff981f;
	private static final int WHITE = 0xffffff;

	private final Client client;
	private final Widget universe;
	private final Widget frame;
	private final Widget content;
	private final Widget list;

	/** The portal next to the list. */
	private final Widget model;
	private final int modelHeight;

	private final int listX;
	private final int listY;
	private final int listHeight;

	/** The pieces of the border have fixed sizes, so they are moved and stretched by hand. */
	private final int frameHeight;
	private final List<BorderPiece> border = new ArrayList<>();

	/** The container this window has resized, and to what. */
	private Widget resized;
	private int resizedHeight;

	private final SearchBar searchBar;
	private final Widget[] grip = new Widget[2];

	private NexusWindow(Client client, Widget universe, Widget frame, Widget content, Widget list, Runnable onSearch,
		Runnable onClear)
	{
		this.client = client;
		this.universe = universe;
		this.frame = frame;
		this.content = content;
		this.list = list;

		listX = list.getOriginalX();
		listY = list.getOriginalY();
		listHeight = list.getOriginalHeight();

		model = client.getWidget(InterfaceID.TelenexusTeleport.NEXUS_MODEL);
		modelHeight = model == null ? 0 : model.getHeight();

		frameHeight = frame.getHeight();
		final Widget[] pieces = frame.getDynamicChildren();
		if (pieces != null)
		{
			for (Widget piece : pieces)
			{
				if (piece != null)
				{
					border.add(new BorderPiece(piece));
				}
			}
		}

		searchBar = new SearchBar(content, BAR_OPACITY, onSearch, onClear);
		for (int i = 0; i < grip.length; i++)
		{
			grip[i] = frame.createChild(-1, WidgetType.RECTANGLE).setFilled(true)
				.setXPositionMode(WidgetPositionMode.ABSOLUTE_CENTER)
				.setYPositionMode(WidgetPositionMode.ABSOLUTE_BOTTOM)
				.setOriginalY(3 + 3 * i)
				.setOriginalWidth(GRIP_WIDTH)
				.setOriginalHeight(1);
		}
	}

	/** Null if the window is not open, or not built the way this plugin expects. */
	static NexusWindow create(Client client, Runnable onSearch, Runnable onClear)
	{
		final Widget universe = client.getWidget(InterfaceID.TelenexusTeleport.UNIVERSE);
		final Widget frame = client.getWidget(InterfaceID.TelenexusTeleport.FRAME);
		final Widget content = client.getWidget(InterfaceID.TelenexusTeleport.CONTENT);
		final Widget list = client.getWidget(InterfaceID.TelenexusTeleport.LIST_1);
		if (universe == null || frame == null || content == null || list == null)
		{
			return null;
		}
		return new NexusWindow(client, universe, frame, content, list, onSearch, onClear);
	}

	/** Whether this is still the window on the screen, and not one that has been closed since. */
	boolean isCurrent()
	{
		return client.getWidget(InterfaceID.TelenexusTeleport.CONTENT) == content
			&& searchBar.isCurrent();
	}

	/** The height the window gets when asked for the given one. */
	int limitHeight(int wanted)
	{
		final Widget container = resizableContainer();
		if (container == null)
		{
			return DEFAULT_HEIGHT;
		}
		final int available = Math.max(DEFAULT_HEIGHT, container.getParent().getHeight());
		return Math.max(DEFAULT_HEIGHT, Math.min(wanted, available));
	}

	/** Whether the game, or a change to the size of the client, has undone the height. */
	boolean needsLayout(int wanted)
	{
		final Widget container = resizableContainer();
		return container != null && container.getOriginalHeight() != limitHeight(wanted);
	}

	void layout(int wanted, boolean searchBarShown)
	{
		final int space = searchBarShown ? BAR_SPACE : 0;
		resize(limitHeight(wanted));

		list.setOriginalY(listY + space);
		list.setOriginalHeight(listHeight + space);
		revalidateList();

		searchBar.place(listX, listY, list.getWidth());
		if (!searchBarShown)
		{
			searchBar.hide();
		}
		for (Widget line : grip)
		{
			line.revalidate();
		}
	}

	/** Puts everything back the way the game made it. */
	void restore()
	{
		if (!isCurrent())
		{
			return;
		}
		resize(DEFAULT_HEIGHT);
		list.setOriginalY(listY);
		list.setOriginalHeight(listHeight);
		revalidateList();
		drawGrip(false, false);
		searchBar.hide();
	}

	/**
	 * To be called when the window has closed. The game's windows share a container, so the next one should not inherit
	 * the height, unless the game has already set it.
	 */
	void releaseContainer()
	{
		if (resized != null && resized.getHeightMode() == WidgetSizeMode.ABSOLUTE && resized.getOriginalHeight() == resizedHeight)
		{
			resized.setOriginalHeight(DEFAULT_HEIGHT);
			resized.revalidate();
		}
	}

	private Widget resizableContainer()
	{
		final Widget container = universe.getParent();
		return container == null || container.getParent() == null || container.getHeightMode() != WidgetSizeMode.ABSOLUTE
			? null : container;
	}

	private void resize(int height)
	{
		final Widget container = resizableContainer();
		if (container == null)
		{
			return;
		}
		container.setOriginalHeight(height);
		container.revalidate();
		resized = container;
		resizedHeight = height;

		// Absolute, as the outermost widget of a window can't be placed relative to its container from here
		universe.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT)
			.setYPositionMode(WidgetPositionMode.ABSOLUTE_TOP)
			.setWidthMode(WidgetSizeMode.ABSOLUTE)
			.setHeightMode(WidgetSizeMode.ABSOLUTE);
		place(universe, MARGIN, MARGIN, container.getWidth() - 2 * MARGIN, height - 2 * MARGIN);

		frame.revalidate();
		final int growth = height - 2 * MARGIN - frameHeight;
		for (BorderPiece piece : border)
		{
			piece.grow(growth);
		}

		content.revalidate();
		if (model != null)
		{
			// Keep the size of the portal, as Jagex doesn't allow resizing the click zones of 3D components
			model.setHeightMode(WidgetSizeMode.ABSOLUTE);
			model.setOriginalHeight(modelHeight);
			model.revalidate();
		}
		revalidate(InterfaceID.TelenexusTeleport.OPTIONS_FRAME);
	}

	private void revalidateList()
	{
		list.revalidate();
		revalidate(InterfaceID.TelenexusTeleport.LIST_1_RECT2);
		revalidate(InterfaceID.TelenexusTeleport.SCROLLING1);
		revalidate(InterfaceID.TelenexusTeleport.SCROLLBAR1);
		final Widget scrollbar = client.getWidget(InterfaceID.TelenexusTeleport.SCROLLBAR1);
		final Widget[] pieces = scrollbar == null ? null : scrollbar.getDynamicChildren();
		if (pieces != null)
		{
			for (Widget piece : pieces)
			{
				if (piece != null)
				{
					piece.revalidate();
				}
			}
		}
	}

	private void revalidate(int component)
	{
		final Widget widget = client.getWidget(component);
		if (widget != null)
		{
			widget.revalidate();
		}
	}

	/** The part of the bottom border that can be dragged, on the canvas. */
	Rectangle getGripArea()
	{
		final Rectangle bounds = frame.getBounds();
		return new Rectangle(bounds.x, bounds.y + bounds.height - GRIP_AREA, bounds.width, GRIP_AREA);
	}

	void drawGrip(boolean shown, boolean hovered)
	{
		for (Widget line : grip)
		{
			line.setHidden(!shown);
			line.setTextColor(hovered ? WHITE : ORANGE);
		}
	}

	SearchBar getSearchBar()
	{
		return searchBar;
	}

	private static void place(Widget widget, int x, int y, int width, int height)
	{
		widget.setOriginalX(x);
		widget.setOriginalY(y);
		widget.setOriginalWidth(width);
		widget.setOriginalHeight(height);
		widget.revalidate();
	}

	private class BorderPiece
	{
		private final Widget widget;
		private final int y;
		private final int height;

		private BorderPiece(Widget widget)
		{
			this.widget = widget;
			y = widget.getOriginalY();
			height = widget.getOriginalHeight();
		}

		/** Pieces at the bottom move, and pieces along the whole side stretch. */
		private void grow(int growth)
		{
			if (y > frameHeight / 2)
			{
				widget.setOriginalY(y + growth);
			}
			else if (height > frameHeight / 2)
			{
				widget.setOriginalHeight(height + growth);
			}
			widget.revalidate();
		}
	}
}
