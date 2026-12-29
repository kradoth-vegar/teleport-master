package com.teleportmaster;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import lombok.Value;
import net.runelite.api.KeyCode;
import net.runelite.client.config.Keybind;

/** A key, with or without Ctrl, Shift and Alt. */
@Value
class Hotkey
{
	private static final int MODIFIERS = InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK | InputEvent.ALT_DOWN_MASK;

	/** The game's own key codes, by those of Java. */
	private static final Map<Integer, Integer> GAME_KEY_CODES = new HashMap<>();

	static
	{
		final int[] letters = {
			KeyCode.KC_A, KeyCode.KC_B, KeyCode.KC_C, KeyCode.KC_D, KeyCode.KC_E, KeyCode.KC_F, KeyCode.KC_G,
			KeyCode.KC_H, KeyCode.KC_I, KeyCode.KC_J, KeyCode.KC_K, KeyCode.KC_L, KeyCode.KC_M, KeyCode.KC_N,
			KeyCode.KC_O, KeyCode.KC_P, KeyCode.KC_Q, KeyCode.KC_R, KeyCode.KC_S, KeyCode.KC_T, KeyCode.KC_U,
			KeyCode.KC_V, KeyCode.KC_W, KeyCode.KC_X, KeyCode.KC_Y, KeyCode.KC_Z,
		};
		for (int i = 0; i < letters.length; i++)
		{
			GAME_KEY_CODES.put(KeyEvent.VK_A + i, letters[i]);
		}

		final int[] digits = {
			KeyCode.KC_0, KeyCode.KC_1, KeyCode.KC_2, KeyCode.KC_3, KeyCode.KC_4,
			KeyCode.KC_5, KeyCode.KC_6, KeyCode.KC_7, KeyCode.KC_8, KeyCode.KC_9,
		};
		final int[] numpad = {
			KeyCode.KC_NUMPAD0, KeyCode.KC_NUMPAD1, KeyCode.KC_NUMPAD2, KeyCode.KC_NUMPAD3, KeyCode.KC_NUMPAD4,
			KeyCode.KC_NUMPAD5, KeyCode.KC_NUMPAD6, KeyCode.KC_NUMPAD7, KeyCode.KC_NUMPAD8, KeyCode.KC_NUMPAD9,
		};
		for (int i = 0; i < digits.length; i++)
		{
			GAME_KEY_CODES.put(KeyEvent.VK_0 + i, digits[i]);
			GAME_KEY_CODES.put(KeyEvent.VK_NUMPAD0 + i, numpad[i]);
		}

		final int[] functionKeys = {
			KeyCode.KC_F1, KeyCode.KC_F2, KeyCode.KC_F3, KeyCode.KC_F4, KeyCode.KC_F5, KeyCode.KC_F6,
			KeyCode.KC_F7, KeyCode.KC_F8, KeyCode.KC_F9, KeyCode.KC_F10, KeyCode.KC_F11, KeyCode.KC_F12,
		};
		for (int i = 0; i < functionKeys.length; i++)
		{
			GAME_KEY_CODES.put(KeyEvent.VK_F1 + i, functionKeys[i]);
		}

		GAME_KEY_CODES.put(KeyEvent.VK_MINUS, KeyCode.KC_MINUS);
		GAME_KEY_CODES.put(KeyEvent.VK_EQUALS, KeyCode.KC_EQUALS);
		GAME_KEY_CODES.put(KeyEvent.VK_BACK_QUOTE, KeyCode.KC_BACK_QUOTE);
		GAME_KEY_CODES.put(KeyEvent.VK_OPEN_BRACKET, KeyCode.KC_OPEN_BRACKET);
		GAME_KEY_CODES.put(KeyEvent.VK_CLOSE_BRACKET, KeyCode.KC_CLOSE_BRACKET);
		GAME_KEY_CODES.put(KeyEvent.VK_SEMICOLON, KeyCode.KC_SEMICOLON);
		GAME_KEY_CODES.put(KeyEvent.VK_QUOTE, KeyCode.KC_QUOTE);
		GAME_KEY_CODES.put(KeyEvent.VK_NUMBER_SIGN, KeyCode.KC_NUMBER_SIGN);
		GAME_KEY_CODES.put(KeyEvent.VK_COMMA, KeyCode.KC_COMMA);
		GAME_KEY_CODES.put(KeyEvent.VK_PERIOD, KeyCode.KC_PERIOD);
		GAME_KEY_CODES.put(KeyEvent.VK_SLASH, KeyCode.KC_SLASH);
		GAME_KEY_CODES.put(KeyEvent.VK_BACK_SLASH, KeyCode.KC_BACK_SLASH);
		GAME_KEY_CODES.put(KeyEvent.VK_SPACE, KeyCode.KC_SPACE);
		GAME_KEY_CODES.put(KeyEvent.VK_ADD, KeyCode.KC_ADD);
		GAME_KEY_CODES.put(KeyEvent.VK_SUBTRACT, KeyCode.KC_SUBTRACT);
		GAME_KEY_CODES.put(KeyEvent.VK_MULTIPLY, KeyCode.KC_MULTIPLY);
		GAME_KEY_CODES.put(KeyEvent.VK_DIVIDE, KeyCode.KC_DIVIDE);
		GAME_KEY_CODES.put(KeyEvent.VK_DECIMAL, KeyCode.KC_DECIMAL);
		GAME_KEY_CODES.put(KeyEvent.VK_LEFT, KeyCode.KC_LEFT);
		GAME_KEY_CODES.put(KeyEvent.VK_RIGHT, KeyCode.KC_RIGHT);
		GAME_KEY_CODES.put(KeyEvent.VK_UP, KeyCode.KC_UP);
		GAME_KEY_CODES.put(KeyEvent.VK_DOWN, KeyCode.KC_DOWN);
		GAME_KEY_CODES.put(KeyEvent.VK_INSERT, KeyCode.KC_INSERT);
		GAME_KEY_CODES.put(KeyEvent.VK_HOME, KeyCode.KC_HOME);
		GAME_KEY_CODES.put(KeyEvent.VK_END, KeyCode.KC_END);
		GAME_KEY_CODES.put(KeyEvent.VK_PAGE_UP, KeyCode.KC_PAGE_UP);
		GAME_KEY_CODES.put(KeyEvent.VK_PAGE_DOWN, KeyCode.KC_PAGE_DOWN);
	}

	int keyCode;
	/** As in {@link InputEvent#getModifiersEx()}. */
	int modifiers;

	/** Null if the game doesn't know the key. */
	static Hotkey of(int keyCode, int modifiers)
	{
		return GAME_KEY_CODES.containsKey(keyCode) ? new Hotkey(keyCode, modifiers & MODIFIERS) : null;
	}

	/** The hotkey the game has given a teleport, such as "5" or "A". Null if it has none. */
	static Hotkey ofLabel(String label)
	{
		return label.length() == 1 ? of(KeyEvent.getExtendedKeyCodeForChar(label.charAt(0)), 0) : null;
	}

	/** Reads what {@link #toConfig()} wrote. Null if there is nothing, or nothing valid. */
	static Hotkey fromConfig(String value)
	{
		if (value == null || !value.matches("\\d{1,9}:\\d{1,9}"))
		{
			return null;
		}
		final String[] parts = value.split(":");
		return of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
	}

	String toConfig()
	{
		return keyCode + ":" + modifiers;
	}

	int gameKeyCode()
	{
		return GAME_KEY_CODES.get(keyCode);
	}

	/** The key with the same digit on the numpad, or null if this is not a plain digit. */
	Hotkey onNumpad()
	{
		return modifiers == 0 && keyCode >= KeyEvent.VK_0 && keyCode <= KeyEvent.VK_9
			? new Hotkey(KeyEvent.VK_NUMPAD0 + keyCode - KeyEvent.VK_0, 0) : null;
	}

	@Override
	public String toString()
	{
		return new Keybind(keyCode, modifiers).toString();
	}
}
