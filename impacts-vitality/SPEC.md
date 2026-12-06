# Impact's Realistic Vitality — Mod Spec

Nov 14, 2026 · @Supa

## Overview

> **3.0 add-on pivot (third playtest, Dec 2026, decided by the user).** Vitality is now an add-on to **Cold Sweat**, **Thin Air** and **Thirst Was Taken or Thirst Was Taken 2** (edition 2 when both are installed). Those mods own temperature, air and thirst. Everything below that those mods already do is gone. The rest of this spec describes 2.0 and stays as history; where it disagrees with this box, this box wins. See "3.0: add-on to Cold Sweat, Thin Air and Thirst Was Taken 2" under Implementation changes for the details.
>
> - **Kept:** the water grades (since 3.3.a, the thirst mod's own five, made worse by the ground; see "3.3.a" under Implementation changes), the Wooden Cup, Tidebound Canteen, Hydration Pack and Rain Barrel, drinking from Crafting's Wooden Bucket, the Cloth Mask and Rebreathers, Air Tanks, the Shulker Air Tank, the loose Air Tank, the Air Compressor, the Hand Air Pump, Bottled Air, and the Straw Hat.
> - **New:** the Pressure Gauge.
> - **Told to Lib:** the Hydration Pack's sip, and shivering or wiping the brow from Cold Sweat's body temperature, as work motions.
> - **Removed:** body and ambient temperature, the thirst bar, air bubbles and air quality, the health cap, the dry-food rule, sipping, Parched, Vitality's own gesture system, the handovers, every HUD piece but the Pressure Gauge, the Sewing Table, linings, Fur and Linen clothing, the Thermometer, the Waterskin, Canteen and Insulated Flask, the Water Filter and Copper Still, the Charcoal Filter, the Respirator and the Air Bladder.

Impact's Realistic Vitality (IRV) adds three survival needs on top of health and hunger: **thirst**, **temperature** and **air**. They feed into each other: heat makes you thirsty, thirst and hunger together decide how far you can heal, and the Nether is both hot and smoky.

**Target platform**

- Minecraft 1.20.1, Forge (Java 17), like the other Impact mods.
- Mod ID: `impactsvitality`, package `com.impact.realisticvitality`. Display name: Impact's Realistic Vitality.
- **Requires Impact's Lib** (`impactslib`) as a separate download.
- **Optional:** [Impact's Realistic Crafting](https://claude.ai/artifact/SaBQus4NifLnCSbvWYGWWL) (IRC), [Impact's Realistic Food](https://claude.ai/artifact/H85Ku1ujPuD8QUSVhTsUAF) (IRF), [Impact's Realistic Inventory](https://claude.ai/artifact/Euz9kvYYXiDVHnaD9xRjkB) (IRI), JEI, and Salty's Realistic Forging (SRF). None of them is needed, and IRV never imports their classes.

**Inspirations** (ideas only; no code or assets are copied):

- **Thirst:** *Thirst Was Taken 2*. A thirst bar that works like hunger, water that has to be cleaned before drinking, and drinks that hydrate.
- **Air:** *Thin Air*. Air gets harder to breathe up high, deep down, and in the Nether and End, with breathing gear to cope.
- **Temperature:** *Cold Sweat*. A world temperature from biome, height, time and nearby blocks, and a body temperature that drifts toward it, slowed by clothing.

**Goals**

1. Each need is simple to read on the HUD and works like hunger: a bar or gauge, clear thresholds, and clear effects.
2. The needs connect: heat drains water, thirst limits healing, extreme places stack several needs at once.
3. Every need has an answer you can build or craft, and the answers use the other Impact mods' items when they're installed.

**Non-goals**

- **No air circulation.** Air depends only on height, dimension and nearby lava. A furnace, fire or campfire in a house never makes it hard to breathe.
- No diseases or wounds. No body-part damage. No seasons (temperature uses biome, time and weather only).

## Thirst

Thirst works like hunger: a bar of 20 points (10 droplets) with a hidden **Hydration** value that works like saturation and drains first.

**What drains it**

- The same actions that drain hunger (sprinting, jumping, attacking, mining, taking damage) add thirst exhaustion at the same rates. There's also a small constant drain: 1 point every 5 minutes at rest.
- **Heat:** Hot body temperature multiplies thirst drain by 1.5, and Very Hot by 2 (see Temperature).
- Unclean water can make you **Parched**, a new effect that drains thirst like the Hunger effect drains food.

**Low and empty**

- At 6 points (3 droplets) or less, you can't sprint, just like low hunger.
- At 0, you take dehydration damage on vanilla's starvation rules: down to 10 health on Easy, 1 on Normal, and death on Hard.

**Health cap: hunger and thirst share healing**

Natural regeneration depends on **both** bars. The fuller bar has to be at 18 or more (9 icons) for any regeneration, as vanilla requires of hunger. Then the emptier bar decides how far your health can fill:

| Fuller bar | Emptier bar | Health regenerates up to |
| --- | --- | --- |
| 18–20 | 18–20 | Full (20 health) |
| 18–20 | 7–17 | Three-quarters (15 health) |
| 18–20 | 0–6 (3 icons or fewer) | Half (10 health) |
| Below 18 | Any | No natural regeneration |

For example: 3 bars of hunger (6) with full water heals you to half. Full hunger with empty water also heals to half. Full on both heals to full. The limits are fractions of max health, so they scale with mods that change max health.

- Regeneration only stops at the limit. It never takes away health you already have.
- Vanilla's fast regeneration (from saturation) only happens when both bars are full and both saturation and Hydration are above 0. The exhaustion it costs is split evenly between hunger and thirst.
- **Only natural regeneration is limited.** Potions, golden apples, beacons, Regeneration and other healing work as in vanilla.

**Water and drinks**

| Drink | Thirst | Hydration | Notes |
| --- | --- | --- | --- |
| Unclean Water (any bottle filled from a river, lake, rain or cauldron) | 4 | 1 | 30% chance of Parched for 30 seconds |
| Salt Water (filled from an ocean or beach biome) | −2 | 0 | Makes thirst worse. Boil it to get Purified Water |
| Purified Water | 6 | 4 | Unclean or salt water, boiled or smelted (below) |
| Cold Water | 6 | 4 | Purified Water + ice. Also cools you (see Temperature) |
| Milk | 6 | 3 | Clears Parched, as it clears all effects |
| Any potion | 3 | 1 |  |
| Honey bottle | 2 | 0 |  |
| Bowl soups and stews | 4 | 2 | Also warm you |
| Melon slice | 2 | 1 | Also cools you |
| Sweet berries, glow berries, apples, carrots, beetroot | 1 | 0 |  |
| Dry foods (bread, cookies, dried kelp; with IRF, every dried food) | −1 | 0 | Can't be eaten while Hot (see Temperature) |

- **Purifying water:** smelt any water bottle in a furnace, smoker or campfire to get Purified Water. With IRF installed, a glass bottle filled from a boiling cauldron, campfire bucket or stone-boiling pot gives Purified Water: IRV asks Lib's `isBoiling`, which IRF answers.
- **Drinking from a source:** sneak-right-click water with an empty main hand to take a sip: 1 point of thirst, and the Unclean Water Parched chance.
- **Bottles pick up their purity.** Every bottle of water picks up its purity when filled (separate items: unclean\_water, salt\_water, purified\_water, cold\_water). IRV handles the glass bottle on water blocks itself and replaces the glass-bottle entry in vanilla's `CauldronInteraction.WATER` map, so filling never gives a vanilla water bottle.
- **Nothing that needs a water bottle breaks.** Purified Water brews like a water bottle: IRV registers Forge brewing recipes (`IBrewingRecipe`) for every vanilla brew that starts from one (Awkward, Mundane and Thick Potions, and splash and lingering water bottles). Any IRV water turns dirt into mud and pours into a cauldron like a water bottle. IRV adds its water items to Lib's `#impactslib:water_bottles`, so recipes using Lib's `impactslib:water_bottle` ingredient (like IRF's Dough) accept them. A vanilla water bottle from anywhere else (a villager, a loot chest, creative) still works, and drinks as Unclean Water.

**Water gear by stage.** There's something new for water at each of five stages, from a wooden cup to a canteen that refills itself. With IRC, iron and copper items need the Makeshift Stone Table, and gold and diamond items need the Crafting Table.

| Stage | Item | What it does | Recipe (alone) | Recipe (with IRC) |
| --- | --- | --- | --- | --- |
| 1. Early | Sipping by hand | Sneak-right-click water with an empty hand: 1 thirst, unclean | — | — |
| 1. Early | Wooden Cup | Holds 1 drink. Set a filled cup on a campfire to purify it (300 ticks) | Bowl + stick | Bowl + Trimmed Stick |
| 2. Mid-early | Waterskin | Holds 3 drinks | 3 leather + string | 2 Leather Panels + Twine + (Bone Needle) |
| 2. Mid-early | Rain Barrel (block) | Collects clean rainwater under open sky: 1 drink per minute of rain, up to 16. Fill cups, bottles and containers from it | Barrel + 3 planks | Wooden Bucket + 2 Wooden Panels (the funnel) |
| 2. Mid-early | Smelting bottles | Smelt any water bottle into Purified Water (needs glass bottles) | — | — |
| 3. Mid | Canteen | Holds 5 drinks | 3 iron ingots + leather | 3 Iron Plates + Leather Strip + Iron Rivets |
| 3. Mid | Water Filter (block) | Pour in unclean or salt water (a bucket is 4 drinks). It drips out purified water, 1 drink every 30 seconds. Uses Charcoal Filters, the same item the Respirator takes | Barrel + Charcoal Filter + iron bars | Wooden Bucket + Charcoal Filter + Iron Bars |
| 4. Mid-late | Insulated Flask | Holds 8 drinks, and drinks keep their temperature effect: Cold Water stays cooling and soups stay warming | Canteen + 2 gold ingots + 2 wool | Canteen + 2 gold ingots + Wool Lining material (2 wool) + Twine + (Bone Needle) |
| 4. Mid-late | Copper Still (block) | Automatic: with a heat source under it, turns water from hoppers or buckets into purified water, 1 bucket per minute. Outputs to hoppers | Cauldron + 4 copper ingots + glass | Cauldron + 4 copper ingots + glass |
| 5. Late | Tidebound Canteen | Holds 8 drinks that refill themselves with purified water: 1 every 20 seconds, or every 5 seconds in rain or water | Canteen + Heart of the Sea + 4 prismarine shards | Same |
| 5. Late | Hydration Pack | Holds 24 drinks, and a keybind (default V) lets you sip without holding it. Worn in the back slot when Lib reports one (IRI installed), otherwise in the chest slot | Canteen + 5 leather + 2 diamonds | Canteen + 4 Leather Panels + 2 diamonds + Twine + (Bone Needle) |

**With IRC, you can drink from a Water-filled Wooden Bucket** (`impactscrafting:wooden_water_bucket`): hold use while aiming at the air. A full bucket holds 4 drinks, counted in IRV's own `impactsvitality:drinks` tag, and drinking doesn't cost bucket uses. Its purity comes from Lib's water-filled event: when IRC fills the bucket, or IRF hands it back from a stone-boiling pot, IRV stamps `impactsvitality:purity` (purified if it boiled, salt in ocean and beach biomes, otherwise unclean). After the last drink, or when you pour it over yourself to cool off (sneak + use at the air), IRV swaps it for IRC's empty `impactscrafting:wooden_bucket`, found by registry ID, keeping only its uses tag.

Containers remember their water's purity. Filling one with a different purity mixes down to the worst (one sip of salt water spoils a canteen). Rain Barrel water counts as purified. Sneak-use a container to pour it over yourself and cool off (see Temperature).

## Temperature

There are two temperatures. **Ambient** is how hot or cold the world is where you stand, shown in °F (config `display.units`, °F or °C). **Body temperature** runs from −100 to +100, with 0 as comfortable. It drifts toward what the ambient temperature calls for, and clothing slows the drift and widens your comfort range.

**Ambient temperature** (all values configurable)

| Factor | Effect |
| --- | --- |
| Biome | Base = 30 + 40 × the biome's vanilla temperature. Plains (0.8) is 62°F, desert (2.0) 110°F, snowy plains (0.0) 30°F |
| Dimension | Nether +40°F on top of its biomes. End is a flat 20°F |
| Height | Above Y 100, −1°F per 4 blocks. Underground (no sky above, below Y 50), it drifts toward a steady 55°F; below Y 0, it rises toward 75°F |
| Time of day | Night −15°F; in deserts and badlands −35°F, so desert nights get cold |
| Weather | Rain −10°F, snow −15°F (only with open sky above) |
| Sun | +10°F at midday under open sky |
| Nearby heat (within 5 blocks; Lib's `#impactslib:heat_sources`) | Lava +25, fire or lit campfire +15, lit furnace, smoker or blast furnace +10, magma block +8. Closer counts more; the total from blocks is capped at +40 |
| Nearby cold (within 5 blocks; Lib's new `#impactslib:cold_sources`) | Blue ice −20, packed ice −15, ice −10, powder snow −10, snow block −5. Capped at −40 |
| Water | Standing in water counts as 20°F colder, and leaves you **Wet** for 30 seconds afterward (also from rain or pouring water on yourself) |
| Shelter | No sky above you removes the sun, rain and snow effects |

**Body temperature**

- The comfortable ambient range is 50–80°F. Inside it, body temperature drifts back to 0. Outside it, body temperature drifts toward ±100, faster the further outside you are (about 1 point per second per 10°F beyond the range).
- **Insulation** widens the comfortable range: each point of warmth lowers the cold edge by 3°F, and each point of cooling raises the hot edge by 3°F.
- Being Wet cools you, and drinking Cold Water or eating a melon slice drops body temperature by 15 right away. A bowl of soup or stew raises it by 15.

| State | Body temperature | Effects |
| --- | --- | --- |
| Freezing | ≤ −100 | 1 freezing damage every 3 seconds, the frost screen overlay from powder snow, Slowness II |
| Very Cold | −100 to −75 | Slowness II, can't sprint |
| Cold | −75 to −50 | Slowness I, mining 15% slower |
| Chilly | −50 to −25 | No effect, just a warning on the gauge |
| Comfortable | −25 to +25 | None |
| Warm | +25 to +50 | No effect, just a warning on the gauge |
| Hot | +50 to +75 | Thirst drains 1.5×. **You can't eat dry foods** |
| Very Hot | +75 to +100 | Thirst drains 2×, Weakness I, still no dry foods |
| Overheating | ≥ +100 | 1 heat damage every 3 seconds, Nausea, still no dry foods |

**Too hot for dry food:** while Hot or worse, right-clicking a food in `#impactsvitality:dry_foods` does nothing, and the action bar says "Too hot to eat anything dry." Without IRF the tag holds bread, cookies and dried kelp. With IRF it also holds every dried food (jerky, Dry Bread, crisps, chips), Dough Buns and Flatbread: the tag includes `#impactsfood:dried_foods` and those two IRF items as `"required": false` entries, so it loads fine without IRF.

**Insulation**

| Source | Warmth | Cooling |
| --- | --- | --- |
| Leather armor | 2 per piece (chestplate 3) | 0 |
| Iron armor | −1 per piece | −1 per piece. Metal conducts, so it makes both heat and cold worse |
| Gold, diamond and netherite armor | 0 | 0 |
| Chainmail armor | 0 | 1 per piece (it breathes) |
| Wool Lining (for cold) | +2 | 0 |
| Fur Lining (rabbit hide, for bitter cold) | +3 | 0 |
| Leather Lining (for heat) | 0 | +2 |
| Straw Hat (helmet) | 0 | +4, but only in the sun |
| Wet | 0 | +6 |

Negative insulation narrows the comfortable range: a full set of iron armor (−4 each way) moves the cold edge up to 62°F and the hot edge down to 68°F. With SRF installed, its iron armor counts as iron.

- **Linings** are sewn into any armor piece, and there are two ways to do it:
  - **With IRC:** in any crafting grid, armor piece + lining material + Twine + (Bone Needle). This is IRV's own recipe type, `impactsvitality:armor_lining`, gated by `forge:mod_loaded impactscrafting`. The result is a copy of the armor piece with all its NBT (damage, enchantments, trims, name) plus the lining. The needle stays in the grid and takes 1 damage through Lib's `ToolCrafting.damageTools`, as with all IRC sewing.
  - **Without IRC:** at an anvil, with the armor piece in the left slot and the lining material in the right, for 1 XP level. IRV handles this in `AnvilUpdateEvent`, which also copies the armor's NBT.
  - Lining materials: 3 wool (Wool Lining), 4 rabbit hide (Fur Lining), or 3 leather (Leather Lining).
- The lining is stored as NBT on the armor (`impactsvitality:lining`) and shown in its tooltip. One lining per piece; a new lining replaces the old one, and the old material isn't returned.
- Straw Hat: 5 wheat in a helmet shape. With IRC: 5 wheat + Twine.
- Armor materials are read from tags (`#impactsvitality:warm_armor`, `#impactsvitality:cooling_armor`, `#impactsvitality:conductive_armor`), so modded armor can be added. conductive\_armor holds iron armor by default.

**Thermometer:** glass + iron ingot + redstone (with IRC: glass + Iron Plate + redstone, at the Makeshift Stone Table). Held in either hand or carried in your inventory, it adds the ambient temperature readout to the HUD.

## Air

Air is only a problem in four kinds of places: very high up, very deep down, the Nether and End, and right next to lava. Everywhere else it's fine. **There's no air circulation.** Air quality comes only from your height, your dimension and nearby lava, so a furnace, fire, campfire or torch in a sealed house never affects breathing.

**Air quality**

| Where | Quality | Air bubbles lost |
| --- | --- | --- |
| Overworld, Y −40 to 160 | Good | None; bubbles refill at vanilla's rate |
| Overworld, Y 160 to 220 | Thin | 1 bubble every 6 seconds (empty in about 1 minute) |
| Overworld, above Y 220 | Very Thin | 1 bubble every 3 seconds |
| Overworld, below Y −40 | Thin (stale deep air) | 1 bubble every 6 seconds |
| The End | Thin | 1 bubble every 6 seconds |
| The Nether | Smoky | 1 bubble every 4 seconds |
| Within 3 blocks of lava (any dimension) | Smoky | 1 bubble every 4 seconds |
| Right next to lava (within 1 block) | Very Smoky | 1 bubble every 2 seconds |

- It reuses vanilla's air supply and bubble row, so it shows above the hunger bar as it does underwater. Being underwater still uses vanilla rules.
- When the bubbles run out, you take 2 damage every 2 seconds, like drowning. The damage types are `impactsvitality:thin_air` and `impactsvitality:fumes`, with their own death messages ("... ran out of air on the mountaintop", "... choked on lava fumes").
- Lava means lava blocks (source or flowing) and lava cauldrons. Fire, magma blocks and campfires don't make fumes.
- **Water Breathing** and **Conduit Power** protect against bad air too (config `air.waterBreathingProtects`, default true). **Respiration** slows bubble loss by a third per level.
- Heights are configurable, and other dimensions can be given a quality through a datapack file (`data/impactsvitality/air_quality/<dimension>.json`).

**Breathing gear by stage.** Each stage has an answer for thin air and one for smoke. With IRC, iron and copper items need the Makeshift Stone Table, and gold, diamond and shulker items need the Crafting Table.

| Stage | Item | What it does | Recipe (alone) | Recipe (with IRC) |
| --- | --- | --- | --- | --- |
| 1. Early | Cloth Mask (helmet slot) | Use it on water to dampen it. A damp mask halves smoky air loss for 2 minutes, then dries out | 2 wool + string | 2 wool + Twine + (Bone Needle) |
| 1. Early | Air Bladder | Fill it by using it in Good air. In Thin air, use it to get back 4 bubbles. 3 uses per fill | Leather + string | Leather Panel + Twine |
| 2. Mid-early | Bottled Air | Use a glass bottle in Good air to bottle it (not in the Nether, the End or Thin air). Drinking it gives back 5 bubbles. Stacks to 16 | Glass bottle | Glass bottle |
| 2. Mid-early | Respirator (helmet slot) + Charcoal Filter | With a filter, Smoky and Very Smoky air count as Good. A filter lasts 10 minutes of smoky air | Respirator: 2 leather + glass pane + string. Filter: charcoal + wool + string | Respirator: Leather Panel + glass pane + Twine + (Bone Needle). Filter: charcoal + wool + Leather Strip |
| 3. Mid | Air Tank | Carried anywhere in your inventory with a Respirator on: supplies air in Thin air for 3 minutes before your bubbles start dropping. Refills by itself in Good air (full in 6 minutes, starting 10 seconds after its last breath) | 5 iron ingots + glass | 4 Iron Plates + Iron Hinge (the valve) + Iron Rivets → loose tank, then hammer |
| 4. Mid-late | Rebreather (helmet slot) | Respirator upgrade: filters last twice as long, any Air Tank lasts twice as long, and it gives 2 armor | Respirator + 2 gold ingots + Air Bladder | Respirator + 2 gold ingots + Air Bladder + Iron Rivets |
| 4. Mid-late | Air Compressor (block) | Refills an Air Tank in 5 seconds, even in Thin air, burning furnace fuel. Lets you set up camp high up or in the End | 4 copper ingots + piston + furnace | 4 copper ingots + Redstone Mechanism + Stone Casing |
| 5. Late | Netherite Rebreather | Upgraded from the Rebreather at a smithing table with a netherite ingot and an upgrade template. Never needs a filter: smoky air never affects you. Fire-resistant | Smithing upgrade | Smithing upgrade |
| 5. Late | Shulker Air Tank | Holds 15 minutes of air and refills in Good air in 6 minutes | Air Tank + 2 shulker shells | Air Tank + 2 shulker shells |

Water Breathing, Conduit Power and Respiration still help, as described above.

With IRI installed, an Air Tank or Shulker Air Tank can go in the back slot instead of a pack, so going high or into the End means choosing between air and storage. IRV adds both tanks and the Hydration Pack to Lib's `#impactslib:back_slot_items` and reads the slot through Lib's `BackSlot.get`, never through IRI's classes. Without IRI, the back slot is always empty and tanks work from anywhere in the inventory, as described above.

## How it all connects

**Between the three needs**

| Cause | Effect |
| --- | --- |
| Hot body temperature | Thirst drains 1.5× (Hot) or 2× (Very Hot), and dry foods can't be eaten |
| Eating dry food | Costs 1 thirst |
| Low thirst or low hunger | Lowers the health cap: one bar empty and the other full lets health regenerate only to half |
| Being Wet (water, rain, pouring a drink on yourself) | Cools you, so it fights heat and the thirst that comes with it |
| Standing near lava | Hard to breathe (Smoky air) and hot (+25°F), so thirst drains faster too |
| The Nether | Hot and Smoky everywhere: you need cooling, water and a filtered Respirator |
| The End and high mountains | Cold and Thin: you need warm clothing and an Air Tank |
| Deep caves below Y −40 | Warm and Thin, and often near lava |

**Other Impact mods** (connected through Impact's Lib and recipe conditions, never direct code references)

| Mod | How IRV fits |
| --- | --- |
| Impact's Lib | Uses Lib's `#impactslib:heat_sources` for warmth and adds a matching `#impactslib:cold_sources` tag to Lib. Asks Lib's `isHeated`, `isBoiling` and `BackSlot`, listens to the water-filled event, adds its water items to `#impactslib:water_bottles`, and places its HUD rows through Lib's HUD layout. Uses Lib's per-player counters and shared achievement triggers, and registers itself so "Why am I here?" stays hidden |
| IRF | A bottle filled from a boiling cauldron, campfire bucket or stone-boiling pot is Purified Water (Lib's `isBoiling`, answered by IRF). IRF soups (`#impactsfood:soups`) hydrate (6 thirst) and warm you (+15). Boiled foods (`#impactsfood:boiled_foods`) give +2 thirst. Toasted foods (`#impactsfood:toasted_foods`) warm you slightly (+5). Every IRF dried food (`#impactsfood:dried_foods`) is a dry food: −1 thirst, and it can't be eaten while Hot. All of these are optional tag references, so IRV loads without IRF |
| IRC | Container, lining, thermometer and breathing-gear recipes switch to IRC parts (Leather Panels, Twine, Bone Needle, Iron Plates through `#impactscrafting:iron_plates`). Iron items need the Makeshift Stone Table. IRV ships an `impactscrafting:hammering` recipe for its loose Air Tank, gated by `forge:mod_loaded impactscrafting`. You can drink from a Water-filled Wooden Bucket (see Drinks). Linings are sewn with the Bone Needle through IRV's `armor_lining` recipe. Rabbit hide for Fur Lining also drops from IRF's knife cutting |
| IRI | Drinking needs the container in your active hand slot, and a Waterskin takes up a precious pocket. Air Tanks and the Hydration Pack can go in the back slot through Lib. Wearing a Frame Pack (`impactsinventory:frame_pack`, an optional entry in IRV's `#impactsvitality:heavy_packs`) adds 10% to thirst drain from exertion. IRV's HUD lines up with IRI's hotbar through Lib's layout |
| SRF | Claude Code reads the decompiled SRF source for hot blocks and items (forges, heated metal) and adds them to `#impactslib:heat_sources` as `"required": false` entries. IRV's cauldron handling only touches glass bottles and IRV's own containers, so SRF's ore washing is unaffected |

## Achievements

IRV's advancement tab, "Realistic Vitality", has 22 achievements in three branches, one for each need. **Goals** mark big steps; **challenges** give 50 XP.

| Achievement | How to get it | Unlocks after | Type |
| --- | --- | --- | --- |
| **Stay Hydrated** (tab root, Waterskin icon) | Drink any water | — | task |
| Something in the Water | Get Parched from unclean water | Stay Hydrated | task (hidden) |
| Worth Its Salt | Drink salt water | Stay Hydrated | task (hidden) |
| Clean Living | Drink Purified Water | Stay Hydrated | task |
| Skin in the Game | Craft a Waterskin | Clean Living | task |
| Half Measures | Have your health stop regenerating at the limit because one bar is low | Stay Hydrated | task |
| Well Watered | Drink 500 times | Skin in the Game | challenge |
| Cold Feet | Become Cold | Stay Hydrated | task |
| Albert and Einstein | Catch on fire while Cold | Cold Feet | task (hidden) |
| Bundle Up | Wear 4 armor pieces with Wool or Fur Linings | Cold Feet | task |
| Taking the Temperature | Craft a Thermometer | Cold Feet | task |
| Dry Spell | Try to eat a dry food while Hot | Stay Hydrated | task (hidden) |
| It's getting hot in here! (so hot!) | Reach Overheating, the dangerous end of hot | Dry Spell | task |
| Hat Trick | Wear a Straw Hat in a desert at noon | Dry Spell | task |
| Breathtaking | Lose air from Thin air on a mountain | Stay Hydrated | task |
| Is it worth it? | Go down near bedrock (Y −58 or lower) with no air support: no Respirator, Rebreather, Air Tank, Bottled Air or breathing effect | Breathtaking | task |
| Up in Smoke | Lose air from lava fumes | Breathtaking | task |
| Masked Up | Wear a Respirator with a filter in the Nether | Up in Smoke | goal |
| It feels like… nothing | Enter the End | Breathtaking | task |
| Into Thin Air | Use an Air Tank in the End | It feels like… nothing | goal |
| Peak Condition | Stand above Y 300 with full thirst, full air and a Comfortable body temperature | Into Thin Air | challenge |
| In Balance | Spend a whole Minecraft day (20 minutes) with thirst above 6, air never empty, and body temperature never past Cold or Hot | Bundle Up | challenge |

**Implementation:** datagen advancements. IRV triggers: `impactsvitality:drank` (with drink type and purity), `impactsvitality:temperature_state`, `impactsvitality:air_lost` (with cause: thin or fumes), `impactsvitality:health_capped`, `impactsvitality:dry_food_refused`, `impactsvitality:gear_used`. It feels like… nothing uses vanilla's changed\_dimension trigger, and Albert and Einstein checks for being on fire while Cold. Well Watered and In Balance use Lib's per-player counters (In Balance resets whenever a condition breaks).

## Items, HUD, config and handoff

**Items and effects**

| Group | IDs |
| --- | --- |
| Water | `unclean_water`, `salt_water`, `purified_water`, `cold_water` |
| Water gear | `wooden_cup`, `waterskin`, `canteen`, `insulated_flask`, `tidebound_canteen`, `hydration_pack` (purity and drinks stored in NBT; stack 1) |
| Water blocks | `rain_barrel`, `water_filter`, `copper_still` |
| Breathing gear | `cloth_mask`, `air_bladder`, `bottled_air`, `respirator`, `charcoal_filter`, `air_tank` (plus `loose_air_tank`, only obtainable with IRC), `rebreather`, `netherite_rebreather`, `shulker_air_tank` |
| Breathing blocks | `air_compressor` |
| Clothing | `straw_hat`. Linings are NBT on existing armor, not items |
| Tools | `thermometer` |
| Effect | `parched` |
| Damage types | `dehydration`, `heatstroke`, `thin_air`, `fumes` (cold damage uses vanilla's `freeze`) |
| Tags | `dry_foods`, `drinks`, `warm_armor`, `cooling_armor`, `conductive_armor`, plus Lib's `heat_sources` and new `cold_sources` |

**HUD**

- **Thirst:** a row of 10 droplets directly above the hunger row, mirroring it. Droplets shake when thirst is at 6 or less, and turn green while Parched.
- **Air:** vanilla's bubble row, shown above the thirst row whenever air isn't full (not only underwater), with a small cloud icon at its end: gray for Thin, darker gray for Very Thin, orange for Smoky.
- **Body temperature:** a round gauge centered just above the hotbar, between the health and hunger columns. It's blue when cold, white when comfortable and red when hot, with a needle that moves. It pulses at Cold/Hot and worse.
- **Ambient readout** (°F or °C) appears under the gauge only while you carry a Thermometer.
- IRV never hard-codes positions. The thirst and air rows stack on the right through Lib's HUD layout (Forge's right-side height), and the gauge centers on the hotbar bounds Lib publishes, so everything lines up over vanilla's hotbar or IRI's two-slot one.

**Config** (every number from this spec): `impactsvitality-server.toml` (per world, synced to clients) holds thirst.\* (drain rates, Parched chance, sip size), healthCap.enabled true, healthCap.capAllHealing false, temperature.\* (biome formula, height, time, weather, block values, comfort range, drift speed), air.\* (height bands, drain rates, lava radius) and air.waterBreathingProtects true. `impactsvitality-client.toml` holds display.units F and HUD options. `impactsvitality-common.toml` holds the need toggles thirst.enabled, temperature.enabled and air.enabled, plus debug.\*. Each need can be turned off on its own, and its gear recipes with it, so the toggles are read by recipe conditions and must be COMMON. The server sends its toggles to clients at login, so the HUD matches.

**Extended configuration** (Lib's framework; files under `config/impactslib/` and `serverconfig/impactslib/`, see Lib's Configuration). Beyond the keys above, `impactsvitality-server.toml` holds per-item drink and food values (`drinks.overrides`, as `item=thirst,hydration`), purity rules (the salt-water biome list, whether rain counts as clean), per-biome and per-dimension temperature overrides, block heat and cold values (`blockTemps`, as `block=value`), each armor tag's insulation, lining values (wool, fur, leather), per-dimension air rules and height bands, every water and breathing gear item's capacity, refill rate, durability and filter life, the Rain Barrel, Water Filter and Copper Still rates, and dehydration, freezing, overheating and air damage. `impactsvitality-common.toml` also switches off single pieces (the health cap, the dry-food rule, sipping, linings, each gear item) along with their recipes. `impactsvitality-client.toml` holds HUD positions and offsets, gauge size, droplet shake, sounds and units.

**Technical**

- **Build:** ForgeGradle 6, Forge 47.x, Parchment mappings, Mixin, Java 17. Impact's Lib is a required `mods.toml` dependency (`implementation fg.deobf("com.impact:impactslib:<version>")`). JEI 15.x is optional.
- **Packages:** `com.impact.realisticvitality` → registry, thirst (ThirstData, drinks, purity, sipping, bottle filling, brewing recipes), temperature (AmbientCalculator, BodyTemperature, insulation, linings, ArmorLiningRecipe, the anvil handler), air (AirQuality, breathing gear), health (the shared cap), client (HUD overlays through Lib's layout), network, compat (IRC, IRF and IRI conditions, Lib listeners, JEI), debug (log categories), config, datagen.
- **Player data:** one capability holds thirst, hydration, thirst exhaustion, body temperature, the Wet timer and gear state. It's saved, copied on respawn when keepInventory-style rules apply, and synced to the client every time a value changes.
- **Performance:** ambient temperature and air quality are recalculated once a second per player, not every tick. The heat, cold and lava scans (5- and 3-block radius) use cached block-tag lookups and Lib's `isHeated`.
- **Health cap:** a mixin in FoodData.tick checks the cap before vanilla's natural regeneration heals, and splits the regeneration exhaustion between hunger and thirst.
- **Dry foods:** LivingEntityUseItemEvent.Start cancels eating while Hot. Thirst values from foods are applied in LivingEntityUseItemEvent.Finish.
- **Water bottles:** glass-bottle filling is IRV's own handler on water blocks plus the glass-bottle entry of `CauldronInteraction.WATER`. Brewing uses `BrewingRecipeRegistry.addRecipe` with `IBrewingRecipe`. Dirt-to-mud and cauldron pouring live on IRV's water items. Wooden Bucket purity comes from a listener on Lib's water-filled event.
- **Peaceful mode:** thirst doesn't drain, like hunger. Temperature and air still work, but never deal damage.
- **Tests:** GameTests for thirst drain and refill, purification by smelting, the health cap at full/empty, the dry-food refusal while Hot, ambient temperature next to lava and ice, air loss at Y 230 and next to lava, a filtered Respirator in Smoky air, an Awkward Potion brewed from Purified Water, an enchanted iron chestplate keeping its enchantments when lined, and the Wooden Bucket's drink count. They run in every family test setup that includes IRV.

**Debug logging.** IRV logs through Lib's `ImpactsLog` (see Lib's Debug logging). It's on by default (`debug.enabled = true` in `impactsvitality-common.toml`), and every line starts with `[Impact/vitality/<category>]`. Per-second systems log only changes. The categories:

- `startup`: version, Lib version, which Impact mods and SRF were found, need toggles, tag sizes, brewing recipes registered.
- `compat`: SRF heat entries resolved or missing, and which Lib providers answered (boiling, back slot).
- `thirst`: thirst crossing each 2-point step, dehydration damage, Parched given or cleared.
- `drink`: each drink (item, purity, thirst and hydration gained), sips from a source, bottles filled (source, purity, whether Lib said boiling), Wooden Bucket drinks left.
- `purity`: purity stamped on a Wooden Bucket from the water-filled event, and smelting conversions.
- `health`: natural regeneration stopped by the cap (hunger, thirst, the cap reached).
- `temperature`: body state changes (Comfortable to Warm, and so on). With `debug.verbose`, each second's ambient breakdown (biome, height, time, weather, sun, blocks, water, armor).
- `food`: dry food refused while Hot, and food thirst and warmth applied.
- `air`: air quality band changes, bubble drain starting and stopping, air damage.
- `gear`: tank refills and empties, filters wearing out, masks drying, linings sewn or refused, back-slot items found.

**Milestones**

**Before milestone 1:** Impact's Lib is built and published to mavenLocal.

1. **Skeleton:** mod loads with Lib; the server, client and common configs; IRV's debug categories; player capability.
2. **Thirst:** the bar, drain, HUD through Lib's layout, dehydration damage.
3. **Drinks and water gear:** water purity items, bottle filling on water blocks and cauldrons, brewing and mud with IRV water, sipping, smelting, all five stages (cup, Waterskin, Rain Barrel, Canteen, Water Filter, Insulated Flask, Copper Still, Tidebound Canteen, Hydration Pack).
4. **Health cap.**
5. **Ambient temperature:** biome, dimension, height, time, weather, sun, blocks, water.
6. **Body temperature:** drift, states, effects, the gauge, the dry-food rule.
7. **Insulation:** armor tags (iron makes both worse), linings by Bone Needle (the armor\_lining recipe) or anvil, Straw Hat, Thermometer.
8. **Air:** quality bands, lava fumes, bubble drain, damage types.
9. **Breathing gear:** all five stages (Cloth Mask, Air Bladder, Bottled Air, Respirator and filters, Air Tank, Rebreather, Air Compressor, Netherite Rebreather, Shulker Air Tank).
10. **Integration:** IRF purification through Lib's `isBoiling` and the IRF food tags, IRC recipes and the hammering recipe, the Wooden Bucket (water-filled event, drinks), IRI's back slot through Lib, SRF heat entries from the decompiled source, and the family test setups.
11. **Achievements.**
12. **Polish:** JEI info pages, tooltips, lang, sounds (panting when thirsty, shivering, coughing in fumes).

**Acceptance criteria**

- [ ] Thirst drains with exertion, twice as fast when Very Hot, and dehydration damage follows vanilla's difficulty rules.
- [ ] With 3 bars of hunger and full water, health regenerates to 10 and stops. Full hunger with empty water also stops at 10. Full on both regenerates to 20. A healing potion still heals past the limit.
- [ ] A river bottle gives Unclean Water, an ocean bottle gives Salt Water, and smelting either gives Purified Water.
- [ ] Purified Water brews into an Awkward Potion, turns dirt into mud, and works in IRF's Dough.
- [ ] A Rain Barrel fills in the rain under open sky; a Water Filter turns unclean water into purified water; a Tidebound Canteen refills on its own.
- [ ] Standing in a desert at noon makes you Hot, and bread can't be eaten until you cool down.
- [ ] A full set of iron armor narrows the comfortable range to 62–68°F.
- [ ] With IRC, a Wool Lining is sewn on with the Bone Needle; without IRC, at an anvil. Either way, an enchanted, damaged chestplate keeps its enchantments and damage.
- [ ] A lit furnace in a sealed room warms it, but never affects air.
- [ ] At Y 230 air drains; within 1 block of lava it drains faster; a Respirator with a filter stops the lava drain; a Netherite Rebreather never needs a filter.
- [ ] Going below Y −58 with no air gear grants "Is it worth it?"; entering the End grants "It feels like… nothing".
- [ ] With IRF, a glass bottle filled from a boiling cauldron gives Purified Water, and from an unheated one, Unclean Water. With IRC, gear recipes use IRC parts. With IRI, air tanks and the Hydration Pack fit in the back slot.
- [ ] With IRC, a Water-filled Wooden Bucket gives 4 drinks of the right purity, then becomes an empty Wooden Bucket with the same uses.
- [ ] Each need can be turned off in config without breaking the others.
- [ ] A dedicated server starts with IRV alone and with every Impact mod installed, and IRV passes every family test setup that includes it, SRF included.
- [ ] With default settings, every event under Debug logging writes its line. With `debug.enabled = false`, IRV logs only warnings and errors.

**Open questions**

- None right now. Decided on Nov 14, 2026: no seasons; iron armor makes heat and cold worse; the healing limit applies to natural regeneration only; linings are sewn with the Bone Needle (IRC) or at an anvil (without IRC).
- From the family review: Purified Water does everything a vanilla water bottle does (brewing, mud, cauldrons, recipes); Wooden Bucket purity comes from Lib's water-filled event; linings copy the armor's NBT.

**Handoff:** build after Impact's Lib (published to mavenLocal). Export as Markdown and save it as SPEC.md in the IRV repo. Debug logging is on by default: read `logs/impacts-debug.log` first when something misbehaves, and add log lines with every new feature. The decompiled SRF copy is reference only (see Lib's checklist). For IRV, list SRF's hot blocks and items in `docs/srf-notes.md` and add them as optional heat sources.

## Implementation changes

Changes made during implementation, following the handoff rule "follow the API and note the change".

- **Platforms (decided Nov 14, 2026):** 1.20.1 Forge first, then NeoForge 1.20.1, then Forge and NeoForge up to 1.21. No Fabric. The mod is split into a `common` module (vanilla code) and a `forge` module, and a `neoforge` module gets added at port time.
- **Saved data:** wherever this spec says "capability", the data is stored with vanilla NBT (mixins on the owning entity or block entity, or `SavedData` for world data) in common code. NeoForge replaces capabilities in 1.20.5, so this keeps the later ports small. Behavior is unchanged: saved, synced and copied exactly as the spec describes.
- **Config placement:** the common file holds the need switches (`thirst.enabled`, `temperature.enabled`, `air.enabled`), the piece switches `pieces.sipping`, `pieces.linings` and `pieces.dryFoodRule`, and one switch per gear item under `gear.` (`gear.canteen`, `gear.respirator`, ...). Recipes read them through IRV's `impactsvitality:feature_enabled` condition, which names a need by its config key, a piece as `sipping`, `linings` or `dry_food_rule`, and gear by its item ID. A piece or gear item is off whenever its need is. The health cap stays in the server file (`healthCap.enabled`), as the Config paragraph lists it there, because it has no recipe.
- **Player data on death:** thirst, Hydration, body temperature, the Wet timer and air reset on death like hunger, even with keepInventory, and are kept when returning from the End. Copying them with keepInventory would respawn a player who died of thirst at 0 thirst.
- **Sync:** the player's values go to their client at login and then whenever a value the HUD shows changes (checked at the end of each player tick), on IRV's `impactsvitality:main` channel. The server's need switches go with the login message.
- **Thirst exhaustion:** a mixin on `Player.causeFoodExhaustion` adds the same exhaustion to thirst, so every action vanilla charges food for costs thirst at the same rate (times `thirst.exhaustionMultiplier`, default 1). The Hunger effect drains food through the same method but isn't an action, so it is marked and costs no thirst. Natural regeneration's exhaustion is not charged here; milestone 4 splits it.
- **Resting drain:** the 1 point every 5 minutes is paid as one point's worth of exhaustion (`thirst.exhaustionPerPoint`, default 4, as hunger), so like any other drain it takes Hydration first.
- **Peaceful:** thirst never drops and refills 1 point every 10 ticks, as vanilla refills hunger on Peaceful.
- **Damage types:** all four are generated with their vanilla tags. Dehydration is like starving (`bypasses_armor`, `bypasses_effects`); heatstroke bypasses armor and uses the burning hurt sound; thin air and fumes are like drowning (`bypasses_armor`, `no_impact`, drowning sound). Each has a death message and a "while fighting" variant.
- **Drink table:** the Drinks table lives in `drinks.values` as `item=thirst,hydration` or `#tag=thirst,hydration` entries, checked in order (first match wins); `drinks.overrides` wins over it. Bowl soups and stews are `#impactsvitality:soups`; sweet berries, glow berries, apples, carrots and beetroot are `#impactsvitality:juicy_foods`. Both are IRV tags added for the table.
- **Sipping:** sips have a cooldown, `thirst.sipCooldownTicks` (default 20), so holding the button doesn't drink a lake in a second. A sip is unclean everywhere, as the spec says, even from the ocean. When there's no block behind the water within reach only the client sees the click, so it sends `impactsvitality:main`'s sip message and the server checks everything again.
- **Bottle filling:** cauldron water is never salty (unclean, or purified while Lib says it boils). Dispensers fill glass bottles from water with its purity too; Vitality wraps vanilla's dispenser behavior, so honey from beehives still works. While thirst is off, bottles fill as in vanilla.
- **Brewing:** one `IBrewingRecipe` covers every brew: Purified and Cold Water give whatever vanilla (or another mod) brews from a water bottle with the same ingredient. Unclean and Salt Water don't brew.
- **Water bottle models:** the four bottles reuse vanilla's potion bottle and liquid textures, tinted per water, so the mod ships no copy of vanilla art.
- **Container NBT:** a container saves `impactsvitality:drinks`, `impactsvitality:purity` (`purified`, `unclean` or `salt`), `impactsvitality:contents` (`water`, `cold_water` or `soup`) and, for a soup, `impactsvitality:soup` (the soup's item ID). Emptying removes only these keys.
- **Filling containers:** using a container on water fills it to the top; at a water cauldron, each level is one drink. Bottles pour into a container in any crafting grid through IRV's `impactsvitality:container_filling` recipe (one drink per bottle, glass bottles back, never past the capacity). The spec doesn't say how Cold Water or soup gets into the Insulated Flask, so the same recipe does it: the flask keeps Cold Water cold and takes bowls of soup (bowls back); any other container turns Cold Water into plain Purified Water and refuses soup. A soup never mixes with water or another soup. Drinking soup from the flask feeds and hydrates you as the bowl would.
- **Pouring over yourself:** each sneak-use pours one drink.
- **Tidebound Canteen:** its refills are purified water, mixed with what's already inside like any other filling, so salt water stays salt until it's drunk.
- **Hydration Pack:** without a back slot it's worn in the chest slot (it's `Equipable` there); with one (IRI) it goes in the back slot through `#impactslib:back_slot_items`. The V key drinks one drink from the worn pack, with the same 32-tick wait as drinking from a held container.
- **Wooden Cup on a campfire:** two campfire recipes (unclean and salt) whose ingredient and result carry the cup's NBT. Their time comes from `containers.cupPurifyingTicks` through a small mixin on cooking recipes.
- **Lib addition:** `ResourceIds.item(id)` looks an item up by ID, empty for unknown IDs.
- **Water blocks:** a bucket is 4 drinks (`waterBlocks.bucketDrinks`) and a vanilla water bucket's water counts as unclean. Each block's tank holds 16 drinks per side (`waterBlocks.*Drinks`). The Rain Barrel shows water in its top and gives a comparator signal; bottles and containers fill from it. The Water Filter takes water from buckets, bottles and containers; a Charcoal Filter goes in by using it on the filter and comes out with a sneak-use and an empty hand; each filtered drink uses 10 of the filter's 600 life (`waterBlocks.waterFilterWearPerDrink`, a new number: 60 drinks per filter), and a worn-out filter crumbles. The Copper Still has four slots: water buckets and bottles, and glass bottles, go in from above or the sides; the emptied buckets and bottles and the bottles of purified water come out below. It works only while Lib's `isHeated` says the block under it is hot, shows `lit` while working, and gives a comparator signal.
- **Charcoal Filter switch:** the Charcoal Filter serves both the Respirator and the Water Filter, so its recipe stays on while either thirst or air is on (and `gear.charcoalFilter` is).
- **Health cap:** the mixin injects into `FoodData.tick` just after vanilla pays the tick's exhaustion (where it reads the naturalRegeneration rule) and runs regeneration and starvation itself. Starvation is unchanged. The cap applies while `healthCap.enabled` and thirst are both on; otherwise vanilla's regeneration runs. With `healthCap.capAllHealing`, Forge's heal event caps every heal at the same limit (the fuller-bar rule applies only to natural regeneration). The thresholds and shares are `healthCap.fullBarAtOrAbove` (18), `lowBarAtOrBelow` (6), `middleShare` (0.75) and `lowShare` (0.5).
- **Ambient temperature details:** the per-dimension rules are two lists, `temperature.dimensionOffsets` (`minecraft:the_nether=40`) and `temperature.dimensionFixed` (`minecraft:the_end=20`); per-biome overrides are `temperature.biomeOverrides`. Night and sun follow the sun smoothly: the night drop is full at midnight and the sun bonus full at noon (and none through rain). Underground, with no sky above, the surface temperature gives way to the cave's over `temperature.undergroundBlendBlocks` (20) blocks below Y 50; the cave's own temperature is 55°F down to Y 0 and rises to 75°F at Y −64 (`deepestY`). A block's warmth counts fully right next to you and falls off to 1/5 at the edge of the 5-block radius. Heat sources not in `blockTemps` give `unlistedHeatSource` (10°F) and cold sources `unlistedColdSource` (5°F).
- **Heat sources:** IRV adds furnaces, smokers, blast furnaces and lava cauldrons to Lib's `#impactslib:heat_sources` for its heat table. Everything that asks Lib's `isHeated` sees them, so with IRV installed a lit furnace under an IRF cauldron heats it too.
- **Wet:** you're Wet while in water, rain or a bubble column, and for `temperature.wetTicks` (600) after.
- **Body temperature details:** inside the comfortable range body temperature returns to 0 at `temperature.recoveryPerSecond` (2 points a second, a new number). The band edges are `temperature.warmAt` (25), `hotAt` (50) and `veryHotAt` (75), mirrored below zero; Freezing and Overheating are at ±100. Status effects are refreshed each second for 50 ticks, without particles. Mining is 15% slower at Cold and colder (`temperature.coldMiningSpeed`), and sprinting stops at Very Cold and colder, both on the client too so they match. Freezing deals vanilla's `freeze` damage and Overheating `impactsvitality:heatstroke`, every `temperature.damageIntervalSeconds` (3). IRV draws the frost overlay itself from vanilla's powder-snow texture, without touching vanilla's freezing, so vanilla's own freeze damage and slowness don't stack on top.
- **Heat and thirst:** the Hot and Very Hot multipliers apply to all thirst exhaustion (actions, the resting drain, Parched and the health cap's share).
- **Food temperatures:** `temperature.foodTemperatures` lists what a drink or food changes body temperature by (`impactsvitality:cold_water=-15`, `minecraft:melon_slice=-15`, `#impactsvitality:soups=15`). A container counts as what it holds, so Cold Water or soup from the Insulated Flask still cools or warms.
- **Gauge placement:** the gauge sits centered on Lib's hotbar bounds, just above the experience bar, and moves up above the experience level number while the player has levels.
- **Testing command:** `/impacts vitality show <player>` prints a player's thirst, Hydration, body and ambient temperature and Wet timer; `/impacts vitality set <players> thirst|hydration|body <value>` sets them. Lib gained `ImpactsCommands.addSubcommand` for this.
- **Insulation details:** the values live in `insulation.*` (warm armor 2 a piece and 3 for the chestplate, cooling armor 1, conductive armor −1 each way, linings 2/3/2, the Straw Hat 4 in the sun, Wet 6). The Straw Hat counts only under open sky in daytime without rain. It's a helmet of IRV's own straw armor material with no armor points, so it shows on the head.
- **Anvil linings:** offered only while Crafting isn't installed (with Crafting, linings are sewn with the Bone Needle) and `pieces.linings` and temperature are on. Any `ArmorItem` takes one; the armor is copied with all its NBT, and a name typed into the anvil applies too. The cost is `insulation.anvilLiningLevels` (1) and the material count `insulation.*LiningMaterials` (3 wool, 4 rabbit hide, 3 leather).
- **Thermometer readout:** the readout under the gauge is drawn at `display.readoutScale` (0.5 by default, client config) so it fits between the health and hunger rows.
- **Air details:** a dimension's air comes from data files `data/<namespace>/air_quality/<name>.json` holding `{"dimension": "...", "quality": "good|thin|very_thin|smoky|very_smoky"}`; IRV ships the Nether (smoky) and the End (thin), and the file name doesn't matter. The height bands apply to the dimensions in `air.heightBandDimensions` (the Overworld). When several things apply (the dimension, height, lava), the air that takes bubbles fastest wins. A mixin holds back vanilla's out-of-water refill (`LivingEntity.increaseAirSupply`) while the player is in bad air they aren't protected from; the client does the same from the synced air quality, so the bubble row doesn't flicker. Respiration slows bubble loss by `air.respirationSlowingPerLevel` (a third) per level, so Respiration III stops it. Creative players never lose air.
- **Cloud icon:** the cloud sits where an eleventh bubble would, at the left end of vanilla's bubble row (Lib gained `HudLayout.lastRightRowTop` to find that row).
- **Breathing gear details:** a Respirator or Rebreather takes its Charcoal Filter in any crafting grid through IRV's `impactsvitality:mask_filter` recipe (the old filter comes back); the filter is saved on the mask as `impactsvitality:filter` and loses 1 life per second of smoky air it filters (every other second in a Rebreather), crumbling when worn out. A tank's air is `impactsvitality:air` (ticks; a new tank is full); with a Respirator, Rebreather or Netherite Rebreather on, the first tank with air in the back slot or the inventory supplies thin air (20 ticks a second, 10 with a Rebreather) and every carried tank refills in good air, all once a second so the items aren't re-sent every tick. A Cloth Mask's dampness is `impactsvitality:damp` (ticks) and dries only while worn. The Air Bladder's uses are `impactsvitality:air_uses`. Bottled Air comes from using a glass bottle in good air when it isn't aimed at water. The masks are helmets of IRV's own armor materials (the Rebreather gives 2 armor, the Netherite Rebreather 3 with 3 toughness). The numbers are `breathing.*`.
- **Air Compressor:** use a tank on it to put it in, any furnace fuel to feed it (through Lib's new `LoaderPlatform.burnTicks`, so every mod's fuels count), and an empty hand to take the tank out. Fuel burns only while a tank is filling.
- **Filling from Food's pots:** Food's campfire bucket isn't a fluid or a vanilla cauldron, so Lib gained water vessels (`WaterVessels`): Food registers the bucket as one, and IRV fills a glass bottle or a container from any vessel (one bottle's worth, one of the bucket's boils), purified while Lib's `isBoiling` says it boils, otherwise unclean. Food still refuses bottles at a soup. The stone-boiling pot arrives with Crafting.
- **Food's tables:** `drinks.values` gains `#impactsfood:soups=6,2` (before the vanilla soups' 4,2) and `#impactsfood:boiled_foods=2,0`; `temperature.foodTemperatures` gains `#impactsfood:toasted_foods=5`. `#impactsvitality:soups` includes `#impactsfood:soups` as an optional entry, so Food's soups warm you and fit the Insulated Flask. The spec gives no Hydration for Food's soups; they give 2, like the vanilla ones.
- **Frame Pack:** `#impactsvitality:heavy_packs` holds `impactsinventory:frame_pack` as an optional entry; a pack from that tag in Lib's back slot multiplies thirst from exertion by `thirst.heavyPackMultiplier` (1.1).
- **Triggers:** `drank`, `temperature_state`, `air_lost` and `gear_used` are one kind of trigger: fired with named facts, and a criterion lists the facts it needs. `drank` carries `water`, `purity` and `parched`; `temperature_state` fires once a second with `state`, `cold_or_worse`, `hot_or_worse`, `on_fire`, `thirst_full` and `air_full`; `air_lost` fires per bubble with `cause` (`thin` or `fumes`) and `without_gear`; `gear_used` carries `gear` (`air_tank`, `filtered_mask`, `warm_linings`, `straw_hat_in_desert_noon`). Places (a mountain at Y 160, near bedrock at Y −58, Y 300, the Nether, the End) are vanilla player location predicates in the advancement files, so datapacks can change them. "Well Watered" and "In Balance" count with Lib counters up to `counters.wellWateredDrinks` (500) and `counters.inBalanceSeconds` (1200), then fire their own triggers. "Skin in the Game" and "Taking the Temperature" are granted when the item is in the inventory, so they work with Crafting's recipes too. A drink is anything drunk (the drinking animation), sips included; "Hat Trick" counts the hour around noon.
- **Sounds:** `impactsvitality:player.pant`, `player.shiver` and `player.cough` play vanilla sound events (breath, freeze hurt, drowning hurt) until a resource pack gives them their own, like Food's sounds. They're played on the client for the player alone, so the client config's `display.needSounds` can turn them off: panting every 5 seconds at 6 thirst or less, shivering every 4 seconds at Cold or colder, a cough each time smoke takes a bubble.
- **JEI:** Vitality's recipes show in vanilla's categories; the rest is explained on JEI info pages.
- **Creative and spectator players (from playtesting, Nov 2026):** Vitality leaves them alone: no thirst, temperature or air ticks, no hot-weather eating refusal, cold mining slowdown, health cap, frost overlay or need sounds. Spectators always; creative players while `players.exemptCreative` (SERVER, default true) is on.
- **Moist foods (from playtesting, Nov 2026):** `#impactsvitality:moist_foods` always wins over `#impactsvitality:dry_foods`, so boiled food (the soggy cookie too), soups, juicy food and every kind of melon are never refused as dry while Hot. Toasted bread and toasted cookies join the dry foods.
- **Altitude, depth, water and the gauge (from playtesting, Nov 2026):**
  - The air turns Thin at Y 192 (`air.thinAboveY`, was 160) and Very Thin at Y 256 (`air.veryThinAboveY`, was 220).
  - Height cools faster: 1°F per 3 blocks above Y 100 (`temperature.blocksPerDegreeAbove`, was 4).
  - Deep caves get colder instead of warmer, as the user asked: from 55°F at Y 0 down to 35°F at the bottom (`temperature.deepTemperature`, was 75).
  - Water pulls you toward its own temperature instead of a fixed 20°F drop. In water, the air's °F moves `temperature.waterPull` (0.75) of the way to `temperature.waterTemperature` (60°F), or to `temperature.coldWaterTemperature` (35°F) where it's cold enough to snow. Body temperature also changes `temperature.waterSpeedMultiplier` (3) times faster there. A swim in a hot desert now cools you down quickly. `temperature.waterDrop` is gone.
  - The temperature gauge is drawn like a boiler's pressure gauge (21 pixels, drawn in code, no texture). It has a brass bezel and a 270° scale whose zones are always colored: blues for the cold bands, green for comfortable, then yellow, orange and red for the hot bands, with edges from the server's `warmAt`/`hotAt`/`veryHotAt`. A needle sweeps from the coldest end at the lower left to the hottest at the lower right. A small arrow in the face shows warming (red, up) or cooling (blue, down), and the bezel flashes in the zone's color at Cold, Hot and beyond.
- **Curios head slot (requested by the user, Nov 2026):** when Curios is installed (optional, not required), Vitality gives every player Curios's `head` slot (`data/impactsvitality/curios/entities/player_head.json`) and tags its masks and the Straw Hat `#curios:head`. Headwear works from either the helmet slot or the head slot: masks, filters, tank connection, damp cloth, the Straw Hat's shade and insulation all read `Headwear`, which checks the helmet slot and then Curios's slots. Curios draws headwear worn there with the item's own armor model and texture. The Curios code lives in `com.impact.realisticvitality.forge.compat.curios` and loads only when Curios is present. The build gains `mod_uses_curios` (compile-only, for optional Curios support).
- **Gear from Crafting's parts (milestone 10, step 5):** every gear recipe with a Crafting version is named `<gear>_with_impactscrafting` and gated by its gear switch and `forge:mod_loaded impactscrafting`; the vanilla-material versions carry `forge:not` of it. Crafting's items are written by ID through Lib's `ForeignRecipeBuilder`. Sewn gear (Waterskin, Insulated Flask, Hydration Pack, Cloth Mask, Respirator) is Lib tool crafting with the Bone Needle. Iron and copper parts put a recipe on the Makeshift Stone Table by themselves, and gold and diamonds on the Crafting Table, through Crafting's tier tags.
  - **The Waterskin takes a Leather Strip** (2 Leather Panels + Twine + Leather Strip + Bone Needle). The spec's 2 Leather Panels + Twine is exactly Crafting's leather boots, and Lib's conflict check refuses two recipes for the same grid. The strip is the neck.
  - **Shapes the spec leaves open:** Wooden Cup and Air Bladder are shapeless; the Canteen is a Leather Strip over Iron Plates around Iron Rivets; the Rain Barrel is two Wooden Panels over the Wooden Bucket; the Water Filter is filter, bucket, Iron Bars top to bottom; the Cloth Mask is wool, Twine, wool in a row; the Rebreather is gold, Respirator, gold over the Air Bladder and Iron Rivets; the Air Compressor is copper around a Redstone Mechanism and a Stone Casing; the Straw Hat is 5 wheat around Twine; the Thermometer is glass, Iron Plate, redstone; the Charcoal Filter is shapeless (charcoal, wool, Leather Strip). The Insulated Flask takes 2 wool where the spec says "Wool Lining material (2 wool)".
  - **The loose Air Tank** (`loose_air_tank`, registered always, in the creative tab only with Crafting) is 4 Iron Plates around an Iron Hinge over Iron Rivets. `air_tank_from_hammering` is a recipe of Crafting's `impactscrafting:hammering` type, written by type ID. The item hands its use methods to Lib's hold-to-use, where Crafting registers its hammering action for every hammering recipe's input, so it hammers like Crafting's own loose items.
  - **Linings with the Bone Needle:** `impactsvitality:armor_lining` is a special recipe (gated by the linings switch and Crafting): exactly one armor piece, one lining's materials in the configured count (wool of any colors mixes), one Twine and one Bone Needle. The needle wears through Lib's `ToolCrafting.damageTools`. With Crafting installed the anvil no longer sews linings.
  - **Checked by** `VitalityCraftingGameTests` in Vitality's own run and in the new `crafting-and-vitality` setup.
- **Drinking from the Wooden Bucket (milestone 10, step 5):** Crafting's Water-filled Wooden Bucket overrides none of vanilla's use methods, so a Vitality mixin on vanilla `Item` gives it a 32-tick drink with the drinking animation, and Vitality's click listener starts the drink when the bucket is aimed at the air (a block clip with vanilla's reach, no fluids, the way Crafting looks for somewhere to pour). Thirst then comes through the same finished-drinking hook as every drink: `DrinkValues` counts the bucket as a bottle of its water. Drinks are `impactsvitality:drinks` and purity `impactsvitality:purity`, stamped from Lib's water-filled event (purified when it boiled, salt in the salt-water biomes, otherwise unclean); a bucket never stamped (a command's) is full of unclean water. The number of drinks is `thirst.woodenBucketDrinks` (4). Sneak-using it at the air pours the whole bucket over you (Wet) rather than one drink, since a bucket can't pour a little. Either way the empty bucket is Crafting's `wooden_bucket` with only the uses tag. The tooltip shows the drinks left and the water's purity.
- **Vanilla compatibility review (Nov 2026):**
  - The anvil leaves vanilla's repair alone: damaged armor with its own repair material (leather armor and leather) is repaired, not lined. Undamaged leather armor still takes a Leather Lining.
  - Bottling air happens only when the bottle is aimed at nothing (no block or fluid within reach) and no dragon's breath cloud is beside the player, as the spec says; otherwise vanilla's glass bottle acts (a beehive that isn't full, the dragon's breath). The aim check (`LookTarget`) is shared with the Wooden Bucket's drinking.
- **Vanilla and shared tags (Nov 2026):** all headwear (the masks and the Straw Hat) is in `#forge:armors/helmets`, the wool Cloth Mask in `#minecraft:dampens_vibrations`, and the Copper Still and Air Compressor in `#minecraft:needs_stone_tool`, like vanilla's copper blocks (a wooden pickaxe breaks them without a drop).
- **Back gear shown with Curios, and Curios equip sounds (review, Nov 2026):** the Air Tank, the Shulker Air Tank and the Hydration Pack worn in Curios's `back` slot (Inventory's back slot) now show on the player's back: a tank standing on the back with its valve on top, banded like the item, and the leather pouch with its drinking tube over the right shoulder. They move out a pixel over a chestplate, and Curios's own render toggle hides them. Vitality registers its headwear and back gear with Curios (`ICurioItem`), so equipping them in a Curios slot sounds like the gear (a mask or hat like its armor material, a tank like iron, the Hydration Pack like leather) instead of Curios's generic sound; Curios's right-click equip stays off, since right-click drinks or wears the item on the head. Models are in `client/BackGearModels` and `BackGearRenderer` (common), drawn through `compat/curios/BackGearCurioRenderer`.
- **Back gear in Curios's back slot without Inventory (requested by the user, Nov 2026):** with Curios installed and Inventory not, Vitality gives players Curios's `back` slot (`data/impactsvitality/curios/entities/player_back.json`, with `forge:not(forge:mod_loaded impactsinventory)`, since Inventory decides with its own config when it's installed), its back gear is in `#curios:back`, and Lib makes that slot the shared back slot. So the Air Tanks and the Hydration Pack go on the back with or without Inventory, and the Hydration Pack no longer takes the chestplate slot when Curios is installed. Right-clicking an Air Tank straps it into an empty back slot (Curios's right-click equip); the Hydration Pack keeps its own right-click (filling, drinking, pouring). Checked in the `vitality-with-curios` setup.
- **The Thermometer in Curios's charm slot (requested by the user, Nov 2026):** with Curios installed, Vitality gives every player Curios's `charm` slot (`data/impactsvitality/curios/entities/player_charm.json`) and tags the Thermometer `#curios:charm`. The temperature readout under the gauge shows while the Thermometer is anywhere in the inventory or in the charm slot (`CarriedItems`, with Curios's charm slot registered by the Curios compat), so it doesn't take one of Inventory's few pockets. Its tooltip says so when Curios is installed. Checked by `theThermometerWorksFromCuriosCharmSlot` in the setups with Curios.
- **Gestures (requested by the user, Nov 2026):** Vitality shows its players' state through Lib's work motions, seen by everyone nearby: cupped hands raised to the mouth for a second after each sip by hand, shivering while Very Cold or Freezing, and wiping the brow every few seconds while Very Hot or Overheating (`player/VitalityGestures`, source `impactsvitality:gestures`). Crafting's motion outranks them. They stop in creative and spectator mode with Vitality's needs. With playerAnimator the elbows bend and a shivering player hunches; without it the arms still take the pose. A player can hide any of them with Lib's client setting `holdToUse.hiddenWorkMotions`. Checked by `gesturesFollowSippingAndBodyTemperature`.
- **QoL tooltips (Nov 2026):** every food and drink with a drink value shows what it does to thirst ("+6 Thirst, +4 Hydration" in blue; dry and salty food in red, like "-1 Thirst"), warming and cooling foods and drinks show their body-temperature change ("Warms you up (+15)"), and every armor piece shows its warmth and cooling under its armor value ("+3 Warmth"; iron's "-1 Warmth, -1 Cooling" in red), linings included. The numbers come from the server's synced config through the same code the server uses (`DrinkValues.of`, `BodyTemperature.foodTemperatureChange`, `Insulations.ofArmorPiece`), and each need's lines show only while that need is on. Checked by `VitalityTooltipGameTests`.
- **Second playtest (Nov 2026): water grades, cold drinks by temperature, the cauldron fix, block heat.**
  - Water comes in six grades plus salt: Pure (the Copper Still; saved as `purified`, item `purified_water`, now named Pure Water), Clean (boiled or filtered), Decent (rain, `purity.rainWater`), Unclean, Dirty and Filthy (taken where 1 or 3+ blocks of `#impactsvitality:dirties_water` touch the water below or on its sides). Pure and Clean are safe; the others can make you Parched (`purity.parchedChanceFactors`); Dirty and Filthy can make you throw up (`purity.vomitChances`: thirst, hunger, Hydration and saturation lost, Nausea). Boiling (smelting, smoking, campfire) makes Clean water from Unclean, Decent, salt and vanilla water, but not from Dirty or Filthy: the Water Filter catches their soot (they come out Unclean; anything else comes out Clean). New bottles: `filthy_water`, `dirty_water`, `decent_water`, `clean_water`.
  - Cold and Frozen are temperatures (Lib's item temperatures), not bottles. `impactsvitality:chilled_bottle` chills any bottle with a coolant (ice or snow: Cold; packed or blue ice: frozen solid, which can't be drunk until it thaws). Drinking or eating something Cold, Warm or Hot changes body temperature (`temperature.coldItemChange`, `warmItemChange`, `hotItemChange`); cold things carried outside packs take off a little of the air's warmth while they warm up (`carriedColdItemChill`, `carriedFrozenItemChill`, `carriedChillCap`). The old `cold_water` bottle stays registered and turns into cold Pure Water.
  - A glass bottle on a cauldron always gets its water: Vanilla's fill helper skipped the bottle in creative when one like it was carried (the cauldron still lost its water); bottles now go to the hand, the inventory or the ground.
  - Hot blocks warm more: lit furnaces, smokers, blast furnaces, fire and campfires 20°F right next to you, lava 30°F.
  - The thirst numbers on food and drink tooltips are off by default (client config `display.thirstTooltip`). The Water Filter, Copper Still and Rain Barrel explain themselves behind "[Hold SHIFT]".
  - Temperature units moved to Lib's client config (`temperature.units`).
- **AppleSkin (optional, Nov 2026):** with AppleSkin installed, food and drink tooltips show Vitality's water drops right under AppleSkin's food icons (Hydration as a blue number), and the thirst row flashes what a held drink would restore. Done with Forge's tooltip events and Vitality's own art (`forge/client/compat/AppleSkinCompat`), so nothing of AppleSkin's is needed at build time; Vitality's runs load it (`mod_runs_with_appleskin`). The new waters have drink values by grade (Filthy 3, Dirty 3, Unclean 4, Decent 5, Clean 6, Pure 6 thirst).
- **Masks (second playtest, Nov 2026):** the Cloth Mask gets damp from a water bottle in the off hand (it becomes a glass bottle) as well as from water. Decent water or better leaves it clean (and washes a dirty one); anything worse makes it a Dirty Mask, which slows smoky air only `breathing.dirtyMaskSmokeSlowing` (1.3) times. Rebreathers no longer take Charcoal Filters: they scrub smoke with their own durability (1 per second of smoke; Rebreather 600, Netherite Rebreather 1800), stop at their last point instead of breaking, and hand back a filter left inside. `breathing.rebreatherFilterMultiplier` is gone.
- **Air (second playtest, Nov 2026):**
  - Air runs out at the player's breathing rate, underwater and in bad air alike (`Breathing`): `air.idleBreathing` 0.5 standing still, `walkingBreathing` 1, `hardBreathing` 2 sprinting or swimming, and each jump or attack costs extra (`jumpBreathTicks`, `attackBreathTicks`). Underwater, vanilla's air loss passes through the same rate (a `decreaseAirSupply` injection).
  - An Air Tank with a Respirator or Rebreather supplies air underwater too (the bubbles stay full while it has air).
  - Tanks hold PSI against a rating (`breathing.airTankRatingPsi` 3000, `shulkerAirTankRatingPsi` 4500; old tanks' ticks of air convert). At the rating a tank lasts `airTankTicks` at a walking pace; harder breathing empties it faster. Good air refills a tank only up to its rating. The Air Compressor fills one to its rating in `compressorRefillTicks` and, left in, keeps pumping up to `tankMaximumOverfill` (120%). Over its rating, each second it's pumped or breathed from may burst it (`tankBurstChancePerSecond`): the tank is left empty (never destroyed) and its wearer hurt (`tankBurstDamage`) and knocked back. Off the compressor an over-rated tank leaks back to its rating. Tooltips show PSI; the bar turns red over the rating.
  - Bottled Air is used in one click and gives a full bar (`bottledAirBubbles` 10).
  - The Hand Air Pump (stick, planks, leather; new gear switch `gear.handAirPump`): hold right-click with an Air Bladder in the off hand, in good air, and each stroke adds a use (full in `breathing.handPumpTicks`). Bladders no longer fill by clicking in good air.
- **Weather clothing and the Sewing Table (second playtest, Nov 2026):**
  - The Fur set (`fur_hood`, `fur_coat`, `fur_trousers`, `fur_boots`) is in `#impactsvitality:very_warm_armor`: `insulation.veryWarmArmorWarmth` 4 per piece, `veryWarmArmorChestWarmth` 5 for the coat. It's made from rabbit hide and leather. Like leather, it's in `#minecraft:freeze_immune_wearables`.
  - The Linen set (`linen_wrap`, `linen_shirt`, `linen_trousers`, `sandals`) is in `#impactsvitality:very_cooling_armor`: `veryCoolingArmorCooling` 3 per piece, `veryCoolingArmorChestCooling` 4 for the shirt. It's made from wheat and string.
  - Both sets protect and last like leather (armor materials `impactsvitality:fur` and `impactsvitality:linen`). The hood and the wrap are headwear, so they also fit Curios's head slot.
  - Each piece has its own gear switch (`gear.furHood`, …, `gear.sandals`). With Crafting, each piece is sewn with the Bone Needle from rabbit hide and Leather Panels or Strips, or from wheat and Twine.
  - The Sewing Table (`sewing_table`, gear switch `gear.sewingTable`) takes armor, a lining material and thread (`#impactsvitality:sewing_thread`: string, plus Crafting's Twine).
    - Taking the result uses the lining's material and `insulation.sewingThreadUsed` (1) thread.
    - Shears in the material slot cut a lining out of lined armor instead. The lining is lost, and the shears wear by 1.
    - Its screen shows the armor's warmth and cooling before and after.
    - It keeps nothing when it's closed: what's left in its slots goes back to the player.
  - The anvil (without Crafting) and the Bone Needle recipe (with Crafting) still sew linings.
  - Checked by `VitalitySewingGameTests`.
- **Handing needs to other mods (second playtest, Nov 2026):**
  - Vitality leaves a need to another mod when that mod is installed:
    - temperature to Cold Sweat (`cold_sweat`)
    - thirst to Thirst Was Taken (`thirst`, or Thirst Was Taken 2's `thirstwastaken2`)
    - its air system to Thin Air (`thinair`)
  - Each handover is a COMMON setting under `compat`: `temperatureToColdSweat`, `thirstToThirstWasTaken` and `airToThinAir`. Each is `AUTO` (the default: when the mod is installed), `ALWAYS` or `NEVER`.
  - A handed-over need keeps its items, recipes and gear. Only Vitality's own system for it stops: ticking, effects, HUD and gestures. `Handovers.isRunning` is what `ThirstDrain.isOn`, `TemperatureTicks.isOn`, `AirTicks.isOn` and the clients' need switches read.
  - Each handover is logged at startup (`[Impact/vitality/compat] need handover`).
  - With Cold Sweat, Vitality's clothing and linings insulate through Cold Sweat's own data:
    - Files: `data/impactsvitality/cold_sweat/item/insulator/*.json`, type `armor`, `insulation` `{cold, heat}`, each with `required_mods: ["cold_sweat"]`.
    - The format comes from Cold Sweat 2.4.5's `InsulatorData` and `StaticInsulation` codecs.
    - On Cold Sweat's scale, leather is 5 to 7 of each. The fur set is 10 to 14 cold, the linen set 8 to 14 heat, and the Straw Hat 6 heat.
    - Linings match any `#forge:armors` piece by its `impactsvitality:lining` NBT: wool 4 cold, fur 6 cold, leather 4 heat. Cold Sweat adds every matching entry to the armor's own.
  - Checked once (Dec 2026) with Cold Sweat 2.4.5, Thirst Was Taken 1.20.1-1.4.0 and Thin Air 8.1.7 on a GameTest server:
    - All three handovers switched on.
    - Cold Sweat loaded all 12 insulators.
    - No Impact warnings or errors were logged.
  - Whether a water grade should map onto Thirst Was Taken's purity was left optional by the user, and isn't done.
  - `VitalityHandoverGameTests` checks the switches.
- **Straw Hat brim (second playtest, Dec 2026):** a wide flat brim (16 by 1 by 16 pixels, 4 pixels past the head on every side, at the hat band) is drawn around the head of a player wearing the Straw Hat in the helmet slot or Curios's head slot. It's a player render layer (`client/StrawHatBrim`, texture `textures/entity/straw_hat_brim.png`), and the hat's own armor layer is its crown. Mobs and armor stands wearing it show only the crown.

- **3.0: add-on to Cold Sweat, Thin Air and Thirst Was Taken 2 (third playtest, Dec 2026, decided by the user):**
  - **Requirements:** Cold Sweat (`cold_sweat` 2.4+), Thin Air (`thinair` 8.1+, with Puzzles Lib) and Thirst Was Taken 2 (`thirstwastaken2` 1.12+) are mandatory in `mods.toml`. The build gets them from Modrinth's Maven (`mod_requires_modrinth` in `gradle.properties`). Thirst Was Taken 1 was added afterwards (below): either edition may be installed, and edition 2 wins when both are.
  - **Links:** common code reaches the two APIs only through `link/ThirstLink` and `link/AirLink`, which the Forge module implements (`forge/link`). One mixin, `ThirstFillCaptureMixin`, targets Thirst Was Taken 2's `FillCapture` by name.
  - **Water grades:**
    - Grades map onto Thirst Was Taken 2's purity: Pure 3, Clean 2, Decent 2, Unclean 1, Dirty 0, Filthy 0, and Salt as its salt water.
    - Filthy and Decent are a Vitality mark on the stack, `impactsvitality:grade`. A mark counts only while the purity still matches it, so boiling or filtering in Thirst Was Taken 2 clears it by itself.
    - Filthy: Thirst Was Taken 2's dirty water filled where `purity.filthyFrom` (3) blocks of `#impactsvitality:dirties_water` touch it.
    - Decent: water from the Rain Barrel.
    - Through Thirst Was Taken 2's drink event, Decent water quenches `purity.decentQuenchedFactor` (0.75) as much. Dirty and Filthy water can make you throw up (`purity.vomitChances`, dirty 0.1, filthy 0.35). Throwing up cancels the drink, adds `purity.vomitExhaustion` thirst exhaustion and costs hunger.
  - **Containers:** the Wooden Cup, Tidebound Canteen, Hydration Pack and Crafting's Wooden Bucket drink with a Thirst Was Taken 2 bottle's points for their purity, then Vitality's grade.
    - Unsafe water from them can give Hunger (`purity.sicknessChances`), since they don't go through Thirst Was Taken 2's own sickness.
    - A data file (`thirstwastaken2/drinks/*.json`, 0 thirst) keeps Thirst Was Taken 2 from also matching them by name.
  - **Air:**
    - The Cloth Mask is Thin Air breathing equipment (`thinair:breathing_equipment`). The Rebreathers are also heavy breathing equipment.
    - A carried or worn Air Tank supplies air with a hose mask on: a Rebreather or Thin Air's Respirator. It works underwater and wherever Thin Air's air isn't breathable (yellow and red, lava smoke included). A low-priority `LivingBreatheEvent` handler does it, after Thin Air.
    - Tanks refill in Thin Air's green air.
    - The Hand Air Pump now fills an Air Tank in the off hand up to its rating, since Thin Air has its own Air Bladder.
  - **Pressure Gauge:** carried or in Curios's charm slot, it shows the fullest tank's PSI next to the hotbar, on the side away from the off-hand slot. CLIENT `display.pressureGauge` turns it off.
  - **Straw Hat:** it's only a Cold Sweat heat insulator (6 heat). The other insulator files went with the clothing and linings.
  - **Retired items:** the removed items stay registered, so old worlds keep them.
    - Out of the creative tab, each turns into its replacement as soon as a player carries it (`item/RetiredItems`). Old water bottles become Thirst Was Taken 2 bottles of the same grade.
    - Gear the other mods replaced becomes theirs, by registry ID: Waterskin, Copper Canteen, Iron Flask, Respirator, Air Bladder, Thermometer and Sewing Table.
    - The rest becomes its main material, and old clothing becomes the leather piece for the same slot.
    - The removed blocks (Water Filter, Copper Still, Sewing Table) disappear from old worlds.
  - **Achievements:** the tab keeps water and air branches only: Stay Hydrated, Something in the Water (throw up), Worth Its Salt, Clean Living, Skin in the Game (get a Hydration Pack), Well Watered, Hat Trick, Breathtaking (breathe from a tank), Masked Up (a tank in the Nether), It feels like… nothing, and Into Thin Air.
  - **Config:** the SERVER file keeps `purity`, `containers`, `waterBlocks`, `breathing`, `counters` and `players`. The COMMON file keeps one switch per gear item and debug.
  - **Network:** the channel (protocol 2) carries only the Hydration Pack's sip key.
- **3.1: Thirst Was Taken 1, and condition motions (Dec 2026, decided by the user):**
  - **Thirst Was Taken 1** (`thirst` `[1.3,2)`) is optional beside edition 2 (`thirstwastaken2` `[1.12,2)`, also optional). Forge cannot require one of the two, so the mod refuses to start when neither is loaded. Edition 2 wins when both are installed, and its link class is the only one loaded. Edition 1 is `mod_compiles_with_modrinth` (compiled against, not loaded by the default runs or family setups).
  - Edition 1's purity is 0 to 3 with no salt and no drink event. Salt is the stack mark `impactsvitality:salt`, which `WaterGrades.setMark` does not clear. Filthy, Decent and Salt drinks cancel `PlayerThirst.drink` and go through `Drinking.drinkWater`. The host's own grades stay with Thirst Was Taken 1. The drink mixin applies only when edition 1 is the one in use; `ThirstFillCaptureMixin` applies only when edition 2 is loaded.
  - Vitality's containers are written into edition 1's drink map as 0 thirst and 0 quenched when the server starts, the same job edition 2's drink data file does. The register event only adds a drink when the item is absent, so the map is replaced.
  - **Condition motions:** every player tick, `ConditionMotions` tells Lib's `WorkMotions` two sources. `impactsvitality:drinking` is `SIP` while the Hydration Pack's 32-tick sip cooldown is running. `impactsvitality:temperature` is `SHIVER` when Cold Sweat's body temperature is -100 or below (the point where Cold Sweat deals cold damage) and `WIPE_BROW` at 100 or above (hot damage). A sip outranks a shiver, and Crafting's craft outranks both. Spectators, and creative players while `players.exemptCreative` is on, report nothing. Held cups already use vanilla's drink pose, so they are not also a sip. Checked by `VitalityConditionMotionGameTests`.
- **3.1.b: containers hold water only:** the Insulated Flask was the only container that kept Cold Water cold or held soup, and it is retired. `ContainerContents` keeps a drink count and a purity. `impactsvitality:contents` and `impactsvitality:soup` are no longer written; an old stack is read as water of its saved purity, and the next save removes those two keys. Checked by `oldSoupTagReadsAsWater`.
- **3.2.a: fourth playtest (Dec 2026, `docs/plans/playtest-4.md`):**
  - **Respirators like Thin Air's:** the Cloth Mask, Rebreather and Netherite Rebreather are drawn the way Thin Air draws its Respirator. Worn, each is a cup over the lower face with a strap that rises over the ears to the back of the head, and the eyes stay free. The old textures had a band at eye level. As items, they are round respirators seen from the front: cloth pleats on the Cloth Mask, a brass or red filter on the Rebreathers. They are new textures of our own. Thin Air draws its Respirator on a humanoid head mesh just over helmet size, so ours keep the vanilla helmet model and only the textures change. Screenshots: `docs/screenshots/respirators-*.png`.
  - **Air Tanks refilled almost at once:** the old default refilled a tank in 30 seconds, about six times faster than breathing empties it, so a short dive refilled within seconds of surfacing. `breathing.tankRefillTicks` is now 7200 (6 minutes). The new `breathing.tankRefillDelayTicks` (200, 10 seconds) holds the refill back after the last breath from a tank. Checked by `aTankWaitsBeforeRefillingAndRefillsSlowly`.
  - **Cold Sweat's Thermometer:** Lib's `#impactslib:thermometers` was empty, so with Cold Sweat's Thermometer held, Lib and Food read no item, food or container temperatures. Vitality now adds `cold_sweat:thermometer` to the tag as an optional entry. Checked by `coldSweatsThermometerReadsLibsTemperatures`.
  - **Wiping the brow:** `WIPE_BROW` used to show for as long as the player was too hot, so the 60-tick stroke repeated non-stop. Now the player wipes their brow once, when they become too hot, and not again until the new SERVER value `gestures.wipeBrowCooldownTicks` (1200, 1 minute) has passed. Shivering still lasts as long as the cold does. `ConditionMotions.forget` clears a player's state when they leave. Checked by `browWipeIsOneStrokeWithACooldown`.
  - **Water grades on Thirst Was Taken 2's qualities:** TWT2 has four qualities: Dirty (0), Murky (1), Clean (2) and Pure (3). Before, Vitality's Dirty was TWT2's Dirty and Filthy was a mark on it, but TWT2 rarely grades natural water 0, so neither one ever showed. The new mapping:
    - Filthy is TWT2's Dirty (0), and TWT2's own Dirty water reads as Filthy.
    - Dirty is TWT2's Murky (1) with the `impactsvitality:grade` mark.
    - Unclean is Murky, unmarked.
    - Decent (Clean, marked), Clean and Pure stay as they were.
    - When TWT2 fills a bottle or bucket with Murky or Clean water, `thirst/SootyWater` (formerly `FilthyWater`) grades it by the ground around the source: Dirty from `purity.dirtyFrom` (1) blocks of `#impactsvitality:dirties_water`, Filthy from `filthyFrom` (3). Filthy lowers the stack's TWT2 quality to 0 through the new `ThirstLink.setPurity`.
    - Tooltips put Vitality's word (Filthy, Dirty, Decent) in place of TWT2's quality line, in its color, so a Dirty bottle no longer reads "Murky". Unclean keeps TWT2's word, Murky.
    - Under Thirst Was Taken 1, Dirty, Decent and Salt are the grades it lacks.
    - Checked by `waterTakenAmongSootIsDirtyOrFilthy` and `gradesMapOntoThirstWasTaken2Qualities`.
- **3.3.a: water grades are Thirst Was Taken 2's own (Dec 2026, the Vitality review, decided by the user):** TWT2 has no way to add grades: its purity is 0 to 3 (Dirty, Murky, Clean, Pure) or salty, and every part of it (cauldron block states, the waterskin's mixing, pots, the distiller, its integrations) keeps only that. Vitality's Filthy and Decent marks were lost on every transfer, and only glass bottles and buckets went through the old `FillCapture` hook, so TWT2's bowl, waterskin, canteen, flasks and drinking by hand never showed them. Vitality's containers also graded water on their own and ignored a cauldron's stored grade, so sea water poured into a cauldron came out fresh in a Wooden Cup.
  - **Grades:** `WaterPurity` is now TWT2's five: Pure (`purified`), Clean, Unclean (TWT2's Murky, shown as "Murky Water"), Dirty and Salt. Filthy and Decent are gone; old saves read `filthy` as Dirty and `decent` as Clean. The `impactsvitality:grade` mark is no longer written or read. The tooltip line swap is gone, since TWT2's own line now names the grade.
  - **Ground soiling:** `thirst/GroundSoiling` (was `SootyWater`) lowers TWT2's own grade of water in the world: one grade from `purity.dirtyFrom` (1) blocks of `#impactsvitality:dirties_water` below or on its four sides, two from `purity.filthyFrom` (3), never below Dirty. It runs on the server, at the return of TWT2's `WaterPurity.sampleAt`, the one place TWT2 grades world water, so bottles, buckets, its bowl, waterskin, canteen and flasks, drinking by hand and TWT2's sickness all agree. Cauldrons are not soiled.
  - **The hook can't crash the game:** `ThirstSamplingMixin` moved to the Forge module (it names TWT2's classes, which also clears the old annotation-processor warning). `forge/mixin/ThirstSamplingTarget` reads TWT2's jar before anything loads and checks that `static WaterQuality sampleAt(Level, BlockPos)` is still there; the mixin plugin applies the mixin only then, and the injector has `require = 0`. When the check fails, the mod logs `ground soiling off` with the reason (a warning) and runs without soiling. `ThirstWasTaken2Link` catches a `LinkageError` from TWT2's two non-API calls it can do without (`sampleAt`, `applyEffects`), logs it once, and falls back to Vitality's own grading and sickness.
  - **Vitality's containers ask TWT2:** `ThirstLink.sampleAt` (new) gives TWT2's grade for water in the world or a cauldron (its stored grade: Pure from dripstone, Clean from rain, salty if sea water was poured in). `WaterSources.purityAt` uses it for the Wooden Cup, Tidebound Canteen, Hydration Pack and cauldron filling, and for Crafting's Wooden Bucket when the source block is still there. With Thirst Was Taken 1, which grades no world water, `WaterSources.ownGrading` keeps the old rules (salt biomes, otherwise Unclean, soiled by the ground). Boiling water (Lib) is at least Clean and never loses its salt. Lib vessels (Food's campfire bucket) keep `WaterSources.vesselPurity`.
  - **Drinking from Vitality's containers:** `ThirstLink.applyDrinkEffects` (new) hands the drink to TWT2's own sickness (`WaterPurity.applyEffects` on a bottle of that grade), so a cup of Dirty water makes you ill exactly as a TWT2 bottle does. `purity.sicknessChances` and `sicknessTicks` apply only where the thirst mod has no sickness (Thirst Was Taken 1). Salt water from a container no longer gives thirst points (it used to drink as Dirty water). Vomiting stays, for Dirty water only (`purity.vomitChances`, `dirty=0.2`).
  - **Config:** `purity.decentQuenchedFactor` is removed. `purity.rainWater` defaults to Clean, like TWT2's rain cauldrons. `purity.sicknessChances` defaults to `unclean=0.2, dirty=0.5`.
  - **Thirst Was Taken 1:** its 0 to 3 now carries Dirty to Pure, so Salt is the only grade Vitality adds there.
  - Checked by `thirstWasTaken2GradesWaterOnDirtLower` and `aGlassBottleFilledThroughThirstWasTaken2IsSoiled` (through TWT2's real `sampleAt` and a real glass bottle), `cauldronsKeepTheirGradeInVitalityContainers`, `saltWaterFromAContainerQuenchesNothing`, `dirtyWaterCanBeThrownUp` and `gradesMapOntoThirstWasTaken2Qualities`.
