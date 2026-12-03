# Impact's Realistic Mods

> **Made with AI.** This project was made with artificial intelligence: its code, data and documentation were written in large part by Claude Code (an AI coding assistant by Anthropic), directed and reviewed by the project's author. **Any fork or derivative work must keep this disclosure and state its own AI origins and usage.** See [NOTICE](NOTICE).

A family of Minecraft mods that make survival more hands-on. Each mod works on its own with Impact's Lib, and the mods connect automatically when they're installed together.

| Mod | Mod ID | What it adds | Status |
| --- | --- | --- | --- |
| [Impact's Lib](impacts-lib/SPEC.md) | `impactslib` | Shared systems every Impact mod needs. Required by all of them, and itself requires [playerAnimator](https://www.curseforge.com/minecraft/mc-mods/playeranimator) and [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | Core done |
| [Impact's Realistic Inventory](impacts-inventory/SPEC.md) | `impactsinventory` | Two hand slots, four pockets, weight, bags, wheelbarrows, a wagon with a block deck and keyed chests. Also requires [Carry On](https://modrinth.com/mod/carry-on) | Done on 1.20.1 Forge |
| [Impact's Realistic Food](impacts-food/SPEC.md) | `impactsfood` | Knives, boiling, soups, spit roasting, cooking styles and baking | Done on 1.20.1 Forge, with Vitality; Crafting integration comes with Crafting |
| [Impact's Realistic Vitality](impacts-vitality/SPEC.md) | `impactsvitality` | Thirst, temperature and air | Done on 1.20.1 Forge, standalone; Crafting integration comes with Crafting |
| [Impact's Realistic Crafting](impacts-crafting/SPEC.md) | `impactscrafting` | Multi-step crafting from shared parts, timed and tiered tables. Also requires Salty's Realistic Forging | Done on 1.20.1 Forge |

The build order and progress are in [ROADMAP.md](ROADMAP.md).

## Platforms

1. Minecraft 1.20.1 on Forge, until every mod is established.
2. Minecraft 1.20.1 on NeoForge.
3. Forge and NeoForge for each Minecraft version from 1.20.2 up to 1.21.

There is no Fabric version.

## Building

Minecraft 1.20.1 builds and runs on Java 17. Gradle itself can run on a newer Java. If a JDK 17 is installed (on Arch-based systems: `sudo pacman -S jdk17-openjdk`; on Debian or Ubuntu: `sudo apt install openjdk-17-jdk`), Gradle finds it on its own. If none is installed, Gradle downloads one into `~/.gradle/jdks` the first time you build.

```
./gradlew build
```

Every mod's jar is collected in `build/mods/` at the top of the repository (each one is also in `<mod>/forge/build/libs/`). Every mod also needs playerAnimator and Curios API in your mods folder (Impact's Lib requires them), Impact's Realistic Inventory needs Carry On, and Impact's Realistic Crafting needs Salty's Realistic Forging. To build and test Crafting, put SRF's jar in `libs/` (git-ignored), as `realisticforgingores-4.1.6.jar` or under its download name, `realisticforgingores - no tools -4.1.6-forge-1.20.1.jar`. To run a mod's GameTests on a headless server:

```
./gradlew :impacts-lib:forge:runGameTestServer
```

## Repository layout

| Path | Contents |
| --- | --- |
| `<mod>/SPEC.md` | The mod's design specification |
| `<mod>/common/` | Code and data that don't depend on a mod loader |
| `<mod>/forge/` | Forge-specific code, `mods.toml` and run configurations |
| `CLAUDE.md` | Working rules for AI-assisted development sessions |
| `.claude/skills/` | The project's coding conventions |

## License

Apache License 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
