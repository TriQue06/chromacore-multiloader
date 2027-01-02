# Stranger Depths

Stranger Depths is a Minecraft mod that adds new cave biomes, blocks, items, spells and more.

- **Minecraft:** 26.3
- **Loaders:** Fabric and NeoForge (one shared codebase)
- **Requires on both loaders:** [TerraBlender](https://modrinth.com/mod/terrablender) and [GeckoLib](https://modrinth.com/mod/geckolib)
- **Requires on Fabric:** [Fabric API](https://modrinth.com/mod/fabric-api) and [Trinkets Updated](https://modrinth.com/mod/trinkets-updated)
- **Requires on NeoForge:** [Curios](https://modrinth.com/mod/curios)
- **Java:** 25

## Project layout

- `common/`: all shared game code and assets, compiled against vanilla Minecraft
- `fabric/`, `neoforge/`: loader entrypoints, registries and loader-specific hooks
- `common/src/generated/`: data generator output (committed)

## Building

```sh
./gradlew build
```

The jars end up in `fabric/build/libs/` and `neoforge/build/libs/`.

## Data generation

The data generators run on NeoForge and write to `common/src/generated/resources`:

```sh
./gradlew :neoforge:runData
```

## License

MIT, see [LICENSE](LICENSE).
