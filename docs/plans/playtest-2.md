# Plan: second playtest notes (Nov 2026)

Status: **done (Dec 2026), released as 2.0.a.** The plan was approved as reviewed; where the code went another way, each mod's SPEC ("Implementation changes") says why (for example, "Recipe by" lines are hidden in JEI instead of moving recipes to vanilla IDs).

Order of work: **Plan → Review Plan → Code → Finish**, for all of it.

- **Plan**: this file.
- **Review plan**: my own review is at the end (section R). Then the user reviews it, and the plan changes until approved.
- **Code**: the phases below, in order. Each milestone: code, tests, a commit and a push. Screens and HUD get screenshots.
- **Finish**: all family setups pass, all mods move to **2.0.a** (a major overhaul, so Release goes up), jars go in `releases/1.20.1-forge/`, and docs, specs and the roadmap get updated.

Points marked **(check)** are my reading of a note. Correct any that are wrong during the review.

---

## Phase 0: dependencies and build

| Mod | Requires (after) | Today |
| --- | --- | --- |
| Lib | Forge, **playerAnimator, Curios** | both optional |
| Inventory | Lib (and so Curios) | Lib, Curios |
| Food | Lib | Lib |
| Vitality | Lib | Lib, optional Curios |
| Crafting | Lib, **Salty's Realistic Forging** | Lib, optional SRF |

- `mods.toml`: the dependencies become `mandatory=true`, with the version ranges kept.
- **Build:**
  - Lib's runs and every test setup load playerAnimator and Curios.
  - Crafting's runs load SRF from `libs/`. That jar stays git-ignored and comes from the user, as it does today.
  - The setups for "Crafting without SRF" are removed.
- **Code cleanup:**
  - The "is playerAnimator here?" and "is Curios here?" branches in Lib and Vitality become direct code. They stay in their Forge modules.
  - Lib's own arm poses (`HoldMotionPoses`) stay for first person, which playerAnimator doesn't cover.
- **Other mods without Crafting:**
  - Every Inventory, Food and Vitality item keeps a vanilla-ingredient recipe for when Crafting is absent.
  - A new GameTest in each mod's "no Crafting" setup checks that each item of that mod has a recipe.
- **Docs:** CLAUDE.md "Family rules" and the specs get the new required list. The rule "every mod runs with only Lib" becomes "with only its required mods".

## Phase 1: Lib's shared systems

These are built first because several mods use them.

### 1a. Item temperature (Lib API)

- **One temperature on any item stack**, for water and food alike. This replaces the planned Cold and Frozen marks, which the note asked to rework so they also cover food.
  - Saved as NBT `impactslib:temperature` (degrees F) plus the game time it was last updated.
  - It's updated lazily: when the stack is ticked in an inventory, or when a container is opened. It moves toward its surroundings at a rate set in the config, faster in a bigger gap.
  - Stacks whose temperatures fall in the same 5° bucket still stack together. That bucket size is a config value.
- **What the player sees:**
  - Without a Thermometer, one word on the tooltip, styled like an enchantment line: **Freezing, Cold, Average, Warm, Hot**.
  - With a Thermometer in the off hand, the exact temperature of the main-hand item shows on the HUD, next to the hand bar. This is the "off-hand thermometer" note.
  - Items whose state is obvious keep only the word, even with a Thermometer: boiling soup reads "Hot", frozen water reads "Frozen".
- **Surroundings:**
  - On a player: the player's ambient temperature.
  - In a container: the container's temperature (1c).
  - On the ground: the ambient temperature at that spot.
- **What ignores it:** items in packs aren't cooled by the wearer's body. A cold bottle in a pack doesn't cool you, and you don't warm it either.

### 1b. Item weight (Lib API, used by Inventory)

- **Weight comes from recipes.**
  - At server start (and on `/reload`), Lib walks the recipe graph.
  - An item's weight is the sum of its ingredients' weights divided by the result count, taking the lightest recipe.
  - So 3 iron ingots weigh what a bucket weighs, without either being configured.
  - Tools and other unconsumed parts don't count, and loops (ingot ↔ block) are broken by taking the lightest path.
- **Raw items** (no recipe: ores, logs, dirt, mob drops) get a default:
  - Blocks: 1.0.
  - Other items: 0.1.
  - A small built-in table for raw materials: raw iron weighs an ingot, a log weighs 4 planks, and so on.
- **Config, kept simple:**
  - `weights.overrides`: a list of `item_id = weight`.
  - `weights.blockDefault` and `weights.itemDefault`.
  - Overrides also flow into everything crafted from them.
- `/impacts weight <item>` shows an item's weight and where it came from.
- The weights are computed on the server and sent to clients, so tooltips can show them. The tooltip line is optional (client config), off by default to keep things immersive.

### 1c. Containers have a temperature (Lib)

- Every block entity with an inventory (chests, barrels, packs placed on the ground, other mods' containers through the item-handler capability) gets a temperature. It starts at the biome and height ambient.
- Ice Cubes inside (Phase 4) pull it down. Being next to a heat source (Lib's existing heat-source list: furnaces, fires, lava) pushes it up.
- Saved in a per-level `SavedData`, keyed by position, so vanilla blocks need no mixin. Entries are removed when the block goes.
- **Attached Thermometer:**
  - Right-click a container with a Thermometer to attach it. The Thermometer is used up and comes back when the block breaks.
  - Looking at the container then shows its exact temperature on the HUD.
  - Opening it shows the temperature in the screen's title bar.
  - Without one, the screen shows the word (Cold, Warm...).

### 1d. Gloves (Lib)

- **Items:**
  - Leather Gloves: vanilla recipe, or Leather Panels with Crafting.
  - Work Gloves: leather and wool.
  - Durability is used by the tasks below.
- They go in Curios's **hands** slot. Lib now requires Curios, and Lib's data gives players the `hands` slot.
- **Without gloves:**
  - Breaking logs and other wood blocks by hand: half a heart of damage every 4th block, with a sound and the hurt tilt.
  - Hammering, knapping and grinding with a stone or wooden tool: a 10% chance per blow of a splinter for half a heart.
  - Picking from sweet berry bushes and handling cactus: thorns damage.
- Every number is a server config value. **(check: which other tasks should hurt?)**

### 1e. Shift-to-expand tooltips (Lib helper)

- One Lib helper for every mod's item hints:
  - Normally: one gray line, "[Hold SHIFT to show how to use]".
  - Holding Shift: the full text. It's split into titled parts ("Hands:", "Paper:"...) in aqua, like the reference screenshot, and wrapped to a readable width.
- **Crafting** moves all its hints to it. That's the note for Crafting, and the other mods follow for consistency **(check)**.
- **Not copied from SRF:** the layout idea only. No SRF text, keys or code.

## Phase 2: Inventory

### 2a. One pack screen, like a chest

- **Look:** the pack screen uses vanilla's chest look: the chest background, 9 slots per row, the player's inventory below.
- **One screen for both packs:** when both a back pack and a chest pack are worn, they open together in one screen.
  - The back pack's rows come first, then a thin divider labeled with each pack's name, then the chest pack's rows.
  - Each keeps its own items (two containers, one menu).
  - Shift-click fills the back pack first, then the chest pack.
- **Scrolling:** when the packs have more rows than fit (6 rows on screen, like a large chest), a scroll bar appears and the mouse wheel scrolls. The slot positions update per scroll step.
- **What stays:** the sort button sorts each pack separately. The open-pack keys still open the combined screen.
- **Chest slot:** only the Satchel (tier 1) and Backpack (tier 2) can go there. The others are refused, with a hint. That means the Curios `body` slot tag lists only those two, plus a check in our own code.

### 2b. Pack weight and slowdown

- **Each pack's own weight:**

  | Pack | Satchel | Backpack | Frame Pack | Explorer's | Expedition | Netherite | Ender |
  | --- | --- | --- | --- | --- | --- | --- | --- |
  | Weight | 0.5 | 1.5 | 0 | 3 | 4.5 | 6 | 0 |

  It roughly follows the room the pack adds. Every value is in the config.
- **(check)** "All backpacks worn past the Frame Pack should slow the player down; the Frame Pack shouldn't (along with the Ender Pack)":
  - The Explorer's, Expedition and Netherite Packs slow you directly, by their own weight.
  - The Frame Pack (its frame carries the load) and the Ender Pack don't.
  - The Satchel and Backpack are light, so they have no direct slowdown either.
  - What's inside any pack still counts toward encumbrance (2c).
- The Frame Pack loses its current flat slowness effect.

### 2c. Encumbrance (Project Zomboid-like)

- **Carried weight** is everything in the inventory, both hands and the cursor, plus each worn pack's own weight and its contents' weight times the pack's reduction (2d).
- **Capacity** is `encumbrance.capacity`, 25 by default. Over capacity, the Heavy Load level rises:

  | Level | Load (×capacity) | Effects (defaults, all configurable) |
  | --- | --- | --- |
  | 1 | > 1.0 | walk −10%, hunger and thirst drain +10% |
  | 2 | > 1.25 | walk −25%, no sprinting past a short burst, jump −15% |
  | 3 | > 1.5 | walk −45%, no sprinting, jump −35%, fall damage +25% |
  | 4 | > 2.0 | walk −70%, can't jump, can't swim up, fall damage +50% |

- **Display:**
  - A small weight icon next to the hand bar shows the level. It's empty below level 1.
  - The inventory screen shows "Weight 18.4 / 25".
  - Both can be turned off in the client config.
- **Config:** `encumbrance.enabled`, the capacity, each level's threshold and each effect's size, weight from armor (on or off, off by default), and exempt items. Creative and spectator players are exempt.
- Strength gives a configurable capacity bonus per level.

### 2d. Pack enchantments

These are enchantments on packs only (an `impactsinventory:pack` enchantment category), from the enchanting table and the anvil.

| Enchantment | Levels | Effect (defaults) |
| --- | --- | --- |
| Floating Bag | I–V | Contents weigh 15% less per level (75% at V). From III, a dropped pack floats on water for 20 s (config), then sinks normally. |
| Pull Ups | I–V | Contents weigh 10% less per level (50% at V). I–II: falls 10% slower and 15% less fall damage. III–V: falls 30% slower and 40% less damage, unless sneaking. |
| Feathering | I–II | The pack's own weight is 50% less per level (none at II). |

- Floating Bag and Pull Ups exclude each other.
- **The full-negation rule:** Feathering II together with Floating Bag V or Pull Ups V removes all of that pack's weight and encumbrance. That's a rule in the code, so the percentages can change without breaking it.

## Phase 3: Vitality

### 3a. HUD and thirst display

- **Temperature dial:** done in 1.0.c. It shows only with a Thermometer, centered, with no numbers. Container and item readings come from 1a and 1c.
- **No thirst numbers in tooltips by default:** the tooltip line from the QoL pass is off by default (client config `tooltips.thirstValues`).
- **With AppleSkin installed** (optional, compile-only):
  - Water drops are drawn in the tooltip, right after AppleSkin's food icons.
  - The thirst bar flashes the thirst a held drink would restore, the way AppleSkin previews hunger.
  - This uses AppleSkin's `TooltipOverlayEvent` and its HUD timing. The code lives in `forge/compat/appleskin` and loads only with AppleSkin.

### 3b. Water grades

- **Grades, best first:** Pure, Clean, Decent, Unclean, Dirty, Filthy. Salt water stays a separate kind.
- **Where each comes from:**
  - Filthy or Dirty: collected next to natural blocks (dirt, mud, gravel, sand, clay, leaves; a tag, `#impactsvitality:dirties_water`). It's Filthy if 3 or more of those blocks touch the water, Dirty if 1–2. Swamps and rivers have a config bias.
  - Unclean: any other natural water.
  - Decent: rain (the Rain Barrel, a cauldron filled by rain).
  - Clean: filtered or boiled water.
  - Pure: distilled water from the Copper Still. For now it does nothing more than Clean.
- **Effects:**
  - Clean and Pure are safe.
  - Decent has a small Parched chance, and Unclean the current chance.
  - Dirty and Filthy have a higher Parched chance plus **vomiting**: a chance to throw up, with a sound, particles and the gesture. Throwing up costs hunger and thirst points and clears food effects.
- **Treatment:**
  - The Water Filter removes the soot: Filthy → Unclean, Dirty → Unclean.
  - Boiling makes Clean, but only from Unclean or Decent water. Dirty water has to be filtered first.
  - The Still makes Pure.
- **Items:** one bottle item per grade: `filthy_water`, `dirty_water`, `unclean_water` (kept), `decent_water`, `clean_water`, and `purified_water` (kept, renamed "Pure Water").
- **Existing items:**
  - `cold_water` turns into Pure Water with a Cold temperature in your inventory.
  - Canteens and other containers save the grade in NBT, using the same grade names.
  - No item is deleted.
- **Cold and Frozen** are temperatures (1a), not separate items.
  - A cold or frozen bottle in your inventory, not in a pack, slowly cools you while it warms up. A frozen bottle can't be drunk until it thaws.
- **Boiling cauldron:**
  - Filling a bottle takes one water level and gives Clean water.
  - **(check)** "purified water on first use only; after that it drains the cauldron and gives no water": I read this as a bug report. Today the first bottle works, and later ones take water and give nothing. I'll fix it so each bottle takes a level and gives one bottle until the cauldron is empty.
- **Water Filter and Copper Still tooltips:** what goes in, what comes out, and how long it takes. These use the shift-to-expand helper from 1e.

### 3c. Masks

- **Damping the Cloth Mask:** right-click while wearing it, with a water bottle in the off hand.
  - Decent water or better gives a damp mask.
  - Water worse than Decent gives a **Dirty Mask**: it blocks less smoke and can make you cough.
  - Washing it with Clean water fixes it.
- **Rebreathers:** durability only. The seconds of air are removed, and each second of use wears it.

### 3d. Air

- **Activity drain:** air loss scales with what you're doing, like hunger's exhaustion.
  - Idle: 0.5×. Walking: 1×. Sprinting or swimming fast: 2×. Jumping and attacking add bursts.
  - Every multiplier is in the config.
  - This applies underwater and in bad air.
- **Air Tanks drain underwater too:** a tank supplies your air while you're underwater, using its stored air. Today a tank doesn't drain there.
- **Tanks in PSI:**
  - Each tank has a rating (Air Tank 3000 PSI, Reinforced Tank 4500; config) and a current pressure in NBT.
  - Breathing drains PSI at a rate per second, scaled by activity.
  - The compressor can fill past the rating (to 120%).
  - Over the rating, each fill step has a chance to burst the tank: it breaks, with a bang, knockback and damage.
  - A tank above its rating also leaks back down toward it.
  - The tooltip shows the PSI and the rating.
- **Bottled Air:** one use gives all of it at once (a full bar).
- **Hand Air Pump (wooden):** an early-game item. Hold right-click with an Air Bladder in the off hand to pump it full in about 5 s, with a hold motion. It can't fill tanks.

### 3e. Heat from blocks

- Standing near a furnace, smoker, blast furnace (while lit), campfire, fire, lava or magma warms you. The strength falls off with distance, up to 3 blocks (config).
- Today the ambient check misses lit furnaces.
- Lib's heat-source table is the single list for this, so other mods' heaters can join it through Lib's API.

### 3f. Temperature armor and the sewing table

- **Sewing Table** (block): the place to add or remove armor linings.
  - Slots: the armor, the lining material, needle and thread.
  - The screen shows the warmth and cooling before and after.
  - It replaces the hidden Bone Needle crafting and anvil routes, which keep working as alternatives **(check)**.
- **Dedicated armor:**
  - **Cold weather:** Fur Hood, Fur Coat, Fur Trousers and Fur Boots (rabbit hide and leather; high warmth).
  - **Hot weather:** Linen Wrap (head), Linen Shirt, Linen Trousers and Sandals (from wheat/straw fiber and string; high cooling).
  - Both sets have low protection, like leather.
  - They're worn in armor slots. The hoods and wraps also fit Curios's head slot.

### 3g. Compatibility

- **Cold Sweat installed:** Vitality turns off its own temperature system (body temperature, ambient, the dial, gestures from temperature, the effects). Cold Sweat handles heat. Vitality's linings and temperature armor register as Cold Sweat insulation, through its data files.
- **Thirst Was Taken (1 or 2) installed:** Vitality turns off its own thirst system. Its waters still work as items, and TWT's own purity system takes over drinking. **(check: should our water grades map onto TWT's purity levels?)**
- **"Thin Air" installed (check):** I read "along with Thin Air" as the Thin Air mod. When it's installed, Vitality turns off its own air system (thin air at height, bad air) and keeps only the masks and tanks.
- Each of these is detected at startup, logged, and can be forced in the COMMON config.

## Phase 4: Food

### 4a. Spoiling

- **Every food item spoils:** vanilla foods, Food's items, and other mods' foods through `#impactsfood:spoils`, which defaults to every edible item.
- **Freshness:**
  - Saved as an "expires at" game time in NBT (`impactsfood:expires`), rounded to the hour so stacks still merge.
  - Temperature changes the rate: Freezing ×0 (paused), Cold ×0.5, Average ×1, Warm ×1.5, Hot ×2.5. It follows the item's temperature from 1a.
- **Default shelf lives**, in Minecraft days, all in the config per item or tag:
  - Raw meat: 2. Cooked meat: 4. Bread: 6. Crops: 8.
  - Dried and salted foods: 30. Honey and sugar: they never spoil.
- **What spoiling looks like:**
  - Tooltip words: Fresh, Stale, Spoiling, plus the exact time left with a Thermometer **(check)**.
  - Spoiled food turns into Rotten Food (compostable). Meat turns into Rotten Flesh.
  - Eating stale food has a small sickness chance.
- **In containers:** food spoils based on the container's temperature (1c). It's worked out when the container is opened, so nothing ticks in unloaded chunks.

### 4b. Ice cubes

- Fill a Glass Bowl (new: glass, from Lib or Food) or a vanilla bowl with water, using a bottle or by dipping it.
- The bowl of water freezes when its item temperature reaches Freezing: in a cold biome, in a container with ice or snow, or in a pack outside. It then becomes a Bowl of Ice Cubes, which empties into 4 Ice Cubes and gives the bowl back.
- **Ice Cubes:** in a container, they keep it Cold or Freezing while they melt. They melt faster in warm places. Each one cools a stack of food or water by contact in the crafting grid.
- **With Vitality:** a bottle and an ice cube make a Cold bottle (it replaces the old Cold Water recipe).

### 4c. Hot Pebbles

- No damage when held in the main hand. The off hand still burns without gloves (1d) **(check)**.
- The timer is removed. A pebble has a temperature (1a) and cools toward its surroundings: fast in snow or water, slowly in hot biomes. It's "Hot" while it's hot enough to boil.

### 4d. Food tooltips and visuals

- **Preparation hints on vanilla foods** through the shift-to-expand helper: wheat ("grind into flour, bake..."), potatoes, carrots, beetroot, raw meats, fish, eggs, milk and others. Each says what Food can turn it into.
- **"Raw" warnings removed:** the name says it.
- **Boiling:** the vessel (cauldron, stone boiling pot) draws a small copy of each item inside, floating and bobbing on the water like campfire cooking, and spinning slowly.
- **Grinder bowl:**
  - The filled bowl uses a different sprite per content (wheat, seeds, sugar cane... and a generic "ground" look for others).
  - The bowl and the Grinding Stick get tooltips: put the item in the bowl, hold the stick in the other hand, hold right-click.

## Phase 5: Crafting

### 5a. Loose tools fall apart

- Mining or attacking with a loose (unhammered) item breaks it apart.
- It drops the ingredients of its recipe in front of the player, with a crack sound. The recipe is looked up, so it matches whatever recipe made it, and nothing is lost.
- The tooltip already says it needs hammering. That line moves into the shift text (1e), and the short line says "Unfinished".

### 5b. Tooltips like SRF's

- Every Crafting hint ("next step", "made from", hammering, molds, tables) moves to the shift-to-expand helper from 1e.

### 5c. Results shown properly (check)

- I read "the finished product shown as a tiny icon doesn't cut it" as the timed craft's progress. While a timed craft runs, the result is drawn small inside the progress arrow.
- New look: the result sits in the output slot at full size, faded, and a fill sweeps up over it as the craft progresses. It turns solid when it's done.
- **(check: if you meant something else, such as loose items showing a tiny result icon, say which.)**

### 5d. "Recipe by ..." lines

- JEI adds "Recipe by Impact's Realistic Crafting" when a recipe's ID is in a different namespace from the item it makes. That happens for every vanilla item we re-recipe under `impactscrafting:`.
- **Fix:** recipes that replace a vanilla item's recipe use the vanilla recipe's own ID (`minecraft:...`). The "Only one Impact mod may override a given vanilla recipe" rule already guarantees no clashes.
- New recipes for vanilla items that have no vanilla recipe to replace keep our namespace. If JEI still shows the line for them, Lib's JEI plugin hides it (JEI has no switch for this, so it would be a tooltip filter) **(check)**.

## Phase 6: immersion fixes

- **Straw Hat:** a 3D brim model that sticks out from the head, with a wide flat brim, instead of the flat helmet overlay. It renders in the armor slot and the Curios head slot.
- **Results** (see 5c).

## Finish

1. Every module builds. Each mod's GameTests pass, and the new tests cover each milestone above.
2. Family setups are updated for the new required mods: all with playerAnimator and Curios; Crafting's with SRF; new setups for AppleSkin, Cold Sweat and Thirst Was Taken if their jars can be fetched (otherwise noted as untested).
3. **Multiplayer:**
   - A dedicated-server run with two mock players covers synced state: encumbrance, pack screens, item temperatures, gloves.
   - The new network messages raise each mod's protocol version.
4. Screenshots of every new screen and HUD piece go into the review.
5. All five mods move to **2.0.a**. The jars and the zip go in `releases/1.20.1-forge/`.
6. CLAUDE.md, the five SPECs ("Implementation changes"), `docs/API.md`, and ROADMAP.md (ticked) are updated.

---

## R. My review of this plan

**Risks**
- **Size:** this is bigger than any earlier pass, roughly a new mod's worth per phase. I'll commit after each milestone so nothing is lost and you can stop it at any point.
- **SRF as required:** Crafting's tests can only run with the SRF jar in `libs/`. If a later session lacks the jar, Crafting can still be built, but not tested.
- **Recipe weights:** Crafting rewrites hundreds of recipes, so derived weights must be computed after Crafting's recipes load. I'll recompute on every datapack reload and add a check that no item ends up weighing 0 or more than 64.
- **Water and food performance:** item temperature and spoiling are lazy (worked out when a stack is looked at or ticked in an inventory), so loaded chests don't tick every item.
- **Stacking:** temperature buckets and hourly expiry rounding keep most stacks merging. Stacks that differ by more won't merge. That's intended, and it's how TerraFirmaCraft-style spoiling behaves.
- **Downloads:** AppleSkin is here (your upload). Cold Sweat, Thirst Was Taken and Thin Air must be downloaded to test them. If their hosts are blocked, I'll code against their documented data formats and mark them untested.

**Choices I made where the notes left room** (each marked **(check)** above)
- Pack slowdown: by weight, only past the Frame Pack (2b).
- Cold and Frozen became a general item temperature (1a), as the "may need rework" note suggested.
- Boiling cauldron: treated as a bug, fixed so each bottle uses a level (3b).
- "Thin Air" read as the Thin Air mod (3g).
- 5c read as the timed craft's progress icon.
- Shift tooltips for every mod, not only Crafting.

**Order:** Lib comes first, because Inventory needs weights, Vitality and Food need temperatures, and Crafting needs the tooltip helper. Inventory, Vitality, Food and Crafting follow.
