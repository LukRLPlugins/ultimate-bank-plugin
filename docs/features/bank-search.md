# Bank Search

- **Package:** `com.ultimatebank.feature.banksearch` (+ shared `core/snapshots`)
- **Formerly:** "Where's my stuff" (renamed in #21 before release; keys were never released).
- **Status:** done (#21, merged in #33); ships in v1.2.0. Snapshots in `core/snapshots` are always on (Storage
  savings uses them too). Ships **on for new installs, off for existing ones** (`NEW_FEATURE_TOGGLES`).
- **Sources:** Where's My Stuff / Bank POH Search by Wozak-1 (https://github.com/Wozak-1/bank-poh-searcher, Hub
  commit `95ec7f4`), BSD-2. Bank value (#10): ideas from Bank Value by spudjb
  (https://github.com/spudjb/runelite-bank-value, Hub commit `cdf25aa`), BSD-2, folded in here instead of a
  separate panel (no code copied). See docs/attribution.md.

## Behaviour
- **Snapshots (core, always on):** one snapshot per visit to the bank or a POH costume room storage (magic
  wardrobe, toy box, cape rack, treasure chest, armour case, fancy dress box, bookcase). While it's open the visit's
  snapshot is kept up to date, so the previous snapshot vs the latest shows everything taken or deposited in that
  visit. A visit with no net change only refreshes the last snapshot's time. Saved per account, last N kept
  ("Visits kept", default 5).
- **Container storages (#41):** the POH pet house, seed vault, tackle box, huntsman's kit and forestry kit are read
  from their item container while their interface is open (`core/snapshots/ContainerStorage`), with the same
  one-snapshot-per-visit rule.
  The pet house's real pets aren't in its container: they're bits in varps `PRAYER20`, `MENAGERIE_CONTENTS2` and
  `MENAGERIE_CONTENTS3`, mapped to items by game enum 985 (`MenageriePets`, as `[proc,poh_menagerie_drawlist]`
  does). When those change (dropping a pet in the house), the pet house is recorded without opening it. Pet
  *items* (e.g. a fishbowl) put in while it's closed can't be seen: the game sends no container update or message,
  so they show up the next time it's opened.
- **Varbit storages (#41):** the tool leprechaun, fossil storage, master scroll book, Nightmare Zone potion
  barrels, Elnock Inquisitor and mysterious stranger (Hallowed Sepulchre tools) are read from varbits
  (`core/snapshots/VarbitStorage`), decoded as the game's own scripts do (`[proc,farming_tools_getstored]`,
  `[proc,fossil_storage_get]`, `[proc,bookofscrolls_populate]`, `[proc,nzone_rewards_updatepotion]`,
  `[proc,ii_elnock_storage_getstored]`, `[proc,hallowed_tools_getstored]`; the watering can's item comes from game
  enum 136). They're read a couple of ticks after login (recorded only if they changed and aren't empty, since the
  varbits may not be in yet), and like the containers while their interface is open. Nightmare Zone barrels count
  doses, recorded as 1-dose potions.
- **Steel key ring (#41):** no vars or container; its interface (`FAVOUR_KEYRING`) shows one key at a time plus
  "Key total: N". Keys are collected from the shown key (`FavourKeyring.MAIN`) and the server-run script 861's
  arguments (current, previous, next) while it's open (`KeyRingKeys`, pure). Recorded once every key has been
  paged past, or once the last recorded keys plus those seen add up to the total. Removing a key redraws the ring
  with the next key and a total one lower, so the key that was showing is the one removed. Using a key on the ring
  (or removing one) outside it is caught from the chat message ("You add the dusty key to your key ring."), matched
  by name to the inventory.
- **Potion storage (#41):** read whenever the bank is read (and on varp changes while it's open) by
  `PotionStorageReader`, ported from core's package-private bank tags `PotionStorage`: for each potion enum in
  enums 4826/4829, `runScript(POTIONSTORE_DOSES)` gives its doses, recorded as the fewest-dose item × doses so
  nothing is lost; vials from `VarPlayerID.POTIONSTORE_VIALS`. Not recorded until it holds something.
- **Not readable (#41):** the spice rack and Flamtaer bag have no container, varbit or interface data on the client;
  they'd need their "Check" chat message, which nobody has captured yet.
- **Sidebar tabs** "Items" and "History" of the shared sidebar panel (`core/sidebar`), with one search box for both:
  - **Items:** a collapsible section per location: name (POH in orange), item count, total value, "seen X ago"
    (orange/red once old/stale). A search opens every section it matches; searching a location name shows all its
    items. Sort by Value (stack value), Quantity or Name.
  - **Bank value (#10):** a Total card above the sections: item count and value of everything recorded, or of what
    matches the search (with its share of everything). Each row's tooltip shows its share of everything you own.
    Value items at **GE price** (high alch for untradeables) or **High alch**, from the box next to the sort (saved
    as `bankSearchValueType`). Coins and platinum tokens count at face value either way. Core's bank title already
    shows the open tab's GE/HA value, so there's no bank overlay.
  - **History:** one card per visit (consecutive snapshots of a location), newest first across all locations: the
    location, when, the net value change, and each item taken out (red −) or put in (green +). A location's first
    snapshot isn't a visit.
  - Rows are Loot Tracker style: icon, name, quantity over value. Up to 200 per section/visit, then "search to
    narrow". Everything fits the sidebar width: long names are cut short with "..." (full name on hover).
- **Storage savings uses the snapshots:** works from the saved bank before you open it this session ("from your
  bank as last seen X ago"); its tooltip shows how many copies a snapshotted storage already holds ("(2 stored)").

Dropped for v1 (follow-ups): equipment stat comparison, STASH units in the search.

## Config
Section "Sidebar": `bankSearchEnabled` ("Search and History tabs", true for new installs; set false once for existing installs by
`core/FeatureRollout`). Section "Bank Search: General": `bankSearchSnapshotCount` ("Visits kept", 5, 2–20, also used by core snapshots),
`bankSearchWarnHours` (24), `bankSearchStaleHours` (168), `bankSearchValueType` (GE price / High alch, GE).
Storage savings: `storageSavingsUseSnapshots` (true).
Stored per RS profile: `ultimatebank.snapshots.<location>` (JSON list of `{quantities, takenAt}`, oldest first).

## Implementation
- `core/snapshots/StorageSnapshots`: registered on the EventBus by `UltimateBankPlugin` (not a feature, so it records
  even with both features off). Bank: `ItemContainerChanged` → read next tick, only while `Bankmain.ITEMS` exists;
  placeholders (quantity 0) skipped. POH: `WidgetLoaded` for `InterfaceID.POH_COSTUMES` → scan after 2 ticks, up to
  6 tries, then rescan the tick after each inventory change while it's open. `SnapshotHistory` (pure, tested): the
  first change in a visit appends, later ones replace that entry; unchanged contents only refresh the timestamp. A
  visit ends when `Bankmain.ITEMS` / `PohCostumes.UNIVERSE` is gone, on logout, or on an account switch.
- `core/snapshots/PohStorageScanner`: storage from interface text (`SnapshotLocation.fromInterfaceText`), stored
  items = item widgets under `PohCostumes.ITEMS` with opacity 0. Logs `PohCostumes.TIER` text (for #14).
- `feature/banksearch`: `SnapshotDiff`, `VisitLog` (history → visits) and `StuffGroups` (group/filter/sort) are
  pure; `StuffRow`/`StuffVisit` are display rows; `BankSearchPanel` (one component behind both tabs: sections, a `JList`
  renderer per section); `BankSearchFeature` rebuilds on snapshot changes (client thread for names/prices).
- Tests: `SnapshotDiffTest`, `VisitLogTest`, `StuffGroupsTest`, `SnapshotJsonTest`, `SnapshotHistoryTest`.

## In-game test checklist
- [ ] Existing install (the dev profile has v1.x data): first launch has Items and History **off** and the setting unticked.
      Tick "Search and History tabs": both tabs appear; restart: still on. A fresh profile starts with it **on**.
- [ ] Items tab: the Bank section shows its item count, value and "seen 0 minutes ago"; click to open it: rows have
      icons, quantities and values; click again to close
- [ ] Open each POH storage: it gets its own section (orange name)
- [ ] Search "shark": only sections with sharks, opened automatically; search "toy box": everything in it
- [ ] Sort by Name / Value / Quantity reorders rows
- [ ] Total card: item count and value of everything; search "rune": "Matching" with the share of everything
- [ ] Hover a row: tooltip shows its share of everything you own
- [ ] Switch to High alch: values, totals and History change (coins unchanged); restart: still High alch; the
      setting "Value items at" in Bank Search: General matches
- [ ] Bank visit: withdraw 3 different items and deposit 1, close the bank. History has one "Bank · 0 minutes ago"
      card with those changes (red −, green +) and the net value
- [ ] Open and close the bank without changes: no new card
- [ ] Take an item out of the toy box: a toy box card with −1
- [ ] Open the seed vault: a "Seed vault" section with your seeds; search a seed name: it's found there. Withdraw a
      seed and close the vault: a seed vault History card with the change
- [ ] Same for the tackle box, huntsman's kit, forestry kit (open each) and the POH pet house (orange)
- [ ] Bank Savings: a banked seed that's also in the vault says "Seed vault (N stored)" on hover
- [ ] Log in: "Tool leprechaun" and "Fossil storage" sections appear without opening them (if they hold anything),
      with the right counts (compost, buckets, tools, watering can level; each fossil)
- [ ] Deposit compost at a tool leprechaun and close it: a leprechaun History card with the change
- [ ] Steel key ring: Check-keys, click Next until it wraps: a "Steel key ring" section with every key, as many as
      "Key total". Close and reopen without paging: no new History card
- [ ] (Needs the storage) Master scroll book, Nightmare Zone, Elnock Inquisitor, mysterious stranger: a section at
      login with the right counts; potion storage: a section after opening the bank, each potion as 1-dose × doses
- [ ] Set "Visits kept" to 2: after the next visit, at most one card per location
- [ ] Large bank: scrolling stays smooth
- [ ] Turn off "Bank Search": button disappears; Storage savings unaffected (saved bank, "(N stored)")
