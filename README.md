# Zenith Client 2.0 — Minecraft 1.21.11 / Fabric / Java 21

A client-side Fabric project with a redesigned dark neon-purple module browser.

## Build

Use Java 21 and Gradle 8.14.3, then run:

```bash
gradle build
```

The GitHub Actions workflow builds the project and uploads the JAR as an artifact.

## GUI

Open the menu with **Right Shift**. The sidebar contains Combat, Movement, Render, Player and Misc. Click a module card to toggle its UI state. Click the theme selector to cycle the accent palette (purple, violet-blue, pink and mint).

## Implementation status

This update delivers the redesigned GUI, category navigation, module registry and theme switching. Module cards are currently a UI/registry foundation; entries marked as pending are not yet gameplay implementations. No anti-cheat bypass or undetectability is provided.
