package com.teleportmaster;

import java.awt.event.InputEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.KeyCode;

/**
 * Changes which keys the game's own hotkeys for the teleports listen for. The game still handles the key press itself.
 *
 * The game can match a key but not Ctrl, Shift or Alt, so the hotkeys that need them are only turned on while they are
 * held, together with those that don't.
 */
class TeleportHotkeys
{
	/** How long to wait after a modifier is released, so that a key which is still held doesn't count without it. */
	private static final int RELEASE_CYCLES = 10;

	private final Client client;
	private final TeleportMenu menu;
	private final List<TeleportRow> rows;

	private final Set<Hotkey> custom = new HashSet<>();
	private boolean paused;
	private boolean changed;
	private int heldModifiers;
	/** The hotkeys are off until the game has reached this cycle. */
	private int startCycle;

	TeleportHotkeys(Client client, TeleportMenu menu)
	{
		this.client = client;
		this.menu = menu;
		this.rows = menu.getRows();
	}

	/** False if another plugin, such as Better Teleport Menu, has replaced the game's hotkeys with its own. */
	boolean isSupported()
	{
		return rows.stream().anyMatch(row -> menu.isGameListener(row.getOriginalListener()));
	}

	/** To be called after the rows, or their custom hotkeys, have changed. */
	void refresh()
	{
		custom.clear();
		for (TeleportRow row : rows)
		{
			if (row.getCustomHotkey() != null)
			{
				custom.add(row.getCustomHotkey());
			}
		}
		changed = true;
		update();
	}

	/** To be called when the game may have changed the hotkeys back. */
	void setChanged()
	{
		changed = true;
	}

	void setPaused(boolean paused)
	{
		this.paused = paused;
		changed = true;
		update();
	}

	/** What to show as the hotkey of a row, or null to leave it as it is. */
	String labelOf(TeleportRow row)
	{
		if (!isSupported())
		{
			return null;
		}
		if (row.getCustomHotkey() != null)
		{
			return row.getCustomHotkey().toString();
		}
		// A custom hotkey takes the key from the teleport that had it
		return custom.contains(row.getOriginalHotkey()) ? "" : row.getOriginalLabel();
	}

	/** To be called every tick, to follow the modifiers. */
	void update()
	{
		final int held = (client.isKeyPressed(KeyCode.KC_CONTROL) ? InputEvent.CTRL_DOWN_MASK : 0)
			| (client.isKeyPressed(KeyCode.KC_SHIFT) ? InputEvent.SHIFT_DOWN_MASK : 0)
			| (client.isKeyPressed(KeyCode.KC_ALT) ? InputEvent.ALT_DOWN_MASK : 0);
		if ((heldModifiers & ~held) != 0)
		{
			startCycle = client.getGameCycle() + RELEASE_CYCLES;
			changed = true;
		}
		else if (startCycle != 0 && client.getGameCycle() >= startCycle)
		{
			startCycle = 0;
			changed = true;
		}
		if (held == heldModifiers && !changed)
		{
			return;
		}
		heldModifiers = held;
		changed = false;

		if (!isSupported())
		{
			return;
		}
		for (TeleportRow row : rows)
		{
			// The game turns the hotkey off itself while it waits for the teleport
			if (!row.isBusy() || !row.isAvailable())
			{
				row.getKeyListener().setOnKeyListener(paused || startCycle != 0 ? null : listenerFor(row));
			}
		}
	}

	private Object[] listenerFor(TeleportRow row)
	{
		if (!row.isAvailable())
		{
			// Hidden by the game or another plugin
			return null;
		}

		final Hotkey hotkey = row.getCustomHotkey();
		if (hotkey != null)
		{
			return hotkey.getModifiers() == heldModifiers ? menu.createListener(row, hotkey) : null;
		}

		final Hotkey original = row.getOriginalHotkey();
		if (row.getOriginalListener() == null || original == null)
		{
			return row.getOriginalListener();
		}
		if (custom.contains(original) || custom.contains(new Hotkey(original.getKeyCode(), heldModifiers)))
		{
			return null;
		}
		// The game matches digits by character, which would include the numpad
		return custom.contains(original.onNumpad()) ? menu.createListener(row, original) : row.getOriginalListener();
	}

	/** Gives all rows the game's hotkeys back. */
	void restore()
	{
		if (isSupported())
		{
			rows.forEach(row -> row.getKeyListener().setOnKeyListener(row.getOriginalListener()));
		}
	}
}
