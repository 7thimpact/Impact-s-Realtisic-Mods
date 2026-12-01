# Plan: third playtest notes (Dec 2026)

Status: **direction decided, waiting for the user's review of the plan.** Order: Plan → Review Plan → Code → Finish.

## 0. Direction first (the user's note)

The user suggests making the mods add-ons to mods that already do the heavy work:

- **Vitality:** an add-on to Cold Sweat, Thin Air (with Thin Air Create) and Thirst Was Taken (1 and/or 2).
- **Crafting:** an add-on to Salty's Realistic Forging.
- **Food:** an add-on to Crafting.

This decides most of the plan below.

**If Vitality becomes an add-on:**
- Its own temperature, thirst and air systems are removed: the body temperature, ambient model, thirst bar and air bubbles.
- What stays is its content, wired into those mods:
  - Clothing and linings go into Cold Sweat's insulation.
  - The water grades, containers and Water Filter work through Thirst Was Taken's purity.
  - Masks, tanks and the pressure gauge go through Thin Air's air.
- Several bugs below (the temperature gauge, the cloud icon, Respirator air) then belong to the removed systems or turn into integration work.
- The 2.0.a handover already proves these mods load together.

**If Food becomes an add-on to Crafting:**
- Crafting becomes a required dependency of Food.
- The "works without Crafting" recipes in Food go away.

The questions to the user (asked with this plan) pick between:
- **(A)** Keep standalone mods and fix everything below.
- **(B)** Pivot to add-ons first, then do the parts below that still apply.

**Decided by the user (Dec 2026):**
- **(B):** pivot to add-ons, released as 3.0.a.
- **Thirst:** support either Thirst Was Taken (`thirst`) or Thirst Was Taken 2 (`thirstwastaken2`), whichever is installed.
- **Wagons:** their own inventory first; the 4×2 block deck later.

**Pivot work, done before the changes below:**
- **P1 Vitality requirements:** Cold Sweat, Thin Air and one Thirst Was Taken become required. Remove the body temperature, ambient model, thirst need, air bubbles and their HUD, effects, gestures and config. Drop the handover switches, since there's nothing left to hand over. Keep:
  - Clothing, linings and the Sewing Table, through Cold Sweat insulation data.
  - Water grades, containers, the Rain Barrel, Water Filter and Copper Still, giving water with Thirst Was Taken's purity on the items.
  - Masks, tanks, the Air Compressor and the new Pressure Gauge. Masks and tanks supply air in Thin Air's bad air, through its API or events, after a read of its jar (reference only).
  - The thermometer reads Cold Sweat's temperature.
- **P2 Crafting:** already requires SRF; add the tong integration (#3).
- **P3 Food:** requires Crafting. Remove Food's without-Crafting recipes and recipe coverage, and update the family setups (food-alone and food-and-vitality become setups with Crafting).
- **P4 Setups:** `vitality-*` setups load Cold Sweat, Thin Air (Puzzles Lib) and Thirst Was Taken from Modrinth's Maven. A second setup runs with Thirst Was Taken 2.
- **P5 Removed with the pivot:**
  - B1 (cloud icon) and #5 (temperature gauge size) go with Vitality's HUD.
  - B7 (bottles freezing) becomes Lib's item temperature plus Thirst Was Taken's drinks.
  - B8 (Respirator air) is redone on Thin Air.

## 1. Changes

| # | Change | Where | Notes |
| --- | --- | --- | --- |
| 1 | Packs reduce their contents' encumbrance by 5% by default | Inventory | New config `encumbrance.packContentsReduction` (0.05); enchantments stack on top |
| 2 | Drop "Made from:" everywhere | Crafting | Keep only "Next step" behind Shift |
| 3 | SRF tongs hold hot items. Gloves stop protecting from heat and give a small Haste and a lower chance of hand damage from physical work | Crafting + Lib | Look up SRF's tong items by ID (reference only, no SRF code); Lib's hot-item burn checks the other hand for `#impactslib:tongs`. Gloves: a small haste-like mining speed boost while worn (attribute modifier), and halved splinter/thorn chance instead of full protection (config) |
| 4 | Pressure Gauge charm: tank PSI in the HUD | Vitality | Curios charm slot or carried; a small dial under the air row |
| 5 | Temperature gauge too big in the middle, overlaps UI | Vitality | Smaller, moved off the centre line; screenshot with every HUD piece showing |
| 6 | Grinding stick on a glass bowl: shatters, hurts, achievement "Rock go Glass, Glass go Kaboom", death message "%1$s found out why glass is glass" | Food / Lib | Glass Bowl in the grinder bowl slot plus a stick blow: glass sound and particles, damage (config), achievement, damage type |
| 7 | "What Food can make of it" too long: a short "where to go next" | Food | One line per item ("Grind it into flour", "Cut it with a knife") |
| 8 | Less over-explaining everywhere | All | Pass over every tooltip, hint and JEI page: "Cooks faster" instead of "cooks in half the time", "Hot enough to boil water" alone. Keep facts, drop mechanics |
| 9 | Weights built up from base forms (a gold block = 9 ingots = 81 nuggets) | Lib | Weights flow from the smallest form up (nuggets, then ingots, then blocks) so storage blocks weigh their full contents. Raw ores and blocks get realistic per-item weights; check gold, iron and copper blocks are heavy |
| 10 | Wheelbarrows (wooden, metal) showing their contents | Inventory | A placeable entity with a small inventory (wooden 9 slots, metal 18, config); pushed by the player at walking pace; contents drawn in the tray. Its weight doesn't count against encumbrance while pushed |
| 11 | Wagons and a harness | Inventory | A wagon entity with its own inventory (27 slots) to start. The 4×2 block deck needs block-on-entity rendering and collision; offered as a later step. A Harness on a horse lets it pull a wagon at near full speed; a player pulls one slowly; it rests on its own when let go |
| 12 | Biome heat | — | **Already in:** Ambient = `biomeBase` + `biomeScale` × the biome's vanilla temperature, with per-biome overrides (`temperature.biomeOverrides`). No change, just answered. |

## 2. Bugs

| # | Bug | Likely cause, to confirm | Fix |
| --- | --- | --- | --- |
| B1 | Cloud icon by the hotbar, off-centre | Vitality's air-quality icon draws even in good-air situations it shouldn't, at the bubble row's 11th spot | Show only in bad air, aligned with the bubble row; or drop it if Thin Air takes over |
| B2 | Can't add iron ingots to the bucket mold | The mold fills in a crafting grid, not by clicking; the hint was removed with the tooltip trim | Make clicking work (the mold in the main hand, ingots in the off hand, hold use) and keep a short hint |
| B3 | No damage holding hot Crafting items | The burn only checks the off hand and only items with a Lib temperature; Crafting's hot items (the molten mold, hot ingots) have their own hot state, not a Lib temperature | Give Crafting's hot items a Lib temperature, and burn in either hand unless tongs (#3) are held |
| B4 | Off hand missing from chest screens | Inventory's container-screen layout doesn't add the off-hand slot | Add the off-hand slot to container screens |
| B5 | Pack inventory buttons unneeded | — | Remove them (packs open with their key and from the worn slot) |
| B6 | Food spoils the same at 13°F and 90°F in chests | Items in containers age only when the chest is opened, and the chest's temperature is read then; it may read the air, not the coolant-made temperature, or never catch up while open | Reproduce with a GameTest at both temperatures; fix the catch-up |
| B7 | Water bottles don't freeze in the cold | Only bowls of water freeze; Vitality's bottles only take a temperature | Bottles freeze (Frozen mark) when their temperature reads Freezing, and thaw back |
| B8 | Respirator without filter + Air Tank gives no air in lava or magma smoke | The tank only supplies air with a filter fitted, or the smoky-air path skips the tank | A worn mask plus tank air always supplies air, in any bad air |

## 3. Finish

- Everything builds; every mod's GameTests and every family setup pass.
- Screenshots of the HUD (gauge size, pressure gauge, no cloud), the wheelbarrow and the wagon.
- Versions:
  - Inventory, Crafting, Food and Vitality get a new release: 3.0.a under (B), 2.1.a under (A).
  - Lib gets 2.1.a.
- Multiplayer playtest is later (the user's note).
