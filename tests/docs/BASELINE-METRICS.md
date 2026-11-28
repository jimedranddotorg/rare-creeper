# Baseline Evidence - rare-creeper

Observation date: 2026-11-28

## Test and coverage evidence

- Pure Java unit test command: `./gradlew :common:test --rerun-tasks` -> 14 tests executed, 14 passed, 0 failed (`RareCreeperConfigTest`: 2, `TomlConfigIOTest`: 3, `SpawnPolicyTest`: 6, `CreeperTrackerTest`: 2, `ExplosionPolicyTest`: 1).
- Full build & verification command: `./gradlew check collectReleaseJars --console=plain` -> `BUILD SUCCESSFUL in 3s` (with configuration cache reuse; `56s` full rerun of all tasks).
- Release tag verification command: `./gradlew verifyReleaseVersion -PreleaseModVersion=2.0.0 --console=plain` -> `BUILD SUCCESSFUL`.
- Built standalone `1.21.1` artifacts (`build/release/`):
  - `rare_creeper-1.21.1-forge-2.0.0.jar` (38 KB, Mojang-mapped, `mods.toml`, `pack.mcmeta`, `accesstransformer.cfg`, `reduce_creeper_spawns.json`)
  - `rare_creeper-1.21.1-neoforge-2.0.0.jar` (38 KB, Mojang-mapped, `neoforge.mods.toml`, `pack.mcmeta`, `accesstransformer.cfg`, `reduce_creeper_spawns.json`)
  - `rare_creeper-1.21.1-fabric-2.0.0.jar` (41 KB, Intermediary-remapped, `fabric.mod.json`, zero `fabric-api` dependency)
  - `rare_creeper-1.21.1-quilt-2.0.0.jar` (40 KB, Intermediary-remapped, `quilt.mod.json`, zero QSL dependency)
- Runtime deployment to FjordLauncher/PrismLauncher instances: intentionally skipped per development-only directive (in-game server launch runtime behavior remains unmeasured until manually deployed).

## Known issues and technical debt

- Legacy root `src/` and hardcoded FjordLauncher `build.sh` were replaced by the multi-module Gradle build and deleted.
- No open P0–P4 defects in the `1.20.1` baseline.

## Security evidence

- Gradle wrapper distribution SHA-256 pinned in `gradle/wrapper/gradle-wrapper.properties` (`f1771298a70f6db5a29daf62378c4e18a17fc33c9ba6b14362e0cdf40610380d`).
- GitHub Actions workflows `.github/workflows/build.yml` and `.github/workflows/release.yml` use full commit SHA action pins and read-only default permissions.

## Performance and code quality

- Host environment measured: 2 CPU cores, 7.6 GiB RAM, Java 17 (`17.0.15`) toolchain, Java 21 (`21.0.7`) Gradle JVM, Gradle `8.14.4`.
- Configuration cache store + full clean build: ~2m; configuration cache reuse no-op check: 3s.
- Java compilation uses `-Xlint:all,-processing` with zero warnings across `:common`, `:forge`, and `:fabric`.
