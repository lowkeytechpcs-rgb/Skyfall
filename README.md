# Skyfall – The Aura Farming Experience

Client-side Fabric mod for **Minecraft 1.21.1 / Java 21**.

Skyfall adds cinematic falling, visual-time slow motion, aura particles, and mid-air emotes. Its visual-time scale does not slow server ticks or change player movement.

## Controls

- `L` – toggle cinematic falling
- `K` – toggle cinematic camera effects
- `G` – toggle aura mode
- `H` – cycle aura style
- `J` – cycle through mid-air emotes
- `\\` – clear the current emote

All controls can be rebound in Minecraft Controls under Skyfall.

## Current visual features

- Smoothly blended full-body player-model poses for the ten built-in emotes.
- Collision-aware third-person orbit camera with speed-driven angle and elevation, subtle speed-triggered zoom punches, and a slight cinematic bank. The camera ray clips against solid block shapes and never changes player movement.
- Speed-sensitive camera movement, visual slow-motion indicator, aura particles, and HUD.
- Settings persisted to `config/skyfall.properties`.

The emote pose mixin affects the local player's rendered model; it does not change server-side player movement or other players' models. The camera choreography is client-side and cosmetic; it does not alter server movement or grant gameplay advantages.

## Build

Requires JDK 21 and Gradle 8.12.1 or newer. Run:

```sh
gradle :fabric:build
```

The jar should be generated in `fabric/build/libs/`.

## Compatibility

This project targets Fabric on Minecraft 1.21.1 with Java 21. Other Minecraft versions and loaders are not currently supported.
