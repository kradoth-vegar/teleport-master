package com.teleportmaster;

import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.chatbox.ChatboxInput;
import net.runelite.client.game.chatbox.ChatboxPanelManager;
import net.runelite.client.input.KeyListener;

/** Asks for a hotkey in the chatbox. */
class HotkeyInput extends ChatboxInput implements KeyListener
{
	private final ChatboxPanelManager chatboxPanelManager;
	private final ClientThread clientThread;
	private final String target;
	private final Consumer<Hotkey> onDone;
	private final Runnable onClose;

	private String hint = "Backspace: reset to the game's hotkey - Esc: cancel";
	private boolean done;

	/** @param onDone called with the new hotkey, or null to reset it */
	HotkeyInput(ChatboxPanelManager chatboxPanelManager, ClientThread clientThread, String target,
		Consumer<Hotkey> onDone, Runnable onClose)
	{
		this.chatboxPanelManager = chatboxPanelManager;
		this.clientThread = clientThread;
		this.target = target;
		this.onDone = onDone;
		this.onClose = onClose;
	}

	@Override
	protected void open()
	{
		ChatboxHint.draw(chatboxPanelManager.getContainerWidget(), "Press a new hotkey for " + target, hint);
	}

	@Override
	protected void close()
	{
		onClose.run();
	}

	@Override
	public void keyTyped(KeyEvent e)
	{
		e.consume();
	}

	@Override
	public void keyPressed(KeyEvent e)
	{
		e.consume();
		if (done)
		{
			return;
		}

		switch (e.getKeyCode())
		{
			case KeyEvent.VK_CONTROL:
			case KeyEvent.VK_SHIFT:
			case KeyEvent.VK_ALT:
			case KeyEvent.VK_ALT_GRAPH:
				// Wait for the key that goes with it
				return;
			case KeyEvent.VK_ESCAPE:
				finish();
				return;
			case KeyEvent.VK_BACK_SPACE:
				finish();
				onDone.accept(null);
				return;
		}

		final Hotkey hotkey = Hotkey.of(e.getKeyCode(), e.getModifiersEx());
		if (hotkey == null)
		{
			hint = "That key can't be used, please try another one - Esc: cancel";
			clientThread.invokeLater(() ->
			{
				if (chatboxPanelManager.getCurrentInput() == this)
				{
					open();
				}
			});
			return;
		}
		finish();
		onDone.accept(hotkey);
	}

	private void finish()
	{
		done = true;
		chatboxPanelManager.close();
	}

	@Override
	public void keyReleased(KeyEvent e)
	{
	}
}
