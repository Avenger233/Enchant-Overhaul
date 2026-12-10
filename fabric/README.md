# Enchant Overhaul — Fabric 1.21.1

Build with Java 21 using `gradlew.bat build`. Targets Minecraft 1.21.1, Fabric Loader 0.16.x, and Fabric API 0.116.0+1.21.1. Install on both client and server for rerolls. When optional Mod Menu is installed, open the settings screen through its Config button. Without Mod Menu, edit `config/enchantoverhaul-fabric.json` directly for client presentation settings.

Server reroll rules are stored separately in `config/enchantoverhaul-fabric-server.json` and loaded by the server: `allowReroll` (default `true`), `rerollCooldownTicks` (default `20`, range 0–1200), and `rerollLevelCost` (default `0`, any non-negative Java integer). Restart the server after changing these values.
