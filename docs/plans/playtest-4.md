# Fourth playtest: changes and bug fixes, split by mod (Dec 2026)

The user's list, sorted into the mod that owns each item, so each area's session can take its own part (see
`docs/HANDOFF.md` for branches and file ownership). Numbers in brackets are the item's line in the user's original
list. Questions for the user are marked **Q**; answers get written in under the item before work starts.

Items that touch two mods name the owner first and the helper second. Mods still meet only through Lib's API, tags
and shared items (CLAUDE.md, "Family rules").

## Lib (`impacts-lib/`)

Lib owns the shared systems these items run through: hot items and gloves, spoilage, tool crafting and the recipe
book.

1. **Hot items burn fast** [16]. Holding a hot item (the Hot Pebble, a hot mold) deals damage at the pace of fire
   ticks (every 10 ticks), not slower. Lib's hot-item handling (`temperature/ItemTemperatures`, `#impactslib:cool_handled`).
2. **Hot items in the off hand** [38]. The off hand can't hold a hot item either (the Bucket Mold was the example).
   - **Answer:** the Bucket Mold isn't a hot item at all: it never burns, and either hand may hold it. The off-hand
     rule is for the items that are still hot.
3. **Gloves make hand breaking vanilla speed** [4, 5]. Lib's gloves (`gloves/Gloves`) give back vanilla speed when
   breaking hand-breakable blocks. The slower bare-hand speed itself is Crafting's (below); Lib provides the glove
   check.
4. **Tool crafting in the recipe book** [40]. Recipes whose tool stays in the grid (pebbles, knives, chisels, axes):
   - The pebble (and any other tool) isn't shown as an ingredient in the vanilla recipe book.
   - Clicking such a recipe doesn't fill the table.
   - Without the tool showing, recipe unlocks never progress.
   - Lib's `crafting/ToolCraftingRecipe` is `isSpecial()`, which hides it from the recipe book; it needs a real
     recipe-book entry (with the tool as a placed ingredient) and the book's auto-fill. Crafting's tiered tables need
     the same.
5. **Freshness when food stacks** [46, 47].
   - Cooked food taken off a cooking slab stacks only in pairs. Likely each pair gets a different spoil timestamp,
     so the stacks don't merge.
   - When foods with the same freshness label merge, the stack takes the **lowest** freshness, so topping up an
     almost-stale stack with fresh food doesn't refresh it.
   - Food's slab code (and any other source) needs to write timestamps that merge.

## Inventory (`impacts-inventory/`)

Every bug here was found on **4.1.a** (`build/mods`), Carry On included. Carry On picking up a wheelbarrow [31] is a
real 4.1.a bug.

### Changes
1. **Spinning wheelbarrow wheels** [7]. The wheel turns with distance moved; the Wagon's wheels too.
2. **Wheelbarrows built in place** [8]: craft the body, place it, then use a cart wheel on it to finish it.
   - **Answer:** the Wagon too: place its body, then add its four wheels one by one.
   - Still open, for the session to propose:
     - The bodies come from the Wheelwright's Bench, and the wheel recipes move off the cart recipes.
     - An unfinished body holds items but can't be moved.
     - Breaking it gives back the body and any wheels already on it.
3. **Keyed chests that look like chests** [9-13].
   - The Keyed, Netherite and Obsidian Keyed Chests become retextured vanilla chests: the chest model, lid and
     opening animation, with a keyhole latch.
   - New **Stone** and **Iron** Keyed Chests.
   - New plain **Stone, Iron, Obsidian and Netherite Chests**, each made first and then keyed.
   - Every keyed chest takes 2.5 times as long to break as its material's block. The config value is
     `locks.breakTimeMultiplier`.
   - **Answer:** the plain material chests hold 27 slots each and, like vanilla's, two side by side join into a
     double chest. The keyed ones become chest-shaped too and should join the same way.
   - Still open: whether the plain Obsidian and Netherite Chests are blast-proof like their keyed versions.
4. **Elytra while over-encumbered** [14]. Gliding sinks much faster from over-encumbered up. Untested by the user;
   check it first.
   - **Answer:** gravity grows smoothly with weight: the further past capacity, the faster you sink. There are no
     steps per state. The scale is a config value (`encumbrance.elytraGravityPerExcessWeight`, or similar).
5. **Number keys 1-4 swap pockets** [20]. Key N swaps the main hand with pocket N. The swap takes a short,
   animated moment (`hotbar.pocketSwapTicks`, under a second).
6. **Punch Cutter costs levels** [21]: 2 levels per Key and 8 per Lock, like an enchanting table (on top of the iron).
7. **Leather-Lined Chest and Leather-Lined Barrel** [25]. Each has 54 slots and holds only items that provide
   nutrition. **Answer:** Inventory owns them.
   - "Provides nutrition" is any edible item, plus water and drink containers.
   - Other mods' items are named by tag or ID at runtime: Vitality's and Thirst Was Taken 2's containers, Food's foods.
   - A new tag, `#impactsinventory:lined_storage_accepts`, lets packs add more.

### Bugs
1. Pushing a wheelbarrow, it glitches and turns erratically [29].
2. The Wagon attaches to the player's back and can't be let go [30].
3. A wheelbarrow's inventory only opens by sneak-right-clicking its very bottom; elsewhere Carry On picks it up
   [31]. 4.1.a puts carts in `#carryon:entity_blacklist`. Check that the tag stops Carry On, and that the open
   gesture works on the whole hitbox.
4. Wheelbarrows can't be hit and broken [33].
5. In creative mode, the inventory label and the encumbrance text overlap on the backpack screen [34].
6. Carried blocks count toward encumbrance, with their contents [39]. Done in 4.1.a; verify in a real game.
7. No sleeping while encumbered [42].
8. The Key shows backwards in the main hand [43]. Fix its item model's hand transforms.
9. After cutting one key, no other Key or Lock can be put into the Punch Cutter [44]. Likely the result slot
   blocks it, or the input slot only takes iron. Find out which.

## Crafting (`impacts-crafting/`)

1. **Slower bare-hand breaking; the pebble restores vanilla speed** [4].
   - Breaking any block a bare hand can break is slower than vanilla, and a pebble gives vanilla speed.
   - The pebble loses durability like a tool and gets the proper tool tags.
   - Lib's gloves also give vanilla speed (Lib item 3).
   - **Answer:** bare hands break at **half** vanilla speed (config `handBreaking.bareHandSpeed`, 0.5) on every
     block a bare hand can break.
   - A pebble (or Lib's gloves) restores vanilla speed on all of them.
2. **Wood hurts bare hands** [6]. Breaking wood by hand deals a very light poison-like damage while you break it.
   - **Q:** something like half a heart every few seconds of breaking, never below one heart? Do gloves stop it?
3. **The Bucket Mold deals no damage** [19]. It isn't a hot item, so either hand can hold it (answered; see Lib item 2).
4. **"Next:" hints become recipe unlocks** [24]. Picking up a material unlocks every part made from it in the
   recipe book. For example, oak unlocks Panels and Trimmed Planks. The hint text goes, to cut clutter.
   - **Q:** do Food's "Next:" hints go too, or only Crafting's? Do the unlocks need Lib item 4 first? They are
     only useful once those recipes show in the book.
5. **Bugs:**
   - An axe with logs in the Makeshift Table doesn't work [36].
   - An axe can't make Trimmed Planks [37].
   - Making shaped stone also makes stone pebbles [41]. Fix:
     - Pebbles alone in the grid make shaped stone.
     - Pebble + stone makes more pebbles.
     - Pebbles from pebble + stone currently lose durability and don't stack; they should come out whole and
       stackable.

## Food (`impacts-food/`)

1. **Hot cauldrons burn** [15]. Standing in a boiling cauldron burns you. **Q:** standing in a boiling cauldron
   only, or also touching (standing against) a hot cauldron? Is the damage like standing in fire?
2. **Food on plain slabs** [17]. Food can be put on any regular slab, where it doesn't cook.
   - A campfire under a plain slab with food on it burns the food instantly and grants the new achievement
     **"Cutting Corners"**.
   - On a wooden slab, the slab catches fire too.
   - **Answer:** a hidden achievement, not needed for "Well Fed".
3. **Taking food off a Cooking Slab with only two hands** [18]. It's hard to grab. Make it easy: for example, an
   empty-hand click takes one item, and a sneak-click takes everything at once (through give-or-drop).
4. **Food sources of the stacking bug** [46]. The fix is Lib's (Lib item 5); Food's slab code has to write merging
   timestamps.

## Vitality (`impacts-vitality/`)

1. **Respirators like Thin Air's** [22, 23]. Vitality's other respirator kinds match how Thin Air shows its
   respirator, both worn and as an item. They cover only the lower face and leave the eyes free.
2. **Bugs:**
   - The Air Tank refills instantly when you surface into air [27]. Cause unknown.
   - Holding Cold Sweat's thermometer hides the container and food temperatures [28].
   - Not every water quality addition shows in Thirst Was Taken 2 [45]. **Q:** which ones are missing (salt,
     unclean, purified, or something in the tooltip or the HUD)?
   - The sweat-wiping gesture repeats far too often [35]. Give it a cooldown (a config value) and play it only on
     a change of state.

## More answers (Dec 2026)
- **Crafting, wood [6]:** half a heart every 3 seconds of breaking wood bare-handed, never below 1 heart. Gloves or a pebble prevent it. Config values: `handBreaking.woodDamage`, `handBreaking.woodDamageIntervalTicks` (60), `handBreaking.woodDamageFloor`.
- **Crafting and Food, "Next:" hints [24]:** both mods drop the "Next:" lines; materials unlock their recipes in the recipe book instead.
- **Food, cauldron [15]:** standing inside a boiling cauldron burns like fire. Touching (standing against) a hot cauldron deals a small hit.
- **Vitality, Thirst Was Taken 2 [45]:** the Filthy and Dirty tiers are missing. The user presumes TWT2 replaced Dirty with its own Murky. Check TWT2's quality levels, and map Vitality's tiers onto the ones it has.
- **Still open:** whether the plain Obsidian and Netherite Chests are blast-proof. Default for the Inventory session: yes, like their keyed versions.
