# ElytraArc

Client-side Minecraft mod for **Fabric**, **NeoForge**, and **Forge** that draws a minimal airflow line around the crosshair showing the optimal elytra glide angle.

<img src="https://raw.githubusercontent.com/mel1x/ElytraArc/refs/heads/main/preview.gif" alt="ElytraArc optimal glide indicator in flight">

## Features

- Minimal white tapered airflow line around the crosshair that shifts up or down relative to your pitch; align the crosshair with the line for optimal glide.
- Automatically fades in while gliding and hides when holding firework rockets or touching water.
- Two glide modes: **Steady Glide** (~10:1 cruise angle with optional dynamic speed assist) and **Wave Glide (40/40)** (±38° dive/climb cycles for maximum distance).
- Built-in settings screen with live preview (via **Mod Menu** on Fabric, **Mods → Config** on Forge/NeoForge, or optional keybinds).
- Customizable radius, line thickness, opacity, airflow shimmer, third-person visibility, and optional angle/speed readout.
- English and Russian translations. Config saved to `config/elytraarc.json`.

## Supported versions

- **Fabric**: `1.20.1`, `1.21.1`–`1.21.11`, `26.1`–`26.4.1`
- **NeoForge**: `1.21.1`–`1.21.11`, `26.1`–`26.4.1`
- **Forge**: `1.20.1`, `1.21.1`, `1.21.3`–`1.21.11`, `26.1`–`26.4.1`

## Installation

1. Install **Fabric** (+ Fabric API on `1.20.1`–`1.21.11`), **NeoForge**, or **Forge** for your Minecraft version.
2. Put the matching `elytraarc-*.jar` into `mods/`.
3. Glide with an elytra; configure via **Mod Menu** / **Mods → Config** or optional keybinds in **Controls**.

## Building

Requires JDK 25 (`1.20.1` targets Java 17, `1.21.x` targets Java 21; set `JAVA17_HOME`, `JAVA21_HOME`, and `JAVA25_HOME` for Forge/NeoForge).

```powershell
.\gradlew.bat buildAll              # Fabric -> build/libs/
.\gradlew.bat -p neoforge buildAll  # NeoForge -> neoforge/build/libs/
.\gradlew.bat -p forge buildAll     # Forge -> forge/build/libs/
```

## License

[MIT + NO CLAUDE (MITNC-1.0)](LICENSE)
