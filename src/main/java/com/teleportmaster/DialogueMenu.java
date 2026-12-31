package com.teleportmaster;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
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

	private static final Pattern TITLE = Pattern.compile("(?i).*\\b(where (would|do|to)\\b|teleport|travel).*");
	/** Such as "Teleport to the Slayer Tower". */
	private static final Pattern BEFORE_NAME = Pattern.compile("^(teleport |travel |go )?(to )?(the )?");
	private static final Pattern YES_OR_NO = Pattern.compile("(?i)^(yes|no)\\b.*");

	/** Some items have a title that says nothing. What the options start with then tells that they are teleports. */
	private static final Set<String> PLACES = Set.of(
		"edgeville", "karamja", "draynor village", "al kharid",
		"emir's arena", "castle wars", "ferox enclave", "fortis colosseum",
		"burthorpe", "barbarian outpost", "corporeal beast", "tears of guthix", "wintertodt camp",
		"warriors' guild", "champions' guild", "ranging guild", "fishing guild", "mining guild", "crafting guild",
		"cooking guild", "cooks' guild", "woodcutting guild", "farming guild",
		"miscellania", "grand exchange", "falador", "dondakan",
		"chaos temple", "bandit camp", "lava maze",
		"wizards' tower", "outpost", "eagle's eyrie", "eagles' eyrie", "wyrmscraig",
		"digsite", "fossil island", "lithkren",
		"stronghold slayer cave", "slayer tower", "fremennik slayer dungeon", "tarn's lair", "dark beasts",
		"ver sinhaza", "darkmeyer", "slepe",
		"rellekka", "waterbirth island", "neitiznot", "jatizso",
		"lletya", "prifddinas",
		"air altar", "water altar", "earth altar", "fire altar",
		"shantay pass", "uzer", "bedabin camp", "pollnivneach", "north pollnivneach", "south pollnivneach", "nardah",
		"sophanem", "menaphos");
	private static final int ENOUGH_PLACES = 2;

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
		if (!isAboutTeleports(title, names))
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

	static boolean isAboutTeleports(String title, List<String> options)
	{
		if (options.stream().anyMatch(option -> YES_OR_NO.matcher(option).matches()))
		{
			return false;
		}
		return TITLE.matcher(title).matches() || options.stream().filter(DialogueMenu::isPlace).count() >= ENOUGH_PLACES;
	}

	private static boolean isPlace(String option)
	{
		final String name = BEFORE_NAME.matcher(option.toLowerCase(Locale.ROOT)).replaceFirst("");
		return PLACES.stream().anyMatch(name::startsWith);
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
