# Rare Creeper Test Cases

Authoritative test specifications following AAA structure (`Arrange -> Act -> Assert`).
Targets the unified multi-version architecture on `main` (`common/`, `build-logic/`, and `versions/{1.20.1,1.21.1,26.3}`) strictly in the development workspace without deploying to launcher instances.

---

### TC-CORE-001: Default config values and range clamping

**Priority**: P0
**Type**: Unit
**Estimated Time**: 1 minute

**Prerequisites**:
- `:common` unit tests available under `common/src/test/java/`

**Test Steps**:
1. Construct `RareCreeperConfig.defaults()` and inspect all 13 configuration fields.
2. Construct `RareCreeperConfig` with out-of-range integers (`500`, `0`, `-99`, `999`), `Double.NaN`, and sub-minimum spawn distances.
3. Run `./gradlew :common:test --tests "*RareCreeperConfigTest"` from each version root.

**Expected Result**:
- Defaults match `biomeSpawnWeight=1`, `maxPackSize=1`, `additionalSpawnPassChance=0.15`, `maxActiveCreepersPerPlayer=1`, `affectSpawners=false`, `affectStructureSpawns=true`, `preventBlockDestruction=true`, `reduceExplosionParticles=true`, `hostileMobCap=70`.
- Out-of-range values clamp cleanly inside documented bounds without throwing.

**Pass/Fail Criteria**:
- PASS: All assertions pass with exit code `0`.
- FAIL: Any field falls outside valid bounds or throws on `NaN`.

---

### TC-CORE-002: Dependency-free TOML config creation, round-trip, and fault tolerance

**Priority**: P0
**Type**: Unit
**Estimated Time**: 1 minute

**Prerequisites**:
- Temporary directory provided by JUnit `@TempDir`

**Test Steps**:
1. Call `TomlConfigIO.loadOrCreate(path)` on a non-existent path.
2. Serialize a customized `RareCreeperConfig` and parse it back with `TomlConfigIO.parse(...)`.
3. Parse partial TOML with `#` inline comments and invalid integer strings.

**Expected Result**:
- Missing file is created on disk matching defaults.
- Custom config round-trips identically.
- Malformed entries fall back to defaults while preserving valid entries.

**Pass/Fail Criteria**:
- PASS: All assertions pass in `TomlConfigIOTest`.
- FAIL: I/O error, round-trip mismatch, or unhandled `NumberFormatException`.

---

### TC-CORE-003: Creeper spawn policy, bypasses, active cap, distance, and interval throttling

**Priority**: P0
**Type**: Unit
**Estimated Time**: 1 minute

**Prerequisites**:
- `SpawnPolicy` initialized with deterministic RNG `DoubleSupplier`

**Test Steps**:
1. Verify `SpawnKind.DIRECT_OR_OTHER` (spawn eggs / `/summon`) passes even when natural weights and pass chance are `0`.
2. Verify `SpawnKind.NATURAL` fails when `biomeSpawnWeight == 0` or `additionalSpawnPassChance == 0.0`.
3. Verify active Creeper cap (`maxActiveCreepersPerPlayer * max(1, playerCount)`) blocks spawns at or above the cap.
4. Verify `maxHostileSpawnDistance` denies spawns outside radius and allows inside radius.
5. Verify `shouldRunHostileSpawnCycle(gameTime)` enforces `hostileSpawnIntervalTicks`.

**Expected Result**:
- Deterministic pass/deny outcomes match policy rules in `SpawnPolicyTest`.

**Pass/Fail Criteria**:
- PASS: All 6 tests in `SpawnPolicyTest` pass.
- FAIL: Spawn eggs blocked, cap bypassed, or interval math wrong.

---

### TC-CORE-004: Per-dimension active Creeper tracker & explosion policy

**Priority**: P1
**Type**: Unit
**Estimated Time**: 1 minute

**Prerequisites**:
- `CreeperTracker` and `ExplosionPolicy` test classes present

**Test Steps**:
1. Add and remove Creepers across dimensions; test underflow past zero.
2. Verify periodic resync triggers after interval and corrects drift.
3. Verify `ExplosionPolicy.scaleRadius` and block/particle flags.

**Expected Result**:
- Count never drops below zero; resync overwrites stale counts; radius scales accurately.

**Pass/Fail Criteria**:
- PASS: `CreeperTrackerTest` and `ExplosionPolicyTest` pass.
- FAIL: Negative counts, missing resync, or wrong radius scaling.

---

### TC-BLD-001: Build and package standalone artifacts for 1.20.1, 1.21.1, and 26.3 across Prism modloaders

**Priority**: P0
**Type**: Integration
**Estimated Time**: 5 minutes

**Prerequisites**:
- Java 17, Java 21, and Java 25 available
- Gradle wrapper (`gradle/wrapper/gradle-wrapper.properties`) configured with `-bin.zip` and `distributionSha256Sum` per version root

**Test Steps**:
1. In `versions/1.20.1`, `versions/1.21.1`, and `versions/26.3`, run `./gradlew verifyReleaseVersion check collectReleaseJars -PreleaseModVersion=2.0.0`.
2. Inspect `versions/<mc>/build/release/` and verify all 12 standalone JARs (`forge`, `neoforge`, `fabric`, `quilt` across `1.20.1`, `1.21.1`, and `26.3`).
3. Inspect each JAR's entries via `jar tf` and metadata (`pack.mcmeta`, `mods.toml`, `neoforge.mods.toml`, `fabric.mod.json`, `quilt.mod.json`, `rare_creeper.mixins.json`, `LICENSE`, `com/jimedrand/rarecreeper/*`).

**Expected Result**:
- All 3 builds exit `0` with 12 loader JARs produced.
- Every JAR embeds `:common` classes, version-appropriate `pack.mcmeta`, `LICENSE`, and loader descriptors with zero external mod dependencies.

**Pass/Fail Criteria**:
- PASS: All 12 artifacts exist, validate cleanly, and require zero external library mods.
- FAIL: Missing metadata, unremapped classes, missing `:common` classes, or unexpected dependencies.

---

### TC-COMPAT-001: Cross-loader dependency-isolation and packaging compatibility check

**Priority**: P0
**Type**: Integration
**Estimated Time**: 2 minutes

**Prerequisites**:
- All 12 loader JARs built by `TC-BLD-001`

**Test Steps**:
1. Inspect `fabric.mod.json` `depends` blocks: verify NO `fabric-api` dependency is declared across `1.20.1`, `1.21.1`, and `26.3`.
2. Inspect `quilt.mod.json` `depends` blocks: verify NO `quilted_fabric_api` or `qsl` dependency is declared (`intermediate_mappings` on `1.20.1`/`1.21.1`; unobfuscated on `26.3`).
3. Inspect Forge `META-INF/mods.toml` and NeoForge `META-INF/mods.toml` (`1.20.1`) / `META-INF/neoforge.mods.toml` (`1.21.1`, `26.3`) ranges and access transformers.
4. Verify Mixin bytecode and refmaps (`1.20.1`, `1.21.1`) or unobfuscated `EntityTypes.CREEPER` Java 25 bytecode (`26.3`).

**Expected Result**:
- All metadata dependencies and Mixin/Forge/NeoForge bytecode resolve cleanly with zero external library dependencies.

**Pass/Fail Criteria**:
- PASS: Zero unexpected dependencies and verified bytecode across all 12 JARs.
- FAIL: Empty refmap entries, wrong `quilt.mod.json` keys, or unexpected external dependencies.

---

### TC-GRD-001: Gradle Best Practices & Anti-Slop Audit

**Priority**: P1
**Type**: Integration
**Estimated Time**: 3 minutes

**Prerequisites**:
- Unified `main` Gradle scripts and Java sources in place

**Test Steps**:
1. Audit all `*.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, and `build-logic/` against `gradle-best-practices` rules.
2. Audit source code for unused imports, single-use wrappers, dead branches, hardcoded local launcher paths, or stale raw SRG literals.
3. Verify `./gradlew verifyReleaseVersion check collectReleaseJars` across `versions/{1.20.1,1.21.1,26.3}` with Configuration Cache enabled.

**Expected Result**:
- Shared convention plugins in `build-logic/` eliminate duplicated root/Quilt scripts and configuration-time disk I/O.
- Zero unused imports or needless single-use wrappers in Java sources.

**Pass/Fail Criteria**:
- PASS: All build audit checks clean and verified across all 3 version roots.
- FAIL: Unfixed Gradle anti-patterns or residual source slop.
