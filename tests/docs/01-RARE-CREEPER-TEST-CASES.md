# Rare Creeper Test Cases

Authoritative test specifications following AAA structure (`Arrange -> Act -> Assert`).
Targets the `1.21.11` multi-loader architecture (`:common`, `:forge`, `:neoforge`, `:fabric`, `:quilt`) strictly in the development workspace without deploying to launcher instances.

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
3. Run `./gradlew :common:test --tests "*RareCreeperConfigTest"`.

**Expected Result**:
- Defaults match `biomeSpawnWeight=1`, `maxPackSize=1`, `additionalSpawnPassChance=0.15`, `maxActiveCreepersPerPlayer=1`, `preventBlockDestruction=true`, `reduceExplosionParticles=true`, `hostileMobCap=70`.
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
- Malformed entries safely fall back to defaults while preserving valid entries.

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

### TC-BLD-001: Build and package standalone 1.21.11 artifacts for all Prism modloaders

**Priority**: P0
**Type**: Integration
**Estimated Time**: 5 minutes

**Prerequisites**:
- Java 21 available
- Gradle wrapper (`gradle/wrapper/gradle-wrapper.properties`) configured with `-bin.zip` and `distributionSha256Sum` (`9.9.3`)

**Test Steps**:
1. Run `./gradlew check collectReleaseJars`.
2. Inspect `build/release/` and verify the four standalone JARs:
   - `rare_creeper-1.21.11-forge-2.0.0.jar`
   - `rare_creeper-1.21.11-neoforge-2.0.0.jar`
   - `rare_creeper-1.21.11-fabric-2.0.0.jar`
   - `rare_creeper-1.21.11-quilt-2.0.0.jar`
3. Inspect each JAR's entries via `jar tf` and metadata (`pack.mcmeta`, `mods.toml`, `neoforge.mods.toml`, `fabric.mod.json`, `quilt.mod.json`, `rare_creeper.mixins.json`, `rare_creeper-refmap.json`, `LICENSE`, `com/jimedrand/rarecreeper/*`).

**Expected Result**:
- Build exits `0` with all 4 loader JARs produced.
- Every JAR embeds `:common` classes, `pack.mcmeta` (`min_format`/`max_format: 94`), `LICENSE`, and loader-specific descriptors with zero external mod dependencies.
- Forge JAR targets EventBus 7 (`BUS` fields), `MobSpawnSettingsBuilder`, `ModConfig.Type.COMMON`, and `EntityType.CREEPER`; NeoForge JAR targets `ModConfig.Type.COMMON`, `ServerExplosion`, and `EntityType.CREEPER`.
- Fabric/Quilt JARs contain Intermediary-remapped Java 21 Mixin classes (`major version 65`), `EntityType.CREEPER`, `ServerLevelMixin` particle control, and `rare_creeper-refmap.json`.

**Pass/Fail Criteria**:
- PASS: All 4 artifacts exist, validate cleanly, and require zero external library mods.
- FAIL: Missing metadata, missing `:common` classes, or unexpected dependencies.

---

### TC-COMPAT-001: Cross-loader dependency-isolation and packaging compatibility check

**Priority**: P0
**Type**: Integration
**Estimated Time**: 2 minutes

**Prerequisites**:
- All 4 loader JARs built by `TC-BLD-001`

**Test Steps**:
1. Inspect `fabric.mod.json` `depends` block: verify NO `fabric-api` dependency is declared (`minecraft: 1.21.11`, `java: >=21`).
2. Inspect `quilt.mod.json` `depends` block: verify NO `quilted_fabric_api` or `qsl` dependency is declared (`minecraft: =1.21.11`, `intermediate_mappings: net.fabricmc:intermediary`).
3. Inspect `META-INF/mods.toml` inside Forge JAR (`[61,)`, `[24,)`, `[1.21.11,1.22)`) and `META-INF/neoforge.mods.toml` inside NeoForge JAR (`[21.11,)`, `[3,)`, `[1.21.11,1.22)`).
4. Verify `rare_creeper.mixins.json` targets `JAVA_21` and `rare_creeper-refmap.json` maps `NaturalSpawner`, `MobSpawnSettings`, `MobCategory`, `Creeper`, `ServerLevel`, `SpawnPlacements`, `ServerLevel$EntityCallbacks`, and `Commands`.

**Expected Result**:
- All metadata dependencies and Intermediary refmap mappings resolve cleanly with zero external library dependencies.

**Pass/Fail Criteria**:
- PASS: Zero unexpected dependencies and verified `1.21.11` class signatures.
- FAIL: Wrong `1.21.11` ranges, missing Mixin refmap entries, or stale symbols.

---

### TC-GRD-001: Gradle Best Practices & Anti-Slop Audit

**Priority**: P1
**Type**: Integration
**Estimated Time**: 3 minutes

**Prerequisites**:
- Gradle build scripts and Java sources in place

**Test Steps**:
1. Audit all `*.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.properties`, and `build-logic/` against `gradle-best-practices` rules.
2. Audit source code for unused imports, dead branches, hardcoded local launcher paths, or raw SRG literals.
3. Verify `./gradlew check --configuration-cache` or record any third-party plugin configuration-cache constraint transparently.

**Expected Result**:
- Zero High/Medium Gradle best-practice violations introduced by project scripts.
- Zero hardcoded personal paths or dead SRG literals in Java sources.

**Pass/Fail Criteria**:
- PASS: All build audit checks clean and documented.
- FAIL: Unfixed Gradle anti-patterns or residual source slop.
