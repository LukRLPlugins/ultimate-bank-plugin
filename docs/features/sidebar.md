# Sidebar

One sidebar button (chest icon) for the whole plugin (#46). Features add tabs to it.

## Behaviour
- Tabs, left to right: **Savings** (Bank Savings), **Items** and **History** (Bank Search).
- The tab row is hidden when there's only one tab. With no tabs, the button is removed.
- Opens on Savings, then stays on the last tab until RuneLite closes (not saved).
- Everyone gets the single button on updating; there's no option for two.

## Config
Section "Sidebar". Both keys are from earlier versions, so nobody's choice changes:
- `storageSavingsPanel` ("Savings tab"): also needs `storageSavingsEnabled`.
- `bankSearchEnabled` ("Search and History tabs"): Bank Search's enable toggle.

## Implementation (`core/sidebar`)
- `Sidebar`: owns the button. `add`/`remove` a `SidebarTab` from any thread; the work happens on the Swing thread.
- `SidebarTabs` (pure, tested): the tabs in order and which one is open.
- `SidebarPanel`: the tab row and the open tab's content. Items and History share one component, so the search stays.
- `ScrollContent`, `WrappedLabel`: scrolling and wrapped text that fit the sidebar's width.

## In-game test checklist
- [ ] One chest button in the sidebar, no magnifier. It opens on Savings
- [ ] Click each tab: only the open one is highlighted, and its content shows
- [ ] Search on Items, switch to History: the search stays. Go to Savings and back: still there
- [ ] Close and reopen the panel: same tab as before
- [ ] Settings › Sidebar: turn Savings tab off and on while on Items: Items stays open
- [ ] Turn Search and History tabs off: only Savings, with no tab row. Turn Savings off too: the button goes, and bank
      markers and the `storable` tab still work. Turn both on: the button and all three tabs return
- [ ] Turn Bank Savings off (Bank Savings: General › Enable): the Savings tab goes. Turn it on: it returns
- [ ] Open the bank with each tab open: it updates without switching tabs or losing your search
- [ ] Turn the whole plugin off and on: one button, no duplicates
