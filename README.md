# YUNG's Better Witch Huts for 1.7.10 (unofficial backport)

Replaces the plain vanilla witch hut with three new hut designs (small, large and a double hut joined by a bridge), and
adds witch circles: small ritual sites in the swamp. Huts and circles keep spawning witches, like vanilla huts do.

Original: [YUNG's Better Witch Huts](https://github.com/YUNG-GANG/YUNGs-Better-Witch-Huts) by YUNGNICKYOUNG,
LGPL-3.0. This port stays LGPL-3.0. The structure templates and loot tables are the originals.

Written by Claude (Anthropic) for Tiago Oliveira's modpack.

## Requirements
Forge 1.7.10 (10.13.4.1614). No required dependencies.

**Recommended: Et Futurum Requiem** (GTNH build) for colored beds, spruce trapdoors and fence gates, barrels and other
newer blocks. Without it, the closest 1.7.10 blocks are used. Can be turned off with `useEtFuturum`.

## How it works on 1.7.10
- `template`: reads the original `.nbt` files and converts block states to 1.7.10 (same engine as the Better
  Strongholds, Dungeons and Fortresses backports).
- `jigsaw` / `world`: assembles and places the huts chunk by chunk in swamp biomes (any biome tagged SWAMP in the
  Forge biome dictionary, so modded swamps count), using 1.18's random spread placement.
- Vanilla swamp huts are turned off (desert and jungle temples are untouched); `disableVanillaWitchHuts` brings them
  back.
- Hut chests use Forge ChestGenHooks categories (`betterwitchhuts:chests/hut_0#0` and `#1`, one per loot pool), so
  other mods can change the loot, and the Lootr port gives each player their own loot.

## Config (`config/betterwitchhuts.cfg`)
| Option | Default | What it does |
|---|---|---|
| `generateHuts` | true | Generate the new witch huts |
| `generateCircles` | true | Generate witch circles |
| `hutSpacing` / `hutSeparation` | 30 / 8 | Average / minimum distance between huts, in chunks |
| `circleSpacing` / `circleSeparation` | 40 / 10 | Average / minimum distance between circles, in chunks |
| `spawnWitches` | true | Witches keep spawning inside huts and circles |
| `disableVanillaWitchHuts` | true | Stop vanilla witch huts from generating |
| `useEtFuturum` | true | Use Et Futurum Requiem blocks when installed |
| `dimensions` | 0 | Dimension ids the huts and circles generate in |

## Building
`./gradlew build` (Java 21 toolchain to run Gradle; the mod targets Java 8). The jar is in `build/libs`. Releases are
built by GitHub Actions when a version tag is pushed.

## License
LGPL-3.0, like the original. See `LICENSE`.
