# Prism Modloader Support and LiteLoader Evaluation

Rare Creeper supports the server-capable modloaders available in Prism-based launchers (`Forge`, `NeoForge`, `Fabric`, and `Quilt`, plus `LegacyFabric` on `1.12.2` and `1.7.10`).

## Why LiteLoader is not built standalone

LiteLoader (`com.mumfrey:liteloader`, up through `1.12.2-SNAPSHOT`) describes itself in upstream version metadata as a lightweight bootstrap *"designed to provide basic loader functionality for mods which don't need to modify game mechanics."*

Its mod contract (`LiteMod`, `Tickable`, `RenderListener`) only hooks client ticks, rendering, and packet/UI callbacks. It exposes no dedicated server biome spawn table, natural mob-spawn cancellation event, or explosion block-destruction hook. A standalone `.litemod` cannot keep Creepers rare on a world server or prevent terrain damage without breaking scope into client-only render hiding.

When LiteLoader is chained alongside Forge on `1.12.2` or `1.7.10` in Prism/FjordLauncher, the Rare Creeper Forge JAR handles all server and integrated-world spawn and explosion rules.
