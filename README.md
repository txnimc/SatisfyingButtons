# Satisfying Buttons

![banner](banner.png)

Adds button sounds and enhanced hover effects.

- A soft sound when the mouse enters a button, and a quieter one when it leaves.
- The highlighted button border fades in instead of switching on.
- A dark overlay fades in under the button's label.
- Works with FancyMenu's buttons that use the default button look.
- Everything can be switched off or tuned in `config/satisfying_buttons-client.toml`.
- Client side only: servers do not need the mod, and nothing is added to the game's registries.

## Requirements

| | |
|---|---|
| Minecraft | 26.4.1, 26.1.2, 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge) |
| Required | [TxniLib](https://modrinth.com/mod/txnilib) 2.0, Fabric API on Fabric |

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed), and TxniLib's jars in `../txnilib/dist`.

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```

See `dev/playtest/README.md` for the automated playtests.
