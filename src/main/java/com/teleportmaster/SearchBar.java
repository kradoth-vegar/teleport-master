package com.teleportmaster;

import java.util.List;
import net.runelite.api.FontID;
import net.runelite.api.FontTypeFace;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetTextAlignment;
import net.runelite.api.widgets.WidgetType;

/** A search bar that is added to one of the game's windows. */
class SearchBar
{
	static final int HEIGHT = 20;

	private static final int CLEAR_WIDTH = 20;
	private static final int PADDING = 6;

	private static final int ORANGE = 0xff981f;
	private static final int GRAY = 0x9f9f9f;
	private static final int WHITE = 0xffffff;
	private static final int SELECTION = 0x113399;

	private final Widget parent;
	private final Widget background;
	private final Widget selection;
	private final Widget text;
	private final Widget cursor;
	private final Widget outline;
	private final Widget clear;

	private int x;
	private int y;

	/** @param opacity of the background, where 255 is fully see-through */
	SearchBar(Widget parent, int opacity, Runnable onSearch, Runnable onClear)
	{
		this.parent = parent;
		background = parent.createChild(-1, WidgetType.RECTANGLE).setFilled(true).setTextColor(0).setOpacity(opacity);
		background.setAction(0, "Search");
		background.setOnOpListener((JavaScriptCallback) e -> onSearch.run());
		background.setHasListener(true);
		selection = parent.createChild(-1, WidgetType.RECTANGLE).setFilled(true).setTextColor(SELECTION);
		text = parent.createChild(-1, WidgetType.TEXT).setFontId(FontID.PLAIN_12).setTextShadowed(true)
			.setYTextAlignment(WidgetTextAlignment.CENTER);
		cursor = parent.createChild(-1, WidgetType.RECTANGLE).setFilled(true).setTextColor(WHITE);
		outline = parent.createChild(-1, WidgetType.RECTANGLE).setTextColor(0);
		clear = parent.createChild(-1, WidgetType.TEXT).setFontId(FontID.PLAIN_12).setTextShadowed(true).setText("x")
			.setTextColor(ORANGE).setXTextAlignment(WidgetTextAlignment.CENTER).setYTextAlignment(WidgetTextAlignment.CENTER);
		clear.setAction(0, "Clear search");
		clear.setOnOpListener((JavaScriptCallback) e -> onClear.run());
		clear.setHasListener(true);
	}

	/** Whether the bar is still part of the window, which the game may have closed or built again. */
	boolean isCurrent()
	{
		return parent.getChild(background.getIndex()) == background;
	}

	void place(int x, int y, int width)
	{
		this.x = x;
		this.y = y;
		place(background, x, y, width, HEIGHT);
		place(outline, x, y, width, HEIGHT);
		place(text, x + PADDING, y, Math.max(0, width - PADDING - CLEAR_WIDTH), HEIGHT);
		place(clear, x + width - CLEAR_WIDTH, y, CLEAR_WIDTH, HEIGHT);
	}

	void hide()
	{
		for (Widget widget : List.of(background, selection, text, cursor, outline, clear))
		{
			widget.setHidden(true);
		}
	}

	/** @param input null while the player is not typing in the bar */
	void draw(String query, SearchInput input, String placeholder)
	{
		background.setHidden(false);
		outline.setHidden(false);
		outline.setTextColor(input == null ? 0 : ORANGE);
		text.setHidden(false);
		clear.setHidden(query.isEmpty());
		cursor.setHidden(true);
		selection.setHidden(true);

		if (input == null)
		{
			text.setText(fit(query.isEmpty() ? placeholder : query, 0));
			text.setTextColor(query.isEmpty() ? GRAY : ORANGE);
			return;
		}

		// Show the end of a query that is too long for the bar, or the part around the cursor
		final String value = input.getValue();
		final int cursorEnd = Math.min(input.getCursorEnd(), value.length());
		final int cursorStart = Math.min(input.getCursorStart(), cursorEnd);
		int first = 0;
		while (first < cursorEnd && textWidth(value.substring(first, cursorEnd)) > text.getWidth())
		{
			first++;
		}
		text.setText(fit(value, first));
		text.setTextColor(WHITE);

		final int startX = x + PADDING + textWidth(value.substring(first, Math.max(first, cursorStart)));
		final int endX = x + PADDING + textWidth(value.substring(first, cursorEnd));
		if (cursorStart != cursorEnd)
		{
			place(selection, startX, y + 3, endX - startX, HEIGHT - 6);
			selection.setHidden(false);
		}
		else if (System.currentTimeMillis() % 1000 < 500)
		{
			place(cursor, endX, y + 4, 1, HEIGHT - 8);
			cursor.setHidden(false);
		}
	}

	/** As much of the text as there is room for, from the given character. */
	private String fit(String value, int first)
	{
		int end = value.length();
		while (end > first && textWidth(value.substring(first, end)) > text.getWidth())
		{
			end--;
		}
		return value.substring(first, end);
	}

	private int textWidth(String value)
	{
		final FontTypeFace font = text.getFont();
		return font == null ? 0 : font.getTextWidth(value);
	}

	private static void place(Widget widget, int x, int y, int width, int height)
	{
		widget.setOriginalX(x);
		widget.setOriginalY(y);
		widget.setOriginalWidth(width);
		widget.setOriginalHeight(height);
		widget.revalidate();
	}
}
