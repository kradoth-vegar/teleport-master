package com.teleportmaster;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;

/** How the game writes the hotkey of a teleport in front of its name. */
@RequiredArgsConstructor
enum RowFormat
{
	/** Such as "&lt;col=ffffff&gt;1&lt;/col&gt; :  Varrock". */
	PORTAL_NEXUS(Pattern.compile("^<col=ffffff>([^<]*)</col> : *"), "<col=ffffff>", "</col> :  "),

	/** Such as "&lt;col=ccccff&gt;1:&lt;/col&gt; Castle Wars". */
	JEWELLERY_BOX(Pattern.compile("^<col=ccccff>([^<]*):</col> "), "<col=ccccff>", ":</col> "),

	/** Such as "&lt;col=735a28&gt;1&lt;/col&gt;: Tree Gnome Village". */
	CLASSIC_LIST(Pattern.compile("^<col=735a28>([^<]*)</col>: "), "<col=735a28>", "</col>: "),

	/** Such as "&lt;col=ffffff&gt;1&lt;/col&gt;: Tree Gnome Village". */
	MODERN_LIST(Pattern.compile("^<col=ffffff>([^<]*)</col>: "), "<col=ffffff>", "</col>: ");

	private final Pattern hotkey;
	private final String before;
	private final String after;

	/** The hotkey a row shows, or an empty string if it shows none. */
	String hotkeyOf(String text)
	{
		final Matcher matcher = hotkey.matcher(text);
		return matcher.find() ? matcher.group(1) : "";
	}

	/** Changes the hotkey a row shows. An empty one is left out, like the game does. */
	String replaceHotkey(String text, String label)
	{
		final String name = removeHotkey(text);
		return label.isEmpty() ? name : before + label + after + name;
	}

	String removeHotkey(String text)
	{
		return hotkey.matcher(text).replaceFirst("");
	}
}
