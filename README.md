# HachiCraft Java Edition

An original voxel sandbox prototype targeting a Java 1.0.0-era feature baseline, built with Java 17, LWJGL 3, OpenGL 3.3 and JOML. World saves use the custom `.hcr` format; textures are ordinary PNG files, definitions are JSON and shaders are GLSL.

## Run

Install Java 17 and Gradle, then run:

```bash
gradle run
```

Or use `./run-hachicraft.sh` after the Gradle wrapper/runtime is available. Launch from the project root so the relative resource paths resolve.

## Controls

- WASD: move; mouse: look
- Space: jump (survival) / fly up (creative)
- Left Ctrl: sprint; Left Shift: fly down (creative)
- Left mouse: mine; right mouse: place/use
- Number keys / mouse wheel: select hotbar slot
- E: inventory; right-click a placed crafting table for 3×3 crafting
- C: toggle creative; F2: save; F3: debug; Esc: return to title/save

## Assets

Block textures use a nearest-neighbour 16×16 pixel-art style and a 128×96 atlas. `make_legacy_textures.sh`, `make_legacy_item_textures.sh` and `make_item_atlas.sh` regenerate the original block/item assets and 160×192 icon atlas using ImageMagick. Each block face that needs a different material has its own PNG/tile (grass, logs, crafting table).

## Save data

Worlds are stored under `saves/HachiCraftWorld.hcr`. The compressed format is versioned; v3 stores player experience state and retains v1/v2 loading compatibility.

## Scope and status

This is active development, not a finished Minecraft-compatible implementation. See [FEATURE_AUDIT.md](FEATURE_AUDIT.md) for a strict list of working client features, tested gameplay models and remaining work. In particular, the Nether/End, full mob AI, infinite terrain streaming, complete redstone, and full potion/enchantment UI are not yet finished. The complete LWJGL client build has not been verified in the current build environment.

## Current streaming and creature systems

The Overworld now generates signed-coordinate chunks on demand beyond the original spawn region. Streamed chunk edits are retained in memory and included in HCR v5 saves; older HCR versions remain loadable. The client renders nearby streamed chunk meshes and releases distant GPU meshes. Current terrain remains 64 blocks tall and streaming generation is synchronous on the render thread.

Creatures have a voxel-model renderer, basic locomotion/hostile behavior, melee targeting, and loot/XP on player kills. This is an active approximation rather than complete Java Edition 1.0.0 mob AI. See `FEATURE_AUDIT.md` for verified scope and remaining work.
