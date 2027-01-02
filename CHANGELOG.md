# Changelog

## 26.4.1.9

### Fixed

- The config screen showed codes like `improved_slimes.configuration.health.smallSlimes` instead of the names of the settings, and on some screens instead of their descriptions too. Every setting and section now has a name and a description again. Only the screen was wrong: your settings stay as they are.

## 26.4.1.8

### Fixed

- Weapons from other mods that have their own damage type did full damage to slimes and magma cubes, while swords and axes do two thirds. If a mod adds its damage to the physical damage tag of Fabric, NeoForge or Forge (`c:is_physical`, `neoforge:is_physical` or `forge:is_physical`), slimes now resist it like any other attack. It follows the same settings: `resistance.damage`, and `magmaCubes.damageResistance` for magma cubes. Magic weapons still hit the weakness to magic.

### Added

- The `improved_slimes:modded_physical` damage type tag decides which damage from other mods counts as an attack. A datapack can add damage types to it or take them out. Minecraft's own damage types in it are ignored, so cactus and suffocation still do normal damage.

### Changed

- On Fabric, `/reload` now also reads the config file again, and slimes that are loaded get the new settings right away. A Fabric server used to need a restart for that.

## 26.4.1.7

### Fixed

- Magic from other mods did normal damage to slimes and magma cubes, even though they're weak to magic. If a mod adds its damage to the magic tag of Fabric, NeoForge or Forge (`c:is_magic`, `neoforge:is_magic` or `forge:is_magic`), it now hits that weakness: 30% more damage by default. It follows the same settings: `boost.weakness`, and `magmaCubes.weakness` for magma cubes.
- A Bob who was made smaller to fit in a cave could have less health than an ordinary slime of his size: 11.25 instead of 13.5 at size 3. He now gets the health multiplier for his size if that's higher than `health.rareSlimes`. A full-size Bob has the same health as before.

### Added

- The `improved_slimes:modded_magic` damage type tag decides which damage from other mods counts as magic. A datapack can add damage types to it or take them out. Minecraft's own damage types in it are ignored, so thorns and the wither effect still do normal damage.

## 26.4.1.6

### Fixed

- Explosions still pushed slimes and magma cubes away at full strength, because the game gives explosions a knockback resistance of their own. Their knockback is now cut in half like any other, from TNT and creepers to wind charges. It follows the same settings: `resistance.knockback`, and `magmaCubes.knockbackResistance` for magma cubes.
- Slimes that were already in your world could still turn into Bob. On Forge and NeoForge that could happen the first time they loaded with the mod, and on every loader when you turned the mod on with slimes around. Now only a slime that has just spawned can become Bob. Older slimes still get the normal boosts.

## 26.4.1.5

### Fixed

- Magma cubes didn't get their full attack boost. The game adds 2 damage to every magma cube hit, and the boost skipped that part, so they only hit 12 to 23% harder instead of 35%. Now the whole hit is boosted: before armor and on Normal difficulty, a large magma cube does 8.1 damage instead of 7.4, and a small one 4.05 instead of 3.35. To soften them, lower `magmaCubes.strength`.

### Added

- Bob can leave a reward. The new `rareSlime.extraDrops` setting is how many slimeballs a rare slime drops when it dies, up to 64, on top of what slimes normally drop. Rare magma cubes drop magma cream instead. It's 0 by default, so nothing changes unless you turn it on.

## 26.4.1.4

### Fixed

- On NeoForge, poison only did normal damage to slimes and magma cubes, because NeoForge gives poison its own damage type. Poison now hits their weakness there too, like on Fabric and Forge: 30% more damage by default.

### Changed

- Improved Slimes is now open source under the MIT License. You can use, change and share it freely, as long as the copyright and license notice stay with it.
- Slimes that are loaded are now updated right away when you reload datapacks with `/reload`. A change to the `improved_slimes:affected` tag used to wait until a slime's chunk loaded again or the config was reloaded.

## 26.4.1.3

Magma cubes now have their own settings. If you changed the slime settings, set the ones in the new `magmaCubes` section too: magma cubes start from the defaults.

### Added

- Magma cubes have their own settings, in the new `magmaCubes` section: health, damage and knockback resistance, attack damage and weakness. Fire can't hurt them, so their weakness is the new `improved_slimes:magma_cube_weaknesses` damage type tag, magic by default.
- The `improved_slimes:affected` entity type tag decides which mobs the mod changes: slimes and magma cubes by default. A datapack can add slimes from other mods or take a mob out, and mobs taken out lose their boosts as they load. Sulfur cubes stay out unless a datapack adds them.
- The `improved_slimes:slime_resistances` damage type tag decides which damage slimes and magma cubes resist: player and mob attacks, stings, projectiles, explosions and falling blocks by default.

### Changed

- Only damage in the resistance tag is resisted. Other damage that isn't a weakness, like cactus, suffocation and the wither effect, is now normal damage.
- Slimes from other mods are no longer changed just because they're built on the vanilla slime. Add them to the `improved_slimes:affected` tag to change them.

## 26.4.1.2

### Added

- An `enabled` setting, on by default. Turn it off and load your world before removing the mod: slimes lose their boosts as they load, so none are left boosted after you uninstall. While it's off the mod changes nothing: slimes have their normal stats, take normal damage and no rare slimes spawn. Rare slimes that already exist keep their size and name.

### Changed

- Config changes reach slimes that are loaded right away, instead of when their chunk loads again. That happens when you save the config screen, and on Forge and NeoForge also when you save the config file. A Fabric server still reads the file only when it starts.
- A slime that gets the boosts for the first time keeps its share of health, as it does on every later change, instead of being healed to full. Slimes that were hurt before you installed the mod stay hurt.

## 26.4.1.1

The first release for Minecraft 26.4.1, on Fabric, Forge and NeoForge.

- Same features and settings as 26.4.0.2. On Minecraft 26.4, keep using 26.4.0.2.
- On Forge it needs Forge 68, the Forge for 26.4.1.

## 26.4.0.2

### Fixed

- Slimes that split off a bigger slime only had their normal health: the extra health was added without filling it up. They now start at full health, so small slimes really get their double health.
- Bob's children counted as rare slimes, so they got the rare slime's health multiplier instead of the one for their size. They still inherit his name, but they're ordinary slimes now.
- Any new slime could become Bob, including slimes from spawn eggs, spawners and `/summon`. Now only slimes that spawn naturally can.
- Bob could spawn stuck in a cave wall, because the game only checks for room at the slime's normal size. He's now made as big as fits where he spawns, up to `rareSlime.size`. A slime that can't grow at all stays an ordinary slime.
- A 0 for a health multiplier or `resistance.damage` still left slimes with almost no health or made them take a hundred times the damage. These settings now go down to 0.1, and every setting has a range that the config screen enforces.
- Magma cubes, which have armor, took different damage on NeoForge than on Fabric and Forge, because NeoForge changed the damage before armor. Every loader now changes it after armor.

### Changed

- When a health setting changes, slimes that already exist keep the same share of their health instead of the same number of hearts. Slimes don't heal, so raising a health multiplier used to leave every existing slime hurt.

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
