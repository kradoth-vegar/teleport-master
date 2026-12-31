# Teleport Master

Make the game's teleport menus your own: give the teleports the names, hotkeys and search words you want, and find the
right one by searching.

![The portal nexus with a search bar, a pinned teleport and custom hotkeys](docs/portal-nexus.png)

| | Portal nexus | Jewellery box | Spirit trees, Achievement diary cape and Construction cape | Other teleport menus |
| --- | --- | --- | --- | --- |
| Your own names | Yes | Yes | Yes | Yes |
| Your own hotkeys | Yes | Yes | Yes | Yes |
| Search and search words | Yes | Yes | Yes | |
| Pinned teleports | Yes | | | |
| Wilderness levels | Yes | | | |
| Window height | Yes | | | |

The other teleport menus are:

- The options in the chatbox when you rub jewellery or use another teleport item, such as an amulet of glory
- The list menus with teleports, such as those of the skills necklace, Xeric's talisman and minecarts
- The pendant of ates
- The Magic Mushtrees on Fossil Island

Menus in the list style work with the *Modern menu interface* setting of the game both on and off. Maps without hotkeys
of their own, such as fairy rings, gnome gliders and quetzals, are not changed.

![The spirit tree menu with a search bar and a custom hotkey](docs/spirit-tree.png)

## Rename teleports

Right-click a teleport, choose **Rename** and type a name. Leave it empty to go back to the game's name. The names
in the portal nexus, jewellery box, spirit trees and those two capes are also in the settings of Teleport Master, with one
text field for each teleport.

In the chatbox and the other list menus, a name or hotkey belongs to the destination. If you rename Edgeville there, it
has that name in all of those menus.

## Search

Click the search bar at the top of the window or press **Ctrl+F**, and type to filter the teleports. The search looks at
the game's name of the teleport, the name you gave it and its search words. You can type parts of words, in any order.

Press **Enter** when you are done typing: the results stay, and you can use the hotkeys of the teleports again. Press
**Escape**, or click the **x** in the search bar, to get all the teleports back.

Choose which menus can be searched, and the search hotkey, under **Search** in the settings. Turning it off for a menu
removes both the search bar and the search words from it.

## Search words

Right-click a teleport and choose **Add search word**. Add several at once by separating them with commas, such as
`herb run, fishing, bank`. To remove one, right-click the teleport again and choose it under **Remove search word**.

![Finding the Mining Guild in the jewellery box by the search word "mlm"](docs/jewellery-box-search.png)

## Hotkeys

Right-click a teleport, choose **Set hotkey** and press the key you want. Most keys work, such as letters, digits, the
numpad and F-keys, also together with Ctrl, Shift and Alt. If another teleport in the same menu already has the key, it
loses it. To get the game's hotkey back, choose **Set hotkey** again and press Backspace.

If another plugin already handles the hotkeys of a menu, it keeps doing so, and **Set hotkey** is not available there.

## Pin teleports

Right-click a teleport in the portal nexus and choose **Pin to top** to keep it at the top of the list. Pinned teleports
have an orange background, and keep their hotkeys. Change their order with **Move up** and **Move down**, and choose
**Unpin** to put one back in its normal place.

## Wilderness levels

Teleports that go to the Wilderness have a skull and the Wilderness level behind their name. Turn off **Show Wilderness
level** in the settings to hide them.

![Wilderness teleports with a skull and their level](docs/wilderness-levels.png)

## Window height

Drag the bottom edge of the portal nexus to change its height, or set **Window height** in the settings. It can't be
lower than the game's own window. In fixed mode there is no room for a taller window.

## Help

Found a bug or have an idea? Open an issue on
[GitHub](https://github.com/kradoth-vegar/teleport-master/issues).
