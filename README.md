# Rare Creeper

Rare Creeper makes Creepers rare in the Overworld, keeps Creeper explosions from shredding terrain or spiking frames, and gives lower-end PCs a middle ground between vanilla monster floods and Peaceful mode.

Every build ships as a standalone JAR with no external library mod required: no Fabric API, no Quilt Standard Libraries, and no Architectury runtime mod.

## What it changes in game

Creepers do not vanish completely under default settings, but you stop running into packs of them every night:

- Natural biome weight drops from vanilla `100` to `1`, and maximum pack size drops from `4` to `1`, across both vanilla and modded biomes.
- An extra spawn pass roll (`0.15` by default) filters natural Creeper spawn checks before expensive light-level work stacks up, while keeping spawn eggs and `/summon` unrestricted.
- An active per-dimension cap (`1` Creeper per online player by default) stops Creepers from accumulating in unlit caves under your base.
- Creeper explosions keep block damage disabled (`preventBlockDestruction = true`) and skip heavy particle bursts (`reduceExplosionParticles = true`) without turning off global `mobGriefing`.
- Optional hostile mob stability settings (`hostileMobCap`, `hostileSpawnIntervalTicks`, `maxHostileSpawnDistance`) let you trim overall monster AI and rendering load while keeping combat and mob drops active.

## Configuration and commands

All four loaders read and write `config/rare_creeper-common.toml`. Defaults leave global hostile spawning near vanilla while locking Creepers down. For older hardware or tight frame budgets, try editing `[hostile_mob_stability]`:

```toml
[hostile_mob_stability]
  hostileMobCap = 35
  hostileSpawnIntervalTicks = 5
  maxHostileSpawnDistance = 64
```

In game, `/rarecreeper status` prints active Creeper counts, config caps, and check/protection counters for the current dimension. On Fabric and Quilt, `/rarecreeper reload` (operator level 2) reloads `config/rare_creeper-common.toml` from disk without restarting. Forge and NeoForge reload the TOML automatically when modified.

## Supported versions and branches

The `main` branch shares `common/` and `build-logic/` across the three primary verified releases:

| Version | Loaders | Java | Local verification |
| --- | --- | --- | --- |
| `26.3` | Forge (`66.1.9`), NeoForge (`26.3.0.118`), Fabric, Quilt | 25 | Built all 4 JARs and passed 14/14 unit tests |
| `1.21.1` | Forge (`52.1.21`), NeoForge (`21.1.268`), Fabric, Quilt | 21 | Built all 4 JARs and passed 14/14 unit tests |
| `1.20.1` | Forge (`47.4.29`), NeoForge (`47.1.106`), Fabric, Quilt | 17 | Built all 4 JARs and passed 14/14 unit tests |

Additional version-specific branches live under `mc/<version>`:

- `mc/1.21.11` (Forge, NeoForge, Fabric, Quilt; Java 21): `:common:test` (14/14) and Loom/ModDev configuration verified locally; full loader JARs targeted for GitHub Actions CI.
- `mc/1.20.4` (Forge, NeoForge, Fabric, Quilt; Java 17): statically verified against `1.20.4` mappings and loader JARs; built via CI.
- `mc/1.19.2`, `mc/1.18.2` (Forge, Fabric, Quilt; Java 17): statically verified against upstream mappings and Forge JARs; built via CI.
- `mc/1.16.5` (Forge, Fabric, Quilt; Java 8 bytecode): `:common` main and test suites compiled locally with `javac --release 8` (`major version 52`); full loader JARs targeted for CI.
- `mc/1.12.2`, `mc/1.7.10` (Forge via RetroFuturaGradle, LegacyFabric; Java 8 bytecode): statically verified against MCP and LegacyFabric Yarn mappings; built via CI.

Single-version builds for `1.20.1`, `1.21.1`, and `26.3` are also available on `mc/1.20.1`, `mc/1.21.1`, and `mc/26.3`. See [docs/LOADER-COMPATIBILITY.md](./docs/LOADER-COMPATIBILITY.md) for the Prism modloader matrix and why LiteLoader is excluded as a standalone target.

## Building from source

Run Gradle from the version directory you want to build (for example `versions/26.3`, `versions/1.21.1`, or `versions/1.20.1`):

```bash
cd versions/26.3
./gradlew check collectReleaseJars
```

Standalone loader JARs are written to `versions/<mc>/build/release/`.

## License

GNU General Public License v2.0 only (`GPL-2.0-only`). See [LICENSE](./LICENSE).
