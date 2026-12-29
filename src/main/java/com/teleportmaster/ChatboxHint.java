package com.teleportmaster;

import net.runelite.api.FontID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.api.widgets.WidgetSizeMode;
import net.runelite.api.widgets.WidgetTextAlignment;
import net.runelite.api.widgets.WidgetType;

/** Two lines of text in the chatbox, for the inputs that only listen for keys. */
final class ChatboxHint
{
	private static final int TEXT_COLOR = 0x800000;

	private ChatboxHint()
	{
	}

	static void draw(Widget container, String title, String hint)
	{
		container.deleteAllChildren();
		addLine(container, title, FontID.QUILL_8, 30);
		addLine(container, hint, FontID.PLAIN_12, 60);
	}

	private static void addLine(Widget container, String text, int font, int y)
	{
		container.createChild(-1, WidgetType.TEXT)
			.setText(text)
			.setTextColor(TEXT_COLOR)
			.setFontId(font)
			.setXPositionMode(WidgetPositionMode.ABSOLUTE_CENTER)
			.setOriginalY(y)
			.setOriginalHeight(24)
			.setWidthMode(WidgetSizeMode.MINUS)
			.setXTextAlignment(WidgetTextAlignment.CENTER)
			.setYTextAlignment(WidgetTextAlignment.CENTER)
			.revalidate();
	}
}
