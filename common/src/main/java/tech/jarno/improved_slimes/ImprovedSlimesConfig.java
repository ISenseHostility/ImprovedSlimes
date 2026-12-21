package tech.jarno.improved_slimes;

import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.Range;

@Config(ImprovedSlimes.MOD_ID)
public class ImprovedSlimesConfig {

    @Comment("Whether the mod changes slimes at all. Turn this off and load your world before removing the mod: slimes lose their boosts as they load, so none are left boosted.")
    public boolean enabled = true;

    @Comment("Whether magma cubes get the same changes. The game treats them as a kind of slime.")
    public boolean affectMagmaCubes = true;

    @Comment("How much health slimes get, as a multiple of their normal health.")
    public Health health = new Health();

    @Comment("How well slimes hold up against physical hits.")
    public Resistance resistance = new Resistance();

    @Comment("How hard slimes hit, and how much their weaknesses hurt.")
    public Boost boost = new Boost();

    @Comment("Now and then a slime spawns as a big rare slime.")
    public RareSlime rareSlime = new RareSlime();

    public static class Health {
        @Comment("Health multiplier for small slimes (size 1 and 2).")
        @Range(min = "0.1", max = "100")
        public double smallSlimes = 2.0;

        @Comment("Health multiplier for large slimes (size 3 and up).")
        @Range(min = "0.1", max = "100")
        public double largeSlimes = 1.5;

        @Comment("Health multiplier for rare slimes. Used instead of the multipliers above.")
        @Range(min = "0.1", max = "100")
        public double rareSlimes = 1.25;
    }

    public static class Resistance {
        @Comment("Damage from physical attacks is divided by this. Fire and magic are not resisted.")
        @Range(min = "0.1", max = "100")
        public double damage = 1.5;

        @Comment("Knockback is divided by this. 1 turns knockback resistance off.")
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
    }
}
