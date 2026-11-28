# Prism Loader Compatibility & LiteLoader Evaluation

## Supported Loaders for `1.12.2`

| Loader | Status | Build Toolchain | Notes |
| --- | --- | --- | --- |
| **Forge** (`14.23.5.2864`) | Supported | RetroFuturaGradle `2.0.6` (Java 8 target) | Modifies biome monster spawn entries, `EnumCreatureType.MONSTER` cap, `LivingSpawnEvent.CheckSpawn`, `ExplosionEvent.Start/Detonate`, and `/rarecreeper`. |
| **LegacyFabric** (`1.12.2`) | Supported | `legacy-looming:1.13.2` + `yarn:1.12.2+build.604` | Uses Mixins (`Biome`, `MobSpawnerHelper`, `World`, `Explosion`, `EntityCategory`, `CommandManager`) with zero external library mod dependencies. |
| **NeoForge** | N/A | — | NeoForge starts at `1.20.1`. |
| **Quilt** | N/A | — | Quilt Loader targets modern `1.14+` Fabric Intermediary, not LegacyFabric `1.12.2`. |
| **LiteLoader** (`1.12.2-SNAPSHOT`) | Out of Scope (Client-Only) | — | See evaluation below. |

## LiteLoader Evaluation (`1.12.2-SNAPSHOT`)

LiteLoader (`com.mumfrey:liteloader`) describes itself in upstream metadata (`versions.json`) as *"a lightweight mod bootstrap designed to provide basic loader functionality for mods which don't need to modify game mechanics."*

Because LiteLoader only exposes client-side lifecycle/render/tick callbacks (`LiteMod`, `Tickable`, `RenderListener`) and provides no dedicated server-world spawn table, natural mob-spawning cancellation, or server explosion block-destruction hooks:
- A standalone `.litemod` cannot enforce server-side Creeper rarity, biome weights, monster caps, or non-destructive explosions.
- When running **LiteLoader chained with Forge** in Prism/FjordLauncher (`net.minecraft.launchwrapper` tweaks alongside FML), the Rare Creeper Forge JAR already handles every world, spawn, and explosion rule on both integrated singleplayer and dedicated servers.
