# YUNG's Better Witch Huts for 1.7.10 (unofficial backport)

Replaces the plain vanilla witch hut with three new hut designs (small, large and a double hut joined by a bridge), and
adds witch circles: small ritual sites in the swamp. Huts and circles keep spawning witches, like vanilla huts do.

Original: [YUNG's Better Witch Huts](https://github.com/YUNG-GANG/YUNGs-Better-Witch-Huts) by YUNGNICKYOUNG,
LGPL-3.0. This port stays LGPL-3.0. The structure templates and loot tables are the originals.

Written by Claude (Anthropic) for Tiago Oliveira's modpack.

## Requirements
Forge 1.7.10 (10.13.4.1614) and **Witchery** (0.24.1).

**Recommended: Et Futurum Requiem** (GTNH build) for colored beds, spruce trapdoors and fence gates, barrels and other
newer blocks. Without it, the closest 1.7.10 blocks are used. Can be turned off with `useEtFuturum`.

## Witchery integration
The huts and circles belong to Witchery's world:

- **Kettles.** Hut cauldrons are Witchery kettles. *Brewing circles* have a kettle over an everlasting fire (fire on
  netherrack), ready to brew in.
- **Ritual circles.** About half the circles are *ritual circles* instead: a working Witchery small circle, a heart
  glyph in the middle with a ring of 16 ritual chalk glyphs, so you can perform small rituals there right away.
- **Candelabras** on the circle pillars and on the hut tables.
- **Wild plants** around huts and circles: fully grown belladonna, mandrake, wormwood, wolfsbane and garlic, water
  artichoke and leaping lilies on the water, and the odd glintweed. Harvesting a mandrake can still wake it.
- **Spanish moss** hangs from the huts' walls and stilts.
- **Familiars.** An owl sometimes sits in the hut instead of the black cat, and toads live around the circles.
- **Loot.** Hut chests also hold Witchery seeds, ingredients (wood ash, belladonna, mandrake root, mutandis, clay jars,
  bat wool, toe of frog...), ritual chalk, taglock kits, the Witchery books, and rarely a poppet or a witch's hat.

## Abandoned huts and circles
Some huts are abandoned (`ruinedHutChance`, 20%): the roof and windows are falling in, the beds are gone, the potted
plants have died, there are cobwebs, no witch lives there and the chest holds only leftovers (bones, graveyard dust,
spectral dust, condensed fear...). Abandoned circles (`ruinedCircleChance`, 25%) have half-worn chalk, a cold kettle
and crumbling pillars; redraw the missing glyphs to use the ritual circle again.

## Other mods (optional)
- **Thaumcraft:** hut chests can also hold shards, quicksilver, amber, salis mundus, knowledge fragments and treasure
  bags.
- **Botania:** mystical flowers grow around huts and circles and sometimes stand in the flower pots.

## Biomes
By default huts and circles generate in every biome the Forge biome dictionary tags `SWAMP`, so modded swamps count.
`biomeTypes`, `extraBiomes` and `excludedBiomes` in the `biomes` section change that, for example
`biomeTypes=SWAMP,SPOOKY` or `excludedBiomes=Bayou`.

## How it works on 1.7.10
- `template`: reads the original `.nbt` files and converts block states to 1.7.10 (same engine as the Better
  Strongholds, Dungeons and Fortresses backports).
- `jigsaw` / `world`: assembles and places the huts chunk by chunk in the configured biomes, using 1.18's random
  spread placement.
- Vanilla swamp huts are turned off (desert and jungle temples are untouched); `disableVanillaWitchHuts` brings them
  back.
- Hut chests use Forge ChestGenHooks categories, one per loot pool, so other mods can change the loot:
  `betterwitchhuts:hut_0#0` and `#1` (the original pools), `betterwitchhuts:hut_witchery`,
  `betterwitchhuts:hut_thaumcraft`, `betterwitchhuts:ruined_hut#0` and `betterwitchhuts:ruined_hut_witchery`. A chest
  is filled through `betterwitchhuts:hut` (or `betterwitchhuts:ruined_hut`), whose single entry rolls all the pools, so
  the Lootr port gives each player their own roll of every pool.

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
| `biomes.biomeTypes` | SWAMP | Biome dictionary types that get huts and circles |
| `biomes.extraBiomes` / `excludedBiomes` | (empty) | Biome names to add / leave out |
| `witchery.kettles` | true | Kettles instead of cauldrons; kettle over fire in brewing circles |
| `witchery.chalkCircles` / `ritualCircleChance` | true / 0.5 | Ritual circles, and how many circles are ritual circles |
| `witchery.candelabras` | true | Candelabras in huts and on circle pillars |
| `witchery.plants` | true | Wild Witchery plants around huts and circles |
| `witchery.spanishMoss` | true | Spanish moss on the huts |
| `witchery.familiars` | true | Owls in huts, toads at circles |
| `witchery.loot` | true | Witchery items in hut chests |
| `ruins.ruinedHutChance` / `ruinedCircleChance` | 0.2 / 0.25 | How many huts and circles are abandoned |
| `compat.thaumcraftLoot` | true | Thaumcraft items in hut chests (with Thaumcraft) |
| `compat.botaniaFlowers` | true | Mystical flowers around huts and in pots (with Botania) |

## Building
`./gradlew build` (Java 21 toolchain to run Gradle; the mod targets Java 8). The jar is in `build/libs`. Releases are
built by GitHub Actions when a version tag is pushed.

## License
LGPL-3.0, like the original. See `LICENSE`.
