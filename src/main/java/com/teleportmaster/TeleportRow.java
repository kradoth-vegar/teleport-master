package com.teleportmaster;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import net.runelite.api.widgets.Widget;

/** A teleport in one of the menus. */
@Getter
class TeleportRow
{
	/** Identifies the teleport in the settings. */
	private final String id;
	/** Key of the setting with the player's own name for it, or null if there is none. */
	private final String nameKey;
	/** The Wilderness level it goes to, or 0. */
	private final int wildernessLevel;
	private final RowFormat format;

	/** The game's name for the teleport. */
	private final String originalName;
	private Widget text;
	/** Or another widget that goes with the text. Null if there is none. */
	private final Widget icon;
	/** The background the plugin gives its own colors. Null if there is none. */
	private final Widget background;
	private final Widget keyListener;

	/** The name the row shows now. */
	private String name;
	private String label;
	private String suffix = "";
	private String lastText;
	/** The row shows something else than its name now, such as "Please wait..." after it was clicked. */
	private boolean busy;

	/** What the game runs when a key is pressed. Null if the row has no hotkey, or another plugin handles it. */
	private final Object[] originalListener;
	/** The hotkey from the game, as shown and as a key. Empty and null if it has none. */
	private final String originalLabel;
	@Setter(AccessLevel.PACKAGE)
	private Hotkey originalHotkey;

	/** The widget that gets the clicks, if it is not one of the above. */
	@Setter(AccessLevel.PACKAGE)
	private Widget button;

	/** The hotkey chosen by the player, or null. */
	@Setter
	private Hotkey customHotkey;

	private final int originalX;
	private final int originalY;
	private final int originalColor;
	private final int originalOpacity;

	/** Hidden by the search, and not by the game or another plugin. */
	private boolean filteredOut;

	TeleportRow(String id, String nameKey, int wildernessLevel, RowFormat format, String originalName, Widget text,
		Widget icon, Widget background, Widget keyListener)
	{
		this.id = id;
		this.nameKey = nameKey;
		this.wildernessLevel = wildernessLevel;
		this.format = format;
		this.originalName = originalName;
		this.text = text;
		this.icon = icon;
		this.background = background;
		this.keyListener = keyListener;
		originalListener = keyListener.getOnKeyListener();
		originalLabel = format.hotkeyOf(text.getText());
		originalHotkey = Hotkey.ofLabel(originalLabel);
		originalX = text.getOriginalX();
		originalY = text.getOriginalY();
		originalColor = background == null ? 0 : background.getTextColor();
		originalOpacity = background == null ? 0 : background.getOpacity();
	}

	/**
	 * Shows the given name and hotkey. Cheap to call again when nothing has changed.
	 *
	 * @param newLabel null to leave the hotkey as it is
	 * @param newSuffix shown behind the name
	 */
	void show(String newName, String newLabel, String newSuffix)
	{
		final String current = text.getText();
		if (current == null || current.equals(lastText) && newName.equals(name) && Objects.equals(newLabel, label)
			&& newSuffix.equals(suffix))
		{
			return;
		}

		final String withoutSuffix = current.endsWith(suffix) ? current.substring(0, current.length() - suffix.length()) : current;
		String changed = TeleportText.replaceName(withoutSuffix, name == null ? originalName : name, originalName, newName);
		if (changed == null)
		{
			// Not a name, but something another plugin shows here
			changed = current;
			busy = true;
		}
		else
		{
			changed = (newLabel == null ? changed : format.replaceHotkey(changed, newLabel)) + newSuffix;
			suffix = newSuffix;
			busy = false;
		}
		if (!changed.equals(current))
		{
			text.setText(changed);
		}
		if (format == RowFormat.JEWELLERY_BOX && !newName.equals(name))
		{
			// The jewellery box has the name in the right-click menu too
			text.setAction(0, newName);
		}
		if (button != null && button.getName() != null && !newName.equals(name))
		{
			button.setName(button.getName().replace(name == null ? originalName : name, newName));
		}
		lastText = changed;
		name = newName;
		label = newLabel;
	}

	/** Rows can also be hidden by the game or another plugin, and are left alone then. */
	boolean isAvailable()
	{
		return filteredOut || !text.isSelfHidden();
	}

	void show()
	{
		filteredOut = false;
		for (Widget widget : widgets())
		{
			widget.setHidden(false);
		}
	}

	/** Moves the row, without changing its hotkey. */
	void showAt(int y, int color, int opacity)
	{
		show();
		background.setTextColor(color);
		background.setOpacity(opacity);
		for (Widget widget : widgets())
		{
			widget.setOriginalY(y);
			widget.revalidate();
		}
	}

	/** Moves the row in a menu where all its widgets are in the same place. */
	void moveTo(int x, int y)
	{
		for (Widget widget : widgets())
		{
			widget.setOriginalX(x);
			widget.setOriginalY(y);
			widget.revalidate();
		}
	}

	private List<Widget> widgets()
	{
		return Stream.of(text, icon, background).filter(Objects::nonNull).collect(Collectors.toList());
	}

	/** The widget to right-click. */
	Widget getClickable()
	{
		return button != null ? button : background != null ? background : text;
	}

	/** To be called when the game may have made the text again, with its own name and hotkey. */
	void setText(Widget newText)
	{
		if (newText != null && newText != text)
		{
			text = newText;
			lastText = null;
			name = null;
			label = null;
			suffix = "";
		}
	}

	void filterOut()
	{
		filteredOut = true;
		for (Widget widget : widgets())
		{
			widget.setHidden(true);
		}
	}

	/** Puts the row back the way the game made it. */
	void restore()
	{
		if (isAvailable() && background != null)
		{
			showAt(originalY, originalColor, originalOpacity);
		}
		else if (isAvailable())
		{
			show();
			moveTo(originalX, originalY);
		}
		show(originalName, label == null ? null : originalLabel, "");
	}
}
