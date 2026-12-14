# Frost Client

A Fabric client-side mod for Minecraft 1.21.11.

## Features
- Frost-themed FPS/CPS HUD
- **Edit HUD:** open the Mods screen and select Frost Client, or assign the Edit Frost HUD key in Options → Controls. Drag the preview panel to reposition it.
- Toggleable HUD (H)
- Toggle sprint (assign a key in Options → Controls)
- Zoom toggle (C)

## Mod Menu
Install Mod Menu 17.0.1 for Minecraft 1.21.11 to access Frost Client's settings screen from the Mods list. Mod Menu is optional; Frost Client can run without it.

## Build
Requires Java 21 and Gradle 9.2.1. Run `gradle build`; the mod JAR is created in `build/libs/`.

GitHub Actions builds the mod and uploads the JAR as an Actions artifact on pushes, pull requests, and manual workflow runs.

This is an early client foundation; more PvP and performance features can be added in future versions.
