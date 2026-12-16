package tech.jarno.improved_slimes.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.ImprovedSlimesConfig;

/**
 * Everything Improved Slimes changes about a slime.
 * <p>
 * The stat boosts are permanent attribute modifiers with fixed ids. They are saved with the slime and re-applied
 * (replaced, never stacked) each time the slime is added to a level, so reloading a chunk can't buff a slime twice
 * and config changes reach slimes that already exist. The one-off parts (the rare slime roll and healing to full)
 * only happen the first time, which is remembered with an entity tag.
 */
public final class SlimeImprovements {

    /** Added to every slime once it has been set up. */
    public static final String IMPROVED_TAG = ImprovedSlimes.MOD_ID + ".improved";
    /** Added to slimes that turned into a rare slime. */
    public static final String RARE_TAG = ImprovedSlimes.MOD_ID + ".rare";
    /** Damage types slimes are weak to: fire and magic by default. Datapacks can change it. */
    public static final TagKey<DamageType> SLIME_WEAKNESSES = TagKey.create(Registries.DAMAGE_TYPE, ImprovedSlimes.id("slime_weaknesses"));

    private static final String RARE_SLIME_NAME_KEY = "improved_slimes.rare_slime.name";
    private static final String RARE_SLIME_NAME_FALLBACK = "Bob";

    private static final Identifier HEALTH_BOOST = ImprovedSlimes.id("health_boost");
    private static final Identifier ATTACK_BOOST = ImprovedSlimes.id("attack_boost");
    private static final Identifier KNOCKBACK_RESISTANCE = ImprovedSlimes.id("knockback_resistance");

    /** Slimes of this size and up count as large. Natural slimes are size 1, 2 or 4. */
    private static final int LARGE_SLIME_SIZE = 3;
    /** Lower bound for multipliers and divisors, so a config value of 0 can't kill slimes or divide by zero. */
    private static final double MIN_FACTOR = 0.01;

    private SlimeImprovements() {
    }

    /**
     * Whether this cube mob is one the mod knows: a slime or a magma cube. Since Minecraft 26.2, magma cubes are no
     * longer a kind of slime: both are cube mobs, like the sulfur cube, which is left alone.
     */
    public static boolean isSlime(AbstractCubeMob mob) {
        return mob instanceof Slime || mob instanceof MagmaCube;
    }

    public static boolean isAffected(AbstractCubeMob slime) {
        return !(slime instanceof MagmaCube) || ImprovedSlimes.config().affectMagmaCubes;
    }

    /** Called whenever a slime is added to a level: on spawn, and every time its chunk loads. */
    public static void apply(AbstractCubeMob slime) {
        if (!isAffected(slime)) {
            removeModifiers(slime);
            return;
        }

        final ImprovedSlimesConfig config = ImprovedSlimes.config();
        // addTag only returns true the first time, so the one-off changes below never repeat.
        final boolean firstTime = slime.addTag(IMPROVED_TAG);
        if (firstTime && rollRareSlime(slime, config)) {
            makeRare(slime, config);
        }

        applyModifiers(slime, config);

        if (firstTime || slime.getHealth() > slime.getMaxHealth()) {
            slime.setHealth(slime.getMaxHealth());
        }
    }

    /** Physical damage is divided by the resistance, damage the slime is weak to is multiplied. */
    public static float adjustDamage(DamageSource source, float amount) {
        final ImprovedSlimesConfig config = ImprovedSlimes.config();
        if (source.is(SLIME_WEAKNESSES)) {
            return amount * (float) Math.max(0, config.boost.weakness);
        }

        // Leave /kill and the void alone.
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return amount;
        }

        return amount / (float) Math.max(MIN_FACTOR, config.resistance.damage);
    }

    public static boolean isRare(AbstractCubeMob slime) {
        return slime.entityTags().contains(RARE_TAG);
    }

    private static boolean rollRareSlime(AbstractCubeMob slime, ImprovedSlimesConfig config) {
        final double chance = Math.clamp(config.rareSlime.chance, 0, 100);
        return chance > 0 && slime.getRandom().nextDouble() * 100 < chance;
    }

    private static void makeRare(AbstractCubeMob slime, ImprovedSlimesConfig config) {
        slime.setSize(Math.clamp(config.rareSlime.size, AbstractCubeMob.MIN_SIZE, AbstractCubeMob.MAX_SIZE), false);
        slime.addTag(RARE_TAG);
        if (!slime.hasCustomName()) {
            // The fallback is shown to players who don't have the mod installed.
            slime.setCustomName(Component.translatableWithFallback(RARE_SLIME_NAME_KEY, RARE_SLIME_NAME_FALLBACK));
        }
    }

    private static void applyModifiers(AbstractCubeMob slime, ImprovedSlimesConfig config) {
        final double health;
        if (isRare(slime)) {
            health = config.health.rareSlimes;
        } else if (slime.getSize() >= LARGE_SLIME_SIZE) {
            health = config.health.largeSlimes;
        } else {
            health = config.health.smallSlimes;
        }

        setMultiplier(slime, Attributes.MAX_HEALTH, HEALTH_BOOST, Math.max(MIN_FACTOR, health));
        setMultiplier(slime, Attributes.ATTACK_DAMAGE, ATTACK_BOOST, Math.max(0, config.boost.strength));

        // Knockback is scaled by (1 - knockback resistance), so dividing it by k means a resistance of 1 - 1/k.
        final double knockbackDivisor = Math.max(1, config.resistance.knockback);
        setModifier(slime, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, 1 - 1 / knockbackDivisor, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void removeModifiers(AbstractCubeMob slime) {
        setModifier(slime, Attributes.MAX_HEALTH, HEALTH_BOOST, 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setModifier(slime, Attributes.ATTACK_DAMAGE, ATTACK_BOOST, 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setModifier(slime, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, 0, AttributeModifier.Operation.ADD_VALUE);
        if (slime.getHealth() > slime.getMaxHealth()) {
            slime.setHealth(slime.getMaxHealth());
        }
    }

    private static void setMultiplier(AbstractCubeMob slime, Holder<Attribute> attribute, Identifier id, double multiplier) {
        setModifier(slime, attribute, id, multiplier - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    /** Replaces our modifier on the attribute, or removes it if the amount is 0. */
    private static void setModifier(AbstractCubeMob slime, Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation operation) {
        final AttributeInstance instance = slime.getAttribute(attribute);
        if (instance == null) {
            return;
        }

        instance.removeModifier(id);
        if (amount != 0) {
            instance.addPermanentModifier(new AttributeModifier(id, amount, operation));
        }
    }
}
