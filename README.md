# MedievalRTS

A medieval real-time strategy game for Android.

## Project

MedievalRTS is an original medieval RTS project.

Inspired by:
- Medieval RTS visual design
- Stronghold-style castle defense
- Rusted Warfare-style RTS controls

## Technology

- Kotlin
- Android Canvas
- Android SDK 35
- Java 17
- Procedural graphics

## Art Direction

- Top-down camera
- Pixel-art inspired visuals
- Medieval terrain
- Stone castles and walls
- Medieval soldiers and armies

All game graphics are procedurally drawn using Kotlin Canvas.

No external image assets are required.

## Map

- 256 x 256 tiles
- 32 world units per tile
- 16 x 16 tiles per chunk
- Seed-based procedural generation

## Current Development Stage

Stage 1: Map and Camera

- [x] Procedural grassland
- [x] Forest generation
- [x] River generation
- [x] Road generation
- [x] Stone deposits
- [x] Camera movement
- [x] Camera zoom

Planned:

- [ ] Unit system
- [ ] Unit selection
- [ ] Pathfinding
- [ ] Castle construction
- [ ] Wall system
- [ ] Gates and towers
- [ ] Combat system
- [ ] Economy system

## Build

Open the project in Android Studio and build:

```bash
gradle assembleDebug
