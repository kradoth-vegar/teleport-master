package com.teleportmaster;

import com.google.inject.Provides;
import java.awt.event.KeyEvent;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Menu;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.ScriptPostFired;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.chatbox.ChatboxInput;
import net.runelite.client.game.chatbox.ChatboxPanelManager;
import net.runelite.client.input.KeyListener;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.util.HotkeyListener;

@PluginDescriptor(
	name = "Teleport Master",
	internalName = "teleport-master",
	description = "Your own names and hotkeys for the game's teleport menus, and search for the portal nexus, jewellery box and more",
	tags = {"poh", "house", "teleport", "jewellery", "jewelry", "box", "spirit tree", "glory", "talisman", "pendant", "mushtree", "diary", "construction", "cape", "rename", "name", "search", "pin", "hotkey", "keybind", "filter"},
	conflicts = {"Portal nexus search", "POH Teleport Sorter"}
)
public class TeleportMasterPlugin extends Plugin
{
	/** [proc,toplevel_resize], which sets the size of the frame the game shows its windows in. */
	private static final int SCRIPT_RESIZE = 909;

	private static final int WILDERNESS_COLOR = 0xff4040;
	private static final String TARGET_COLOR = "<col=ff9040>";

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private KeyManager keyManager;

	@Inject
	private MouseManager mouseManager;

	@Inject
	private ChatboxPanelManager chatboxPanelManager;

	@Inject
	private PluginManager pluginManager;

	@Inject
	private SkullIcon skullIcon;

	@Inject
	private TeleportSettings settings;

	@Inject
	private TeleportMasterConfig config;

	private NexusMenu nexus;
	private JewelleryBoxMenu jewelleryBox;
	private ListMenu listMenu;
	private DialogueMenu dialogue;
	private PendantMenu pendant;
	private MushtreeMenu mushtrees;

	/** The menu that is open, or null. */
	private TeleportMenu menu;
	/** Whether the search hotkey does anything. */
	private volatile boolean searchable;

	/** The open chatbox input, if it is one of ours. */
	private ChatboxInput input;
	/** The input of the search bar while the player is typing in it, or null. */
	private SearchInput searchInput;

	private Plugin pausedPlugin;

	private final HotkeyListener searchHotkey = new HotkeyListener(() -> config.searchHotkey())
	{
		@Override
		public void keyPressed(KeyEvent e)
		{
			if (searchable)
			{
				super.keyPressed(e);
			}
		}

		@Override
		public void hotkeyPressed()
		{
			clientThread.invokeLater(TeleportMasterPlugin.this::toggleSearch);
		}
	};

	@Provides
	TeleportMasterConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(TeleportMasterConfig.class);
	}

	@Override
	protected void startUp()
	{
		// The search bars call these while the game is running a script
		final Runnable onSearch = () -> clientThread.invokeLater(this::openSearch);
		final Runnable onClear = () -> clientThread.invokeLater(this::clearSearch);
		nexus = new NexusMenu(client, clientThread, configManager, config, settings, onSearch, onClear);
		jewelleryBox = new JewelleryBoxMenu(client, settings, config, onSearch, onClear);
		listMenu = new ListMenu(client, settings, config, onSearch, onClear);
		dialogue = new DialogueMenu(client, settings);
		pendant = new PendantMenu(client, settings);
		mushtrees = new MushtreeMenu(client, settings);

		skullIcon.load();
		keyManager.registerKeyListener(searchHotkey);
		mouseManager.registerMouseListener(nexus.getResizer());
	}

	@Override
	protected void shutDown()
	{
		keyManager.unregisterKeyListener(searchHotkey);
		mouseManager.unregisterMouseListener(nexus.getResizer());
		searchable = false;
		clientThread.invokeLater(() ->
		{
			closeInput();
			resumeHotkeys();
			input = null;
			searchInput = null;
			if (menu != null)
			{
				menu.restore();
				menu.forget();
				menu = null;
			}
		});
	}

	@Subscribe
	public void onScriptPreFired(ScriptPreFired event)
	{
		switch (event.getScriptId())
		{
			case NexusMenu.SCRIPT_BUILD:
				setMenu(nexus);
				nexus.open();
				break;
			case NexusMenu.SCRIPT_CREATE_ROW:
				nexus.beforeRow();
				break;
			case JewelleryBoxMenu.SCRIPT_BUILD:
				setMenu(jewelleryBox);
				jewelleryBox.forget();
				break;
			case ListMenu.SCRIPT_BUILD_CLASSIC:
			case ListMenu.SCRIPT_BUILD_INDEXED:
			case ListMenu.SCRIPT_BUILD_MODERN:
				// It is not known which menu it is until it has been built
				setMenu(null);
				break;
			case PendantMenu.SCRIPT_BUILD:
				setMenu(pendant);
				pendant.forget();
				break;
			case MushtreeMenu.SCRIPT_BUILD:
				setMenu(mushtrees);
				mushtrees.forget();
				break;
		}
	}

	/** Runs after Better Teleport Menu, which identifies its custom hotkeys by the game's names. */
	@Subscribe(priority = -1)
	public void onScriptPostFired(ScriptPostFired event)
	{
		switch (event.getScriptId())
		{
			case NexusMenu.SCRIPT_CREATE_ROW:
				nexus.afterRow();
				break;
			case NexusMenu.SCRIPT_BUILD:
				loadMenu();
				break;
			case JewelleryBoxMenu.SCRIPT_BUILD:
				jewelleryBox.open();
				loadMenu();
				break;
			case ListMenu.SCRIPT_BUILD_CLASSIC:
			case ListMenu.SCRIPT_BUILD_INDEXED:
			case ListMenu.SCRIPT_BUILD_MODERN:
				if (listMenu.open(event.getScriptId() == ListMenu.SCRIPT_BUILD_MODERN))
				{
					setMenu(listMenu);
					loadMenu();
					// Later, as the game is running a script now
					clientThread.invokeLater(listMenu::updateScroll);
				}
				break;
			case DialogueMenu.SCRIPT_BUILD:
				if (dialogue.open())
				{
					setMenu(dialogue);
					loadMenu();
				}
				else if (menu == dialogue)
				{
					setMenu(null);
				}
				break;
			case PendantMenu.SCRIPT_BUILD:
				pendant.open();
				loadMenu();
				break;
			case PendantMenu.SCRIPT_DRAW:
				if (menu == pendant)
				{
					pendant.updateTexts();
					updateRows();
				}
				break;
			case MushtreeMenu.SCRIPT_RESET:
				mushtrees.afterReset();
				break;
			case SCRIPT_RESIZE:
				nexus.layout();
				break;
		}
	}

	private void setMenu(TeleportMenu newMenu)
	{
		closeInput();
		searchInput = null;
		if (menu != newMenu)
		{
			closeMenu();
			menu = newMenu;
		}
	}

	private void closeMenu()
	{
		if (menu == nexus)
		{
			nexus.close();
		}
		else if (menu != null)
		{
			menu.forget();
		}
		menu = null;
	}

	private void loadMenu()
	{
		if (menu != null)
		{
			menu.loadHotkeys();
			menu.arrange();
			updateRows();
		}
	}

	/** Picks up changed settings, and rows that the game or another plugin has written the game's name back to. */
	private void updateRows()
	{
		final TeleportHotkeys hotkeys = menu.getHotkeys();
		for (TeleportRow row : menu.getRows())
		{
			final boolean wasBusy = row.isBusy();
			row.show(settings.getName(row), hotkeys.labelOf(row), suffixOf(row));
			if (wasBusy && !row.isBusy())
			{
				hotkeys.setChanged();
			}
		}
		hotkeys.update();
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		if (menu != null && !menu.isOpen())
		{
			closeInput();
			searchInput = null;
			closeMenu();
		}
		final boolean shown = menu != null && menu.isShown();
		searchable = shown && menu.isSearchEnabled();
		if (menu == null)
		{
			return;
		}

		if (menu.addNewRows())
		{
			loadMenu();
		}
		updateRows();
		if (menu == nexus)
		{
			nexus.updateWindow();
		}

		final SearchBar searchBar = menu.getSearchBar();
		if (searchBar != null && searchBar.isCurrent())
		{
			if (searchable)
			{
				searchBar.draw(menu.getQuery(), searchInput, "Search (" + config.searchHotkey() + ")");
			}
			else
			{
				searchBar.hide();
			}
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (TeleportMasterConfig.GROUP.equals(event.getGroup()))
		{
			// For the pins and hotkeys, and as the names and search words may match differently now
			clientThread.invokeLater(() ->
			{
				if (menu != null)
				{
					menu.updateSearchBar();
					if (!menu.isSearchEnabled() && (searchInput != null || menu.isFiltering()))
					{
						clearSearch();
					}
					loadMenu();
					menu.updateScroll();
				}
			});
		}
	}

	/** What to show behind the name: a skull and the level, if it goes to the Wilderness. */
	private String suffixOf(TeleportRow row)
	{
		if (row.getWildernessLevel() == 0 || !config.showWildernessLevel())
		{
			return "";
		}
		// Looks the same on every row this way, as the background is drawn on top of it
		final int color = TeleportText.colorUnder(WILDERNESS_COLOR, row.getBackground().getTextColor(), row.getBackground().getOpacity());
		return "  " + skullIcon.getTag() + String.format("<col=%06x>", color) + row.getWildernessLevel() + "</col>";
	}

	@Subscribe
	public void onMenuOpened(MenuOpened event)
	{
		if (menu == null)
		{
			return;
		}

		for (MenuEntry entry : event.getMenuEntries())
		{
			for (TeleportRow row : menu.getRows())
			{
				if (row.getClickable().getId() == entry.getParam1() && row.getClickable().getIndex() == entry.getParam0())
				{
					addMenuEntries(row);
					return;
				}
			}
		}
	}

	/** Adds the entries from the bottom up. */
	private void addMenuEntries(TeleportRow row)
	{
		if (menu.isSearchEnabled())
		{
			addSearchWordEntries(row);
		}

		if (row.getNameKey() != null)
		{
			addMenuEntry(row, "Rename").onClick(e -> openNameInput(row));
		}

		if (menu.getHotkeys().isSupported())
		{
			addMenuEntry(row, "Set hotkey").onClick(e -> openHotkeyInput(row));
		}

		if (menu.hasPins())
		{
			addPinEntries(row);
		}
	}

	private void addSearchWordEntries(TeleportRow row)
	{
		final List<String> searchWords = settings.getSearchWords(row);
		if (!searchWords.isEmpty())
		{
			final Menu subMenu = addMenuEntry(row, "Remove search word").createSubMenu();
			for (String word : searchWords)
			{
				subMenu.createMenuEntry(0)
					.setOption(word)
					.setType(MenuAction.RUNELITE)
					.onClick(e -> settings.removeSearchWord(row, word));
			}
		}
		addMenuEntry(row, "Add search word").onClick(e -> openSearchWordInput(row));
	}

	private void addPinEntries(TeleportRow row)
	{
		// Only the ones that are in the list now, as those are the ones to switch places with
		final List<String> ids = settings.getPinned();
		final List<TeleportRow> pinned = menu.getRows().stream()
			.filter(other -> ids.contains(other.getId()))
			.sorted(Comparator.comparingInt(other -> ids.indexOf(other.getId())))
			.collect(Collectors.toList());

		final int index = pinned.indexOf(row);
		if (index == -1)
		{
			addMenuEntry(row, "Pin to top").onClick(e -> settings.setPinned(row, true));
			return;
		}

		addMenuEntry(row, "Unpin").onClick(e -> settings.setPinned(row, false));
		if (index < pinned.size() - 1)
		{
			addMenuEntry(row, "Move down").onClick(e -> settings.swapPinned(row, pinned.get(index + 1)));
		}
		if (index > 0)
		{
			addMenuEntry(row, "Move up").onClick(e -> settings.swapPinned(row, pinned.get(index - 1)));
		}
	}

	private MenuEntry addMenuEntry(TeleportRow row, String option)
	{
		// Index 1 is right above Cancel
		return client.getMenu().createMenuEntry(1)
			.setOption(option)
			.setTarget(TARGET_COLOR + row.getName() + "</col>")
			.setType(MenuAction.RUNELITE);
	}

	private void openHotkeyInput(TeleportRow row)
	{
		openInput(new HotkeyInput(chatboxPanelManager, clientThread, row.getName(),
			hotkey -> clientThread.invokeLater(() -> setHotkey(row, hotkey)), this::inputClosed));
	}

	private void setHotkey(TeleportRow row, Hotkey hotkey)
	{
		settings.setHotkey(row, hotkey != null && hotkey.equals(row.getOriginalHotkey()) ? null : hotkey);
		if (hotkey == null || menu == null)
		{
			return;
		}

		// Take the key from the teleport that had it
		for (TeleportRow other : menu.getRows())
		{
			if (other != row && hotkey.equals(other.getCustomHotkey()))
			{
				settings.setHotkey(other, null);
			}
		}
	}

	private void openNameInput(TeleportRow row)
	{
		openInput(chatboxPanelManager.openTextInput("New name for " + row.getOriginalName() + " (leave empty for the game's name)")
			.value(settings.getOwnName(row))
			.onDone((String value) -> settings.setName(row, value))
			.onClose(this::inputClosed));
	}

	private void openSearchWordInput(TeleportRow row)
	{
		openInput(chatboxPanelManager.openTextInput("Add search words for " + row.getName() + " (separate with commas)")
			.onDone((String value) -> settings.addSearchWords(row, value))
			.onClose(this::inputClosed));
	}

	private void toggleSearch()
	{
		if (searchInput != null)
		{
			clearSearch();
		}
		else
		{
			openSearch();
		}
	}

	private void openSearch()
	{
		if (menu == null || !menu.isShown() || !menu.isSearchEnabled() || menu.getRows().isEmpty() || searchInput != null)
		{
			return;
		}

		final SearchInput newInput = new SearchInput(chatboxPanelManager, clientThread, menu.getSearchBar() == null,
			() -> clientThread.invokeLater(this::clearSearch));
		newInput.prompt("Type to search: " + menu.getName())
			.value(menu.getQuery())
			// Select the previous search, so that typing replaces it
			.cursorAt(0, menu.getQuery().length())
			.onChanged((String value) -> clientThread.invokeLater(() -> search(value)))
			.onClose(this::inputClosed);
		openInput(newInput);
		searchInput = newInput;
	}

	private void clearSearch()
	{
		if (searchInput != null)
		{
			closeInput();
		}
		search("");
	}

	private void search(String query)
	{
		if (menu != null)
		{
			menu.search(query);
		}
	}

	/** The input has to call {@link #inputClosed()} when it closes. */
	private void openInput(ChatboxInput newInput)
	{
		// It opens later on the client thread, and closes the previous one when it does
		chatboxPanelManager.openInput(newInput);
		input = newInput;
		clientThread.invokeLater(() ->
		{
			if (chatboxPanelManager.getCurrentInput() == newInput)
			{
				pauseHotkeys();
			}
		});
	}

	/** This can be called while the game is running a script, so it must not run another one. */
	private void inputClosed()
	{
		resumeHotkeys();
		// These are already set to the next input if this one is being replaced
		if (chatboxPanelManager.getCurrentInput() == input)
		{
			input = null;
		}
		if (chatboxPanelManager.getCurrentInput() == searchInput)
		{
			searchInput = null;
		}
	}

	private void closeInput()
	{
		if (input != null && chatboxPanelManager.getCurrentInput() == input)
		{
			chatboxPanelManager.close();
		}
	}

	/** Stops the letters typed in the chatbox from also being used as teleport hotkeys. */
	private void pauseHotkeys()
	{
		if (menu != null)
		{
			menu.getHotkeys().setPaused(true);
		}

		// Better Teleport Menu handles the hotkeys itself, and sees the keys before the chatbox does
		for (Plugin plugin : pluginManager.getPlugins())
		{
			if (plugin instanceof KeyListener
				&& plugin.getName().equals("Better Teleport Menu")
				&& pluginManager.isPluginActive(plugin))
			{
				keyManager.unregisterKeyListener((KeyListener) plugin);
				pausedPlugin = plugin;
			}
		}
	}

	private void resumeHotkeys()
	{
		nexus.getHotkeys().setPaused(false);
		jewelleryBox.getHotkeys().setPaused(false);
		listMenu.getHotkeys().setPaused(false);
		dialogue.getHotkeys().setPaused(false);
		pendant.getHotkeys().setPaused(false);
		mushtrees.getHotkeys().setPaused(false);

		if (pausedPlugin != null && pluginManager.isPluginActive(pausedPlugin))
		{
			keyManager.registerKeyListener((KeyListener) pausedPlugin);
		}
		pausedPlugin = null;
	}
}
