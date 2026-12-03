# HachiCraft Java Edition — feature audit

Baseline: Java Edition 1.0.0 and the Beta/Alpha systems that form its historical foundation. This document distinguishes playable client integrations from standalone logic. It is not a claim of feature parity with Minecraft.

## Integrated in the current client

- LWJGL/OpenGL first-person client, title screen with a live orbiting 3D world panorama, HUD, inventory and hotbar.
- Procedural Overworld with an 8×8 spawn region plus signed-coordinate on-demand chunk streaming with hills, plains/forest/desert/snow biome classification, caves, trees, water, coal/iron/gold/diamond/lapis/redstone ores and sandstone strata.
- Generated small village house clusters, gravel paths and a timber-supported mine passage in the original spawn region.
- 41-tile 8×6 nearest-neighbour block atlas; grass top/side/bottom and oak log side/end use distinct tiles; crafting table top/side/bottom use distinct materials.
- 16×16 pixel-art block textures for classic stone, dirt, ores, wood, glass, water, sandstone, lapis, redstone, obsidian, Nether materials, ice, clay, stone bricks, crops/vegetation, bookshelf, TNT, snow block, farmland and crafting table.
- 16×16 item icons (rendered in the HUD, inventory and crafting grids) including five material families of tools and four armor material families.
- First-person movement, collision, jumping, sprinting, creative flight, block mining/placement and survival health/hunger ticking.
- 2×2 personal crafting and an in-world crafting-table interaction that opens a 3×3 grid; recipe output is transactional and consumes ingredients only when taken. Item PNGs are packed into a nearest-neighbour atlas and drawn in the HUD, inventory, crafting inputs and result slot.
- Drinkable potion use is connected to player status effects for instant healing/damage, speed, slowness, regeneration and poison; potion effect durations tick at 20 ticks per second.
- `.hcr` compressed world save format, atomic save replacement, and compatibility with HCR v1–v4; HCR v5 persists streamed chunks and player progression.

## Implemented gameplay logic with smoke tests (not all wired to the client)

- Shaped recipe matching with offsets and mirroring; tool families, armor sets, boats, rails, minecarts, buckets, compass/clock, bed, fence, ladder, cake/cookie and classic block recipes.
- Inventory stacks, furnace, brewing stand, potion status effects, 17 Java 1.0 enchantment definitions and compatibility rules.
- Enchantment offers, bookshelf power, level payment and item compatibility model.
- Experience level thresholds, combat damage/armor/critical-hit/durability math, crop growth/hydration and a tick-based redstone wire/repeater/torch/lever/lamp model.
- Breeding, mob/loot/spawn models, achievements, portal coordinate scaling, dimension descriptors and world rules.

## Still incomplete — do not treat these as finished

- Full world border, proper biome distribution and ocean/river/ravine generation; streamed terrain is currently 64 blocks tall and generated synchronously.
- Accurate village/stronghold/mineshaft/nether fortress structures, villager jobs/trading and mob population/AI/model animation.
- Complete block states, collision/selection shapes, stairs/slabs/fences/doors/rails, block entities and drops/tool-tier requirements.
- Fully playable Nether and End dimension switching, portal construction/activation, end portal room, dragon boss fight, exit portal and credits.
- Full brewing ingredient graph, splash potion throwing/area effects and potion effect application for all potion variants; complete enchanting UI, weighted selection and persistent multi-enchantment item data.
- Furnace/chest/container UIs, armor equipment slots and actual armor/tool enchantment application.
- Full redstone simulation, pistons, dispensers, note blocks, TNT fuse/explosion, fluids, fire, lightning, rain/snow rendering and crop placement/harvest integration.
- Complete mob-specific AI and navigation, advanced combat and drops, experience orb entities/pickup, hardcore deletion flow, beds/sleep, fishing, boats and minecart movement.
- All historical Alpha/Beta content, sounds, particles, music, settings, statistics and achievements wired to gameplay events.

## Verification

- Gameplay package compiles with the available Java compiler and dependency-free smoke tests pass.
- World generation smoke test passes, including sandstone, lapis and redstone generation and biome classification.
- HCR v3 save/load round-trip passes; v1/v2 read paths are retained in code.
- Texture scripts pass Bash syntax validation; all block/item PNGs are 16×16 and atlas dimensions are 128×96.
- All JSON resources parse; ZIP integrity is checked after packaging.
- Full Gradle/LWJGL/JOML build and live client launch remain unverified in this environment because Gradle and the native dependency cache are unavailable.

## Additional client integrations added in the current maintenance pass

- Four visible/equippable armor slots (helmet, chestplate, leggings, boots); armor material contributes Java-era armor points and equipped pieces lose durability when the player is hit.
- Player damage now applies armor and protection reduction before health loss; broken armor is removed from its equipment slot.
- Fall distance is tracked and landing damage is applied after a safe-distance threshold.
- Player death is represented as a real state; movement and normal survival updates stop while dead, and the death overlay offers `R` to respawn.
- HCR v4 persists active potion effects (effect type, amplifier, remaining ticks and ambient flag). HCR v5 additionally persists streamed chunk data; the loader accepts HCR v1 through v5.

Verification added for this pass:
- Armor points, armor damage mitigation, death transition and respawn smoke test passed.
- HCR v4 world/player/XP/status-effect round-trip smoke test passed.
- Existing dependency-free gameplay smoke test passed.
- Full client Java syntax scan found no syntax errors; external LWJGL/JOML resolution and native runtime remain unverified.

## 2026-12-03 maintenance update

- Fixed the Java compiler type error in the title-screen orbit camera by explicitly converting `Math.sin` / `Math.cos` results to `float` before constructing `Vector3f`.
- Added `MobSimulation` and connected it to the main world tick. It performs capped natural passive/hostile spawning, player line-of-sight checks, chase/flee/wander movement, basic terrain/edge collision, distance despawn, daylight damage for exposed undead, melee attacks, creeper fuse/explosion damage, skeleton/blaze/ghast ranged damage events, enderman teleport behavior and squid flee movement.
- Mob simulation source compiles with Java 17 against the gameplay/world/player code, and a 120-second simulated-world smoke test reached the configured population cap.

Still not complete: mob-specific AI and animation are simplified; mob models are animated voxel approximations rather than Java Edition-faithful models. The Overworld has horizontal procedural chunk streaming and HCR v5 persistence, but remains 64 blocks tall, has no asynchronous chunk generation, and does not yet provide all biomes, oceans, rivers or ravines. This is not complete Java Edition 1.0 parity.

## 2026-12-04 development pass

- Corrected the title-screen camera vector construction with explicit `float` casts for every trigonometric coordinate. The uploaded project already contained this correction; it was rechecked against the reported compiler line.
- Added horizontal procedural chunk streaming beyond the original 8×8 spawn region. Chunk coordinates use signed world positions, so travel continues east/west/north/south without the former 128×128 boundary. The original spawn region remains compatible with its existing terrain data.
- Added deterministic on-demand terrain generation for streamed chunks, including caves, water table, ore strata, biome surface materials and locally generated trees. Streamed chunk meshes are built around the player and distant GPU meshes are released while generated/edited chunk data remains available.
- Upgraded `.hcr` to v5. It stores all generated streamed chunk coordinates and block arrays in addition to player/inventory/effect data. HCR v1–v4 readers remain supported.
- Added a first-person melee hit test for creatures, weapon-family damage, mob loot insertion and experience rewards. Corrected a double-movement defect where AI movement was applied once in `Mob.tick` and again in collision handling.
- Added an animated low-poly voxel model renderer for all mob kinds currently declared in `Mob.Kind`, including distinct silhouettes for animals, villagers, undead, creepers, spiders, enderman, blaze, ghast, magma cube, snow golem, ender dragon, silverfish and squid.

Verification for this pass:
- Java 17 gameplay/world/player/save compilation with dependency stubs: passed.
- Existing `GameSystemsTest`: passed.
- Infinite-world smoke test: generated a chunk at (16000, -12000), edited a block, streamed it, saved it to HCR v5, loaded it, and verified the edit and player position: passed.
- Full LWJGL/JOML client compilation and live OpenGL launch remain unverified because Gradle and the dependency cache are not available in this environment. Streaming generation currently runs on the render thread; background generation and complete mob behavior/animation fidelity remain follow-up work.

This is not complete Java Edition 1.0.0 parity. The Nether/End gameplay loop, all historical mechanics, full mob population/spawn ecology, advanced navigation, and several block/container systems remain unfinished.

## 2026-12-04 dependency and texture packaging pass

- Added `fatJar` as the supported distributable. It merges `runtimeClasspath`, including JOML and LWJGL Java classes, into `HachiCraft-Java-Edition-all.jar`; the plain thin JAR must not be launched by itself.
- Added `AssetIO` so shaders, block atlases, item atlases and the item UV index load from either the development tree or the packaged JAR classpath.
- Reworked the block texture generator into `make_minecraft_textures.sh`. It authors all 41 block atlas tiles as 16×16 pixel textures with material-specific seams, ore clusters, grain, cracks, highlights and shading, then rebuilds the fixed 8×6 atlas in the same tile order used by `World`.
- Rebuilt the item icon atlas and removed generated atlas snapshots from the icon index so they cannot appear as inventory items. Item atlas UVs remain nearest-neighbour and inset by half a texel to prevent neighbour-tile bleed.
- Added `verify-runtime-package.sh` to check that the distributable contains `org/joml/Vector3fc.class`, LWJGL classes, shader assets and both atlases.

Verification: all shell scripts pass `bash -n`; all resource JSON files pass `jq empty`; all 41 block atlas entries and 112 item atlas entries exist; block atlas is 128×96 and item atlas is 160×192; `AssetIO` classpath fallback test passes; gameplay smoke tests pass. A full Gradle `fatJar` build could not be executed here because Gradle is not installed and Maven Central is unreachable from this environment. Android/GLFW native compatibility is not verified and is not claimed.
