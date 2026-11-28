# Changelog

## [2.0.0] — 2026-11-28

### Added
- Multi-loader `1.16.5` support for Forge (`36.2.42`), Fabric, and Quilt (Java 8 target) with zero external library mod dependencies.
- `pack.mcmeta` metadata and `/rarecreeper status` diagnostic command (plus `/rarecreeper reload` on Fabric/Quilt).
- Load-time biome spawn-weight modification across vanilla and modded biomes so Creepers are rarely selected before expensive light checks run.
- Per-dimension active Creeper cap per player (`maxActiveCreepersPerPlayer`) to stop cave accumulation.
- Creeper explosion block-destruction protection (`preventBlockDestruction`) and particle reduction (`reduceExplosionParticles`) without disabling global `mobGriefing`.
- Configurable hostile mob stability limits (`hostileMobCap`, `hostileSpawnIntervalTicks`, `maxHostileSpawnDistance`) for lower-end PCs avoiding Peaceful difficulty.
- Pure Java `:common` module with JUnit 6 unit tests and dependency-free TOML configuration.
