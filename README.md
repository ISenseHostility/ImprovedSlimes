<div align="center">

<img src="branding/banner.gif" alt="Improved Slimes" width="100%">

[![CurseForge downloads](https://img.shields.io/curseforge/dt/721551?style=for-the-badge&logo=curseforge&logoColor=white&label=CurseForge&labelColor=132a22&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/improved-slimes)
[![Latest release](https://img.shields.io/github/v/tag/ISenseHostility/ImprovedSlimes?style=for-the-badge&label=Release&labelColor=132a22&color=72c74d)](https://github.com/ISenseHostility/ImprovedSlimes/tags)
[![Minecraft 1.20.1 · 1.21.1 · 26.x](https://img.shields.io/badge/Minecraft-1.20.1%20%C2%B7%201.21.1%20%C2%B7%2026.x-72c74d?style=for-the-badge&labelColor=132a22)](#installation)
[![License: MIT](https://img.shields.io/badge/License-MIT-ffcf3f?style=for-the-badge&labelColor=132a22)](LICENSE)

<a href="https://www.curseforge.com/minecraft/mc-mods/improved-slimes"><img src="branding/badges/curseforge.png" alt="Download on CurseForge" height="40"></a>
<br>
<a href="https://fabricmc.net/use/"><img src="branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<a href="#installation"><img src="branding/badges/minecraft.png" alt="Made for Minecraft 1.20.1, 1.21.1 and 26.x" height="40"></a>
<br>
<a href="https://www.curseforge.com/minecraft/mc-mods/balm"><img src="branding/badges/requires-balm.png" alt="Requires Balm" height="40"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="branding/badges/requires-fabric-api.png" alt="Requires Fabric API (Fabric only)" height="40"></a>

[Features](#features) · [How it works](#how-it-works) · [Meet Bob](#meet-bob) · [Installation](#installation) · [Configuration](#configuration) · [FAQ](#faq) · [Building](#building-from-source) · [Support](#support)

</div>

<a name="about"></a>
<img src="branding/headers/about.gif" alt="About" width="100%">

**Improved Slimes** turns the slime from a bouncy pushover into a real swamp threat. Slimes get **more health**, **shrug off swords and knockback** and **hit harder**, but they have a soft spot: **fire and magic hurt them more than ever.** Bring a flint and steel, a fire aspect sword or a few splash potions, and the swamp is yours again.

And every now and then, a slime spawns as **Bob**: a big, rare slime that is tougher than all the others.

<a name="features"></a>
<img src="branding/headers/features.gif" alt="Features" width="100%">

- **💚 More health:** small slimes get twice their normal health, large slimes one and a half times.
- **🛡️ Tough jelly:** swords, axes, mob attacks, arrows, explosions and falling blocks only do two thirds of their damage. So do weapons from other mods that tag their damage as physical.
- **🪨 Hard to push around:** knockback is cut in half, also from explosions and wind charges, so you can't just juggle a slime away.
- **⚔️ Stronger hits:** slimes deal 35% more damage.
- **🔥 Weak to fire and magic:** fire, lava, fireballs, harming and poison do 30% *more* damage, and skip the damage reduction entirely. So does magic from other mods that tag it as magic.
- **👑 A rare slime:** a 0.5% chance for a naturally spawned slime to become Bob, a size 6 giant.
- **🌋 Magma cubes too:** the slime's fiery cousins get the same boosts, with their own settings. Fire can't hurt them, so their weakness is magic. One setting turns them off.
- **⚙️ Every number is a setting:** health, resistances and damage for slimes and magma cubes, the rare slime's chance, size and extra drops, all in one config file.
- **🧪 Datapack friendly:** tags decide which mobs are changed, which damage they resist and which damage they're weak to.
- **♻️ Safe for existing worlds:** no new blocks, items or entities. The boosts are attribute modifiers that are replaced, never stacked, every time a slime loads, so changing the config updates slimes that already exist, and one setting takes the boosts off again before you uninstall.
- **🌐 Multi-loader:** one codebase for Fabric, Forge and NeoForge, built on [Balm](https://www.curseforge.com/minecraft/mc-mods/balm).

<a name="how-it-works"></a>
<img src="branding/headers/how-it-works.gif" alt="How it works" width="100%">

<img src="branding/stats.gif" alt="Default changes: health ×2 for small and ×1.5 for large slimes, most damage taken ÷1.5, knockback ÷2, attack damage ×1.35, fire and magic damage ×1.3, a 0.5% chance of a rare slime" width="100%">

When a slime or magma cube (any mob in the `improved_slimes:affected` entity type tag) is added to the world, the mod boosts four of its attributes: **max health**, **attack damage**, **knockback resistance** and **explosion knockback resistance**. Because the boosts are modifiers on top of the slime's normal stats, they follow the slime's size, work with other mods' modifiers, and are simply replaced the next time the slime loads or the config or the datapacks are reloaded.

Whenever a slime takes damage, the mod checks the damage type:

1. Damage it is weak to is **multiplied**: for slimes, damage in the `improved_slimes:slime_weaknesses` tag (fire and magic by default) by `boost.weakness`; for magma cubes, damage in the `improved_slimes:magma_cube_weaknesses` tag (magic by default) by `magmaCubes.weakness`. Magic from other mods (the `improved_slimes:modded_magic` tag) counts as the game's own magic.
2. Damage that ignores invulnerability, like `/kill` and the void, is left alone.
3. Damage in the `improved_slimes:slime_resistances` tag (player and mob attacks, projectiles, explosions and falling blocks by default) is **divided** by `resistance.damage`, or `magmaCubes.damageResistance` for magma cubes. Physical damage from other mods (the `improved_slimes:modded_physical` tag) counts as a mob attack.
4. Anything else, like cactus, suffocation or the wither effect, does normal damage.

> [!TIP]
> A sword with **Fire Aspect** sets slimes on fire, so the burning ticks hit their weakness. **Flame** bows and splash potions of **Harming** or **Poison** work great too. Magma cubes can't burn, so bring **Harming** for them.

<a name="meet-bob"></a>
<img src="branding/headers/rare-slime.gif" alt="Meet Bob" width="100%">

Every slime that spawns naturally has a **0.5% chance** to become a rare slime. Rare slimes are **size 6**, bigger than any slime the game spawns on its own, get **×1.25 health** on top of that bigger size, and they're all called **Bob**.

- Only slimes that spawn on their own can become Bob. Slimes from spawn eggs, spawners or `/summon` keep the size they were given, and so do slimes that were there before you installed the mod or turned it on.
- Slimes spawn in caves, so if there isn't room for a size 6 slime, Bob is as big as fits. He then has at least as much health as an ordinary slime of that size. A slime that can't grow at all stays an ordinary slime.
- When Bob dies, he splits like any slime. His little ones inherit the name, but they're ordinary slimes.
- Want a reward for beating him? Set `rareSlime.extraDrops`, and he drops that many slimeballs. A rare magma cube drops magma cream. It's off by default.
- The name is translatable: resource packs can rename him through the `improved_slimes.rare_slime.name` key.

<a name="installation"></a>
<img src="branding/headers/installation.gif" alt="Installation" width="100%">

Download the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/improved-slimes) and put it in your `mods` folder together with its dependencies:

| Loader | Minecraft | Also needs |
| --- | --- | --- |
| [Fabric](https://fabricmc.net/use/) | 1.20.1, 1.21.1, 26.1 to 26.4.1 | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| [NeoForge](https://neoforged.net/) | 1.21.1, 26.1 to 26.4.1 | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |
| [Forge](https://files.minecraftforge.net/) | 1.20.1, 1.21.1, 26.1.1, 26.1.2, 26.3, 26.4, 26.4.1 | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |

The 26.1 download works on 26.1, 26.1.1 and 26.1.2 (on Forge, only 26.1.1 and 26.1.2). Each other version has its own download, so pick the one that matches your game. There is no Forge download for 26.2, because Balm has no Forge build for it.

Minecraft 26.1 and up runs on Java 25. The Minecraft launcher brings its own; for a server, install Java 25.

For multiplayer, install it on the server and on every client.

<a name="configuration"></a>
<img src="branding/headers/configuration.gif" alt="Configuration" width="100%">

The config file is created the first time you start the game, at `config/improved_slimes-common.toml` (on NeoForge for Minecraft 26.3 and up, `config/improved_slimes-local.toml`). Changes reach slimes that are loaded as soon as the config is reloaded: when you save the config screen, and on Forge and NeoForge also when you save the file. Other slimes pick them up when their chunk loads. On Fabric, run `/reload` after editing the file: that reads it again and updates the slimes that are loaded. With the default values, it looks like this on Fabric (Forge and NeoForge write the same options with a slightly different layout):

```toml
# Whether magma cubes get the changes. Their numbers are in the magmaCubes section. Which mobs count as slimes is set by the improved_slimes:affected entity type tag.
affectMagmaCubes = true

# Whether the mod changes slimes at all. Turn this off and load your world before removing the mod: slimes lose their boosts as they load, so none are left boosted.
enabled = true

# How hard slimes hit, and how much their weaknesses hurt.
[boost]
# Attack damage multiplier.
strength = 1.35
# Damage from fire and magic is multiplied by this. Which damage types count is set by the improved_slimes:slime_weaknesses damage type tag.
weakness = 1.3

# How much health slimes get, as a multiple of their normal health.
[health]
# Health multiplier for large slimes (size 3 and up).
largeSlimes = 1.5
# Health multiplier for rare slimes, magma cubes included. Used instead of the multipliers for their size. A rare slime that was made smaller to fit uses the one for its size if that is higher.
rareSlimes = 1.25
# Health multiplier for small slimes (size 1 and 2).
smallSlimes = 2.0

# Magma cubes have their own numbers. They can't be hurt by fire, so their weakness is magic.
[magmaCubes]
# Damage in the improved_slimes:slime_resistances damage type tag is divided by this. Other damage is normal.
damageResistance = 1.5
# Knockback, also from explosions, is divided by this. 1 turns knockback resistance off.
knockbackResistance = 2.0
# Health multiplier for large magma cubes (size 3 and up).
largeHealth = 1.5
# Health multiplier for small magma cubes (size 1 and 2).
smallHealth = 2.0
# Attack damage multiplier.
strength = 1.35
# Damage in the improved_slimes:magma_cube_weaknesses damage type tag (magic by default) is multiplied by this.
weakness = 1.3

# Now and then a slime spawns as a big rare slime.
[rareSlime]
# Chance, in percent (0 to 100), that a naturally spawned slime becomes a rare slime.
chance = 0.5
# How many slimeballs a rare slime drops when it dies (0 to 64), on top of what slimes normally drop. Magma cubes drop magma cream instead. 0 turns this off.
extraDrops = 0
# Size of rare slimes (1 to 127). The biggest natural slime is size 4. A rare slime that wouldn't fit where it spawns is made as big as fits.
size = 6

# How well slimes hold up against physical hits.
[resistance]
# Damage in the improved_slimes:slime_resistances damage type tag (attacks, projectiles, explosions and falling blocks by default) is divided by this. Other damage is normal.
damage = 1.5
# Knockback, also from explosions, is divided by this. 1 turns knockback resistance off.
knockback = 2.0
```

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Whether the mod changes slimes at all. Turn it off before removing the mod (see the FAQ). |
| `affectMagmaCubes` | `true` | Whether magma cubes get the changes. Their numbers are in `magmaCubes`. |
| `health.smallSlimes` | `2.0` | Health multiplier for slimes of size 1 and 2. |
| `health.largeSlimes` | `1.5` | Health multiplier for slimes of size 3 and up. |
| `health.rareSlimes` | `1.25` | Health multiplier for rare slimes, on top of their bigger size. One that was made smaller to fit uses the multiplier for its size if that's higher. |
| `resistance.damage` | `1.5` | Damage in the resistance tag is divided by this. `1` turns it off. |
| `resistance.knockback` | `2.0` | Knockback, also from explosions, is divided by this. `1` turns it off. |
| `boost.strength` | `1.35` | Attack damage multiplier. `1` turns it off. |
| `boost.weakness` | `1.3` | Multiplier for damage in the slime weakness tag. `1` makes it normal damage. |
| `magmaCubes.smallHealth` | `2.0` | Health multiplier for magma cubes of size 1 and 2. |
| `magmaCubes.largeHealth` | `1.5` | Health multiplier for magma cubes of size 3 and up. Rare magma cubes use `health.rareSlimes`. |
| `magmaCubes.damageResistance` | `1.5` | Damage in the resistance tag is divided by this. `1` turns it off. |
| `magmaCubes.knockbackResistance` | `2.0` | Knockback, also from explosions, is divided by this. `1` turns it off. |
| `magmaCubes.strength` | `1.35` | Attack damage multiplier. `1` turns it off. A magma cube's hit always does at least 2 damage before armor. |
| `magmaCubes.weakness` | `1.3` | Multiplier for damage in the magma cube weakness tag. `1` makes it normal damage. |
| `rareSlime.chance` | `0.5` | Percent chance (0 to 100) for a naturally spawned slime to be a rare slime. `0` turns them off. |
| `rareSlime.size` | `6` | Size of rare slimes, from 1 to 127. A rare slime is made smaller if it wouldn't fit where it spawns. |
| `rareSlime.extraDrops` | `0` | How many slimeballs (0 to 64) a rare slime drops when it dies, on top of its normal drops. Rare magma cubes drop magma cream. `0` turns it off. |

Health multipliers and damage resistances can't go below 0.1, so a 0 can't leave slimes with almost no health or make them take a hundred times the damage.

**Tags:** datapacks can change which mobs the mod changes and which damage they resist or are weak to.

| Tag | Type | Default |
| --- | --- | --- |
| `improved_slimes:affected` | entity type | slimes and magma cubes |
| `improved_slimes:slime_resistances` | damage type | player and mob attacks, stings, projectiles, explosions and falling blocks |
| `improved_slimes:slime_weaknesses` | damage type | fire and magic, for slimes. Poison counts as magic, also on NeoForge, where it has its own damage type |
| `improved_slimes:magma_cube_weaknesses` | damage type | magic, for magma cubes, with poison counted the same way |
| `improved_slimes:modded_magic` | damage type | everything in the magic tags mods use: `c:is_magic`, `neoforge:is_magic` and `forge:is_magic`. It does what the game's own magic does. Minecraft's own damage types in it are ignored |
| `improved_slimes:modded_physical` | damage type | everything in the physical damage tags mods use: `c:is_physical`, `neoforge:is_physical` and `forge:is_physical`. It does what the game's own mob attacks do. Minecraft's own damage types in it are ignored |

For example, to make slimes weak to explosions instead of magic, use `data/improved_slimes/tags/damage_type/slime_weaknesses.json`:

```json
{
  "replace": true,
  "values": ["#minecraft:is_fire", "#minecraft:is_explosion"]
}
```

To add a slime from another mod, use `data/improved_slimes/tags/entity_type/affected.json`. Without `replace`, slimes and magma cubes stay in, and `"required": false` keeps the tag working when that mod isn't installed:

```json
{
  "values": [{"id": "othermod:jelly_slime", "required": false}]
}
```

Only cube mobs (the slime, the magma cube, the sulfur cube and mobs built on them) can be changed; other mobs in the tag are ignored. Magma cubes use the `magmaCubes` numbers and their own weakness tag, and every other mob in the tag uses the slime ones. Damage tags work as soon as they're loaded. A change to the affected tag reaches loaded slimes when you run `/reload`, and other slimes when their chunk loads.

<a name="compatibility"></a>
<img src="branding/headers/compatibility.gif" alt="Compatibility" width="100%">

- **Modded slimes:** slimes from other mods aren't changed unless they're in the `improved_slimes:affected` tag. A datapack can add them, and they get the slime's changes.
- **Other mods that change slime stats:** the boosts are multipliers on a slime's base stats, so they stack with modifiers from other mods instead of overwriting them.
- **Damage and combat mods:** the damage change goes through each loader's own damage event (Balm's on Fabric). Modded weapons that deal the vanilla player or mob attack damage are resisted, and so is damage that a mod adds to the physical damage tag of Fabric (`c:is_physical`), NeoForge (`neoforge:is_physical`) or Forge (`forge:is_physical`). Magic from other mods hits the weakness to magic if the mod adds it to the magic tag of Fabric (`c:is_magic`), NeoForge (`neoforge:is_magic`) or Forge (`forge:is_magic`). Other damage types from mods do normal damage unless a datapack adds them to one of the tags.

Found a mod that doesn't get along? Please [open an issue](https://github.com/ISenseHostility/ImprovedSlimes/issues).

<a name="faq"></a>
<img src="branding/headers/faq.gif" alt="FAQ" width="100%">

**Does it work on slimes that already exist?**
Yes. Slimes pick up the changes the next time their chunk loads.

**Does reloading a chunk make slimes stronger every time?**
No. Older versions of the mod had that bug; the boosts are now attribute modifiers that are replaced each time, never stacked.

**What happens if I remove the mod?**
Set `enabled` to `false` first and play for a while: slimes lose their boosts as their chunks load, so visit the places where slimes live. Then remove the mod. Rare slimes keep their size and name. If you remove the mod without doing this, new slimes are vanilla again, but slimes that already exist keep the boosts saved on them until they die or despawn.

**Can I turn off the rare slime?**
Set `rareSlime.chance` to `0`.

**Are sulfur cubes affected?**
Not by default. A datapack can add `minecraft:sulfur_cube` to the `improved_slimes:affected` tag, and they then get the slime's numbers.

**Why can't I use Forge on Minecraft 26.1 or 26.2?**
Improved Slimes is built on Balm. Balm's Forge builds for 26.1 crash on start (26.1.1 and 26.1.2 are fine), and Balm has no Forge build for 26.2 at all. Use NeoForge or Fabric there.

<a name="building-from-source"></a>
<img src="branding/headers/building.gif" alt="Building from source" width="100%">

Gradle needs Java 25 to run on the 26.x branches (Fabric Loom requires it) and Java 21 on the 1.21.1 and 1.20.1 branches. The mod itself is compiled for the `java_version` in [`gradle.properties`](gradle.properties) (25 for Minecraft 26.x, 21 for 1.21.1, 17 for 1.20.1), and Gradle downloads that JDK by itself if you don't have it.

```bash
git clone https://github.com/ISenseHostility/ImprovedSlimes.git
cd ImprovedSlimes
./gradlew build
```

The jars end up in `fabric/build/libs`, `forge/build/libs` and `neoforge/build/libs`.

**Branches:** `master` has the newest Minecraft version, 26.4.1. Every older one has its own branch (`1.20.1`, `1.21.1`, `26.1`, `26.2`, `26.3`, `26.4`). The `26.1` branch covers 26.1, 26.1.1 and 26.1.2. Versions follow Minecraft: `26.4.1.x` is for Minecraft 26.4.1, `26.4.0.x` for 26.4, `26.1.0.x` for 26.1 to 26.1.2, `21.1.x` for 1.21.1 and `20.1.x` for 1.20.1.

**Releasing:** the [Publish Release](.github/workflows/publish-release.yml) workflow bumps the version, tags it, builds every loader and uploads the jars to CurseForge. It needs the `CURSEFORGE_TOKEN` repository secret and `curseforge_project_id` in `gradle.properties`.

**Project layout**

| Path | What's in it |
| --- | --- |
| [`common/`](common) | Shared code: the slime changes, the config, the tags and the translations |
| [`fabric/`](fabric) | Fabric entrypoint, and a mixin that remembers why a mob spawned (Forge and NeoForge do that themselves) |
| [`forge/`](forge) | Forge entrypoint (not on the `26.2` branch) |
| [`neoforge/`](neoforge) | NeoForge entrypoint (Minecraft 1.21.1 and up) |
| [`branding/`](branding) | Logo, banner, headers, badges and infographic, rendered from code |

<a name="support"></a>
<img src="branding/headers/support.gif" alt="Support" width="100%">

Bugs, crashes and ideas go to the [issue tracker](https://github.com/ISenseHostility/ImprovedSlimes/issues). Please include your Minecraft version, mod loader and a log if something crashed.

Improved Slimes is © 2023-2026 ISenseHostility and released under the [MIT License](LICENSE).

<img src="branding/footer.gif" alt="Stay bouncy!" width="100%">
