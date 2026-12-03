# Impact's Realistic Mods: working rules

Read this file first in every session, then [docs/HANDOFF.md](docs/HANDOFF.md) (the work is split between several AI sessions, Dec 2026: branches, file ownership, open work by area), then [ROADMAP.md](ROADMAP.md) (what comes next) and the `SPEC.md` of the mod you are working on.

## The project

- Five mods in one Gradle workspace (the specs call it `impacts-dev`):

  | Folder | Mod ID | Package |
  | --- | --- | --- |
  | `impacts-lib` | `impactslib` (required by every other mod) | `com.impact.lib` |
  | `impacts-inventory` | `impactsinventory` | `com.impact.realisticinventory` |
  | `impacts-food` | `impactsfood` | `com.impact.realisticfood` |
  | `impacts-vitality` | `impactsvitality` | `com.impact.realisticvitality` |
  | `impacts-crafting` | `impactscrafting` | `com.impact.realisticcrafting` |

- Each mod folder holds `SPEC.md` (the design, and the source of truth), `common/` (code and data that compile against vanilla Minecraft) and `forge/` (Forge-only code, `mods.toml`, run configurations). A `neoforge/` module gets added at port time.
- Platform order: Minecraft 1.20.1 Forge until every mod is established, then NeoForge 1.20.1, then Forge and NeoForge for each version from 1.20.2 up to 1.21. **No Fabric.**

## How a session works

- Work one milestone at a time, in ROADMAP.md's order.
- For each milestone: implement it, run the checks below, tick it off in ROADMAP.md, commit and push.
- Stop to report and ask for review after a milestone, unless the user has asked you to keep going. The current goal is to finish all mods: keep going, and save questions for the end of a major task (a whole mod).
- The base branch is `claude/minecraft-mods-dev-tz2j7p`. While the work is split between sessions, each session works on its own branch, `claude/minecraft-mods-dev-tz2j7p-<area>`, and changes only the files its area owns (`docs/HANDOFF.md`).
- If a spec and the real Minecraft or Forge API disagree, follow the API. Record the change under "Implementation changes" at the end of that mod's SPEC.md.

## Checks before every commit

- `./gradlew build`
- `./gradlew :<mod>:forge:runData` whenever generated data changes. Never hand-edit files under `src/generated/`.
- `./gradlew :<mod>:forge:runGameTestServer`, which must exit with code 0. Each GameTest run deletes the run folder's Impact config files first (`run/config/impactslib`, `run/world/serverconfig/impactslib`), so tests always check the default values.
- `./gradlew runFamilyTestSetups` before finishing a mod: every family setup in `test-setups/` must pass. Crafting's runs and every setup with Crafting or `setup_srf=true` need SRF's jar in `libs/`, as `realisticforgingores-4.1.6.jar` or under its download name, `realisticforgingores - no tools -4.1.6-forge-1.20.1.jar` (copied to the first name, `gradle/srf-jar.gradle`).
- Before a release: `tools/multiplayer-check.sh test-setups/all-four <output.png> [steps]` starts the setup's dedicated server (offline mode, in `run-server/`), joins it with a client, runs the steps, and fails on any Impact warning or error on either side.
- HUD and screen work: take screenshots with `tools/client-screenshot.sh <mod folder or test-setups/<name>> <output.png> [steps]` (a setup's folder starts a client with exactly that setup's mods). It starts the mod's Quick Play client on a virtual display in a copy of the GameTest world with cheats on, then runs the steps: chat commands, `key:<name>` presses, `click:`/`rclick:`/`move:<x>,<y>` mouse steps, `rdown`/`rup` to hold the right button, `keydown:`/`keyup:<key>` to hold a key (`Shift_L` to sneak), `wait:<seconds>`, and `shot:<file>` extra screenshots. It needs `xdotool` and ImageMagick (`apt-get install -y xdotool imagemagick`).

## Versions and jar names

- Every change that ships gets a new version. Jars are named `impacts<mod>-<Minecraft version>-<release>.<iteration>.<change>.jar`, for example `impactsfood-1.20.1-1.0.b.jar`.
  - **Release** (number): major changes and overhauls. Resets iteration to 0 and change to `a`.
  - **Iteration** (number): smaller but noticeable changes, such as a new feature. Resets change to `a`.
  - **Change** (letters): every other change, bug fixes included.
- `mod_version` in each mod's `gradle.properties` holds `<release>.<iteration>.<change>`. Bump only the mods that changed.
- Change letters go `a` … `z`, then `za` … `zz`, then `zza` …, so that Forge's version ordering (Maven's) keeps them in order. Never put a digit after a letter: Maven reads `a1`, `b2`, `m3` as alpha, beta and milestone versions, which count as older than the release.
- History: the first build was 1.0.a (shipped as 1.0.0); 1.0.b fixed the missing mixin refmaps in Food and Vitality; Vitality 1.0.c changed the temperature dial; 2.0.a (every mod) is the second playtest's overhaul (`docs/plans/playtest-2.md`); 3.0.a (Inventory, Food, Vitality, Crafting; Lib 2.1.a) is the third playtest's add-on pivot (`docs/plans/playtest-3.md`).

## Code rules

- Follow the four skills in `.claude/skills/` on every change: `variable-structure`, `self-documenting-code`, `clean-naming-coding`, `never-nesting`. Use Java casing: camelCase members, PascalCase types, UPPER_SNAKE_CASE constants.
- **Names a spec defines stay exactly as written.** That covers:
  - mod, item, block, tag and trigger IDs
  - NBT keys and config keys
  - the spec's class and package names (`config`, `compat`, `datagen`, `ImpactsConfig`, ...)

  They are the shared interface between the mods. Everything else follows the rules.
- **Loader split.**
  - Game logic, vanilla-class mixins, data and GameTest logic go in `common`.
  - Anything that imports `net.minecraftforge` goes in `forge`, behind a small interface defined in `common` (see `com.impact.lib.platform.LoaderPlatform`).
- **Saved data.** Player and world data are saved with vanilla NBT (mixins, `SavedData`) in `common` instead of Forge capabilities. NeoForge replaces capabilities in 1.20.5, so this avoids rewriting it for later ports.

## Family rules

These come from `impacts-lib/SPEC.md` ("Integration API and rules").

- Every mod runs with only its required mods installed (decided by the user, Nov 2026; add-ons since the third playtest, Dec 2026):

  | Mod | Requires |
  | --- | --- |
  | Lib | playerAnimator, Curios |
  | Inventory | Lib (so also playerAnimator and Curios) and Carry On |
  | Crafting | Lib and Salty's Realistic Forging |
  | Food | Lib and Crafting (so also SRF) |
  | Vitality | Lib, Cold Sweat, Thin Air (with Puzzles Lib) and Thirst Was Taken 2 |

- Mods from Modrinth's Maven: `mod_requires_modrinth=<project>:<version>,...` in a mod's `gradle.properties` compiles and runs it (and every mod and setup built on it) with them; `mod_compiles_with_modrinth` only compiles against them. Vitality's code reaches them only through small link interfaces in `common` (`com.impact.realisticvitality.link`), implemented in its `forge` module.
- Every Inventory and Vitality item keeps a recipe for when Crafting isn't installed. Each mod's `*RecipeCoverageGameTests` lists the items made by hand instead and fails on any other item without a recipe.
- No Impact mod imports another Impact mod's classes. Mods meet only through Lib's API, shared items, tags and recipe conditions (`forge:mod_loaded`, `forge:not`).
- Refer to other mods' items by registry ID at runtime. Tag entries for them use `"required": false`.
- Interaction handlers act only on items they own (or items in Lib's shared interactions table) and return PASS for everything else.
- NBT written onto other mods' items uses our own namespaced key. Never remove another mod's keys.
- Only one Impact mod may override a given vanilla recipe.
- **Config placement:**
  - SERVER: gameplay numbers.
  - CLIENT: visuals.
  - COMMON: debug settings and anything a recipe condition reads.

  Files live under `config/impactslib/` and `serverconfig/impactslib/`. Every number in a spec is a config value, with that number as its default.
- Each mod registers its own network channel with a protocol version.
- Never delete an item. Anything that might not fit goes through `ImpactsItems.giveOrDrop`.

## Debug logging

- Every feature adds its log lines in the same change, through `ImpactsLog`. Line format: `[Impact/<mod>/<category>] <event> key=value ...`.
- Systems that run every tick log only changes.
- Guard expensive messages with `ImpactsLog.enabled(...)`.
- When something misbehaves, read `logs/impacts-debug.log` first.

## Salty's Realistic Forging (SRF)

- Reference only. Keep its jar and any decompiled copy outside the repo. `libs/` and `reference/` are git-ignored as a safety net.
- Never copy SRF's code or assets.
- Findings are in `<mod>/docs/srf-notes.md`; shared facts are in `impacts-lib/docs/srf-notes.md`.
- To read the jar again: unzip the user's upload into `/home/user/reference/jars/`, decompile with Vineflower, then turn SRG names (`m_12345_`) into readable names with `tools/remap_srg_names.py <mappings.tsrg> <source folder> <output folder>`. The mapping file is ForgeGradle's `impacts-lib/forge/build/createMcpToSrg/output.tsrg`.
- Crafting requires SRF (`mod_requires_srf=true`). SRF isn't on any Maven repository, so its jar goes in `libs/` (git-ignored). Building works without it; Crafting's runs and the setups with Crafting fail with a message until it's there. Other setups add SRF with `setup_srf=true`.

## playerAnimator

- Required by Lib (`playeranimator`, Maven `dev.kosmx.player-anim:player-animation-lib-forge`, `mod_requires_player_animator=true`), so every run and setup loads it. Lib draws hold-to-use motions (hammering, grinding, …) and work motions (`WorkMotions`: crafting at a table, Vitality's gestures) through it, with elbow bends, a torso lean and fades. First person always uses Lib's own hand motion (`HoldMotionPoses`), which is also the third-person fallback if playerAnimator is ever missing.
- Code that touches playerAnimator classes lives in its own Forge client classes.

## Curios

- Required by Lib, and so by every mod (`curios`, Maven `top.theillusivec4.curios:curios-forge:<curios_version>` from https://maven.theillusivec4.top/). Lib and Inventory set `mod_requires_curios=true`; a mod's runs and every test setup load whatever the listed mods (and the Impact mods they build on) require. `mod_uses_curios=true` (Vitality) only compiles against Curios's API.
- Impact's Realistic Vitality uses Curios's slots: headwear in `head`; its Air Tanks and Hydration Pack in `back`, drawn on the back, with or without Inventory; the Pressure Gauge in `charm`; its own equip sounds. Its Curios code lives in `com.impact.realisticvitality.forge.compat.curios`.
- Without Inventory, Lib's shared back slot is Curios's `back` slot (`com.impact.lib.forge.compat.curios`).
- IRI's back slot is Curios's `back` slot, and a second pack can be worn on the chest in Curios's `body` slot. IRI's data gives players both slots (`data/impactsinventory/curios/entities/player_back.json` and `player_body.json`, gated by `impactsinventory:back_slot_enabled` and `impactsinventory:chest_slot_enabled`) and tags its packs `#curios:back` and `#curios:body`. Curios saves, syncs and drops them.
- Code that imports Curios lives in IRI's `forge` module (`com.impact.realisticinventory.forge.curios`), behind `WornSlotBackend` in `common` (`WornSlots`, with `WornOn.BACK` and `WornOn.CHEST`).

## AI notice

- Keep `NOTICE` and the AI notice at the top of `README.md`.
- Every jar packs `LICENSE` and `NOTICE`, and every `mods.toml` description mentions that the mod was made with AI.

## Environment notes

- JDK 17 is required. If `/usr/lib/jvm/java-17-openjdk-amd64` is missing, run `apt-get install -y openjdk-17-jdk-headless`. Without one, Gradle downloads a JDK 17 itself (the foojay resolver plugin in `settings.gradle`); keep toolchain auto-download on, since users' machines rely on it.
- Gradle itself may run on Java 21. Toolchains compile and run Minecraft on 17.
