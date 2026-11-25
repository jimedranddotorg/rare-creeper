# Rare Creeper

A lightweight Minecraft Forge 1.20.1 mod that throttles natural Creeper spawns (`MobSpawnType.NATURAL` and `MobSpawnType.CHUNK_GENERATION`) to ~1% of vanilla frequency, making Creepers the rarest overworld hostile mob and reducing server CPU overhead before entity allocation.

Spawn eggs, `/summon`, and mob spawners remain unaffected.

## Build

Requires Java 17 (`javac` / `jar`) and FjordLauncher / PrismLauncher Forge 1.20.1 SRG libraries:

```bash
./build.sh
```

The built mod JAR is written to `build/libs/rare_creeper-1.0.0.jar`.

You can override `LAUNCHER_DATA`, `LIBS`, `JAVA_BIN`, or `FORGE_VER` via environment variables if your Forge libraries live elsewhere.

## License

GNU General Public License v2.0 only (`GPL-2.0-only`). See [LICENSE](./LICENSE).
