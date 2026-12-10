# Enchant Overhaul — Forge 1.21.1

Build with Java 21 using `gradlew.bat build` from this directory. This port targets Minecraft 1.21.1 and Forge 52.1.21. Install the built JAR on both client and server for rerolls. Open **Enchant Overhaul Settings** from the title screen, or use the mod's Config button in Forge's Mods list. Client settings persist to `config/enchantoverhaul-client.toml`.

Server reroll rules use Forge's server config. On a dedicated server, edit `config/enchantoverhaul-server.toml`; for an integrated world, edit that world's `serverconfig/enchantoverhaul-server.toml`. The `[reroll]` options are `allowReroll` (default `true`), `rerollCooldownTicks` (default `20`, range 0–1200), and `rerollLevelCost` (default `0`, any non-negative Java integer).
