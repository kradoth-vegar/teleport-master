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
	MODERN_LIST(Pattern.compile("^<col=ffffff>([^<]*)</col>: "), "<col=ffffff>", "</col>: "),

	/** The game doesn't show the hotkeys in dialogues, so only the player's own are shown. */
	DIALOGUE(Pattern.compile("^<col=7f0000>([^<]*)</col>: "), "<col=7f0000>", "</col>: "),

	/** Such as "1: Twilight Temple". */
	PENDANT_OF_ATES(Pattern.compile("^([^:<]+): "), "", ": ")
	{
		@Override
		String replaceHotkey(String text, String label)
		{
			// Without it, the start of a name with a colon in it would look like a hotkey
			return super.replaceHotkey(text, label.isEmpty() ? "-" : label);
		}
	},

	/** Such as "&lt;col=8f8f8f&gt;1.&lt;/col&gt; Verdant Valley". */
	MUSHTREE(Pattern.compile("^<col=8f8f8f>([^<]*)\\.</col> "), "<col=8f8f8f>", ".</col> ");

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
