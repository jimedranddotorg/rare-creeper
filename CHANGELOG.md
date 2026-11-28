# Changelog

## [2.0.0] - 2026-11-28

### Added
- Multi-version repository layout on `main` sharing `common/` and `build-logic/` across Minecraft `1.20.1`, `1.21.1`, and `26.3` for Forge, NeoForge, Fabric, and Quilt.
- Pure Java `common/` core with `RareCreeperConfig`, `TomlConfigIO`, `SpawnPolicy`, `CreeperTracker`, `ExplosionPolicy`, `ModStats`, and 14 JUnit tests.
- Load-time biome spawn rewriting across vanilla and modded biomes so Creepers are rarely picked before light-level spawn checks run.
- Per-dimension active Creeper cap per player (`maxActiveCreepersPerPlayer`) to prevent Creepers from filling underground caves.
- Non-destructive Creeper explosion controls (`preventBlockDestruction`, `reduceExplosionParticles`, `explosionDamageMultiplier`) that leave global `mobGriefing` enabled.
- Optional hostile mob stability limits (`hostileMobCap`, `hostileSpawnIntervalTicks`, `maxHostileSpawnDistance`) for lower-end PCs avoiding Peaceful difficulty.
- `/rarecreeper status` diagnostic command on all loaders, plus `/rarecreeper reload` on Fabric and Quilt.
- Separate `mc/<version>` branches covering `1.21.11`, `1.20.4`, `1.19.2`, `1.18.2`, `1.16.5`, `1.12.2`, and `1.7.10`, along with LiteLoader evaluation notes.

### Fixed
- Replaced raw `javac` `build.sh` and hardcoded SRG field references (`f_20558_`) with proper Gradle multi-loader builds and `pack.mcmeta` pack metadata.
- Fixed missing `CHUNK_GENERATION` / spawn-type handling and prevented spawn eggs and `/summon` from being blocked by natural Creeper limits.
