# Impact's Realistic Inventory — Mod Spec

Nov 14, 2026 · @Supa

## Overview

Impact's Realistic Inventory (IRI) shrinks what a player carries to what two hands and a few pockets could hold. The hotbar becomes **two slots**, where the slot you're not using *is* your off hand. The inventory becomes **9 slots in a 3×3 grid**, laid out like a crafting table. Satchels and backpacks let players carry more, at a cost.

**Target platform**

- Minecraft **1.20.1**, **Forge** (Java 17), the same as the other Impact mods.
- Mod ID: `impactsinventory`, package `com.impact.realisticinventory`. Display name: Impact's Realistic Inventory.
- **Requires Impact's Lib** (`impactslib`) as a separate download, like every Impact mod, and **Carry On** (`carryon`, since 4.1.a) for lifting and carrying blocks.
- Optional: [Impact's Realistic Crafting](https://claude.ai/artifact/SaBQus4NifLnCSbvWYGWWL) (IRC), [Impact's Realistic Food](https://claude.ai/artifact/H85Ku1ujPuD8QUSVhTsUAF) (IRF), [Impact's Realistic Vitality](https://claude.ai/artifact/1MFojaKLikF4TDVS8HSyyS) (IRV), JEI, and Salty's Realistic Forging (SRF). It has to work with every vanilla and modded container screen.

**Goals**

1. What you hold is a real choice: two hands, and swapping between them is how you switch tools.
2. What you carry is limited, so trips, storage and backpacks matter.
3. Nothing vanilla breaks: off-hand shields, totems, arrows, maps and the other Impact mods' off-hand mechanics all keep working.
4. No item is ever silently deleted when inventory space runs out.

**Non-goals for v1:** item weight or encumbrance, item sizes (one item per slot regardless of size), changes to chests or other containers.

## The two-slot hotbar

The hotbar has two slots, 1 and 2. The active slot is your main hand and the other slot is your off hand. Switching slots swaps your hands: with a sword in slot 1 (active) and a pickaxe in slot 2, switching to slot 2 puts the pickaxe in your main hand and the sword in your off hand.

| You do | Result |
| --- | --- |
| Press 1 or 2 | That slot becomes active. If it already is, nothing happens |
| Scroll the mouse wheel either way | Switch to the other slot |
| Press the swap-hands key (F) | Switch to the other slot, the same as scrolling |
| Press 3 to 9 | Nothing. Those keys are freed for other bindings |
| Use an item while the other slot holds a shield, torch, totem, map or arrows | Works as vanilla off-hand use, because the other slot is the off hand |

**Rules**

- **Items stay put on screen.** Switching moves the highlight, not the items: the sword stays drawn in slot 1 and the pickaxe in slot 2. Only which hand they're in changes.
- Switching plays vanilla's re-equip animation on both hands and resets the attack cooldown, like changing held items in vanilla.
- Switching while eating, drinking, drawing a bow or doing any hold-to-use action (IRC hammering, grinding) cancels that action.
- An empty slot is an empty hand. Two empty slots means both hands are free (needed for IRF's spit turning and similar empty-hand actions).
- Pick block (middle click) puts the item in the active slot. Whatever was there moves to the pockets through Lib's Give or drop, or drops at your feet if they're full.
- Config `hotbar.swapCooldownTicks` (default 0) can add a short delay before the new main-hand item can attack or be used, for a slower, more deliberate feel.

**HUD**

- The hotbar shows two slots side by side, centered, labeled 1 and 2. The active slot gets vanilla's highlight frame.
- The separate vanilla off-hand slot beside the hotbar is hidden, since slot 2 or slot 1 already shows it.
- The health, hunger, armor and air bars and the XP bar stay where vanilla draws them, so other HUD mods still line up. IRI publishes the hotbar's bounds to Lib's HUD layout, and Impact HUD elements (IRV's thirst row and gauge) position themselves from it.

**Implementation** (keeps vanilla's hand model intact, so every mod that reads the off hand still works)

- Under the hood, the main hand is always vanilla inventory index 0 (`selected` is locked to 0), and the off hand is vanilla's off-hand slot (index 40).
- Switching slots **swaps the two stacks** between index 0 and the off-hand slot, the same way vanilla's F key does, and sends the matching packet.
- A per-player value, `activeSlot` (1 or 2), saved and synced, decides which hand each HUD slot shows. When `activeSlot` is 1, slot 1 shows the main hand and slot 2 the off hand. When it's 2, the reverse. That's why items look like they stay put.
- Mixins: lock `Inventory.selected` to 0; route scroll, number keys and swap-hands to the switch; replace the hotbar HUD render through Forge's `RenderGuiOverlayEvent`.
- Anything else that sets `Inventory.selected` (auto-tool-switch mods, some MCreator procedures) is ignored, and the attempt is logged with the calling class.
- IRI registers with Lib (`registerImpactMod`) and publishes the hotbar's bounds to Lib's HUD layout.

## The 9-slot inventory

The inventory holds 9 stacks ("pockets") in a 3×3 grid laid out like a crafting table's grid. With the two hand slots, a player carries 11 stacks, plus armor and one back slot for a satchel or backpack.

&#91;embedded content: inventory screen layout · 2 hands, 9 pockets, 4 armor, 1 back slot\]

The 2×2 crafting grid stays, separate from the pockets, so early crafting (and IRC's Makeshift Table recipe) still works. It's vanilla's own grid in vanilla's inventory menu (IRI only moves the slots), so with IRC installed it's timed and tier-checked as usual, and IRI's screen draws IRC's filling arrow through Lib's `CraftingProgress` renderer.

**Rules**

- **Pickups:** items go to the hand slots first (only to stack onto what's there, or into an empty active slot), then to the pockets. When everything is full, items stay on the ground. The action bar says "Pockets full" (once every few seconds, not on every item).
- **Stack sizes don't change.** A pocket holds a full stack of 64 cobblestone, so the limit is on how many *kinds* of things you carry.
- **In other containers** (chests, furnaces, modded machines), your pockets appear where vanilla's player inventory goes, as one row of 9, and your main hand appears as the first hotbar slot. To move something into your off hand from a container, hover it and press the swap-hands key (F), as in vanilla.
- **Shift-click** from a container fills pockets, then the hand slots.
- **Crafting results** that don't fit drop at the player's feet instead of being lost.

**Implementation** (vanilla's 36-slot inventory stays the same size, so mods that index into it don't break)

- Index 0 is the main hand. Indexes 9–17 (vanilla's first inventory row) are the 9 pockets. Indexes 1–8 and 18–35 are **locked**: always empty, and nothing can go into them.
- **Locking, inventory side:** mixins on `Inventory.add`, `getFreeSlot`, `getSlotWithRemainingSpace` and `setItem` skip locked indexes. A `setItem` aimed at a locked index (from any mod, including SRF's procedures) never stores the item there. It goes through Lib's Give or drop instead, and the redirect is logged with the caller.
- **Locking, menu side:** mixins on `Slot` make `isActive()`, `mayPlace()` and `mayPickup()` return false for locked player slots, so **every** container screen, vanilla or modded, hides them and refuses clicks, shift-click moves and drag-splits into them.
- **Locking, item handlers:** mixins on Forge's `PlayerMainInvWrapper` make `insertItem` hand the stack back untouched and `isItemValid` return false for locked indexes, so mods that insert through the player's item-handler capability (including `ItemHandlerHelper.giveItemToPlayer`) skip them and fall back to dropping.
- **Your own inventory screen:** IRI keeps vanilla's `InventoryMenu` (`player.inventoryMenu`), so everything that reads it, like IRC's crafting timer, the recipe book and other mods' slot lookups, still works. A client-side mixin moves the pocket slots into the 3×3 layout (`Slot.x` and `Slot.y` through a `@Mutable` accessor). Only the screen is new: `RealisticInventoryScreen` replaces `InventoryScreen` (through `ScreenEvent.Opening`), draws the layout above, and draws IRC's crafting arrow with Lib's renderer. Pockets 9–17 show as a 3×3 grid there and as a row of 9 everywhere else.
- **The back slot** is stored in a player capability (no Curios dependency), drawn on the player model, and saved with the player. It's added to `InventoryMenu` as one extra slot after vanilla's 46 (index 46), so no vanilla index moves, and a `quickMoveStack` mixin handles shift-clicks. IRI registers it as Lib's back-slot provider. It accepts IRI's packs and anything in `#impactslib:back_slot_items` (IRV's Air Tanks and Hydration Pack).

## Carrying more: satchels and backpacks

11 stacks fills up fast, so the back slot holds one pack. Each pack is laid out in 3-wide rows, like the pockets, and bigger packs cost more to make.

| Pack | Slots | Recipe (IRI alone) | Recipe (with IRC) | Drawback |
| --- | --- | --- | --- | --- |
| Satchel | 3 (1 row) | 3 leather + 2 string | 2 Leather Panels + Twine + (Bone Needle) | None |
| Backpack | 9 (3×3) | Satchel + 4 leather + chest | Satchel + 2 Leather Panels + Chest Top + Twine + (Bone Needle) | None |
| Frame Pack | 18 (two 3×3 grids) | Backpack + 4 iron ingots + 2 sticks | Backpack + Wooden Frame + 2 Iron Rods + Iron Rivets, at the Makeshift Stone Table | 10% slower walking while worn |
| Explorer's Pack | 18 (two 3×3 grids) | Frame Pack + 2 phantom membranes + 2 leather | Frame Pack + 2 phantom membranes + 2 Leather Panels + Twine + (Bone Needle) | None: the membranes lighten the frame |
| Expedition Pack | 27 (three 3×3 grids) | Explorer's Pack + 2 diamonds + gold ingot + 2 leather | Explorer's Pack + 2 diamonds + gold ingot + 2 Leather Panels + Twine + (Bone Needle), at the Crafting Table | None |
| Netherite Pack | 36 (four 3×3 grids) | Smithing table: Expedition Pack + Netherite Upgrade + netherite ingot | Same | None, and it survives fire and lava like netherite gear |
| Ender Pack | Opens your Ender Chest (27, shared with every ender chest) | Ender chest + 2 shulker shells + 3 leather | Ender chest + 2 shulker shells + 2 Leather Panels + Twine + (Bone Needle), at the Crafting Table | Holds nothing itself; pickups don't go into it |

**Using packs**

- **Wearing:** put a pack in the back slot, or right-click while holding it. It shows on the player's back.
- **Opening:** press B (a keybind) or click the button next to the back slot to open the worn pack in its own screen, with the pack's slots above your hands and pockets. The inventory screen never shows pack slots, so vanilla's inventory menu never changes size when a pack is worn or taken off.
- **Pickups** go to the hand slots, then pockets, then the worn pack (config `pickup.intoPack`, default true).
- **Placing:** sneak-right-click a block while holding a pack to set it down. A placed pack works like a small chest. Sneak-right-click it with an empty hand to pick it back up with its contents.
- **No nesting:** packs and shulker boxes can't go inside a pack (config `packs.allowShulkers`, default false).
- **Contents** are stored in the pack item's NBT (`Items`, like a shulker box), so a pack keeps everything when dropped, moved or placed. Packs stack to 1.
- **Death:** a worn pack drops as one item with its contents, unless `keepInventory` is on.
- **Dyeing:** packs implement DyeableLeatherItem, so they dye like leather armor: in a crafting grid, or with IRC (which turns grid dyeing off) in the Dye Vat.
- Bows and crossbows only pull arrows from the hand slots and pockets, as vanilla only searches the player inventory. Arrows in a pack don't count.

## Working with other mods and edge cases

**Other Impact mods** (connected through Impact's Lib and recipe conditions, never direct code references)

| Mod | How IRI fits |
| --- | --- |
| IRC | Hammering works naturally: loose tool in the active slot, pebble or Iron Hammer in the other. The grinder bowl goes in the other slot, and items can also be loaded into it bundle-style. IRC's 2×2 grid stays vanilla's, so it's timed and tier-checked, and IRI's screen draws IRC's arrow through Lib. Byproducts like Wood Scraps arrive through Lib's Give or drop, which skips locked slots. Pack recipes switch to IRC parts (using `#impactscrafting:iron_plates` and `#impactscrafting:iron_rods`), the Frame Pack needs the Makeshift Stone Table, and packs dye in IRC's Dye Vat |
| IRF | Knife cutting, eating and buckets on campfires all use the active slot. Turning a spit needs an empty active slot. Two empty slots means both hands are free. Cutting byproducts that don't fit drop at your feet |
| IRV | IRI is Lib's back-slot provider, so IRV's Air Tanks and Hydration Pack go in the back slot (they're in `#impactslib:back_slot_items`). IRV's thirst row, air row and temperature gauge line up with IRI's hotbar through Lib's HUD layout. A worn Frame Pack adds 10% to IRV's thirst drain from exertion. Drinking uses the active hand slot |
| Impact's Lib | IRI uses its recipe conditions, `ImpactsLib.isLoaded`, the shared achievement triggers and per-player counters (for Second Nature). It provides Lib's back slot, publishes the hotbar bounds, routes every locked-slot redirect through Give or drop, and draws crafting progress with Lib's renderer |

**Salty's Realistic Forging.** SRF was made in MCreator, and its procedures may write to fixed inventory slots, loop over the hotbar (0–8), assume 36 slots, change the selected slot, or give items directly. Claude Code reviews the decompiled source for each of these. IRI's locks redirect every one through Lib's Give or drop, nothing is lost, and each case gets a GameTest. SRF's two-handed steps (a hammer in one hand, tongs or the workpiece in the other) work as written, because the inactive hand slot is the off hand.

**Vanilla edge cases**

| Case | Behavior |
| --- | --- |
| Creative mode | Vanilla 9-slot hotbar and full inventory (config `creativeVanilla`, default true). Switching back to survival runs the overflow rule below |
| Spectator mode | Unaffected |
| First join with IRI (existing worlds or mid-game installs) | Items in now-locked slots move to the pockets, then a worn pack, then a chest placed at the player's feet. If there's no room for a chest, they drop in a pile. A one-time chat message explains it. Nothing is deleted |
| Death | Hands, pockets, armor and pack drop as in vanilla. `keepInventory` keeps everything, including `activeSlot` |
| Totem of Undying | Works from either hand, as vanilla |
| Shields | Block with a shield in the inactive slot (off hand), as vanilla |
| Maps, fireworks with elytra, torches | Work from the inactive slot, as vanilla off-hand use |
| Drop key (Q) | Drops from the active slot |
| Packets | Every lock is enforced on the server. A client that tries to move items into a locked slot is refused, and its inventory is resynced |
| Other mods writing to locked slots (`setItem`, item-handler inserts, `giveItemToPlayer`, MCreator procedures) | Never stored there. The item goes to the hands and pockets, then a worn pack, then drops at the player's feet, through Lib's Give or drop. Each redirect is logged with the calling class |
| Mods that change the selected hotbar slot (auto-tool switchers) | Ignored: `selected` stays 0, and the attempt is logged. Auto-tool-switch mods are listed as incompatible on the mod page |
| Other inventory mods (Curios, other backpack mods, inventory sorters) | Not blocked. Sorters must respect `Slot.isActive()`. IRI lists other backpack mods as incompatible on its mod page |

## Achievements

IRI's advancement tab, "Realistic Inventory", has 16 achievements. **Goals** mark big steps; **challenges** give 50 XP.

| Achievement | How to get it | Unlocks after | Type |
| --- | --- | --- | --- |
| **Hands Full** (tab root, Satchel icon) | Switch between your two hotbar slots | — | task |
| Quick Draw | Hit a mob within 1 second of switching slots | Hands Full | task |
| Sword and Board | Block an attack with a shield in your off hand while holding a sword | Hands Full | task |
| Juggler | Switch slots 10 times in 5 seconds | Hands Full | task |
| Second Nature | Switch slots 1,000 times | Juggler | challenge |
| Pocket Space | Fill all 9 pockets | Hands Full | task |
| No Room at All | Walk over an item with every slot full | Pocket Space | task (hidden) |
| Packing Light | Wear a Satchel | Pocket Space | task |
| Pack Mule | Wear a Backpack | Packing Light | task |
| Heavy Lifting | Wear a Frame Pack | Pack Mule | goal |
| Light on Your Feet | Wear an Explorer's Pack | Heavy Lifting | task |
| Into the Wild | Wear an Expedition Pack | Light on Your Feet | goal |
| Fireproof Luggage | Wear a Netherite Pack | Into the Wild | challenge |
| Pocket Dimension | Wear an Ender Pack | Pack Mule | goal |
| Home Away From Home | Set a pack down as a block | Packing Light | task |
| Travel Light | Enter the Nether with empty pockets and no pack | Hands Full | challenge |

**Implementation:** datagen advancements. IRI triggers: `impactsinventory:slot_switched` (with time since the last switch, for Juggler and Quick Draw), `impactsinventory:pickup_refused`, `impactsinventory:pack_worn` (with pack type), `impactsinventory:pack_placed`. Second Nature uses Lib's per-player counter. Sword and Board uses vanilla's `entity_hurt_player` with a blocked-damage check, plus the held items.

## Items, config, technical notes and handoff

**Items and blocks:** `satchel`, `backpack`, `frame_pack` (dyeable, stack 1, contents in NBT) and one block, `placed_pack`, with a block entity that remembers the pack type, color and contents.

**Config:** `impactsinventory-server.toml` (per world, synced to clients): `hotbar.swapCooldownTicks` 0, `creativeVanilla` true, `pickup.intoPack` true, `pickup.fullMessage` true, `packs.allowShulkers` false, `packs.framePackSlowness` 0.1, `firstJoin.overflow` `chest` (or `drop`). `impactsinventory-common.toml`: `packs.enabled` true (it gates the pack recipes, and recipe conditions load before a world's server config) and `debug.*`.

**Extended configuration** (Lib's framework; files under `config/impactslib/` and `serverconfig/impactslib/`, see Lib's Configuration). Every number in this spec is configurable. `impactsinventory-server.toml` also holds each pack's slot count (3, 9, 18), `packs.nestingBlacklist` (items that can't go in a pack; default packs and shulker boxes), the pickup order (hands, pockets, pack), the "Pockets full" message interval, and whether `keepInventory` keeps `activeSlot`. `impactsinventory-common.toml` switches off packs, placed packs and the back slot on their own, along with their recipes. `impactsinventory-client.toml` holds the hotbar's position and scale, slot labels, the pack keybind's default, and whether the worn pack renders on the player model.

**Technical**

- **Build:** ForgeGradle 6, Forge 47.x, Parchment mappings, Mixin, Java 17. Impact's Lib is a required `mods.toml` dependency (`implementation fg.deobf("com.impact:impactslib:<version>")`). JEI 15.x is optional.
- **Packages:** `com.impact.realisticinventory` → `registry`, `hotbar` (switch logic, `activeSlot` capability, key handling), `inventory` (slot locks, pickup order, locked-slot redirects, first-join migration), `client` (HUD overlay, `RealisticInventoryScreen`, `PackScreen`), `pack` (items, back-slot capability and Lib provider, placed block, `PackMenu`, renderer), `mixin`, `network` (switch packet client to server; `activeSlot` and back-slot sync server to client), `compat` (IRC and IRV recipe conditions, JEI), `debug` (log categories), `config`, `datagen`.
- **Mixins:** `Inventory` (lock `selected` to 0; skip locked indexes in `add`, `getFreeSlot` and `getSlotWithRemainingSpace`; redirect `setItem` into locked indexes), `Slot` (`isActive`, `mayPlace` and `mayPickup` for locked player slots), `PlayerMainInvWrapper` (`insertItem`, `isItemValid`), `InventoryMenu` (append the back slot; `quickMoveStack`), client-side slot positions, `Minecraft` and `MouseHandler` (scroll and number keys switch slots), and the vanilla hotbar overlay (replaced).
- **Tests:** GameTests for switching (stacks swap correctly, `activeSlot` flips, off-hand shield still blocks), pickups refused when full, the first-join overflow chest, pack contents surviving placing and picking up, `setItem(20, …)` and `giveItemToPlayer` with full pockets (the item lands in a pocket or at the player's feet), and the back slot holding an IRV Air Tank. They run in every family test setup that includes IRI. Manual checks: a vanilla chest, a furnace and a modded machine screen all hide locked slots.

**Debug logging.** IRI logs through Lib's `ImpactsLog` (see Lib's Debug logging). It's on by default (`debug.enabled = true` in `impactsinventory-common.toml`), and every line starts with `[Impact/inventory/<category>]`. The categories:

- `startup`: version, Lib version, which Impact mods and SRF were found, creative and pack settings.
- `hotbar`: each switch (from and to, main- and off-hand items, and whether it came from a key, the scroll wheel or F), hold-to-use actions it cancelled, and blocked attempts by other code to change `selected` (with the caller).
- `pickup`: items refused when full (item, count) and items sent into a worn pack.
- `locks`: every redirect away from a locked slot (index, item, caller, where it went) and refused client packets.
- `migration`: first-join and creative-to-survival moves (item counts, chest position or drops).
- `packs`: packs worn and taken off, opened, placed and picked up (contents count), and nesting refused.
- `screen` (client): the inventory and pack screens opening. With `debug.verbose`, the slot layout applied.

**Milestones**

**Before milestone 1:** Impact's Lib is built and published to mavenLocal.

1. **Skeleton:** mod loads with Lib as a dependency; config; IRI's debug categories.
2. **Two-slot hotbar:** switching, the stack swap, `activeSlot`, keys and scroll, the new HUD and Lib's hotbar bounds.
3. **Locked slots and pockets:** inventory locks, the `Slot` and item-handler guards, locked-slot redirects through Give or drop, pickup order, the "Pockets full" message.
4. **Inventory screen:** vanilla's `InventoryMenu` with moved slots, the 3×3 pocket layout, hands, armor, 2×2 crafting with IRC's arrow through Lib, the appended back slot, and Lib's back-slot provider.
5. **First-join migration** and the creative-mode switch.
6. **Packs:** satchel, backpack, frame pack, back-slot rendering, the pack screen, pickups into the pack.
7. **Placed packs.**
8. **Integration:** IRC recipe switching and tiers; checks with IRC's hammering, grinding and timer, IRF's knives and spit, and IRV's back-slot items and HUD.
9. **SRF pass:** the decompiled-source review in `docs/srf-notes.md`, and a GameTest for each slot write SRF makes.
10. **Achievements.**
11. **Polish and compatibility:** JEI, tooltips, lang, testing with common container mods, and the family test setups that include IRI.

**Acceptance criteria**

- [ ] With a sword in slot 1 (active) and a pickaxe in slot 2, switching to slot 2 puts the pickaxe in the main hand and the sword in the off hand, and both stay drawn in their own slots.
- [ ] Scroll, keys 1 and 2, and the swap-hands key all switch slots; keys 3 to 9 do nothing.
- [ ] A shield in the inactive slot blocks attacks, and a totem in either slot saves the player.
- [ ] Only 9 pockets accept items; every vanilla and modded container screen hides the locked slots.
- [ ] With every slot full, walking over items leaves them on the ground and shows "Pockets full".
- [ ] Items another mod writes into a locked slot (`setItem`, an item-handler insert, `giveItemToPlayer`) are never lost: they land in a pocket, a worn pack or at the player's feet, and the redirect is logged.
- [ ] Joining an old world moves overflow items into a chest at the player's feet, and nothing is lost.
- [ ] A worn Backpack adds 9 slots; placing it and picking it up keeps its contents; a pack can't go inside a pack.
- [ ] IRC hammering works with the loose tool in one slot and a pebble in the other, and IRC's 2×2 grid in IRI's screen is timed, with a filling arrow.
- [ ] With IRV, an Air Tank and the Hydration Pack go in the back slot, and IRV's HUD lines up with the two-slot hotbar without overlapping anything.
- [ ] Creative mode shows the vanilla inventory.
- [ ] A dedicated server starts with IRI alone and with every Impact mod installed, and IRI passes every family test setup that includes it, SRF included.
- [ ] With default settings, every event under Debug logging writes its line. With `debug.enabled = false`, IRI logs only warnings and errors.

**Open questions**

- None. Decided Nov 14, 2026: the pockets stay storage only, only the Frame Pack slows you down, there are no belt pouches or quivers, and no item takes both hands.

**Handoff:** build after Impact's Lib (published to mavenLocal). Export as Markdown and save it as `SPEC.md` in the IRI repo. Debug logging is on by default: read `logs/impacts-debug.log` first when something misbehaves, and add log lines with every new feature. The decompiled SRF copy is reference only (see Lib's checklist). IRI is the Impact mod most likely to clash with SRF, so search SRF's source for every fixed slot index, hotbar loop (0–8), `selected` change and item give, and record each in `docs/srf-notes.md` with a GameTest.

## Implementation changes

Changes made during implementation, following the handoff rule "follow the API and note the change".

- **Platforms (decided Nov 14, 2026):** 1.20.1 Forge first, then NeoForge 1.20.1, then Forge and NeoForge up to 1.21. No Fabric. The mod is split into a `common` module (vanilla code) and a `forge` module, and a `neoforge` module gets added at port time.
- **Saved data:** wherever this spec says "capability", the data is stored with vanilla NBT (mixins on the owning entity or block entity, or `SavedData` for world data) in common code. NeoForge replaces capabilities in 1.20.5, so this keeps the later ports small. Behavior is unchanged: saved, synced and copied exactly as the spec describes.
- **Curios for the back slot (decided by the user, Nov 2026):** IRI requires Curios API, replacing "no Curios dependency" above. The back slot is the first slot of Curios's `back` slot type: IRI's data gives every player that slot (`impactsinventory:player_back`, gated by the `impactsinventory:back_slot_enabled` condition, which reads `packs.backSlot`) and tags the packs (and `#impactslib:back_slot_items`) `#curios:back`. Curios saves it, syncs it to every client, drops it on death (honoring keepInventory and its own rules) and shows it in its own screen. Packs are registered as curios (they fit while packs and the back slot are on; Curios's right-click equip is off because IRI's own right-click swaps packs), and Curios draws the worn pack through IRI's renderer, so Curios's render toggle applies. IRI no longer runs with only Lib: it needs Lib and Curios.
- **Back slot in IRI's screen (milestone 4):** slot 46 of vanilla's inventory menu is a view of Curios's back slot, appended to every player's vanilla menu on both sides (never to subclasses such as Curios's own menu, which puts its slots from index 46 on). With `packs.backSlot` off, or when a player has no Curios back slot, it hides and refuses items, so client and server menus always agree on the menu's size. A write that finds no back slot hands the item back through Give or drop.
- **Creative mode and the back slot (added):** vanilla's creative inventory tab places slots by index and would draw index 46 on top of a hotbar slot, so IRI moves it to the right of the player model, mirroring the off-hand slot, with its own slot frame. Vanilla's server accepts creative edits only for indexes 1 to 45, so IRI accepts index 46 itself, with the back slot's rules.
- **Inventory screen layout (milestone 4):** the spec's layout image wasn't part of the handoff. The screen keeps vanilla's top half (armor, player, 2×2 grid and output), puts the back slot in vanilla's off-hand frame beside the player, centers the 3×3 pockets below it and the two hands under the pockets, with the hotbar's highlight around the active hand. It's drawn from pieces of vanilla's inventory texture, so resource packs restyle it.
- **Number keys in IRI's screen (added):** hovering a slot and pressing 1 or 2 swaps it with the hand drawn as hotbar slot 1 or 2, matching the HUD. In every other container, vanilla's mapping stays: 1 swaps with the main hand (shown as the first hotbar slot) and F with the off hand; 2 to 9 are refused, because they point at locked indexes.
- **Crafting arrow in IRI's screen:** vanilla's inventory screen has a smaller arrow (16×13) than a furnace's, so Lib's renderer gained `renderInventoryArrow` for it. IRI's screen implements Lib's `DrawsOwnCraftingProgress`, so IRC's hook over vanilla screens skips it and the arrow is never drawn twice.
- **First-join move (milestone 5):** the move runs whenever the locks start to apply to a player: the first join with IRI, every login, and creative mode ending (any change that turns the locks on). Locked items go into the pockets, then a chest, then the ground. The chest goes beside the player when there's room (a spot a player could build in, including water), otherwise where the player stands; one single chest always fits the 26 locked slots. The first time, a chat line explains the new inventory; later moves say "Survival mode: ..." instead. A message only appears when something moved. The worn-pack step joins with packs (milestone 6).
- **Stray items (added):** an item that appears in a locked slot while the locks apply (a mod writing the inventory's lists directly, bypassing `setItem`) is moved out on the next tick through Lib's Give or drop, and logged under `locks`.
- **Pickup order (milestone 6):** like vanilla, an added item first stacks onto what's already carried, then fills empty slots; each pass goes through `pickup.order` (hands, pockets, pack by default). The hands only take stacking items or an empty main hand. Every add without a target slot uses this order: pickups, Lib's Give or drop and other mods' adds. Forge's `giveItemToPlayer` is routed through Give or drop too, so it reaches the worn pack.
- **Packs while open (milestone 6):** while a pack's screen is open, pickups into that pack go through the open menu, so neither overwrites the other. A pack whose configured size shrank hands out the items beyond its size through Give or drop, never deleting them.
- **Pack recipes without IRC (milestone 6):** Satchel `S S / LLL` (string, leather). Backpack `LCL / LPL` and Frame Pack `I I / SPS / I I` are `impactsinventory:pack_upgrade` recipes: shaped, but the result keeps the old pack's NBT (contents, color, name). All three need `impactsinventory:packs_enabled` and `forge:not(forge:mod_loaded impactscrafting)`.
- **`packs.enabled` off:** the items stay registered (registries can't follow a config file), but packs can't be worn, opened or filled, and their recipes don't load.
- **Pack keybind default (client config):** not added. Minecraft's Controls screen already keeps each player's key choice, and key defaults are fixed before config files load.
- **Placed packs (milestone 7):** one block, `placed_pack`, with the pack's kind in its block state (for its size and shape) and a block entity holding the pack item (type, color, name) and its contents. It has no item of its own: picking it up, breaking it, a piston or an explosion gives back the pack with everything inside. It's drawn by its block entity with the same model as a worn pack, in the pack's dye color. Right-click opens it like a small chest, and hoppers use it like one (the nesting rules apply). Sneak-right-click with an empty main hand picks it up through Forge's block-click event, because vanilla skips blocks while sneaking with anything in either hand (with IRI, the off hand is often full). With `packs.placedPacks` off, packs can't be set down, but placed ones can still be opened and picked up.
- **Achievements (milestone 10):** the tab is named after its root, "Hands Full" (Minecraft names a tab after its root advancement). Besides the spec's four triggers, three more cover what no vanilla trigger can tell: `impactsinventory:quick_draw` (a mob hurt by the player within 20 ticks of a switch), `impactsinventory:pockets_filled` (all 9 pockets hold something, checked each tick) and `impactsinventory:travel_light` (arriving in the Nether with empty pockets and no worn pack). `slot_switched` takes an optional `recent_switches` (Juggler: 10 within 5 seconds), `pack_worn` an optional `pack` kind, and Second Nature reads Lib's `impactslib:count` on `impactsinventory:slot_switches`. Sword and Board is vanilla's `entity_hurt_player` with a blocked hit, a `#minecraft:swords` item in the main hand and a shield in the off hand.
- **Hands, back slot and container screens (changed by the user after playtesting, Nov 2026):** these replace the two-slot hotbar, the back slot in IRI's screen, creative mode's back slot and the number-key entries above.
  - **One hotbar slot and vanilla's off hand.** The hotbar is one slot (the main hand, inventory index 0, highlighted) with vanilla's off-hand slot beside it, always drawn. There is no active slot any more: vanilla's swap-hands key (F) swaps the hands, and the scroll wheel sends the same swap. Number keys do nothing. Vanilla moves and syncs the items, which ends the moment where an item showed in both slots. Swaps still count toward Hands Full, Juggler, Second Nature and Quick Draw, and `hotbar.swapCooldownTicks` now applies to the item coming into the main hand. `hotbar.keepActiveSlotWithKeepInventory` and the client's `hotbar.showSlotLabels` are gone, and so are the hotbar network messages (protocol version 2).
  - **No back slot in IRI's screens.** The back slot is only Curios's `back` slot, in Curios's own screen. A pack goes on with a right-click, as before. The inventory menu keeps vanilla's 46 slots. IRI's screen shows the pockets with the main hand below them, and the off hand in vanilla's frame beside the player. The open-pack button sits next to the main hand.
  - **Other containers show the pockets as a 3×3 grid.** Chests, furnaces, crafting tables and modded machines lay the player's slots out as the 3×3 pockets with the main hand beside them, over a plain panel that covers vanilla's 36-slot background. Only the client's slot positions move.
- **Pack recipes with IRC (milestone 8):** the three recipes are Lib `impactslib:tool_crafting` recipes named `<pack>_with_impactscrafting`, gated by `impactsinventory:packs_enabled` and `forge:mod_loaded impactscrafting`. IRC's items are written by ID (Lib's `ForeignRecipeBuilder`), so IRI never loads IRC's classes. The Backpack and Frame Pack keep the smaller pack's NBT through `copy_nbt_from`.
  - **The Satchel takes 2 Twine** (2 Leather Panels + 2 Twine + Bone Needle). With one Twine it had exactly the ingredients of IRC's leather boots, and Lib's conflict check refuses two recipes that match the same grid. The second Twine is the strap.
  - **The Frame Pack's tier comes from its parts.** IRC gives a recipe the highest tier among its ingredients, and Iron Rods and Iron Rivets are in `#impactscrafting:tier/stone`, so the recipe needs the Makeshift Stone Table without a tag entry of IRI's own. The Frame Pack itself stays out of IRC's tier tags.
  - **Dyeing:** IRC's Dye Vat already dyes any `DyeableLeatherItem`, so packs dip like leather armor. Nothing new was needed.
  - **Checked by** `InventoryCraftingGameTests` (which recipe set loads, sewing, kept contents and dye, the Frame Pack's tier) in IRI's own run and in the new `crafting-and-inventory` setup, and by a screenshot of IRC's filling arrow in IRI's screen.
- **Vanilla compatibility review (Nov 2026):**
  - The "Pockets full" notice and the disabled hotbar number keys no longer use `@Redirect` (two mods redirecting the same call crash the game). The notice compares the stack's count just before and after vanilla's `Inventory.add` in `ItemEntity.playerTouch`; the number keys' presses are used up at the start of `Minecraft.handleKeybinds`, before vanilla reads them.
  - With `hotbar.swapCooldownTicks` above 0, a swap never shortens a cooldown the item already has (a thrown ender pearl keeps its own).
- **Vanilla tags (Nov 2026):** a placed pack is in `#minecraft:guarded_by_piglins`, like other storage.
- **More packs (requested by the user, Nov 2026):** the user found three packs too few, with the last one only slowing you down. Four more, each a plain gain:
  - **Explorer's Pack** (`explorers_pack`, 18 slots): the Frame Pack's room without its slowdown.
  - **Expedition Pack** (`expedition_pack`, 27 slots).
  - **Netherite Pack** (`netherite_pack`, 36 slots): fire resistant like netherite gear, so a pack dropped in lava on death can be fished out. Made at the smithing table, as netherite gear is; vanilla's smithing keeps the pack's contents and dye. The same recipe with or without Crafting.
  - **Ender Pack** (`ender_pack`): holds nothing itself. Worn (B or the button) or set down, it opens the Ender Chest of whoever opens it, as an ender chest block does. It isn't an upgrade, so no pack's contents go into it, and pickups never go into the Ender Chest.
  - Each holding pack upgrades the last and keeps its contents and dye (`impactsinventory:pack_upgrade` without Crafting, `copy_nbt_from` with it). Slot counts are `packs.explorersPackSlots` (18), `packs.expeditionPackSlots` (27) and `packs.netheritePackSlots` (36). Only the Frame Pack slows walking (`PackKind.slowsWalking`), and only it is in Vitality's `#impactsvitality:heavy_packs`.
  - Undyed, each later pack has its own color (olive canvas, slate-blue canvas, netherite gray, ender purple) instead of leather brown, so the tiers read apart; dye replaces it as before.
  - Each has its own worn model: the Explorer's Pack on light posts under a bedroll, the Expedition and Netherite Packs deep with three pockets and a bedroll, the Ender Pack a backpack under a shulker-shell lid. Placed, they use the same models.
  - Four achievements follow the ladder: Light on Your Feet, Into the Wild (goal), Fireproof Luggage (challenge), Pocket Dimension (goal).
  - **Checked by** `InventoryPackTierGameTests`: the sizes and no slowdown, the contents and dye kept from the Frame Pack through the smithing upgrade, the Netherite Pack in lava, and the Ender Pack worn and placed.
- **A second pack on the chest (requested by the user, Nov 2026):** packs also fit Curios's `body` slot, so a player can wear one pack on the back and another on the chest.
  - Inventory's data gives every player the `body` slot (`impactsinventory:player_body`, gated by `impactsinventory:chest_slot_enabled`, which reads the new common setting `packs.chestSlot`, default on) and tags the packs `#curios:body`. Curios saves, syncs and drops it like the back.
  - Sneak-right-click in the air wears the held pack on the chest (a plain right-click still wears it on the back); Curios's own screen works for both. N (`key.impactsinventory.open_chest_pack`) opens the chest pack as B opens the back one, and the inventory screen shows a button for each beside the main hand: the chest pack's on the left, the back pack's on the right. In a pack screen, either key closes it.
  - Pickups fill the pack on the back first, then the chest pack. A Frame Pack slows walking on either side, and two don't slow you more than one. Only the back slot is Lib's shared back slot, so other mods' back items (Vitality's Air Tanks) and Vitality's heavy-pack thirst still read the back.
  - The chest pack is drawn with the same model, turned to face forward. Every pack fits the chest.
  - In code the back slot's storage became `WornSlots` with a `WornOn` place (`BACK`, `CHEST`), and the loader backend `WornSlotBackend` (Curios's `back` and `body` slots in `CuriosWornSlots`). The open-pack message carries the place; the channel's protocol is now 3.
  - **Checked by** `InventoryChestPackGameTests`: the body slot and its Curios tag, sneak-wearing, two packs at once, pickups filling back then chest, opening the chest pack on its own, and the Frame Pack's slowdown on either side.
- **Hands refill and packs show how full they are (QoL, Nov 2026):**
  - When a hand's stack is used up (the last block placed, the last food eaten, a snowball thrown, a tool broken), the same item from the pockets, then the worn packs (back first), takes its place. Tools and armor match by item alone (another pickaxe, however worn); everything else by item and NBT. It's watched once a tick (`hotbar/HandRefill`): a hand that went empty while that item left the player's inventory, cursor and 2x2 grid altogether was used up, so a dropped, swapped or moved stack doesn't refill, and nothing refills while another menu is open, in creative, or for an item tossed that tick. Forge has no event for every way a stack runs out, hence the watch. Server setting `hotbar.autoRefill` (default on); each refill logs `hand refilled` under `hotbar`.
  - Pack items show a fullness bar under their icon, like a bundle's: used slots out of the pack's slots. The Ender Pack shows none.
  - **Checked by** `InventoryRefillGameTests`, and in a client: placing the last plank brought the pocket's 20 planks to the hand.
- **JEI pages (QoL, Nov 2026):** Inventory has an optional JEI plugin (`forge/compat/jei/InventoryJeiPlugin`, with `mod_uses_jei` and `mod_runs_with_jei`): an info page on every pack (wearing them on the back or chest, B and N or the buttons, pickups going in, refilling hands, setting them down, upgrades keeping contents and dye), and pages on the Ender, Netherite and Frame Packs. The pack recipes were already in JEI's crafting pages.
- **A sort button in the pack screen (QoL, Nov 2026):** a small button at the top right of the pack screen (worn or placed packs) merges partial stacks and lines everything up from the first slot by item ID, then NBT (`pack/PackSorting`). Nothing is lost: merging only frees slots. It's a serverbound message on Inventory's channel (protocol 4) and logs `pack sorted` with the stacks before and after.
- **Second playtest (Nov 2026): one chest-like pack screen, weight, Heavy Loads, pack enchantments.**
  - The pack screen is laid out like a chest (9-wide rows). With packs on the back and the chest, both open together (B or N): the back pack's rows, then the chest pack's, each under a divider naming it, each keeping its own items. More than 6 rows scroll (mouse wheel or the scroll bar; the scroll position reaches the server as a menu button click, so both sides show the same slots). Shift-click fills the back pack, then the chest pack. The sort button sorts each pack within itself.
  - Only the Satchel and the Backpack fit on the chest (Curios's body slot, `curios:body` lists only them, and sneak-right-clicking a bigger pack says so).
  - Weight: packs weigh `packs.weights` empty (heavier the roomier, the Frame Pack and the Ender Pack nothing) plus their contents (Lib's recipe weights). Packs past the Frame Pack slow walking on their own (`packs.slowness`: 5%, 8%, 10%); the Frame Pack's flat slowness (`packs.framePackSlowness`) is gone.
  - Heavy Loads (`encumbrance.*`, like Project Zomboid): capacity 25 (+5 per Strength level); levels 1 to 4 past 1, 1.25, 1.5 and 2 times it slow walking 10/25/45/70%, add exhaustion, stop sprinting from level 2, lower jumps, add fall damage, and at level 4 stop swimming up. Creative and spectator are exempt. A kettlebell with the level shows left of the hands, and "Weight x / y" shows in the inventory and pack screens.
  - Pack enchantments (registered in the Forge module, since the enchanting-table check is Forge's): Floating Bag I–V (contents 15% lighter per level; from III a dropped pack floats for 20 s), Pull Ups I–V (contents 10% lighter per level; slower, softer falls, more from III unless sneaking), Feathering I–II (the pack itself 50% lighter per level). Floating Bag and Pull Ups exclude each other; Feathering II with either at V makes the pack weigh and slow nothing. Dropped packs without Floating Bag sink in water.

- **Third playtest (3.0.a, Dec 2026):**
  - **Pack contents:** they weigh `encumbrance.packContentsReduction` (5%) less, before enchantments.
  - **Open-pack buttons:** they're gone from the inventory screen; the keys and the worn slots open packs.
  - **Off hand in other screens:** chests (and barrels), shulker boxes, dispensers and droppers, hoppers, crafting tables and furnaces show the off hand.
    - The slot is added at the end of the menu on both sides (`ContainerMenuOffHandMixin`).
    - Inventory's layout puts it above the main hand.
  - **Carts:** the Wooden Wheelbarrow, Metal Wheelbarrow and Wagon are entities with their own inventory: 1, 2 and 3 rows of 9 (`carts.*Rows`).
    - Use one to open it. Sneak-use it with an empty hand to take hold of it or let go. It's let go past `carts.letGoDistance` (8).
    - A wheelbarrow rides in front of its player. The Wagon rides behind, and a player pulling it gets Slowness II (`carts.playerPullSlowness`).
    - The Harness goes on a tamed horse, donkey or mule (saved as the vanilla entity tag `impactsinventory.harnessed`). Its rider sneak-uses the Wagon to hitch it, and it follows the horse at full speed.
    - The first four stacks inside are synced and drawn in the tray or bed. Hitting a cart drops it and what's inside.
    - Their loads aren't carried, so they never count toward encumbrance.
    - The recipes are the same with or without Crafting: planks or iron over a log wheel, a chest on a wheeled bed, and leather, iron and a lead for the Harness.
    - The 4×2 block deck the plan mentions is left for later, as the user chose.

- **Mods.md overhaul (4.0.a, Dec 2026).** The user's Mods.md replaces the earlier design where they differ; features it doesn't mention (pack enchantments, placed packs, sorting, refills) stay.
  - **Pockets:** a 2x2 grid (indexes 9 to 12). The other 31 slots are locked; first-join overflow places as many chests as it needs (sides first, then the feet).
  - **Encumbrance states** (`encumbrance.encumbered`, `overEncumbered`, `deathlyEncumbered`, each with `at`, `slowness`, `jumpHeightBlocks`, `fallDamageMultiplier`, `exhaustionMultiplier`, `canSprint`, `canSwim`): past 1, 1.5 and 2 times the capacity (25, +5 per Strength level). Defaults follow Mods.md: fall damage ×1.1/1.5/2, hunger ×1.2/1.6/2.4 (`PlayerExhaustionMixin` on `Player.causeFoodExhaustion`), jumps of 1/0.7/0.2 blocks (a jump's speed share is the square root of the height share), no sprinting or swimming from over-encumbered (you sink). Walking slows 15/35/60%.
    - "All forms of movement" is walking, jumping, sprinting and swimming; Forge's swim speed attribute isn't touched, since it lives in the Forge module.
    - **Deathly load** (`encumbrance.deathlyLoad`): 1 health a second down to 1 (half a heart), like poison. After 40 seconds deathly-encumbered on that last half heart the player dies of `impactsinventory:folded_under_pressure` ("%1$s folded under pressure"), a damage type that bypasses armor, enchantments and spawn protection.
    - **Display:** a kettlebell icon tinted by state beside the hands and in the inventory and pack screens. Its text ("Encumbered 30.0 / 25.0") shows only in creative or with the common setting `encumbrance.debugText`.
    - **Animations:** Lib 2.2.a's burden motions (`STRAIN`, `HEAVY_STRAIN`, `BUCKLE`), shown through `WorkMotions` with the source `impactsinventory:encumbrance`.
    - What other mods' containers hold now weighs something: an `Items` list on the item (bundles, Tool Belt's belts) or under `BlockEntityTag` (shulker boxes). What's worn in other Curios slots counts too (`encumbrance.otherWornCounts`, on).
  - **Bags:** Leather Sling Bag (`sling_bag`, 3), Leather and Wool Backpacks (9 and 7), Leather and Wool Duffle Bags (18 and 16), Large Backpack (27, slows walking 5%), Enderpack (`enderpack`). Only the sling bag and backpacks fit on the chest. Only wool bags take dye (`DyeablePackItem`); wool holds `packs.woolSlotsLess` (2) less and weighs less. Each bag upgrades into the next and keeps its contents; the Large Backpack takes either duffle bag. Recipes exist with and without Crafting.
    - **Old packs** keep their IDs as hidden items without recipes (`RetiredPack`) and turn into the nearest bag as soon as they're carried, worn or set down: Satchel → Sling Bag, Backpack → Leather Backpack, Frame and Explorer's Packs → Leather Duffle Bag, Expedition and Netherite Packs → Large Backpack, Ender Pack → Enderpack. Whatever the new bag can't hold goes to the player through Lib's give-or-drop; dye on leather is dropped, since leather bags don't take dye. The Netherite Pack's smithing recipe is gone.
  - **Carts:** Wooden, Copper and Iron Wheelbarrows (9, 18, 27; the iron one keeps the ID `metal_wheelbarrow`) and the Wooden Wagon (54). Right-click walks with a cart, sneak-right-click opens it, `carts.hitsToBreak` (3) sneak-attacks break it. The weight inside slows whoever moves it by `carts.slownessPerWeight` (10%) per `carts.*Strength` of weight (wood 10, copper 15, iron 20, wagon 30), at most `carts.maximumSlowness` (70%), as one movement speed modifier (`CartSlowness`), which slows a ridden mob too. The Wagon hitches to any saddled mob its rider rides (`Saddleable`); a player can still pull it by hand with `carts.playerPullSlowness` levels on top. The Harness is retired: registered, hidden, without a recipe.
  - **Keyed Chests and the Iron Punch Cutter** (`lock` package): `keyed_chest`, `netherite_keyed_chest` and `obsidian_keyed_chest` (27 slots; the last two blast-proof, the Netherite one's item fireproof). The cutter's menu takes iron and sets five pins 0 to 6; Key costs `locks.keyIronCost` (1) and Lock `locks.lockIronCost` (4: Mods.md's "4x4" read as the 2x2 plate of four ingots, the summary's reading). Pins and depths are a fixed format (changing them would break cut keys), saved as `Cuts` on the items and `LockCuts` on the chest. A cut Lock used on an unlocked chest fits it; then only a player holding the matching Key opens or breaks it, hoppers can't reach in (the chest is a vanilla `WorldlyContainer`, not a Forge capability), and sneak-using the Key takes the Lock back out. Breaking or blowing up a chest spills its contents and its Lock. Keys and Locks have no crafting recipe (the coverage test lists them).
  - **Achievements:** Mods.md's ten encumbrance achievements (the three "Mythic" ones are challenges, shown purple), and the pack ladder renamed for the new bags. Valuables are the tag `impactsinventory:valuables` (diamonds, emeralds, gold, netherite and their blocks, ancient debris); cave level is below y 50 without sky; bedrock level is within 5 blocks of the bottom of the world.
  - **Tool Belt** (gigaherz, CurseForge only): its swap uses the main hand, which is Inventory's main hand slot, so it works unchanged. The belt and its tools now count toward the carried weight. The family setup `inventory-with-toolbelt` loads `libs/ToolBelt-1.20.1-1.20.03.jar` (git-ignored) through `setup_extra_mods=local:...`.
  - **Checked by** `InventoryEncumbranceGameTests` (states, deathly load and folding, container weights), `InventoryPackGameTests`, `InventoryPackTierGameTests`, `InventoryRetiredPackGameTests`, `InventoryCartGameTests`, `InventoryKeyedChestGameTests`, `InventoryMigrationGameTests` and the cutter screen in a client.


- **Wagon deck, Carry On and the Wheelwright's Bench (4.1.a, Dec 2026):**
  - **Block deck:** the Wagon carries 8 blocks on a 4x2 deck (`cart.WagonDeck`, saved as `Deck`, with `Spot`, `State` and `BlockEntity` on each block), drawn at half size on its bed. Blocks go on and come off only in the player's arms, through Carry On: right-clicking the Wagon while carrying a block sets it on the spot you aim at, or the first free one, and a plain attack with both hands empty lifts the aimed (or last) block off into your arms, with whatever is stored in it. With something in your hands you're told to empty them. A held block item does nothing.
    - Only solid, single-piece blocks with an item ride: no beds, doors or other two-part blocks, nothing unbreakable, and nothing in `#impactsinventory:wagon_deck_refuses` (budding amethyst, spawners). A double chest's half rides as a single chest, and nothing rides waterlogged.
    - `carts.deckEnabled` (SERVER, on) turns loading off. Blocks already on a deck stay and still weigh their share.
    - Breaking the Wagon drops its deck blocks as items, contents included (under vanilla's `BlockEntityTag`, so placing one restores them).
  - **Weight:** a deck block weighs its item plus everything stored in it, through `PackWeights.weightOf`. A cart's load now counts nested containers too: a shulker box, a bundle, or a chest item holding items.
  - **Carry On is required** (Tschipp's, Modrinth `carry-on` 2.1.2.7; decided by the user, Dec 2026, so Inventory uses its lifting and carrying for all of its block handling):
    - `mod_requires_modrinth=carry-on:2.1.2.7`, so every run and family setup with Inventory loads it, and `mods.toml` makes `carryon` mandatory (`[2.1,)`).
    - Its code is in `forge/carryon` (`CarryOnCarriedBlocks`), registered during mod construction behind `carry.CarriedBlockBackend` in `common`, so `common` still compiles against vanilla alone.
    - A carried block weighs on its carrier like a block item with its contents.
    - Carts are in `#carryon:entity_blacklist`, so they can't be picked up.
    - A locked Keyed Chest can't be broken, or lifted with Carry On (which posts a break event first), by anyone without its Key (`InventoryForgeEvents.onBreakBlock`).
  - **Wheelwright's Bench** (`wheelwright` package; block and item `wheelwrights_bench`):
    - A 3x3 grid with its own recipe type, `impactsinventory:wheelwright`: a shaped recipe that crafting tables never see and the recipe book leaves out. JEI has its own page for it, with a recipe transfer.
    - The bench's own result slot takes each ingredient's remainder from the bench's recipe. Vanilla's result slot would look up crafting-table recipes for remainders, and these aren't crafting-table recipes.
    - Its screen uses Inventory's pockets-and-hands layout, like the punch cutter's.
    - It's crafted with an axe that stays in the grid (Lib's tool crafting): a crafting table, logs, planks and iron, or with Crafting installed, fence posts, wooden panels, an iron rod and rivets.
  - **Wheels:** `wooden_wheel`, `copper_rimmed_wheel` and `iron_rimmed_wheel`. The rimmed ones are named apart from Crafting's `iron_wheel`, a minecart part.
  - **Cart recipes move to the bench.** Each wheelbarrow rolls on its tier's wheel, and the Wagon stands on four iron-rimmed wheels with an iron axle. Each recipe has a version from vanilla materials and one from Crafting's parts (`_with_impactscrafting`). The copper wheel and wheelbarrow are the same either way.
  - **Harder lock recipes:**
    - Keyed Chest: a chest with 4 iron ingots and 4 nuggets, or with Crafting, plates, rivets and an iron hinge.
    - Netherite Keyed Chest: smithed (netherite upgrade template, ingot).
    - Obsidian Keyed Chest: 8 obsidian around the chest.
    - Iron Punch Cutter: a piston press with iron over smooth stone, or with Crafting, iron rods, plates and an iron chisel.
  - Recipes written through Lib's `ForeignRecipeBuilder` have no recipe-book unlock advancement. The bench's recipes aren't in the recipe book anyway, and JEI shows them all.
  - **Checked by** `InventoryWagonDeckGameTests` (what rides, a carried chest's weight on the player and the wagon, held items staying in hand, lifting off with empty hands, a full deck, the broken wagon's drops and their contents, locked chests) and `InventoryWheelwrightGameTests` (bench-only recipes on wheels, using up ingredients, giving back the grid).
- **Fourth playtest (4.2.a, Dec 2026, `docs/plans/playtest-4.md`):**
  - **Spinning wheels.** Each wheel is its own model part (`CartModels.WHEEL_PARTS`) and turns by the distance rolled over its radius (3 px for wheelbarrows, 5 px for the Wagon), on the client only.
  - **Built in place.** The Wheelwright's Bench now makes `<cart>_body` items with no wheels. A placed body opens like the cart but can't be held until every wheel is fitted: right-click it with its wheel (Wooden, Copper-Rimmed or Iron-Rimmed; the Wagon takes four). Wheel count syncs and saves as NBT `Wheels`; carts saved before this have every wheel. Breaking an unfinished cart drops its body and the fitted wheels; a finished one drops its cart item. The finished carts have no recipe (listed as made by hand).
  - **Carts can be hit and broken** (bug 4): plain hits count (`isAttackable`); on the Wagon a non-sneak hit takes a deck block off first.
  - **Wheelbarrow jitter** (bug 1): while pulled, the client ignores the server's position lerp, and the yaw turns at up to 18° per tick. **Wagon stuck to the back** (bug 2): the Wagon trails on a rope behind the puller (turning at 10° per tick toward them), so the player can turn around to face it and let go.
  - **Carry On** (bug 3): Inventory handles `EntityInteract` on carts at HIGHEST priority and cancels it, so Carry On never picks a cart up and the whole cart opens.
  - **Chests.** Keyed chests are vanilla `ChestBlock`s with retextured models (`MaterialChestBlock`, Forge `ChestRenderer.getMaterial`), so they open their lids and join into double chests. One lock on a double chest locks both halves (the partner is saved with `LockShared`). New chests: Stone and Iron Keyed Chests, and plain Stone, Iron, Obsidian and Netherite Chests (27 slots each, all join). Locked keyed chests take `locks.breakTimeMultiplier` (2.5) times as long to break (unbreakable while guarded, as before). Plain Obsidian and Netherite Chests are blast-proof; Netherite's item survives fire. Recipes: 8 of the material around a vanilla chest, Netherite by smithing the Obsidian Chest; each keyed chest is its plain chest with the lock parts. Hoppers can't reach a locked chest (a Forge mixin on `ChestBlockEntity.getCapability`, and `WorldlyContainerHolder` for vanilla hoppers, because `CompoundContainer` doesn't pass on `canTakeItem`).
  - **Leather-Lined Chest and Barrel:** 54 slots, food and drinks only (edible items or `#impactsinventory:lined_storage_accepts`, which lists bottles, buckets and Vitality's and Thirst Was Taken's drink containers as optional entries). The lined chest never joins.
  - **Elytra and weight:** while gliding, each point of weight over the limit adds `encumbrance.elytraGravityPerExcessWeight` (0.002) blocks per tick of downward speed.
  - **Keys 1-4** swap the main hand with that pocket after `hotbar.pocketSwapTicks` (8 ticks, at most 19, so always under a second); the hand dips as the swap starts (`PocketSwapMessage`, network protocol 5). Keys 5-9 do nothing.
  - **Punch Cutter levels:** cutting costs `locks.keyLevelCost` (2) per Key and `locks.lockLevelCost` (8) per Lock, free in creative; the cut buttons show the cost. A new pattern slot copies a cut Key's or Lock's cuts into the pins, so a matching lock can be cut from a key (bug 9: after one cut the next Key or Lock could not be fitted).
  - **Bug fixes:** creative pack screen text overlap (the weight shows as an icon with hover text when it would overlap, bug 5); no sleeping while too heavy (bug 7, `Encumbrance.isTooHeavyToSleep`); the Key's item model is `item/handheld` with a diagonal texture (bug 8). Carried Carry On blocks already count toward weight (`CarriedWeight`, bug 6), checked again.
  - **Checked by** `InventoryChestGameTests`, the new tests in `InventoryCartGameTests`, `InventoryEncumbranceGameTests` (glide and sleep), `InventoryHotbarGameTests` (pocket swap) and the keyed chest tests (level costs, copying a key into a lock). Screenshots: `docs/screenshots/playtest4-chests.png`, `playtest4-wheels.png`.
- **Released-jar crash fix (4.2.c, Dec 2026):** the game crashed (`NoSuchMethodError: PackItem.getColor`) whenever a bag's icon or worn bag was drawn. Reobfuscation renamed `PackItem.getColor` to the SRG name of `DyeableLeatherItem.getColor`, because the wool bags' `DyeablePackItem` inherits it for that interface, but left the calls through `PackItem` under the readable name. Development runs and GameTests don't reobfuscate, so only the built jar broke. `PackItem.displayColor` is now the bag's color, and `DyeablePackItem` overrides the interface's `getColor` itself to return it.
- **Review fixes (4.2.d, Dec 2026):**
  - **Placed packs and Carry On.** A placed pack is in `#carryon:block_blacklist` (`forge/src/main/resources/data/carryon/tags/blocks/block_blacklist.json`), so the empty-handed sneak-right-click picks it up as a pack again instead of Carry On lifting it as a block (Carry On's block handler runs before Inventory's).
  - **Other mods' containers weigh what's inside, wherever they save it.** `ContainedItems` finds every saved item stack anywhere in an item's NBT, not only under `Items` and `BlockEntityTag`, so Traveler's Backpack's `Inventory`, loaded crossbow arrows and other mods' item handlers count. Containers that keep their contents outside the item (Sophisticated Backpacks keeps them in world data) weigh a flat amount on top of their own: the new SERVER setting `encumbrance.sealedContainerWeights` (`item_id=weight`; defaults 4 to 18 for Sophisticated Backpacks' six backpacks).
  - **Weighing reads NBT once.** Reading stacks out of NBT (where Forge gathers capabilities for each stack) was the costly part of working out the carried weight, which runs several times a tick per player on both sides. `ParsedContents` remembers the stacks read from each distinct tag (at most 512), for bags and other containers alike; weights are still worked out live from them, so new weight tables and config apply at once, and a changed tag is read again.
  - **Checked by** `InventoryEncumbranceGameTests.otherModsContainersWeighWhatsInside` (a mod's own key, reading again from the cache, a sealed container's weight).
