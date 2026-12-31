---
title: "Plugin Config"
sidebar_position: 10
---

`config.yml` holds the plugin-wide settings: storage, bulk sale pricing, the global shop-item lore, the shared buy, buy-more, sell, sell-more, and mass-sell menus, the sell wand sound, and sell chest settings. It lives at `/plugins/EcoShop/config.yml`. After editing it, run `/ecoshop reload` to apply your changes.

:::warning
Changing `use-local-storage` switches the storage backend, so it does not take effect on a reload; restart the server after changing it, or buy and sell data may not load correctly.
:::

## Default config.yml

```yaml
use-local-storage: false

logging:
  enabled: true # Whether to log every shop buy/sell transaction to logs/shop/*.log.
  max-history-days: 30 # How many days of log files /ecoshop history will search back through.

dynamic-pricing:
  bulk-chunk-size: 64 # Bulk sales re-price after every this-many items. Lower = sales move the price more accurately. Set very high to price whole batches at the starting price.

shop-items:
  register-permissions: false # Show shop permissions in permission plugins. Slows reloads, so off by default.
  sell-strict-match: true # Sold items must match the shop item exactly (name, lore, enchants). False matches only material.
  full-inventory-behaviour: drop-items # What to do when a purchase does not fit in the inventory: drop-items drops the rest on the ground, reject-sale blocks the purchase.
  sold-out-item: "" # Optional. An icon shown in place of an item once it is sold out, e.g. barrier. Items can override it with gui.display.sold-out-item. Empty keeps the normal icon.

  global-bottom-lore: # Options for global lore to be shown on all shop icons, disabled by default.
    buy: [ ] # Shown under buyable items.
    # - "&e&oLeft Click to buy"
    sell: [ ] # Shown under sellable items.
    # - "&e&oRight Click to sell"
    always: [ ] # Always shown.

buy-menu:

  title: "Buying %item%"

  mask: # The background material
    items:
      - black_stained_glass_pane
      - gray_stained_glass_pane
    pattern: # 1 for the first item, 2 for the second item, etc
      - "111111111"
      - "122202221"
      - "122222221"
      - "122222221"
      - "122020221"
      - "111101111"

  item:
    row: 2
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  buy-more:
    row: 6
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: emerald 64 unbreaking:1 hide_enchants
    name: "&aBuy More"

  cancel:
    row: 5
    column: 4
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: barrier
    name: "&cCancel"

  confirm:
    row: 5
    column: 6
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: diamond unbreaking:1 hide_enchants
    name: "&aConfirm"

  add-buttons:
    - add: 1
      row: 4
      column: 6
      item: lime_concrete 1
      name: "&a+1"

    - add: 10
      row: 4
      column: 7
      item: lime_concrete 10
      name: "&a+10"

    - add: -1
      row: 4
      column: 4
      item: red_concrete 1
      name: "&c-1"

    - add: -10
      row: 4
      column: 3
      item: red_concrete 10
      name: "&c-10"

  set-buttons:
    - set: 1
      row: 4
      column: 2
      item: red_concrete 1
      name: "&cSet to one"

    - set: 64
      row: 4
      column: 8
      item: lime_concrete 64
      name: "&aSet to full stack"

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

buy-more:

  title: "Buying more %item%"

  mask: # The background material
    items:
      - black_stained_glass_pane
    pattern: # 1 for the first item, 2 for the second item, etc
      - "000000000"
      - "111101111"

  item-name: "&fBuy &a%stacks%&f stacks"

  amounts:
    - stacks: 1
      row: 1
      column: 1

    - stacks: 2
      row: 1
      column: 2

    - stacks: 3
      row: 1
      column: 3

    - stacks: 4
      row: 1
      column: 4

    - stacks: 5
      row: 1
      column: 5

    - stacks: 6
      row: 1
      column: 6

    - stacks: 7
      row: 1
      column: 7

    - stacks: 8
      row: 1
      column: 8

    - stacks: 9
      row: 1
      column: 9

  back:
    row: 2
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: arrow 1
    name: "&cGo Back"

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

sell-menu:

  title: "Selling %item%"

  mask: # The background material
    items:
      - black_stained_glass_pane
      - gray_stained_glass_pane
    pattern: # 1 for the first item, 2 for the second item, etc
      - "111111111"
      - "122202221"
      - "122222221"
      - "122222221"
      - "122020221"
      - "111101111"

  item:
    row: 2
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  sell-more:
    row: 6
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: emerald 64 unbreaking:1 hide_enchants
    name: "&aSell More"

  cancel:
    row: 5
    column: 4
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: barrier
    name: "&cCancel"

  confirm:
    row: 5
    column: 6
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: diamond unbreaking:1 hide_enchants
    name: "&aConfirm"

  sell-all-button:
    enabled: true
    item: hopper
    name: "&aSell All"
    lore:
      - "&7Sell every matching item you have"
      - "&7Amount: &e%amount%"
      - "&7Price: &e%price%"
    row: 3
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  add-buttons:
    - add: 1
      row: 4
      column: 6
      item: red_concrete 1
      name: "&c+1"

    - add: 10
      row: 4
      column: 7
      item: red_concrete 10
      name: "&c+10"

    - add: -1
      row: 4
      column: 4
      item: lime_concrete 1
      name: "&a-1"

    - add: -10
      row: 4
      column: 3
      item: lime_concrete 10
      name: "&a-10"

  set-buttons:
    - set: 1
      row: 4
      column: 2
      item: lime_concrete 1
      name: "&aSet to one"

    - set: 64
      row: 4
      column: 8
      item: red_concrete 64
      name: "&cSet to full stack"

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

sell-more:

  title: "Selling more %item%"

  mask: # The background material
    items:
      - black_stained_glass_pane
    pattern: # 1 for the first item, 2 for the second item, etc
      - "000000000"
      - "111101111"

  item-name: "&fSell &a%stacks%&f stacks"

  amounts:
    - stacks: 1
      row: 1
      column: 1

    - stacks: 2
      row: 1
      column: 2

    - stacks: 3
      row: 1
      column: 3

    - stacks: 4
      row: 1
      column: 4

    - stacks: 5
      row: 1
      column: 5

    - stacks: 6
      row: 1
      column: 6

    - stacks: 7
      row: 1
      column: 7

    - stacks: 8
      row: 1
      column: 8

    - stacks: 9
      row: 1
      column: 9

  back:
    row: 2
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.
    item: arrow 1
    name: "&cGo Back"

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots: [ ]

# Options for the mass-sell gui (/sell)
sell-gui:
  title: Sell Items

  mask: # The background material
    items:
      - black_stained_glass_pane
    pattern: # 1 for the first item, 2 for the second item, etc
      - "000000000"
      - "000000000"
      - "000000000"
      - "000000000"
      - "000000000"
      - "000000000"

  sell-area: # The slots items can be dropped into to sell them
    top-left:
      row: 1
      column: 1
    bottom-right:
      row: 6
      column: 9

  # Custom GUI slots; see here for a how-to: https://hub.auxilor.io/wiki/eco/pages#custom-gui-slots
  custom-slots:
    - row: 6
      column: 9
      item: paper 1 unbreaking:1 hide_enchants
      name: "&aDrop items in here to sell them!"
      lore:
        - "&fWhen you close this menu, all"
        - "&fitems inside it will be sold!"

sell-wands:
  sound: # Played when a wand sells something.
    enabled: true
    sound: entity_experience_orb_pickup
    pitch: 1.2
    volume: 1

sell-chests:
  sweep-interval: 20 # How often, in ticks, sell chests with new items are checked.
  max-chests-per-sweep: 50 # The most sell chests sold per check. The rest carry over to the next check.
  default-limit: 5 # How many sell chests a player can place. Overridden by ecoshop.sellchest.limit.<n>, highest wins. -1 for unlimited.
  explosion-proof: true # Whether sell chests survive explosions.
  notify-every: 5 # Send the owner a summary at most every this-many sales per chest.
  holograms: true # Master switch for sell chest holograms. Each type also needs hologram.enabled.
  offline-selling:
    enabled: false # Whether sell chests keep selling while their owner is offline. Offline sales only pay money, for items with a fixed price and no conditions.
    summary-on-join: true # Tell players what their sell chests earned while they were offline.
```

<hr/>

## Where to go next

- **Build shops:** [How to make a Shop](how-to-make-a-shop) covers the per-shop configs these menus wrap.
- **Run commands:** [Commands and Permissions](commands-and-permissions) lists `/ecoshop reload` and the `/sell` commands.
- **Default files:** the shipped configs live in the [EcoShop repository](https://github.com/Auxilor/EcoShop/tree/master/eco-core/core-plugin/src/main/resources).