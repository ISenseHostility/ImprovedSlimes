# Changelog

## 26.4.0.1

The first release for Minecraft 26.4, on Fabric, Forge and NeoForge.

- Same features and settings as the 26.3 release. On NeoForge the config file is still `config/improved_slimes-local.toml`.

## 26.3.0.1

The first release for Minecraft 26.3, on Fabric, Forge and NeoForge.

- Same features and settings as the 26.2 release.
- Forge is back: Balm has a Forge build for 26.3 again.
- On NeoForge it needs Balm 26.3.0.3 or newer. Older Balm builds for 26.3 crash on NeoForge 26.3.0.37 and newer.
- On NeoForge the config file is now `config/improved_slimes-local.toml`, because NeoForge renamed its config types in 26.3. Copy your settings over from `improved_slimes-common.toml`.

## 26.2.0.1

The first release for Minecraft 26.2, on Fabric and NeoForge. There is no Forge download, because Balm has no Forge build for 26.2.

- Same features and settings as the 26.1 release.
- Magma cubes are no longer a kind of slime in 26.2, so the mod now picks them out itself. `affectMagmaCubes` works as before.
- Sulfur cubes, new in 26.2, are left alone.

## 26.1.0.1

The first release for Minecraft 26.1. One download runs on 26.1, 26.1.1 and 26.1.2.

- Same features and settings as the 1.21.1 release below. Your `config/improved_slimes-common.toml` carries over.
- Needs Java 25, like Minecraft 26.1 itself.
- On Forge it runs on 26.1.1 and 26.1.2 only: Balm's Forge builds for 26.1 crash on start.
- Works with every Balm build for 26.1. Some of them ignore changed damage on Forge and NeoForge, so on those loaders the mod changes damage through the loader's own damage event.

## 21.1.1

The first release for Minecraft 1.21.1, rebuilt from the ground up for Fabric, Forge and NeoForge on top of [Balm](https://www.curseforge.com/minecraft/mc-mods/balm).

### New

- Runs on Fabric, Forge and NeoForge. Balm is now required (and Fabric API on Fabric).
- Every number is a setting in `config/improved_slimes-common.toml`: separate health multipliers for small, large and rare slimes, damage and knockback resistance, attack strength, the weakness multiplier, and the rare slime's chance and size.
- New `affectMagmaCubes` option. Magma cubes are a kind of slime to the game, so they were always affected; now you can turn that off.
- The damage types slimes are weak to are a damage type tag, `improved_slimes:slime_weaknesses`, that datapacks can change. By default it covers every kind of fire (including fireballs and lava) and both direct and indirect magic (splash potions, poison).
- New icon, banner and mod pages.

### Fixed

- Slimes got stronger every time their chunk loaded: their health and attack were multiplied again on every load, so they kept growing. The boosts are now attribute modifiers that are replaced each time, never stacked.
- Slimes were healed to full and could roll to become a rare slime again every time their chunk loaded. Both now only happen once per slime.
- The large slime health setting was stored under the same key as the small slime setting, so both used the same value and small slimes never got their double health.
- The rare slime chance was 1%, not the advertised 0.5%.
- The knockback reduction checked the previous hit's damage type instead of the current one, and only recognised a few fire types. Knockback resistance is now a normal knockback resistance boost.
- Setting a resistance to 0 in the config divided by zero and made slimes die to any hit. Config values are now kept in safe ranges.
- Rare slimes replaced names given with a name tag or a named spawn egg. Named slimes now keep their name.
- Players without the mod's language file saw a raw translation key instead of the rare slime's name. They now see "Bob".
- The config file was read by hand and never registered with the mod loader. It's now a regular Balm config.
- Wrong resource pack format and an empty issue tracker link in the mod's metadata.

### Upgrading from 1.19.3

- The old `config/improved_slimes-config.toml` is no longer read. Set your values again in `config/improved_slimes-common.toml`.
- Slimes boosted by older versions have the boosts baked into their base stats and keep them until they despawn. Slimes spawned from now on are fine.
