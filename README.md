# Luk's Odd Bank Space Saver

A bank toolkit for [RuneLite](https://runelite.net), formerly called **Ultimate Bank**, with one sidebar panel (chest icon):

- **Bank Savings** (Savings tab) finds banked items that could be stored somewhere else, and which storage upgrades free
  the most bank space.
- **Bank Search** (Items and History tabs) shows everything you own across your bank and POH storage, and what each visit changed.

> **New in 1.7:** one sidebar button instead of two, with **Savings**, **Items** and **History** as tabs of the same panel.
> See the [changelog](CHANGELOG.md) for every version.

## Bank Savings
Open your bank: items that could live somewhere else get a marker, and the **Savings** tab ranks where the space
would come from.

<table>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/bank-markers.png" alt="Bank items with storable markers" height="420"><br>
      <sub>Markers on items that could be stored outside the bank<br>(corner triangle style)</sub>
    </td>
    <td align="center" valign="top">
      <img src="docs/images/storage-panel.png" alt="Bank Savings panel ranking storage by bank slots freed" height="420"><br>
      <sub>Savings: each storage, the bank slots it frees,<br>its items and your POH tier</sub>
    </td>
  </tr>
</table>

- **Markers:** every storable item is marked. Hover it to see where it can go (POH costume room, bookcase, pet
  house, tackle box, seed vault, tool leprechaun, STASH units and more) and how many your POH already holds.
- **Marker styles:** corner triangle, corner icon (a picture of the storage it would go in), item outline or box outline.
- **Upgrade ranking:** storage sorted by bank slots freed. Click a row to list its items.
- **POH tiers:** detected when you visit your costume room, so only what fits is suggested. Upgrade hints only name
  furniture your Construction level can build.
- **`storable` tag tab:** every storable item in one bank tab, grouped by where it goes. The order holds while you
  withdraw, and clicking a group's title shows only that storage.
- **Ignore list:** shift-right-click an item › *Ignore storable*. Best-in-slot items are never flagged by default.
- **Works before you open the bank,** from the last time you saw it.
- **Per character:** POH tiers, storage locations and STASH options are remembered for each character.

<table>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/storable-tab.png" alt="The storable tag tab, grouped by storage, with a picture of the storage on each item" height="420"><br>
      <sub>The <code>storable</code> tab, one titled group per storage,<br>with the corner icon markers</sub>
    </td>
    <td align="center" valign="top">
      <img src="docs/images/poh-tiers.png" alt="POH tier settings"><br>
      <sub>POH tiers: auto-detected, or pick one per storage</sub>
    </td>
  </tr>
</table>

## Bank Search
The **Items** and **History** tabs remember your bank and storage, per character:
- the bank and its potion storage, the POH costume room storages and pet house, seed vault, tackle box, huntsman's kit
  and forestry kit (open each once so it's recorded)
- your tool leprechaun, fossil storage, master scroll book, Nightmare Zone potions, Elnock Inquisitor and Hallowed
  Sepulchre tools (recorded when you log in)
- your steel key ring (check it and page through every key once)


- **Items:** everything you own, grouped by location, with counts, values and when you last saw it. Search by item
  or location to find where something is.
- **Bank value:** the total of everything you own (or of what you searched for), each item's share on hover, sorted
  by value, quantity or name, at GE price or high alch value.
- **History:** what each visit to the bank or a storage took out or put in, newest first, with the value change.

<table>
  <tr>
    <td align="center" valign="top">
      <img src="docs/images/search-items.png" alt="Items tab: every location with its number of items, value and when it was last seen" height="420"><br>
      <sub>Items: every location, its value and when you last saw it</sub>
    </td>
    <td align="center" valign="top">
      <img src="docs/images/search-history.png" alt="History tab: what each bank and POH visit changed" height="420"><br>
      <sub>History: what each visit took out or put in</sub>
    </td>
  </tr>
</table>

## Bank Tweaks
Small changes to what clicks in the bank do. Each only reorders a menu's own options.

- **Left-click: view tag tabs:** the "+" button below your tag tabs lists your tag tabs. Right-click it to make a
  new tab.

## Settings
Everything is under **Configuration › Luk's Odd Bank Space Saver**, where each part can be turned off on its own:

| Section | What's in it |
|---|---|
| Sidebar | Which tabs to show: Savings, and Items with History. Turn both off to remove the button |
| Bank Savings: General | Markers, `storable` tab, STASH units, ignore list |
| Bank Savings: Locations | Which storages to consider |
| Bank Savings: Tiers | Your POH costume room tiers (auto-detect or pick one) |
| Bank Search: General | How many visits to keep, GE or high alch values |
| Bank Tweaks | Turn the bank tweaks on, and each tweak |

New features start **off** when you update, so nothing changes until you turn them on. Updated from 1.1 or earlier?
Turn on *Search and History tabs* under *Sidebar*. Bank Tweaks (1.4) is under *Bank Tweaks*.

## Development
Requires JDK 11.

```sh
./gradlew build   # compile + tests
./gradlew run     # launch RuneLite with the plugin loaded
```

To log in to the dev client with a Jagex account, see
[Using Jagex Accounts](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

## Credits
Built on ideas and code from other BSD-licensed RuneLite plugins (Wasted Bank Space, Where's My Stuff, Bank Skill
Sorting) and storage data from the Old School RuneScape Wiki. See [docs/attribution.md](docs/attribution.md).
