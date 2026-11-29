# Skyfall – The Aura Farming Experience

Client-side Fabric mod for **Minecraft 1.21.1 / Java 21**. Skyfall adds cinematic falling, visual-time slow motion, aura particles, an on-screen status HUD, and selectable mid-air emotes. It does not modify server ticks, movement, or network synchronization.

## Controls
- `L` – toggle cinematic falling
- `K` – toggle camera-effects state
- `G` – toggle aura mode
- `H` – cycle aura style
- `J` – cycle/select emote
- `\\` – clear emote

All controls can be rebound in Minecraft Controls under Skyfall.

## Build
Install JDK 21 and Gradle 8.12, then run `gradle wrapper --gradle-version 8.12` followed by `./gradlew :fabric:build`. The jar is written to `fabric/build/libs/`.

## Current implementation scope
Fabric 1.21.1 client adapter; core fall tracking and visual timing; aura particle spawning; HUD; configurable properties file at `config/skyfall.properties`; keybinds. Full camera choreography and actual player-model pose animation are not yet implemented. No other Minecraft versions/loaders are claimed supported.
