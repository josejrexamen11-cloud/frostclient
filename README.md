# Frost Client

A Fabric client-side mod for Minecraft 1.21.11.

## Included starter features
- Frost-themed FPS/CPS HUD
- Toggleable HUD (H)
- Toggle sprint (unbound by default; assign it in Options → Controls)
- Zoom toggle (C)

## Build
Requires Java 21 and Gradle 9.2.1. Run `gradle build`; the mod JAR is created in `build/libs/`.

## GitHub Actions
The workflow in `.github/workflows/build.yml` builds the mod and uploads the JAR as an Actions artifact on every push, pull request, or manual run.

This is an initial client foundation, not yet a full Lunar/Badlion-style feature set.
