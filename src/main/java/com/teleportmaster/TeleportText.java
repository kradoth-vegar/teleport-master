package com.teleportmaster;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The text handling behind renaming, keywords and search. */
final class TeleportText
{
	private static final Pattern TRAILING_TAGS = Pattern.compile("(?:<[^>]*>|\\s)+$");

	private TeleportText()
	{
	}

	/** Removes what the game would read as formatting tags. */
	static String clean(String input)
	{
		return input == null ? "" : input.replaceAll("[<>]", "").trim();
	}

	/**
	 * Replaces the name at the end of a row such as "&lt;col=ffffff&gt;1&lt;/col&gt; :  Varrock", leaving the
	 * hotkey and any tags alone.
	 *
	 * @param shown the name this plugin last put there
	 * @param original the game's name, in case the row was reset since
	 * @return the new text, or null if the row shows neither name
	 */
	static String replaceName(String text, String shown, String original, String replacement)
	{
		final Matcher tags = TRAILING_TAGS.matcher(text);
		final int end = tags.find() ? tags.start() : text.length();
		final String body = text.substring(0, end);

		// Longest first, as one name can be the end of the other
		final boolean shownFirst = shown.length() >= original.length();
		for (String name : new String[]{shownFirst ? shown : original, shownFirst ? original : shown})
		{
			if (!name.isEmpty() && body.endsWith(name))
			{
				return body.substring(0, end - name.length()) + replacement + text.substring(end);
			}
		}
		return null;
	}

	/**
	 * The color to use for something that is drawn under a see-through rectangle, to make it look like the given color.
	 *
	 * @param opacity of the rectangle, where 255 is fully see-through
	 */
	static int colorUnder(int color, int rectangleColor, int opacity)
	{
		if (opacity <= 0)
		{
			return color;
		}
		int result = 0;
		for (int shift = 16; shift >= 0; shift -= 8)
		{
			final int wanted = color >> shift & 0xff;
			final int above = rectangleColor >> shift & 0xff;
			final int channel = Math.round((wanted * 255 - above * (255 - opacity)) / (float) opacity);
			result |= Math.max(0, Math.min(255, channel)) << shift;
		}
		return result;
	}

	/** Splits comma separated keywords and adds the new ones to the existing ones. */
	static List<String> addKeywords(Collection<String> existing, String input)
	{
		final List<String> keywords = new ArrayList<>(existing);
		for (String part : clean(input).split(","))
		{
			final String keyword = part.trim();
			if (!keyword.isEmpty() && keywords.stream().noneMatch(keyword::equalsIgnoreCase))
			{
				keywords.add(keyword);
			}
		}
		return keywords;
	}

	/** Whether every word of the query is found in at least one of the terms. */
	static boolean matches(String query, Collection<String> terms)
	{
		final String haystack = String.join("\n", terms).toLowerCase(Locale.ROOT);
		for (String word : query.trim().toLowerCase(Locale.ROOT).split("\\s+"))
		{
			if (!haystack.contains(word))
			{
				return false;
			}
		}
		return true;
	}
}
