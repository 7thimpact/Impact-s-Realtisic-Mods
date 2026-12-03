# Hand-off: splitting the work between several AI sessions (Dec 2026)

This file is for each AI session that picks up a piece of this project. Read it after `CLAUDE.md` and before
`ROADMAP.md`. It says where things stand, who owns which files, and how to keep parallel work from colliding.

## Where things stand

- Base branch: `claude/minecraft-mods-dev-tz2j7p`, at commit `c52db75` or later. Everything below is on it.
- **Versions:** Inventory is 4.1.a (the Wagon's block deck, Carry On, the Wheelwright's Bench) and Food 4.0.b (harder
  Cooking Slab recipes) after the user's Mods.md overhaul (4.0.a, Dec 2026); Lib is 2.2.a; Vitality is 3.1.b; Crafting
  is 3.0.a (the third playtest's add-on pivot, `docs/plans/playtest-3.md`).
- **Checks:**
  - The full build passes (`./gradlew build`).
  - Every mod's GameTests pass.
  - All 14 family setups pass (`./gradlew runFamilyTestSetups`), log checks included.
- **Released (Dec 2026):** the multiplayer check (`tools/multiplayer-check.sh test-setups/all-four`) passes, and the
  current jars (Lib 2.2.a, Inventory 4.0.a, Food 4.0.a, Vitality 3.1.b, Crafting 3.0.a) are in `releases/1.20.1-forge/`
  with `impacts-mods-1.20.1-4.0.a.zip`. A mod that changes again gets a new version and new jars there.
- **What changed in 3.0.a and 4.0.a:** each mod's `SPEC.md`, under "Implementation changes" (the last entries,
  "Third playtest" and "Mods.md overhaul").

- **Fourth playtest (Dec 2026):** the user's changes and bugs are split by mod in `docs/plans/playtest-4.md`, with
  their answers so far. Each area's session takes its own section.

## Setting up a session

1. **JDK 17.** If it's missing: `apt-get install -y openjdk-17-jdk-headless`. Gradle can also download one itself.
2. **SRF's jar.** Crafting, Food (which requires Crafting) and every setup with Crafting need
   `libs/realisticforgingores-4.1.6.jar`.
   - It's git-ignored and not on any Maven repository, so the user has to upload it to each new session.
   - Without it, those runs stop with a message. The build itself still works.
3. **Modrinth mods.** Vitality's required mods (Cold Sweat, Thin Air, Puzzles Lib, Thirst Was Taken 2) download from
   Modrinth's Maven by themselves (`mod_requires_modrinth` in `impacts-vitality/gradle.properties`). The session's
   network has to reach `api.modrinth.com`.
4. **Never run two Gradle builds at once** in one checkout. They share the daemon and the run folders.
5. **Decompiled reference copies** (SRF, Cold Sweat, Thin Air, Thirst Was Taken 1 and 2) are kept outside the repo,
   in `/home/user/reference/`, and are lost with the container. Ask the user to re-upload the jars if you need them.
   Never copy their code or assets into the repo.

## Branches: one per session

- Each session works on its own branch, cut from the base branch:
  `claude/minecraft-mods-dev-tz2j7p-<area>`, for example `-inventory`, `-vitality`, `-crafting`, `-food`, `-lib`,
  `-release`.
- Commit and push to your own branch only. Don't push to the base branch or to another session's branch.
- The user, or one session they name, merges the branches back into the base branch one at a time. After each
  merge, run the full build and `runFamilyTestSetups`.
- Merge Lib's branch first. Every other mod builds against Lib.
- No force-pushes and no rebases of shared branches.

## Who owns which files

A session changes only the files its area owns. Anything else is "shared": change it only when the user says your
session owns it, or put the change you need in your hand-back notes (below) instead.

| Area | Owns | Notes |
| --- | --- | --- |
| Lib | `impacts-lib/` | Every mod builds on it. Additive API changes only (new methods, tags, config keys); never rename or remove what another mod uses. Bump `mod_version` in its `gradle.properties` (the change letter) when you change it. |
| Inventory | `impacts-inventory/` | |
| Food | `impacts-food/` | Requires Crafting, so its runs need SRF's jar. |
| Vitality | `impacts-vitality/` | Requires Cold Sweat, Thin Air and Thirst Was Taken 2. Reaches them only through `com.impact.realisticvitality.link` (common) and `forge/link`. |
| Crafting | `impacts-crafting/` | Requires SRF. |
| Release | `releases/`, `docs/screenshots/` | One session, last. |
| **Shared** | `gradle/`, root `build.gradle`, `settings.gradle`, `gradle.properties`, `test-setups/`, `tools/`, `CLAUDE.md`, `ROADMAP.md`, `docs/plans/`, `docs/HANDOFF.md`, `README.md`, `NOTICE` | Ask first, or list the change in your hand-back notes. |

- **Version ranges** live in the root `gradle.properties` (`lib_version_range=[2.1,3.0)`,
  `impact_mod_version_range=[3.0,4.0)`). They're shared: don't change them on a mod branch.
- **ROADMAP.md is shared.** Don't tick boxes in it on your branch. Put "done" lines in your hand-back notes; the merging
  session ticks them.
- **Your own mod's `SPEC.md`** is yours. Record every change under "Implementation changes", as `CLAUDE.md` asks.

## The rules that keep the mods apart

These come from `CLAUDE.md` ("Family rules"), and matter most when several sessions work at once.

- No Impact mod imports another Impact mod's classes. Mods meet only through Lib's API, shared tags, items by registry
  ID, and recipe conditions.
- Food's `mod_dependencies` lists Crafting so its runs load Crafting. That puts Crafting's classes on Food's compile
  classpath, but Food still must not import them.
- A mod that needs something new from Lib asks the Lib session (or the user) for it. Don't edit `impacts-lib/` from
  a mod branch.
- Each mod keeps its own network channel, config files, log categories and GameTests.

## Checks before every commit on your branch

1. `./gradlew :impacts-<mod>:forge:compileJava`, then `./gradlew build`.
2. `./gradlew :impacts-<mod>:forge:runData` when generated data changes. Never hand-edit `src/generated/`.
3. `./gradlew :impacts-<mod>:forge:runGameTestServer`, which must exit 0.
   - A mod's run also runs Lib's GameTests.
   - Food's run also runs Crafting's.
4. Before you hand back: `./gradlew runFamilyTestSetups --continue`. Every setup must pass, including ones for
   mods you didn't touch.

## Open work, by area

From the third playtest's plan and the user's notes. Nothing here blocks another area, except Lib requests and the
release.

### Lib (`impacts-lib/`)
- No open items. Take requests from the other areas.

### Inventory (`impacts-inventory/`)
- **Mods.md overhaul (4.0.a, Dec 2026)** is done on branch `claude`; see the SPEC's last "Implementation changes" entry.
  Tool Belt is checked (its swap uses the main hand; the belt's tools weigh something) and has the setup
  `inventory-with-toolbelt`, which needs `libs/ToolBelt-1.20.1-1.20.03.jar`.
- **4.1.a (Dec 2026)** is done on branch `claude`: the Wagon's 4×2 block deck (blocks weigh with their contents),
  Carry On as a required mod (from Modrinth's Maven; blocks go on and off the deck only in the arms), and the Wheelwright's Bench, where
  wheels and carts are built. Keyed chests and the punch cutter have harder recipes, with versions from Crafting's
  parts. See the SPEC's last "Implementation changes" entry.
- **Release jars** for Inventory 4.1.a and Food 4.0.b aren't in `releases/1.20.1-forge/` yet.

### Vitality (`impacts-vitality/`)
- **Thin Air Create.** The user said Thin Air Create shouldn't need its own support if base Thin Air works. Check it
  once the user sends the jar.
- **Thirst Was Taken 1.** Not supported; the user's pack uses Thirst Was Taken 2. Leave it unless the user asks.
- **Clean-up.**
  - `thirst/ContainerContents` still has Cold Water and soup kinds, and `WaterContainer.keepsTemperature` is
    always false. No container keeps temperature since the Insulated Flask was retired. Remove the dead paths.
  - `ThirstFillCaptureMixin` (common) gives an annotation-processor warning, because it targets Thirst Was Taken 2's
    class by name. Moving it to a Forge-module mixin config would fix that.
- **Screenshots.** The Pressure Gauge's dial and the Straw Hat. Hand them to the release session, or take them in
  `docs/screenshots/` if the user gives you that.

### Crafting (`impacts-crafting/`)
- **No item with two routes.** The plan asks that Crafting's iron recipes be checked against SRF's (the "no tools"
  4.1.6 jar). See `impacts-crafting/docs/srf-notes.md` and `impacts-lib/docs/srf-notes.md`.

### Food (`impacts-food/`)
- **Mods.md overhaul (4.0.a, Dec 2026)** is done on branch `claude`; see the SPEC's last "Implementation changes" entry.
  Food still requires Crafting (the user kept it, Dec 2026). 4.0.b makes the Cooking Slab recipes harder (a chisel
  for the stone ones, riveted plates for the iron one). No open items.

### Release (one session, after every branch is merged)
1. Run `./gradlew build` and `./gradlew runFamilyTestSetups --continue` on the merged base branch.
2. Take screenshots with `tools/client-screenshot.sh test-setups/all-four <file> [steps]`. Needed: the Pressure
   Gauge, a loaded wheelbarrow, the Wagon, and the off hand in a chest.
   - If the client fails with "Failed to load data pack config", delete
     `test-setups/all-four/run/saves/ImpactsTest` (a stale or half-copied world) and run it again.
   - Start the run in the background. The client takes several minutes.
3. Run the multiplayer check: `tools/multiplayer-check.sh test-setups/all-four <output.png> [steps]`.
4. Build the release jars into `releases/1.20.1-forge/` and zip them, as for 2.0.a. See `ROADMAP.md`'s
   second-playtest finish for how it was done. Bump a mod's version again if it changed after 3.0.a.
5. Tick the finish line in `ROADMAP.md` and update `docs/plans/playtest-3.md`'s status.

## Handing back

When your area is done, end with a short note to the user (and in your last commit message) covering:

- **Branch:** its name and last commit.
- **What changed,** and where it's recorded in your mod's `SPEC.md`.
- **Checks:** which ones you ran, and their results.
- **Requests:** any Lib or shared-file changes you need (the exact change), and the `ROADMAP.md` lines to tick.
- **Open questions** for the user.

## A starting prompt for each session

Paste this into a new session and fill in the area:

> Work on the `<area>` area of this repository. Read `CLAUDE.md`, then `docs/HANDOFF.md`, then `ROADMAP.md` and
> `impacts-<area>/SPEC.md`. Create and work on the branch `claude/minecraft-mods-dev-tz2j7p-<area>`, cut from
> `claude/minecraft-mods-dev-tz2j7p`. Change only the files your area owns (see "Who owns which files"). Do the open
> work listed for your area in `docs/HANDOFF.md`, run the checks there, commit and push to your branch, and finish
> with the hand-back note.
