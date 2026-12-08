# Changelog

## 2.0.0

- Now for Minecraft 26.3, 26.1.2, 1.21.1 (Fabric, NeoForge) and 1.20.1 (Fabric, Forge), from one source tree.
- Client side only on every loader. The two sounds are no longer entries in the sound registry, so servers without
  the mod (Forge 1.20.1 included) accept the client.
- The effects are drawn between the button and its label, so the label stays sharp.
- A button focused with the keyboard keeps its highlight (it was lost while the fade was on).
- Turning animations off gives back the game's own highlight.
- No sound for a button that was hovered when its screen closed.
- Needs TxniLib 2.0. Forge Config API Port is no longer needed. The config file is still
  `satisfying_buttons-client.toml`.

## 1.1.2

- Fix issue with servers kicking clients without the mod
