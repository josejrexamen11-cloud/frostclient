# Frost Client

A Fabric client-side mod for Minecraft 1.21.11.

## HUD modules
- FPS counter
- CPS counter (left and right click)
- Server ping
- Keystrokes (WASD, LMB, RMB)
- Armor HUD
- Active potion effects and durations
- Totem inventory counter
- Player coordinates (X, Y, Z)

Modules can be toggled from the in-game module menu with **Right Shift**. Edit the HUD using the Edit Frost HUD keybind. The Mods integration requires optional Mod Menu 17.0.1 for Minecraft 1.21.11.

## Controls
- H: Toggle HUD
- C: Zoom
- Right Shift: Open module toggles
- Edit Frost HUD: Assign a key in Options → Controls

## Build
Requires Java 21 and Gradle. Run `gradle build`; the JAR is created in `build/libs/`.

GitHub Actions builds the project on every push and uploads the resulting JAR as the **frost-client-1.21.11** artifact.

This is an early client foundation. Build status and compatibility should be verified before use in a live game.
