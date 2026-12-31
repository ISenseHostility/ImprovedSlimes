package tech.jarno.improved_slimes;

import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.Range;

@Config(ImprovedSlimes.MOD_ID)
public class ImprovedSlimesConfig {

    @Comment("Whether the mod changes slimes at all. Turn this off and load your world before removing the mod: slimes lose their boosts as they load, so none are left boosted.")
    public boolean enabled = true;

    @Comment("Whether magma cubes get the changes. Their numbers are in the magmaCubes section. Which mobs count as slimes is set by the improved_slimes:affected entity type tag.")
    public boolean affectMagmaCubes = true;

    @Comment("How much health slimes get, as a multiple of their normal health.")
    public Health health = new Health();

    @Comment("How well slimes hold up against physical hits.")
    public Resistance resistance = new Resistance();

    @Comment("How hard slimes hit, and how much their weaknesses hurt.")
    public Boost boost = new Boost();

    @Comment("Now and then a slime spawns as a big rare slime.")
    public RareSlime rareSlime = new RareSlime();

    @Comment("Magma cubes have their own numbers. They can't be hurt by fire, so their weakness is magic.")
    public MagmaCubes magmaCubes = new MagmaCubes();

    public static class Health {
        @Comment("Health multiplier for small slimes (size 1 and 2).")
        @Range(min = "0.1", max = "100")
        public double smallSlimes = 2.0;

        @Comment("Health multiplier for large slimes (size 3 and up).")
        @Range(min = "0.1", max = "100")
        public double largeSlimes = 1.5;

        @Comment("Health multiplier for rare slimes, magma cubes included. Used instead of the multipliers for their size. A rare slime that was made smaller to fit uses the one for its size if that is higher.")
        @Range(min = "0.1", max = "100")
        public double rareSlimes = 1.25;
    }

    public static class Resistance {
        @Comment("Damage in the improved_slimes:slime_resistances damage type tag (attacks, projectiles, explosions and falling blocks by default) is divided by this. Other damage is normal.")
        @Range(min = "0.1", max = "100")
        public double damage = 1.5;

        @Comment("Knockback, also from explosions, is divided by this. 1 turns knockback resistance off.")
        @Range(min = "1", max = "100")
        public double knockback = 2.0;
    }

    public static class Boost {
        @Comment("Attack damage multiplier.")
        @Range(min = "0", max = "100")
        public double strength = 1.35;

        @Comment("Damage from fire and magic is multiplied by this. Which damage types count is set by the improved_slimes:slime_weaknesses damage type tag.")
        @Range(min = "0", max = "100")
        public double weakness = 1.3;
    }

    public static class RareSlime {
        @Comment("Chance, in percent (0 to 100), that a naturally spawned slime becomes a rare slime.")
        @Range(min = "0", max = "100")
        public double chance = 0.5;

        @Comment("Size of rare slimes (1 to 127). The biggest natural slime is size 4. A rare slime that wouldn't fit where it spawns is made as big as fits.")
        @Range(min = "1", max = "127")
        public int size = 6;

        @Comment("How many slimeballs a rare slime drops when it dies (0 to 64), on top of what slimes normally drop. Magma cubes drop magma cream instead. 0 turns this off.")
        @Range(min = "0", max = "64")
        public int extraDrops = 0;
    }

    public static class MagmaCubes {
        @Comment("Health multiplier for small magma cubes (size 1 and 2).")
        @Range(min = "0.1", max = "100")
        public double smallHealth = 2.0;

        @Comment("Health multiplier for large magma cubes (size 3 and up).")
        @Range(min = "0.1", max = "100")
        public double largeHealth = 1.5;

        @Comment("Damage in the improved_slimes:slime_resistances damage type tag is divided by this. Other damage is normal.")
        @Range(min = "0.1", max = "100")
        public double damageResistance = 1.5;

        @Comment("Knockback, also from explosions, is divided by this. 1 turns knockback resistance off.")
        @Range(min = "1", max = "100")
        public double knockbackResistance = 2.0;

        @Comment("Attack damage multiplier.")
        @Range(min = "0", max = "100")
        public double strength = 1.35;

        @Comment("Damage in the improved_slimes:magma_cube_weaknesses damage type tag (magic by default) is multiplied by this.")
        @Range(min = "0", max = "100")
        public double weakness = 1.3;
    }
}
