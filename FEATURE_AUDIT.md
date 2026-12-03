# HachiCraft Java Edition — feature audit

Baseline: Java Edition 1.0.0 and the Beta/Alpha systems that form its historical foundation. This document distinguishes playable client integrations from standalone logic. It is not a claim of feature parity with Minecraft.

## Integrated in the current client

- LWJGL/OpenGL first-person client, title screen with a live orbiting 3D world panorama, HUD, inventory and hotbar.
- Deterministic bounded 8×8 chunk Overworld with hills, plains/forest/desert/snow biome classification, caves, trees, water, coal/iron/gold/diamond/lapis/redstone ores and sandstone strata.
- Generated small village house clusters, gravel paths and a timber-supported mine passage in the current bounded world.
- 41-tile 8×6 nearest-neighbour block atlas; grass top/side/bottom and oak log side/end use distinct tiles; crafting table top/side/bottom use distinct materials.
- 16×16 pixel-art block textures for classic stone, dirt, ores, wood, glass, water, sandstone, lapis, redstone, obsidian, Nether materials, ice, clay, stone bricks, crops/vegetation, bookshelf, TNT, snow block, farmland and crafting table.
- 16×16 item icons (rendered in the HUD, inventory and crafting grids) including five material families of tools and four armor material families.
- First-person movement, collision, jumping, sprinting, creative flight, block mining/placement and survival health/hunger ticking.
- 2×2 personal crafting and an in-world crafting-table interaction that opens a 3×3 grid; recipe output is transactional and consumes ingredients only when taken. Item PNGs are packed into a nearest-neighbour atlas and drawn in the HUD, inventory, crafting inputs and result slot.
- Drinkable potion use is connected to player status effects for instant healing/damage, speed, slowness, regeneration and poison; potion effect durations tick at 20 ticks per second.
- `.hcr` compressed world save format, atomic save replacement, and compatibility with HCR v1/v2 while v3 persists experience totals/levels/progress.

## Implemented gameplay logic with smoke tests (not all wired to the client)

- Shaped recipe matching with offsets and mirroring; tool families, armor sets, boats, rails, minecarts, buckets, compass/clock, bed, fence, ladder, cake/cookie and classic block recipes.
- Inventory stacks, furnace, brewing stand, potion status effects, 17 Java 1.0 enchantment definitions and compatibility rules.
- Enchantment offers, bookshelf power, level payment and item compatibility model.
- Experience level thresholds, combat damage/armor/critical-hit/durability math, crop growth/hydration and a tick-based redstone wire/repeater/torch/lever/lamp model.
- Breeding, mob/loot/spawn models, achievements, portal coordinate scaling, dimension descriptors and world rules.

## Still incomplete — do not treat these as finished

- Infinite world/chunk streaming, full world border, proper biome distribution and ocean/river/ravine generation.
- Accurate village/stronghold/mineshaft/nether fortress structures, villager jobs/trading and mob population/AI/model animation.
- Complete block states, collision/selection shapes, stairs/slabs/fences/doors/rails, block entities and drops/tool-tier requirements.
- Fully playable Nether and End dimension switching, portal construction/activation, end portal room, dragon boss fight, exit portal and credits.
- Full brewing ingredient graph, splash potion throwing/area effects and potion effect application for all potion variants; complete enchanting UI, weighted selection and persistent multi-enchantment item data.
- Furnace/chest/container UIs, armor equipment slots and actual armor/tool enchantment application.
- Full redstone simulation, pistons, dispensers, note blocks, TNT fuse/explosion, fluids, fire, lightning, rain/snow rendering and crop placement/harvest integration.
- Complete mob entities, navigation, combat, drops, experience orb pickup, player death/respawn, hardcore deletion flow, beds/sleep, fishing, boats and minecart movement.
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
- HCR v4 persists active potion effects (effect type, amplifier, remaining ticks and ambient flag). The loader accepts HCR v1 through v4.

Verification added for this pass:
- Armor points, armor damage mitigation, death transition and respawn smoke test passed.
- HCR v4 world/player/XP/status-effect round-trip smoke test passed.
- Existing dependency-free gameplay smoke test passed.
- Full client Java syntax scan found no syntax errors; external LWJGL/JOML resolution and native runtime remain unverified.

## 2026-12-03 maintenance update

- Fixed the Java compiler type error in the title-screen orbit camera by explicitly converting `Math.sin` / `Math.cos` results to `float` before constructing `Vector3f`.
- Added `MobSimulation` and connected it to the main world tick. It performs capped natural passive/hostile spawning, player line-of-sight checks, chase/flee/wander movement, basic terrain/edge collision, distance despawn, daylight damage for exposed undead, melee attacks, creeper fuse/explosion damage, skeleton/blaze/ghast ranged damage events, enderman teleport behavior and squid flee movement.
- Mob simulation source compiles with Java 17 against the gameplay/world/player code, and a 120-second simulated-world smoke test reached the configured population cap.

Still not complete: mob entities are not yet rendered as animated 3D models, several legacy mob-specific mechanics are simplified, and the world is still a fixed 128x128-block region. Infinite chunk streaming, persistent streamed-chunk edits and a streaming-aware HCR save format have NOT been implemented. Do not describe this build as having infinite terrain or complete Java Edition 1.0 parity.
