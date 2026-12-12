# YUNG's Better Nether Fortresses for 1.7.10 (unofficial backport)

A complete redesign of Nether fortresses: much larger and more complex, built from three parts — the **bridge
networks** spanning the lava sea, the **Keep** with its towers, and the **Lava Halls** that extend deep underground
(armory, quarters, mess hall, study, alchemy and puzzle rooms, jail, worship room, obsidian room and more).

Original: [YUNG's Better Nether Fortresses](https://github.com/YUNG-GANG/YUNGs-Better-Fortresses) by YUNGNICKYOUNG,
LGPL-3.0. This port is based on the `1.18.2` branch (v1.0, the first full release) and stays LGPL-3.0. All 167
structure templates (minus the Create-only ones), the jigsaw pools, processor list and loot tables are the originals.

## Requirements
Forge 1.7.10 (10.13.4.1614). No required dependencies.

**Recommended: Et Futurum Requiem** (GTNH build) for red nether bricks (and cracked/chiseled nether bricks),
blackstone, basalt, crimson/warped wood, magma blocks, soul soil, lava cauldrons, nether brick walls, crying obsidian
and raw gold in the loot. Without it, nether bricks and other vanilla stand-ins are used. Can be turned off with
`useEtFuturum`.

## How it works on 1.7.10
- `template`: reads the original `.nbt` files and converts block states to 1.7.10 (same engine as the Better
  Strongholds / Better Dungeons backports).
- `jigsaw`: a port of YUNG's API 1.18 jigsaw assembly: shuffled weighted pools, priority pieces, per-name max counts,
  placement conditions (depth, altitude, rotation, piece in range / in a direction, random chance, all/any/not,
  mod loaded), ignore-bounds pieces, dead-end pools and post-assembly modifiers (covered / beacon / shelter pillars).
- `world`: places each template chunk by chunk with all fortress processors (stair pillars, bridge arches, support
  pillars with magma near the lava, nether wart, lava falls, item frames, rules), spawns the decorative mobs, fills
  chests and barrels.

The fortress replaces vanilla's fortress generator, so **1.7.10's own fortress mob spawning works inside the new
fortresses** (blazes, wither skeletons, zombie pigmen, magma cubes), Nether wart and blaze spawners included.
Fortresses that were generated before installing the mod keep working (same "Fortress" save data).

Placement uses 1.18's random spread (spacing 30, separation 20 chunks, same salt), starting at y 62-82.

**Terrain carving:** in 1.18 the terrain noise is lowered around bridges and towers so they cross open air. 1.7.10
terrain already exists when structures are placed, so the same density contribution is computed per block and terrain
is cleared where 1.18 would have carved it (lava below the lava sea). `carveStrength` tunes how far it reaches,
`carveTerrain` turns it off.

Loot tables are Forge ChestGenHooks categories, one per 1.18 loot pool (`betterfortresses:keep#0`,
`betterfortresses:beacon#1`, ...), so other mods and scripts can edit them. The few chests that use vanilla's fortress
loot use `betterfortresses:nether_bridge#0` (the 1.7.10 fortress chest contents).

## Differences from 1.18
- Item frames lying on tables and floors (most of the decorative ones) can't exist in 1.7.10 and are left out; wall
  frames (weapon racks, the puzzle room) are kept, with 4 rotations instead of 8.
- Piglins become zombie pigmen. Shields in weapon racks are left out; Curse of Binding books become Fire Protection.
- Create mod pieces are never used (Create doesn't exist for 1.7.10).
- The stair-pillar processor uses the template's unrotated facing for the extra stair it places, exactly like the
  original (every version since 1.18 does this).

## Config
`config/betterfortresses.cfg`: replace vanilla fortresses, start height range, spacing/separation, terrain carving
on/off and strength, Et Futurum use.

## Building
`./gradlew build` (GTNH RetroFuturaGradle template, Java 17+ toolchain, targets Java 8 bytecode).
