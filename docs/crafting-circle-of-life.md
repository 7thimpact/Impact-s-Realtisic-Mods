# Plan: the circle of life for Impact's Realistic Crafting (Dec 2026)

Status: **planned.** Nothing here is built yet. It's the next piece of work for Crafting after 3.0.a, and it ships as **3.1.a**: a new feature, so an iteration under `CLAUDE.md`'s versioning.

`impacts-crafting/SPEC.md` stays the source of truth for what's built. This plan adds one system on top of it and renames nothing the spec defines. When a milestone lands, its rules move into SPEC.md under "Implementation changes", as `CLAUDE.md` asks.

**Decided by the user (Dec 2026):**

- Crafting should feel like an ample circle of life with parts.
- This grows the built mod. It isn't a redesign.
- There's no repair. The circle closes by things coming apart: a good returns to the parts tree when it's taken apart or when it wears out.
- The catalog widens too: recipes that still keep their vanilla shape get parts where it makes sense.
- Crafting only. Food, Inventory and Vitality aren't touched.

Sections 1 to 5 are the design. Sections 6 to 9 are for whoever builds it. Sections 10 to 12 are the work order, and the decisions to confirm come last.

## 1. The circle

Today the crafting tree only runs one way: raw material, starting part, shared part, item. Then the item is used until it vanishes. A tool that breaks is gone, a Makeshift Table that falls apart drops nothing, and nothing built can be taken back into its parts.

The circle adds the way back, in four beats:

- **Born.** Parts are joined into a good.
- **Used.** The good works, and what it works with wears.
- **Ended.** It's taken apart, or it wears out. The parts that were only joined come back. The parts that wore turn into scrap. Fasteners and raw materials are spent either way.
- **Reborn.** The parts and the scrap climb back into the tree, and the next good is built from them.

Three rules carry it:

1. **What was joined can be taken apart.** Put a good in a crafting grid with the tool that matches how it's joined, and its parts come back.
2. **What wears out gives back what doesn't wear.** A tool that breaks drops its handle. A table that falls apart drops what was pried onto it.
3. **A part that wore out turns into scrap, and scrap climbs back up.** A stone head shatters into a pebble, nine pebbles make cobblestone, and cobblestone makes the next head.

It feels ample for three reasons. Every joined good takes part, because the dismantle recipes are worked out from the catalog instead of being listed by hand. Loot and mob drops are the same items, so a village door, a skeleton's bow and a raid's crossbows are all parts waiting to come out. And parts live several lives: one Trimmed Stick outlives many heads.

There is still no repair. The rules in sections 2 and 3 keep taking apart from refreshing anything: a head or a blade goes into a tool once, and a used good never gives back the part that wore.

## 2. Taking apart

### Where and how

- It happens in any crafting grid: the 2×2 inventory grid, both Makeshift Tables and the Crafting Table. The good goes in with a tool, the timer runs, and the parts come out of the output slot.
- Dismantle recipes are ordinary Lib tool-crafting recipes (`impactslib:tool_crafting`). Nothing new is needed for them to be timed, tier-checked, shift-clicked in batches, filled in by JEI's + button or played with the crafting work motion.
- The tool stays in the grid and takes 1 use, like a trimming tool.
- The first part is the recipe's result. The other parts arrive through Lib's Give or drop, so with Inventory installed they respect locked pockets, and whatever doesn't fit lands at the player's feet.
- Nothing is held in hand. Lib's hold-to-use needs an item's own class to opt in, and a door or a pickaxe is a vanilla item. The grid is also where the good was built, so taking it apart reads as un-crafting.

### What comes back

Every ingredient of a joined recipe has one of three return kinds.

| Return kind | Comes back | For |
| --- | --- | --- |
| **KEPT** | Always, new or used | Parts and goods that were joined, not changed: handles, panels, frames, casings, hinges, plates, a chest's bucket, a jukebox's diamond |
| **WORN** | Only while the good is unused. Once it's used, each unit leaves scrap instead | The part work wears out: tool heads and blades, a bow's stave, a leather armor's panels, a shield's panels |
| **SPENT** | Never | Fasteners (Twine, Iron Rivets, Mortar), which are cut, sheared or crumbled, and base materials, which were smelted, glued or burnt in |

Parts come back new: no damage, no uses. Fasteners never come back, so something is always lost.

- **Wood.** A part that keeps a wood comes back in the good's wood: birch doors give birch panels. Many goods don't keep one (a Loom, a Bookshelf, a Shield, a Bed Frame), and their parts come back in oak.
- **Tags.** When a recipe takes a tag, Crafting's own part from that tag comes back. `#impactscrafting:iron_plates` gives Iron Plates, whoever else makes plates.

### Which goods can be taken apart

A recipe can be undone when it joins different things: at least two kinds of non-tool ingredients, and at least one of them comes back.

- Something made of one thing alone was cut or pressed, not joined. Slabs, stairs, walls, buttons, polished stone, Wooden Panels, Chest Tops, Iron Rods and Stone Casings stay one-way. So do Wool from String Clumps and Paper from Paper Pulp.
- The tool on a row (a pebble, a chisel, shears, the Bone Needle) never counts as an ingredient.
- A good finished by hammering is undone from the recipe of its loose item, so a pickaxe gives back what the loose pickaxe was made of. Loose items themselves aren't taken apart: they already fall apart in hand.
- Fasteners are never undone (Mortar is a mixture, not an assembly). Mixtures aren't either: concrete powder gives back no sand.
- A few vanilla recipes that Crafting keeps on purpose join finished goods (a chest boat is a chest and a boat). Those get hand-written dismantle recipes, listed in section 5.
- A good that holds things must be empty before it can be taken apart.

Everything else follows from the catalog by the rules above. The exceptions are written once, in `DismantleRules` (section 6).

### The tool

The tool that takes a good apart is the one that matches how it was joined.

| Joined by | Shown in the recipe by | Tool |
| --- | --- | --- |
| Hammering or rivets | A loose item that's finished by hammering, or Iron Rivets among the ingredients | `#impactscrafting:hammers` (a Stone Pebble works) |
| Mortar | Mortar among the ingredients | `#impactscrafting:chisels` (new: the Flint Chisel and the Iron Chisel) |
| Sewing | The Bone Needle as the tool | Shears, as in the carpet recipe |
| Twine | Twine among the ingredients | `#impactscrafting:trimming_tools` |
| None of those | Panels and hinges, frames and plates, casings and mechanisms | `#impactscrafting:hammers` |

When several fit, the first line in the table wins.

### Batches

Many catalog recipes make several of a thing from parts that can't be split: 3 Wooden Panels and 2 Stone Hinges make 3 doors. A dismantle recipe takes the smallest batch that gives whole parts back.

- The batch is the recipe's result count divided by the greatest common divisor of that count and of every returning ingredient's count.
- 3 doors give back 3 panels and 2 hinges. 2 trapdoors give back 2 panels and 1 hinge. 4 rails give back 2 Iron Rods and 1 Trimmed Stick (the recipe makes 8 from 4 rods and 2 sticks). 8 iron bars give back 3 Iron Rods.
- The most any batch needs is 8 goods and the tool, which fills a 3×3 grid exactly. Anything that needs more than one good needs a table.

### Unused and used

- **Unused** means no durability spent: no damage on a vanilla tool, no `uses` tag on one of Crafting's. Everything else counts as used, even after one hit.
- When nothing in a good wears, it has one dismantle recipe, and it gives the same parts new or used.
- When something in it wears, it has two. The unused one gives the KEPT and the WORN parts. The used one gives the KEPT parts and scrap for each WORN part.
- A used recipe that would give nothing back isn't written. Used shears can't be taken apart.

**Why used goods don't give back worn parts.** If they did, a bow at half durability could be taken apart for its stave and restrung, and a leather chestplate could be resewn from its own panels. That's repair by another name. As it stands, a used bow is worth a Wood Scrap, and new panels always take new leather.

**Assemblies take whole goods.** The dispenser's recipe takes an unused bow. Otherwise a worn bow could go into a dispenser and come out new. The tree check fails any assembly that takes a worn good apart.

### Examples

Counts are per batch. "Hammer" includes the Stone Pebble.

| Good | Joined from | Tool | Unused gives | Used gives |
| --- | --- | --- | --- | --- |
| Door (3) | 3 Wooden Panels + 2 Stone Hinges | hammer | 3 panels + 2 hinges | the same |
| Fence gate | 2 Fence Posts + Wooden Panel + Stone Hinge | hammer | all of it | the same |
| Chest | Wooden Bucket + Chest Top + 2 Stone Hinges | hammer | all three | the same |
| Ladder (3) | 3 Trimmed Sticks + Twine | trimming tool | 3 Trimmed Sticks | the same |
| Book | 3 Paper + Leather Strip + Twine, sewn | shears | 3 Paper + Leather Strip | the same |
| Bed (each color) | Bed Frame + Comforter + Sheet, laid in the world | shears | all three | the same |
| Boat | Boat Hull + 2 Oars | hammer | hull + oars | the same |
| Lever | Stone Hinge + Trimmed Stick | hammer | both | the same |
| Furnace | Stone Casing + Stone Hinge | hammer | both | the same |
| Jukebox | Note Block + Diamond | hammer | both | the same |
| Redstone lamp (new) | Wooden Frame + Glass + Glowstone + 2 Redstone | hammer | frame, glass, glowstone | the same |
| Dropper | Stone Casing + Redstone Mechanism | hammer | both | the same |
| Dispenser | Dropper + an unused Bow | hammer | both | the same |
| Rails (4) | 2 Iron Rods + 1 Trimmed Stick | hammer | both | the same |
| Unriveted Iron Door | 2 Iron Plates + Iron Hinge + 2 Iron Rivets | hammer | 2 plates + hinge | the same |
| Piston | Piston Head + Stone Casing + Redstone Mechanism + Iron Rod | hammer | all four | the same |
| Iron Saw, Iron Hammer, Iron Chisel, Flint Chisel | ingots or flint + a Trimmed Stick | hammer | 1 Trimmed Stick | the same |
| Wooden pickaxe, axe or hoe | head + 2 Trimmed Sticks | hammer | head + 2 sticks | 2 sticks + 1 Wood Scrap |
| Stone pickaxe, axe or hoe | head + 2 Trimmed Sticks | hammer | head + 2 sticks | 2 sticks + 1 Stone Pebble |
| Wooden or stone sword, shovel | head + 1 Trimmed Stick | hammer | head + 1 stick | 1 stick + 1 scrap |
| Bow | Bow Stave + 2 Twine | trimming tool | Bow Stave | 1 Wood Scrap |
| Crossbow | Bow Stave + Wooden Panel + Iron Plate + Tripwire Hook + Twine | trimming tool | stave, panel, plate and hook | panel, plate and hook + 1 Wood Scrap |
| Fishing rod | 3 Trimmed Sticks + Twine | trimming tool | 3 Trimmed Sticks | 3 Wood Scraps |
| Shield | 3 Wooden Panels + Iron Plate + Iron Rivets | hammer | 3 panels + plate | plate + 3 Wood Scraps |
| Leather chestplate | 5 Leather Panels + Twine, sewn | shears | 5 Leather Panels | 5 Leather Strips |
| Flint and Steel (new) | Iron Plate + Flint | hammer | both | the plate |
| Shears (new) | 2 Iron Plates + 1 Iron Rivets (the pivot), then hammered | hammer | 2 Iron Plates | nothing, so there's no used recipe |
| Anvil (new) | 3 Iron Blocks + 4 Iron Plates | hammer | all seven | the same |
| Makeshift Table | 4 Planks | hammer | 4 Planks | 4 Wood Scraps |
| Makeshift Stone Table | 2 Flint + 4 Smooth Stone | hammer | 2 Flint + 4 Smooth Stone | 2 Flint + 4 Stone Pebbles |
| Dye Vat | Wooden Bucket + 2 Twine | trimming tool | a new Wooden Bucket (only when empty) | the same |

### Walkthrough: six village doors

1. **Take them apart.** You picked up 6 birch doors and want panels for fence gates. Put 3 doors and a Stone Pebble in the 2×2 grid. The batch of three is what the 2×2 can hold.
2. **Wait.** The timer runs as long as the door's own craft, one depth deeper: 50 ticks.
3. **Collect.** You get 3 Birch Wooden Panels and 2 Stone Hinges. The pebble lost a use.
4. **Repeat** with the other three. Shift-clicking the output runs the batches one after another.
5. **Build.** Two panels and two hinges go into gates. Nothing was created, and nothing vanished.

### What it costs

Taking apart spends one tool use and one table use (at a Makeshift Table), and it takes time. It gives back no more than the good was built from, so running craft and dismantle in a circle makes nothing. Shift-clicking respects the timer, as every timed craft does.

Taking apart needs no higher table than its ingredients ask for. A door comes apart in the 2×2 grid with a pebble, and so does an iron door, since finished goods aren't in the tier tags. The parts it gives still need their own table before they can be used.

## 3. Wearing out

A good that wears out gives the same parts as its used dismantle recipe, without needing the tool. What doesn't wear comes back, and each worn part leaves scrap.

| What wears out | Gives back | Scrap |
| --- | --- | --- |
| Wooden or stone tool | Its Trimmed Sticks | 1 Wood Scrap or 1 Stone Pebble per head |
| Bow | Nothing | 1 Wood Scrap |
| Fishing rod | Nothing | 3 Wood Scraps |
| Crossbow | Wooden Panel, Iron Plate, Tripwire Hook | 1 Wood Scrap |
| Shield | Its Iron Plate | 3 Wood Scraps |
| Leather armor and horse armor | Nothing | 1 Leather Strip per Leather Panel |
| Flint and Steel | Its Iron Plate | None |
| Iron Saw, Iron Hammer, Iron Chisel, Flint Chisel | Its Trimmed Stick | None |
| Iron Tweezers, Bone Needle | Nothing, since no part survives | None |
| Wooden Bucket | Nothing | 5 Wood Scraps |
| Makeshift Table | Nothing | 4 Wood Scraps |
| Makeshift Stone Table | 2 Flint | 4 Stone Pebbles |

- **Vanilla-damage goods** (the wooden and stone tools, bows, armor, shields, Lib's grinder items) break through `ItemStack.hurtAndBreak`. A Mixin there hands the stack to `WornOutParts` just before it's destroyed.
- **Uses-tracked goods** are removed by whoever spent the last use. Crafting gives the parts where it does that itself: `Hammering` (a hammer wearing out), the Wooden Bucket's last pour, and grid crafts, where Lib's `ToolCrafting.onCrafted` reports a tool that broke.
- **Tables.** `TieredCraftingMenu.fallApart` drops a worn-out table's parts next to the grid items.
- Parts go through Give or drop. When the wearer isn't a player, they drop on the ground.
- A loose tool is unchanged: used to mine or hit, it still falls apart into everything it was made from (`LooseToolBreaking`), because nothing in it has worn yet.

Iron never turns into scrap. SRF's full version recycles iron scraps, and the "no tools" jar registers no such item, so Crafting makes none and hands out none. Iron comes back as whole Iron Plates, Rods and Hinges, or not at all.

## 4. Return routes

Scrap is only part of the circle if it can become a part again.

| Scrap | Comes from | Climbs back up |
| --- | --- | --- |
| Stone Pebble | Stone heads, stone tables | 9 make cobblestone (exists), and cobblestone makes Shaped Stone |
| Leather Strip | Leather armor, leather cut with a trimming tool | **New:** 6 Leather Strips + (Bone Needle) make 1 Leather Panel |
| Wood Scraps | Wooden heads, staves, rods, buckets, tables | Furnace fuel and compost, as today. Compost grows the next tree |
| String Clump | Wool's own part | 2 make wool (exists). No cloth wears out, so nothing turns into one |

Six strips is what two leather make, the same as the Leather Panel's own recipe, so the new recipe adds a use for salvaged strips without making leather go further. It loads under `impactscrafting:recipe_enabled`, like the other shared-part recipes.

Wood Scraps don't go back into planks. Planks keep their wood and scraps don't have one.

## 5. Widening the catalog

### Recipes that get parts

Each row replaces its vanilla recipe, so it's switched off by the same rules as the others. Each also gets its dismantle recipe, as the examples show.

| Vanilla item | Crafting recipe | Table | Finish | Category |
| --- | --- | --- | --- | --- |
| Shears | 2 Iron Plates + 1 Iron Rivets | Stone | hammer (a new loose item, `loose_shears`) | `iron` |
| Flint and Steel | Iron Plate + Flint + (Iron Hammer) | Stone | table | `iron` |
| Anvil | 3 Iron Blocks + 4 Iron Plates, in vanilla's shape | Stone | table | `iron` |
| Detector Rail (6) | 6 Iron Rods + Trimmed Stick + Redstone | Stone | table | `redstone` |
| Activator Rail (6) | 6 Iron Rods + 2 Trimmed Sticks + 2 Redstone Torches | Stone | table | `redstone` |
| Clock | Iron Plate + Redstone + Gold Ingot + (Iron Tweezers) | Crafting | table | `redstone` |
| Powered Rail (6) | 6 Gold Ingots + 4 Iron Rods + 2 Trimmed Sticks + Redstone | Crafting | table | `redstone` |
| Redstone Lamp | Wooden Frame + Glass + Glowstone + 2 Redstone | Crafting | table | `redstone` |
| Turtle Helmet | 5 Scutes + Twine + (Bone Needle) | Makeshift | table | `combat` |

- Shears join the riveted goods: their rivet is the pivot, and hammering drives it home. Their tooltip and the hammering hint read like the Unriveted Iron Door's.
- The anvil keeps vanilla's shape, with Iron Plates where vanilla has ingots.
- A **Chipped Anvil** and a **Damaged Anvil** (vanilla's damaged states) get dismantle recipes only: 3 Iron Blocks + 2 Iron Plates, and 3 Iron Blocks + 1 Iron Plate.
- The audit counts these nine recipes as "replaced", so 561 becomes 570. None of them is overridden today.

### Vanilla recipes that are already assemblies

These keep their vanilla recipe. Each gets a hand-written dismantle recipe under `impactscrafting:dismantle/`, loaded with `impactscrafting:dismantling_enabled` alone, since they don't depend on a catalog category.

| Vanilla item | Joined from | Take apart with | Gives back |
| --- | --- | --- | --- |
| Sticky Piston | Piston + Slimeball | hammer | Piston |
| Trapped Chest | Chest + Tripwire Hook | hammer | both |
| Glow Item Frame | Item Frame + Glow Ink Sac | hammer | Item Frame |
| Jack o'Lantern | Carved Pumpkin + Torch | hammer | both |
| Chest Boat and Chest Raft (9 woods) | Boat + Chest | hammer | both |
| Chest, Furnace, Hopper and TNT Minecart | Minecart + the block | hammer | both |

Three aren't undone, and the tree check lists them with the reason: Carrot on a Stick and Warped Fungus on a Stick, because vanilla's recipe takes a worn fishing rod, and a Writable Book, because it's made of raw materials.

### Not widened, and why

| Vanilla recipes | Reason |
| --- | --- |
| Torches, Soul Torches, Jack o'Lantern's recipe | They're the one early recipe the spec deliberately kept easy (decided Nov 14, 2026). Trimmed Sticks would double the wood in the first thing every new player needs, and a torch never wears out, so it adds nothing to the circle |
| Storage blocks (packing and unpacking) | They're the base materials the depth table, Lib's weights and SRF all build on. Rebuilding them would ripple into every craft's time |
| Metal tools and armor | SRF forges them. With the "no tools" jar they keep vanilla recipes, and they break the vanilla way |
| Endgame items, other stations' recipes, special recipes, brewing, banner patterns | No parts in them |
| Spyglass, Brush, Lightning Rod | They're copper, and Crafting has no copper parts |
| Bamboo Mosaic, Hay Bale, Target, Nether Brick Fence, Purpur Pillar, Decorated Pot | One material pressed or cut, or a decoration with no parts |

## 6. Names this plan defines

These names stay exactly as written (`CLAUDE.md`). Everything else follows the code rules.

### IDs

| Kind | Name | What it is |
| --- | --- | --- |
| Recipe ID | `impactscrafting:dismantle/<good>` | The recipe that takes an unused good (or any good with nothing that wears) apart. `<good>` is the forward recipe's own path, or the hammered good's name |
| Recipe ID | `impactscrafting:dismantle_worn/<good>` | The same for a used good, when something in it wears |
| Recipe ID | `impactscrafting:leather_panel_from_strips` | 6 Leather Strips + (Bone Needle) → 1 Leather Panel |
| Ingredient | `impactscrafting:unused` | `{"type": "impactscrafting:unused", "item": "..."}`: that item with no damage, no `uses` tag and nothing inside |
| Ingredient | `impactscrafting:worn` | `{"type": "impactscrafting:worn", "item": "..."}`: that item once it has any damage or a `uses` tag |
| Tag | `#impactscrafting:fasteners` | `twine`, `iron_rivets`, `mortar`. Fasteners are SPENT, and a recipe that makes one is never undone |
| Tag | `#impactscrafting:chisels` | `flint_chisel`, `iron_chisel`, and SRF's Point Chisel (`realisticforgingores:chisel`) as a `"required": false` entry |
| Condition | `impactscrafting:dismantling_enabled` | True while `features.dismantling` is on. Reads the COMMON config, like `overhaul_enabled` |
| Trigger | `impactscrafting:good_dismantled` | A dismantle recipe's result was taken |
| Trigger | `impactscrafting:good_worn_out` | A good wore out and gave its parts. Takes an optional `item` predicate |
| Counter | `impactscrafting:goods_dismantled` | Goods taken apart, counted per good |

- One new item, `loose_shears`, which follows `LooseIron`. No new blocks, recipe types or sounds.
- The two ingredients are custom ingredients, written like Lib's `impactslib:water_bottle`. JEI shows the worn one with its durability nearly spent.
- A dismantle recipe carries three conditions: its forward recipe's own, `impactscrafting:recipe_enabled` with its own ID (so `recipes.disabled` can drop it), and `impactscrafting:dismantling_enabled`.

### Config

| File | Key | Default | Meaning |
| --- | --- | --- | --- |
| COMMON | `features.dismantling` | `true` | Goods can be taken apart, and a worn-out good gives back its parts |
| SERVER | `wornOut.scrapsPerPart` | `1` | Scraps each worn-out part leaves, when a used good is taken apart or wears out |
| SERVER | `achievements.salvageRightsKinds` | `10` | Different goods taken apart for "Salvage Rights" |
| SERVER | `achievements.takenApartGoods` | `100` | Goods taken apart for "Nothing Goes to Waste" |

`wornOut.scrapsPerPart` is applied when the craft runs, through Crafting's tool-crafting overrides, the way `woodScraps.perCraft` is. The recipes themselves carry 1 scrap per worn part.

### Classes

Packages follow `CLAUDE.md`'s table: `com.impact.realisticcrafting` in `common` and `com.impact.realisticcrafting.forge` in `forge`.

| Class | Module | Package | Role |
| --- | --- | --- | --- |
| `PartReturn` | common | `recipe` | The enum `KEPT`, `WORN`, `SPENT` |
| `DismantleRules` | common | `recipe` | What datagen can't infer: which parts are WORN, which raw materials are KEPT, which recipes aren't undone, and the hand-written rows |
| `WornOutParts` | common | `item` | Gives a worn-out good its parts, through Give or drop |
| `ItemStackMixin` | common | `mixin` | Catches a vanilla-damage good as it breaks. Added to `impactscrafting.mixins.json` |
| `UnusedItemIngredient`, `WornItemIngredient` | forge | `crafting` | The two custom ingredients, registered the way Lib registers `water_bottle` |
| `DismantlingEnabledCondition` | forge | `condition` | The feature's recipe condition |
| `CraftingDismantleRecipes` | forge | `datagen` | Works out and writes every dismantle recipe |
| `DismantlingCategory` | forge | `compat.jei` | The JEI page, "Taking Apart" |
| `CraftingCircleGameTests` | forge | `gametest` | The tree check and the end-to-end tests |

Additions to existing classes:

| Class | Added |
| --- | --- |
| `CraftingFeature` | `DISMANTLING("dismantling", ...)` |
| `CraftingLogCategories` | `DISMANTLE = "dismantle"` |
| `CraftingServerConfig` | `WornOutSettings scrapsPerPart`, and the two achievement numbers |
| `CraftingTags` | `FASTENERS`, `CHISELS` |
| `CraftingTriggers` | `GOOD_DISMANTLED`, `GOOD_WORN_OUT`, `GOODS_DISMANTLED_COUNTER` |
| `VanillaRecipeReplacements` | The nine rows of section 5 |
| `SrfTagEntries` | SRF's Point Chisel in `#impactscrafting:chisels` |
| `LooseIron` | `SHEARS("loose_shears", "shears", "item/shears", "Unriveted Shears", Finish.RIVETS)` |

### What datagen writes

A derived recipe, as datagen writes it from the acacia door's own recipe. The conditions let it follow the wood category, be dropped on its own, and follow the feature.

```json
{
  "type": "impactslib:tool_crafting",
  "conditions": [
    { "type": "impactscrafting:overhaul_enabled", "category": "wood", "recipe": "impactscrafting:acacia_door" },
    { "type": "impactscrafting:recipe_enabled", "recipe": "impactscrafting:dismantle/acacia_door" },
    { "type": "impactscrafting:dismantling_enabled" }
  ],
  "ingredients": [
    { "item": "minecraft:acacia_door" },
    { "item": "minecraft:acacia_door" },
    { "item": "minecraft:acacia_door" }
  ],
  "tools": [{ "tag": "impactscrafting:hammers" }],
  "result": { "item": "impactscrafting:wooden_panel", "count": 3, "nbt": "{wood:\"minecraft:acacia\"}" },
  "byproducts": [{ "item": "impactscrafting:stone_hinge", "count": 2 }]
}
```

The used bow's recipe:

```json
{
  "type": "impactslib:tool_crafting",
  "conditions": [
    { "type": "impactscrafting:overhaul_enabled", "category": "combat", "recipe": "impactscrafting:bow" },
    { "type": "impactscrafting:recipe_enabled", "recipe": "impactscrafting:dismantle_worn/bow" },
    { "type": "impactscrafting:dismantling_enabled" }
  ],
  "ingredients": [{ "type": "impactscrafting:worn", "item": "minecraft:bow" }],
  "tools": [{ "tag": "impactscrafting:trimming_tools" }],
  "result": { "item": "impactscrafting:wood_scraps", "count": 1 }
}
```

## 7. How it's built

### Dismantle recipes are worked out, not listed

`CraftingDismantleRecipes` runs after every catalog class, so the forward recipes stay the only place a good's parts are written down. A new assembly gets its dismantle recipe by itself.

1. **Collect** every grid recipe the catalog writes (shaped, shapeless and tool-crafting) and every hammering recipe.
2. **Find the good.** When a grid recipe makes a loose item that hammering finishes, the good is the finished item.
3. **Group the ingredients.** Tools never count. A tag counts as Crafting's own item in that tag, so `#impactscrafting:iron_plates` gives Iron Plates.
4. **Skip** a recipe with fewer than two groups, one that makes a fastener, one listed as not undone, or one where nothing comes back.
5. **Assign return kinds.** Fasteners and base materials are SPENT. `DismantleRules` names the parts that are WORN and the raw materials that are KEPT (a jukebox's diamond, a lamp's and a daylight detector's glass and glowstone, a flint and steel's flint, an anvil's iron blocks). Crafting's parts and the goods it makes are KEPT. Everything else is SPENT.
6. **Keep the wood.** A part that keeps a wood takes the good's wood, or oak when the good has none.
7. **Size the batch** (section 2).
8. **Pick the tool** (section 2).
9. **Write.** The input is `impactscrafting:unused` when something wears, or the plain item when nothing does. The first returning group is the result, with its wood. The rest are byproducts. When something wears, write `dismantle_worn` too, unless it would give nothing back.

`DismantleRules` also holds the hand-written rows: the Makeshift Tables, the Wooden Bucket, the Dye Vat, the anvil family, the 16 beds (laid in the world, so there's no grid recipe to read) and the vanilla assemblies of section 5.

**The forward recipes don't change.** After milestone 1, `runData` must write the same forward recipe files as before, plus the new ones. One forward recipe does change: the dispenser takes an unused bow. The nine widened rows and the strip recipe are new.

### Things that read every recipe

- **The depth table** ignores dismantle recipes as ways to make their results. A Stone Pebble has no recipe today and is depth 0; it has to stay that way, or every craft time would move. A dismantle itself is timed by the usual rule.
- **Lib's weights** skip dismantle recipes too (a Lib request, section 9). A worn bow's recipe makes Wood Scraps its result, and Lib would otherwise weigh a scrap like a bow.
- **The recipe audit** counts the nine widened rows as replaced. Lib's conflict checker must pass with every dismantle recipe loaded.
- **Achievements.** Dismantle results don't count toward "Master Craftsman".

### Player feedback

- **Tooltip.** Every good that can be taken apart gets a "Taking apart" section behind Shift, through Lib's `ExpandableTooltip`, in the client's tooltip event. It names the tool and the parts, for an unused and for a used good where they differ. It follows `nextStepHints`.
- **JEI.** The dismantle recipes get their own page, "Taking Apart", and leave Lib's Tool Crafting page (a Lib request, section 9). JEI's uses view lists a good's dismantle recipe under the good, so the tree browses backwards too.
- **The tables' screens** need nothing new.
- **Logging.** Everything logs under the new `dismantle` category: `taken apart` (player, good, parts, tool uses left), `worn out` (player, good, parts, scrap), `table worn out`, and `skipped` at datagen time for each recipe the rules leave out, with the reason.
- **Dump.** `/impacts dump held` adds what the held good gives back, new and used.

### Achievements

Six achievements join the "Humble Beginnings" tab, beside the steps they belong to.

| Achievement | How to get it | Unlocks after | Type |
| --- | --- | --- | --- |
| **Second Time Around** | Take something apart | Hammer Time | task |
| **Handle With Care** | Have a wooden or stone tool wear out | Second Time Around | task |
| **Chip Off the Old Block** | Have a Makeshift Stone Table fall apart | Handle With Care | task |
| **Salvage Rights** | Take apart 10 different kinds of things | Second Time Around | goal |
| **Nothing Goes to Waste** | Take apart 100 things | Salvage Rights | challenge |
| **Back in the Stitch** | Sew a Leather Panel from 6 Leather Strips | Sew What? | task |

- "Second Time Around" and "Salvage Rights" use `impactscrafting:good_dismantled` and, through `impactslib:count`, the `goods_dismantled` counter (`distinctItems` for the ten kinds).
- "Handle With Care" and "Chip Off the Old Block" use `impactscrafting:good_worn_out` with an item predicate (`#minecraft:wooden_tools`, `#minecraft:stone_tools`, and the stone table).
- "Back in the Stitch" and "Nothing Goes to Waste" use vanilla's `recipe_crafted`.

### Code rules

The four skills in `.claude/skills/` apply (`variable-structure`, `self-documenting-code`, `clean-naming-coding`, `never-nesting`), with Java casing.

- **One source of truth.** A good's parts are written once, in its forward recipe. The dismantle recipes, the tooltips and the worn-out parts all read that.
- **Variable structure.** Config paths stay three levels or fewer (`achievements.salvageRightsKinds`) and every value has a default. What's looked up by key is named for it: `DismantleRules.returnsByRecipe`.
- **Clean naming.** Names say what they do (`WornOutParts`, `scrapsPerPart`), with no abbreviations and no `Utils` class. Units are in names where they could be doubted (`useTicks`).
- **Never nesting.** Check the unhappy paths first and return.

A sketch of the last one, not final code:

```java
public static void give(ServerPlayer player, ItemStack wornOut) {
    List<ItemStack> parts = partsOf(player.level(), wornOut);
    if (parts.isEmpty()) {
        return;
    }
    parts.forEach(part -> ImpactsItems.giveOrDrop(player, part));
    CraftingTriggers.GOOD_WORN_OUT.trigger(player, wornOut);
    LOG.debug(CraftingLogCategories.DISMANTLE, "worn out", "player", player.getScoreboardName(),
            "item", ResourceIds.itemId(wornOut.getItem()), "parts", parts.size());
}
```

## 8. Family and Salty's Realistic Forging

- **SRF's scope stands.** The user's spec says to leave what SRF covers to SRF. This plan adds no ore processing, no forging and no iron scrap.
- **No recipe clash.** SRF's 20 recipes make none of the goods in this plan. Its Smithing Anvil is `IBI` / `_I_`, and Crafting's anvil keeps vanilla's shape.
- **No item with two routes.** SRF makes none of Crafting's outputs today (`impacts-crafting/docs/srf-notes.md`), and the new rows keep that true. A GameTest in `CraftingSrfGameTests` asserts it, which closes the hand-off's open Crafting item.
- **One new optional entry.** SRF's Point Chisel goes into `#impactscrafting:chisels` as `"required": false`, through `SrfTagEntries`, and into the notes' table. `CraftingSrfGameTests` also takes a mortared good apart with it.
- **No Impact mod imports another's classes.** Food and Inventory meet the circle through shared items only. Their own goods get no dismantle recipes here; Food can write some later with Lib's `ForeignRecipeBuilder`.
- **Inventory.** Parts that don't fit drop at the player's feet, because Give or drop already respects locked slots.
- **One owner per vanilla recipe.** The nine widened rows belong to Crafting; the audit records it.

## 9. Lib requests and shared files

Lib changes are additive, and go through the Lib area or the user, as `docs/HANDOFF.md` says. Each one bumps Lib's change letter.

| # | Request | Why |
| --- | --- | --- |
| 1 | `WeightCalculator` skips recipes whose ID starts with a listed path. Suggested: a SERVER list `weights.ignoredRecipes` (`modid:path/`), holding `impactscrafting:dismantle/` and `impactscrafting:dismantle_worn/` | Wood Scraps would otherwise weigh what a bow does (section 7) |
| 2 | Lib's JEI plugin lets another mod's plugin take recipes out of the Tool Crafting page | A few hundred dismantles shouldn't flood the page that teaches trimming |
| 3 | `ToolCraftingRecipeBuilder.byproduct` takes an `ItemStack` | A fence gate gives back Fence Posts and a Wooden Panel of the same wood, and a Bed Frame a Wooden Frame and Trimmed Planks. Only the result can carry a wood today |
| 4 | Later, optional: `UsesDurability.use` reports a worn-out item with its player, as `ToolCrafting.onCrafted` does | A Wooden Bucket that spends its last use in another mod's hands (Food's stone-boiling pot) gives no parts today |

Requests 1 to 3 are needed by the end of milestone 2. Request 4 can wait.

Shared files aren't changed by this plan. When the first milestone lands, `docs/HANDOFF.md`'s Crafting section should point here, and that's a hand-back note for the user.

## 10. Milestones

Each milestone compiles, runs and is playable before the next one starts, and follows the checks in `docs/HANDOFF.md`. This session works on the `glm` branch, as the user directed. Wood is the reference case throughout, as the wooden pickaxe was for the original spec.

1. **Taking apart, wood.** `PartReturn`, the two ingredients, the condition, the feature switch and the log category. `CraftingDismantleRecipes` derives the wood catalog's recipes (doors, trapdoors, fences, gates, signs, ladders, boats, chests, barrels) and the JEI page shows them.
2. **Taking apart, the rest of the catalog.** Stone, iron, redstone, combat, textiles, beds, the shared parts, the grinder items and the hand-written rows. The tree check turns on: every joined recipe has a dismantle recipe or a reason.
3. **Wearing out.** `WornOutParts`, `ItemStackMixin`, the three places Crafting spends a last use itself, and the tables.
4. **The return route.** 6 Leather Strips make a Leather Panel.
5. **Widening the catalog.** The nine rows, the loose shears, the anvil family and the vanilla assemblies.
6. **Polish.** Tooltips, the dump section, the six achievements, lang.
7. **Finish.** The audit and conflict check with SRF, every family setup, the version bump to 3.1.a, and the rules moved into `impacts-crafting/SPEC.md`.

## 11. Acceptance criteria

- [ ] Three birch doors and a pebble in the 2×2 grid make 3 Birch Wooden Panels and 2 Stone Hinges. The timer runs and can't be skipped.
- [ ] A new bow and a trimming tool make a Bow Stave. A bow that was used once makes 1 Wood Scrap.
- [ ] A new leather chestplate and shears make 5 Leather Panels. A used one makes 5 Leather Strips.
- [ ] A stone pickaxe that wears out in hand gives its 2 Trimmed Sticks and 1 Stone Pebble through Give or drop. Nothing is deleted when the inventory is full.
- [ ] A wooden pickaxe taken apart new gives its head back. Taken apart used, or worn out, it never does.
- [ ] A Makeshift Table that falls apart drops 4 Wood Scraps. A Makeshift Stone Table drops 2 Flint and 4 Stone Pebbles.
- [ ] A dispenser can only be built with an unused bow.
- [ ] With `features.dismantling` off, no dismantle recipe loads and a worn-out good breaks the vanilla way.
- [ ] `wornOut.scrapsPerPart` changes the scrap a used bow gives and the scrap a worn-out stone pickaxe gives.
- [ ] No dismantle recipe gives back more than its forward recipe takes. The tree check passes: every joined recipe has a dismantle recipe or a listed reason, nothing is undone that shouldn't be, and no assembly takes a worn good.
- [ ] Craft times don't move. Planks still take 10 ticks and a chest 40, and a Stone Pebble is still depth 0.
- [ ] A Wooden Panel and a Wood Scrap weigh the same with the dismantle recipes loaded and without them.
- [ ] With the wood category off, the doors' recipes and their dismantle recipes are gone together. Listing `impactscrafting:dismantle/oak_door` in `recipes.disabled` drops that recipe alone.
- [ ] Lib's conflict checker passes with every dismantle recipe and SRF loaded, and the audit counts the nine widened rows as replaced.
- [ ] SRF's Smithing Hammer and Point Chisel take goods apart, looked up by registry ID.
- [ ] Before and after milestone 1, `runData` writes the same forward recipe files.
- [ ] Every event under the `dismantle` category writes its line with default settings.
- [ ] Crafting runs with only Lib and SRF, and every family setup that includes it passes.

## 12. Tests

`CraftingCircleGameTests` holds the tree check and the end-to-end tests. Each is one GameTest on Lib's empty template.

**The tree check**

- Every grid recipe with two or more ingredient groups has `dismantle/<good>`, unless `DismantleRules` lists it with a reason.
- Every recipe with a WORN part has `dismantle_worn/<good>`, and no other recipe does.
- For every dismantle recipe, each returned count times the batch is no more than its forward ingredient count.
- No assembly whose result can be taken apart takes a damageable good unless that good's ingredient is `impactscrafting:unused`.
- No SRF recipe makes a Crafting output.

**End to end**

- The doors, the bow and the chestplate from the acceptance list, crafted at a Makeshift Table with `CraftingTestGrids`.
- A worn-out tool: `ItemStack.hurtAndBreak` to the last point in a mock player's hand, then the parts are in the inventory.
- The two tables worn out through `TieredCraftingMenu`.
- Craft times, the pebble's depth and the two weights, with the feature on and off through `ConfigOverrides.withValue`.
- Conditions: the wood category off, and one dismantle recipe disabled.

**By hand in a client** (`tools/client-screenshot.sh`): the Shift tooltip on a door, the JEI page, and the parts landing at the player's feet when the inventory is full.

## Decisions to confirm

1. **Torches stay vanilla.** The approved outline listed them as candidates to widen. I left them out for the reason in section 5. Say so if you want them moved to Trimmed Sticks.
2. **Storage packing stays vanilla.** Same, and for the same kind of reason.
3. **Used means any use at all.** One hit makes a bow "used". The other option is a threshold, half its durability, which is more forgiving but lets players refresh a half-worn item.
4. **The return kinds of a few parts are judgment calls:** a shield's panels wear, a fishing rod's sticks wear, a redstone torch's redstone is spent, a painting's wool is spent.
5. **The six achievement names** are proposals.
6. **Metal tools with the "no tools" jar** stay out of the circle. They keep vanilla recipes and break the vanilla way.
7. **Parts of a good that doesn't keep a wood come back in oak.** A Loom built from spruce gives oak parts. The other choices are leaving those goods alone, or making them keep their wood like doors do.
8. **Finished metal goods come apart in the 2×2 grid**, since finished goods aren't in the tier tags. An iron door and a pebble give Iron Plates early. They're unusable until the Makeshift Stone Table, so it's no shortcut, but a tier could be added for taking apart if you want one.
