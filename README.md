# HachiCraft Java Edition

An original voxel sandbox prototype targeting a Java 1.0.0-era feature baseline, built with Java 17, LWJGL 3, OpenGL 3.3 and JOML. World saves use the custom `.hcr` format; textures are ordinary PNG files, definitions are JSON and shaders are GLSL.

## Build and run

Install Java 17 and Gradle 8.5 or newer. Build the **self-contained** executable JAR (JOML and LWJGL runtime classes are included):

```bash
gradle clean fatJar
java -jar build/libs/HachiCraft-Java-Edition-all.jar
```

`./run-hachicraft.sh` builds the fat JAR when needed and launches it. `gradle run` is also available for development, where Gradle supplies dependencies on the runtime classpath. Do not launch the thin ordinary JAR by itself; that omits JOML and causes `NoClassDefFoundError: org/joml/Vector3fc`.

The executable JAR reads textures and shaders from the classpath, so it does not require the source tree to remain beside it. Saves are written to `saves/HachiCraftWorld.hcr` relative to the working directory.

## Controls

- WASD: move; mouse: look
- Space: jump (survival) / fly up (creative)
- Left Ctrl: sprint; Left Shift: fly down (creative)
- Left mouse: mine; right mouse: place/use
- Number keys / mouse wheel: select hotbar slot
- E: inventory; right-click a placed crafting table for 3×3 crafting
- C: toggle creative; F2: save; F3: debug; Esc: return to title/save

## Assets and UVs

Block textures are individually authored 16×16 pixel-art tiles with material-specific grain, seams, ore clusters, cracks and highlights. The 41-tile block atlas is 128×96; the item atlas is 160×192 with 16×16 item cells. Both use nearest-neighbour filtering and per-cell UV coordinates to avoid texture bleeding. Regenerate block textures with `./make_minecraft_textures.sh`; the legacy item scripts and `make_item_atlas.sh` rebuild the item atlas.

## Save data

Worlds are stored under `saves/HachiCraftWorld.hcr`. The compressed format is versioned and retains older save readers.

## Scope and status

This is active development, not a finished Minecraft-compatible implementation. See [FEATURE_AUDIT.md](FEATURE_AUDIT.md) for verified scope and remaining work. The complete LWJGL client must be built and run on the target platform before that platform can be called verified.

## Pojav / Android

This is a standalone GLFW desktop application, not a Fabric/Forge mod. The fat JAR fixes missing Java dependency classes on supported desktop platforms. Pojav/Android is not yet supported because its native window/input/OpenGL backend and matching native libraries have not been implemented and tested. See [POJAV_TROUBLESHOOTING.md](POJAV_TROUBLESHOOTING.md).
