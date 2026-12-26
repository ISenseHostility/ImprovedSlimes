<p align="center"><img src="https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/banner.png" alt="Improved Slimes" width="100%"></p>

<p align="center">
<a href="https://fabricmc.net/use/"><img src="https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<br>
<a href="https://modrinth.com/mod/balm"><img src="https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/badges/requires-balm.png" alt="Requires Balm" height="40"></a>
<a href="https://modrinth.com/mod/fabric-api"><img src="https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/badges/requires-fabric-api.png" alt="Requires Fabric API (Fabric only)" height="40"></a>
<a href="https://github.com/ISenseHostility/ImprovedSlimes"><img src="https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/badges/github.png" alt="Source on GitHub" height="40"></a>
</p>

<p align="center"><b>Tougher, slimier, bouncier slimes. They shrug off swords, but fear fire and magic!</b></p>

**Improved Slimes** turns the slime from a bouncy pushover into a real swamp threat. Slimes get **more health**, **shrug off swords and knockback** and **hit harder**, but they have a soft spot: **fire and magic hurt them more than ever.** Bring a flint and steel, a fire aspect sword or a few splash potions, and the swamp is yours again.

And every now and then, a slime spawns as **Bob**: a big, rare slime that is tougher than all the others.

![Features](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/features.png)

- **💚 More health:** small slimes get twice their normal health, large slimes one and a half times.
- **🛡️ Tough jelly:** swords, axes, mob attacks, arrows, explosions and falling blocks only do two thirds of their damage.
- **🪨 Hard to push around:** knockback is cut in half, so you can't just juggle a slime away.
- **⚔️ Stronger hits:** slimes deal 35% more damage.
- **🔥 Weak to fire and magic:** fire, lava, fireballs, harming and poison do 30% *more* damage, and skip the damage reduction entirely.
- **👑 A rare slime:** a 0.5% chance for a naturally spawned slime to become Bob, a size 6 giant.
- **🌋 Magma cubes too:** the slime's fiery cousins get the same boosts, with their own settings. Fire can't hurt them, so their weakness is magic. One setting turns them off.
- **⚙️ Every number is a setting:** health, resistances and damage for slimes and magma cubes, the rare slime's chance and size, all in one config file.
- **🧪 Datapack friendly:** tags decide which mobs are changed, which damage they resist and which damage they're weak to.
- **♻️ Safe for existing worlds:** no new blocks, items or entities, changing the config updates slimes that already exist, and one setting takes the boosts off again before you uninstall.
- **🌐 Multi-loader:** available for Fabric, Forge and NeoForge, powered by Balm.

![How it works](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/how-it-works.png)

![Default changes: health ×2 for small and ×1.5 for large slimes, most damage taken ÷1.5, knockback ÷2, attack damage ×1.35, fire and magic damage ×1.3, a 0.5% chance of a rare slime](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/stats.png)

When a slime or magma cube enters the world, it gets a boost to its **max health**, **attack damage** and **knockback resistance**. The boosts sit on top of the slime's normal stats, so they follow its size and never stack up when a chunk reloads.

Whenever a slime takes damage, the mod checks what hit it:

1. **Fire and magic** (the `improved_slimes:slime_weaknesses` tag) are **multiplied** by the weakness setting. Magma cubes can't burn, so for them it's only **magic** (the `improved_slimes:magma_cube_weaknesses` tag).
2. Damage that ignores invulnerability, like `/kill` and the void, is left alone.
3. **Attacks, projectiles, explosions and falling blocks** (the `improved_slimes:slime_resistances` tag) are **divided** by the damage resistance setting.
4. Anything else, like cactus or the wither effect, does normal damage.

> **Tip:** a sword with **Fire Aspect** sets slimes on fire, so the burning ticks hit their weakness. **Flame** bows and splash potions of **Harming** or **Poison** work great too. Magma cubes can't burn, so bring **Harming** for them.

![Meet Bob](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/rare-slime.png)

Every slime that spawns naturally has a **0.5% chance** to become a rare slime. Rare slimes are **size 6**, bigger than any slime the game spawns on its own, get **×1.25 health** on top of that bigger size, and they're all called **Bob**.

- Only slimes that spawn on their own can become Bob. Slimes from spawn eggs, spawners or `/summon` keep the size they were given.
- Slimes spawn in caves, so if there isn't room for a size 6 slime, Bob is as big as fits. A slime that can't grow at all stays an ordinary slime.
- When Bob dies, he splits like any slime. His little ones inherit the name, but they're ordinary slimes.

![Installation](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/installation.png)

1. Install [Fabric](https://fabricmc.net/use/) (Minecraft 1.20.1, 1.21.1 or 26.1 to 26.4.1), [NeoForge](https://neoforged.net/) (1.21.1 or 26.1 to 26.4.1) or [Forge](https://files.minecraftforge.net/) (1.20.1, 1.21.1, 26.1.1, 26.1.2, 26.3, 26.4 or 26.4.1). The 26.1 download works on 26.1, 26.1.1 and 26.1.2.
2. Download [**Balm**](https://modrinth.com/mod/balm) (required on every loader) and, on Fabric, [**Fabric API**](https://modrinth.com/mod/fabric-api).
3. Put Improved Slimes and its dependencies in your `mods` folder.
4. Playing multiplayer? Install it on the server and on every client.

![Configuration](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/configuration.png)

The config file is created the first time you start the game, at `config/improved_slimes-common.toml` (on NeoForge for Minecraft 26.3 and up, `config/improved_slimes-local.toml`). Changes reach slimes that are loaded as soon as the config is reloaded: when you save the config screen, and on Forge and NeoForge also when you save the file. Other slimes pick them up when their chunk loads. A Fabric server reads the file only when it starts, so restart it after editing.

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Whether the mod changes slimes at all. Turn it off before removing the mod (see the FAQ). |
| `affectMagmaCubes` | `true` | Whether magma cubes get the changes. Their numbers are in `magmaCubes`. |
| `health.smallSlimes` | `2.0` | Health multiplier for slimes of size 1 and 2. |
| `health.largeSlimes` | `1.5` | Health multiplier for slimes of size 3 and up. |
| `health.rareSlimes` | `1.25` | Health multiplier for rare slimes, on top of their bigger size. |
| `resistance.damage` | `1.5` | Damage in the resistance tag is divided by this. `1` turns it off. |
| `resistance.knockback` | `2.0` | Knockback is divided by this. `1` turns it off. |
| `boost.strength` | `1.35` | Attack damage multiplier. `1` turns it off. |
| `boost.weakness` | `1.3` | Multiplier for damage in the slime weakness tag. `1` makes it normal damage. |
| `magmaCubes.smallHealth` | `2.0` | Health multiplier for magma cubes of size 1 and 2. |
| `magmaCubes.largeHealth` | `1.5` | Health multiplier for magma cubes of size 3 and up. Rare magma cubes use `health.rareSlimes`. |
| `magmaCubes.damageResistance` | `1.5` | Damage in the resistance tag is divided by this. `1` turns it off. |
| `magmaCubes.knockbackResistance` | `2.0` | Knockback is divided by this. `1` turns it off. |
| `magmaCubes.strength` | `1.35` | Attack damage multiplier. `1` turns it off. |
| `magmaCubes.weakness` | `1.3` | Multiplier for damage in the magma cube weakness tag. `1` makes it normal damage. |
| `rareSlime.chance` | `0.5` | Percent chance (0 to 100) for a naturally spawned slime to be a rare slime. `0` turns them off. |
| `rareSlime.size` | `6` | Size of rare slimes, from 1 to 127. A rare slime is made smaller if it wouldn't fit where it spawns. |

Health multipliers and damage resistances can't go below 0.1, so a 0 can't leave slimes with almost no health or make them take a hundred times the damage.

**Tags:** datapacks can change which mobs the mod changes and which damage they resist or are weak to:

- `improved_slimes:affected` (entity types): slimes and magma cubes. Add slimes from other mods here. Only cube mobs (the slime, the magma cube, the sulfur cube and mobs built on them) can be changed.
- `improved_slimes:slime_resistances` (damage types): player and mob attacks, stings, projectiles, explosions and falling blocks.
- `improved_slimes:slime_weaknesses` (damage types): fire and magic, for slimes.
- `improved_slimes:magma_cube_weaknesses` (damage types): magic, for magma cubes.

![Compatibility](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/compatibility.png)

- **Modded slimes:** slimes from other mods aren't changed unless they're in the `improved_slimes:affected` tag. A datapack can add them, and they get the slime's changes.
- **Other mods that change slime stats:** the boosts are multipliers on a slime's base stats, so they stack with changes from other mods instead of overwriting them.
- **Damage and combat mods:** modded weapons that deal the vanilla player or mob attack damage are resisted; other damage types from mods do normal damage unless a datapack adds them to one of the tags.

Found a mod that doesn't get along? Please [open an issue](https://github.com/ISenseHostility/ImprovedSlimes/issues).

![FAQ](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/faq.png)

**Does it work on slimes that already exist?**
Yes. Slimes pick up the changes the next time their chunk loads.

**Does reloading a chunk make slimes stronger every time?**
No. Older versions of the mod had that bug; the boosts are now replaced each time, never stacked.

**What happens if I remove the mod?**
Set `enabled` to `false` first and play for a while: slimes lose their boosts as their chunks load, so visit the places where slimes live. Then remove the mod. Rare slimes keep their size and name. If you remove the mod without doing this, new slimes are vanilla again, but slimes that already exist keep the boosts saved on them until they die or despawn.

**Can I turn off the rare slime?**
Set `rareSlime.chance` to `0`.

**Are sulfur cubes affected?**
Not by default. A datapack can add `minecraft:sulfur_cube` to the `improved_slimes:affected` tag, and they then get the slime's numbers.

**Why can't I use Forge on Minecraft 26.1 or 26.2?**
Improved Slimes is built on Balm. Balm's Forge builds for 26.1 crash on start (26.1.1 and 26.1.2 are fine), and Balm has no Forge build for 26.2 at all. Use NeoForge or Fabric there.

**Does it need to be on the server?**
Yes. In multiplayer, install it on the server and on every client.

![Support](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/headers/support.png)

Bugs, crashes and suggestions go to the [issue tracker on GitHub](https://github.com/ISenseHostility/ImprovedSlimes/issues). Please include your Minecraft version, mod loader and a log if something crashed.

![Stay bouncy!](https://raw.githubusercontent.com/ISenseHostility/ImprovedSlimes/master/branding/footer.png)
