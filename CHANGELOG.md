# Changelog

## [2.0.0] — 2026-11-28

### Added
- Multi-loader `1.12.2` support for Forge (`14.23.5.2864`) and LegacyFabric (`1.12.2`, Java 8 target), plus documented `LiteLoader` client-only evaluation.
- `pack.mcmeta` metadata and `/rarecreeper status` diagnostic command (plus `/rarecreeper reload` on Fabric/Quilt).
- Load-time biome spawn-weight modification across vanilla and modded biomes so Creepers are rarely selected before expensive light checks run.
- Per-dimension active Creeper cap per player (`maxActiveCreepersPerPlayer`) to stop cave accumulation.
- Creeper explosion block-destruction protection (`preventBlockDestruction`) and particle reduction (`reduceExplosionParticles`) without disabling global `mobGriefing`.
- Configurable hostile mob stability limits (`hostileMobCap`, `hostileSpawnIntervalTicks`, `maxHostileSpawnDistance`) for lower-end PCs avoiding Peaceful difficulty.
- Pure Java `:common` module with JUnit 6 unit tests and dependency-free TOML configuration.
