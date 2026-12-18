# Potion Arrows

A use for the fletching table at last: combine arrows with splash or lingering potions and get
arrows that break like a potion wherever they land.

- **Splash arrow** (4 arrows + a splash potion): bursts like a splash potion, affecting the target
  and anyone within reach, with the potion's full duration.
- **Area arrow** (4 arrows + a splash potion + dragon's breath, or 4 arrows + a lingering potion):
  leaves a lingering cloud, like a lingering potion.

Right-click a fletching table to open it. The arrows cannot be picked up after they land. Vanilla
tipped arrows are unchanged.

## Development

Written in Kotlin (Mixin classes stay as thin Java shims). Built with
[Stonecutter](https://stonecutter.kikugie.dev/): one `src/` for every Minecraft version and
loader, with `versions/{minecraft}-{loader}` subprojects. Needs JDK 25 (Gradle downloads it
if missing).

| Minecraft | Fabric | NeoForge |
|---|---|---|
| 26.1 | yes | yes |
| 26.2 | yes | yes |
| 26.3 | yes | yes |
| 26.4 | yes | yes |

```sh
./gradlew build                          # every version and loader
./gradlew :26.3-fabric:test              # unit tests (Fabric only)
./gradlew :26.3-fabric:runGameTest       # end-to-end game tests in a server (Fabric only)
./gradlew :26.3-fabric:runClientGameTest # end-to-end in a real client; opens a window
./gradlew :26.3-fabric:runClient         # play in dev (also :26.3-neoforge:runClient, ...)
./gradlew :26.3-fabric:runDatagen       # data generation into src/generated/26.3/ (if the mod has it)
./gradlew buildAndCollect                # jars into build/libs/<mod version>/
./gradlew "Set active project to 26.3-neoforge"   # switch the code the IDE sees
./gradlew "Reset active project"         # run before committing
scripts/sync-template.sh                 # bring the template's shared files into this mod
```

Versions of Minecraft, loaders and dependencies live in `stonecutter.properties.toml`.

### Releasing

Pushing to `main` builds and tests the mod. When `mod.version` in
`stonecutter.properties.toml` has no `v<version>` tag yet and `publish.modrinth_id` is set, the
[release workflow](.github/workflows/build.yml) also publishes the Fabric and NeoForge jars to
Modrinth, updates the Modrinth description from this README (everything above «Development») and
creates the tag and a GitHub release. So, to release:

1. Add a `## <version>` section at the top of [CHANGELOG.md](CHANGELOG.md).
2. Bump `mod.version`.
3. Push to `main`.

Pushes that only change Markdown files or `docs/` skip the workflow. When they change the README or
its images, [another workflow](.github/workflows/modrinth-description.yml) updates the Modrinth
description, and [a third one](.github/workflows/modrinth-gallery.yml) makes the Modrinth gallery
the images listed in [docs/media/gallery.tsv](docs/media/gallery.tsv) (file, title, description;
tab separated).

Versions ending in `-alpha…` or `-beta…` are published as alpha or beta.

## Docs

- [Idea](docs/idea.md) (in Spanish).
- [Requirements](docs/requisitos/README.md) (in Spanish), one file per topic.

## License

[MIT](LICENSE)
