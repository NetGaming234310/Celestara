# Celestara: Deadworld 0.1

Standalone Fabric 1.21.1 prototype. It does not require Sable or Create: Aeronautics.

## Current prototype scope
- Adds the `celestara:deadworld` dimension.
- Uses amplified noise terrain with a custom barren-world biome and muted rust/stone atmosphere colours.
- Removes biome decoration features so the surface is intentionally sparse.
- Adds a server-side dust / high-altitude cloud particle storm that varies in intensity over the day.
- Adds `/celestara` to enter and `/celestara return` to return to the Overworld spawn.

## Build
Requires Java 21 and Gradle 8.10+.

```sh
gradle build
```

The jar is produced in `build/libs/`.

## Important prototype notes
This is the first dimension foundation, not the final planetary simulation. Terrain uses Minecraft's amplified noise preset; custom crater profiles, canyon carving, a true orbital storm volume, custom sky rendering, and a saved per-player return location remain follow-up work.
