# Enchant Overhaul

A Minecraft 1.21.1 mod that adds enchantment details, enchanting-table offer previews, bookshelf-power display, and server-authoritative offer rerolls.

This repository contains separate builds for **NeoForge**, **Forge**, and **Fabric**. Install the matching loader-specific JAR on the client and server when using multiplayer rerolls.

## Features

- Localized enchantment descriptions in item and book tooltips.
- Optional current/max enchantment levels, registry IDs, source namespace, and supported-item tags.
- Enchanting-table candidate previews and bookshelf-power display.
- Server-authoritative rerolls that preserve the player's normal enchantment seed and current offer costs.
- Configurable reroll enablement, cooldown, and experience-level cost. Creative players are not charged.
- An OP level 2 or higher can change the server reroll level cost from the in-game settings screen; the screen reads back the server's actual rules.

## Build

Use Java 21. Each loader project has its own Gradle wrapper:

```text
# NeoForge (repository root)
./gradlew build

# Forge
cd forge
./gradlew build

# Fabric
cd fabric
./gradlew build
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Build outputs are under each project's `build/libs/` directory and are intentionally excluded from Git.

## Server configuration

- **NeoForge:** per-world server config, normally under the world's `serverconfig` directory.
- **Forge:** `config/enchantoverhaul-server.toml` on a dedicated server, or the integrated world's `serverconfig` directory.
- **Fabric:** `config/enchantoverhaul-fabric-server.json` on the server.

Defaults are rerolls enabled, 20 ticks of cooldown, and zero level cost. Server rules remain authoritative; remote edits require OP level 2 or higher.

## Localization and enchantment descriptions

English and Simplified Chinese are included. Other mods/resource packs can provide description keys such as `enchantment.<namespace>.<path>.desc`, `.description`, or `.info`, optionally with a level suffix.

## License

Licensed under the MIT License. See [LICENSE](LICENSE).
