package tech.jarno.improved_slimes.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.ImprovedSlimesConfig;

/**
 * Everything Improved Slimes changes about a slime.
 * <p>
 * The stat boosts are permanent attribute modifiers with fixed ids. They are saved with the slime and re-applied
 * (replaced, never stacked) each time the slime is added to a level and when the config is reloaded, so reloading a
 * chunk can't buff a slime twice and config changes reach slimes that already exist. When a boost changes a slime's
 * max health, the slime keeps the same share of its health. While the mod is turned off in the config, the boosts are
 * removed instead, and so they are for mobs that aren't (or are no longer) in the affected tag. The rare slime roll
 * only happens once, for slimes that spawned naturally, which is remembered with an entity tag.
 * <p>
 * Magma cubes have their own numbers and weaknesses. Every other cube mob in the affected tag uses the slime ones.
 */
public final class SlimeImprovements {

    /** Added to every slime once it has been set up. */
    public static final String IMPROVED_TAG = ImprovedSlimes.MOD_ID + ".improved";
    /** Added to slimes that turned into a rare slime. */
    public static final String RARE_TAG = ImprovedSlimes.MOD_ID + ".rare";
    /**
     * The mobs the mod changes: slimes and magma cubes by default. Datapacks can change it, for example to add slimes
     * from other mods. Only cube mobs (anything built on the slime) can be changed; other mobs in the tag are ignored.
     */
    public static final TagKey<EntityType<?>> AFFECTED = TagKey.create(Registries.ENTITY_TYPE, ImprovedSlimes.id("affected"));
    /** Damage types slimes are weak to: fire and magic by default. Datapacks can change it. */
    public static final TagKey<DamageType> SLIME_WEAKNESSES = TagKey.create(Registries.DAMAGE_TYPE, ImprovedSlimes.id("slime_weaknesses"));
    /** Damage types magma cubes are weak to: magic by default, since fire can't hurt them. Datapacks can change it. */
    public static final TagKey<DamageType> MAGMA_CUBE_WEAKNESSES = TagKey.create(Registries.DAMAGE_TYPE, ImprovedSlimes.id("magma_cube_weaknesses"));
    /**
     * Damage types slimes and magma cubes resist: attacks, projectiles, explosions and falling blocks by default.
     * Datapacks can change it. Damage in neither this tag nor the weaknesses is left alone.
     */
    public static final TagKey<DamageType> RESISTANCES = TagKey.create(Registries.DAMAGE_TYPE, ImprovedSlimes.id("slime_resistances"));

    /**
     * Damage types from other mods that count as magic: what mods put in the loaders' own magic tags by default. They do
     * what the game's magic does to a slime. The game's own damage types are ignored here, because NeoForge's magic tag
     * has some that aren't magic to a slime, like thorns and the wither effect.
     */
    public static final TagKey<DamageType> MODDED_MAGIC = TagKey.create(Registries.DAMAGE_TYPE, ImprovedSlimes.id("modded_magic"));

    /**
     * Damage types from other mods that count as attacks: what mods put in the loaders' own physical damage tags by
     * default. They do what the game's mob attacks do to a slime. The game's own damage types are ignored here too,
     * because NeoForge's physical tag has some that slimes don't resist, like cactus and suffocation.
     */
    public static final TagKey<DamageType> MODDED_PHYSICAL = TagKey.create(Registries.DAMAGE_TYPE, ImprovedSlimes.id("modded_physical"));

    private static final String RARE_SLIME_NAME_KEY = "improved_slimes.rare_slime.name";
    private static final String RARE_SLIME_NAME_FALLBACK = "Bob";

    private static final Identifier HEALTH_BOOST = ImprovedSlimes.id("health_boost");
    private static final Identifier ATTACK_BOOST = ImprovedSlimes.id("attack_boost");
    private static final Identifier FLAT_ATTACK_BOOST = ImprovedSlimes.id("flat_attack_boost");
    private static final Identifier KNOCKBACK_RESISTANCE = ImprovedSlimes.id("knockback_resistance");
    private static final Identifier EXPLOSION_KNOCKBACK_RESISTANCE = ImprovedSlimes.id("explosion_knockback_resistance");

    /** What a magma cube's hits do on top of its attack damage attribute. The game adds it after every modifier. */
    private static final double MAGMA_CUBE_EXTRA_DAMAGE = 2;
    /** The most slimeballs a rare slime can drop on top of its normal drops: one stack. */
    private static final int MAX_EXTRA_DROPS = 64;
    /** Slimes of this size and up count as large. Natural slimes are size 1, 2 or 4. */
    private static final int LARGE_SLIME_SIZE = 3;
    /**
     * Lower bound for health multipliers and the damage resistance, the same as the config's. A value of 0 would
     * otherwise leave slimes with almost no health or multiply the damage they take by a hundred.
     */
    private static final double MIN_FACTOR = 0.1;

    private SlimeImprovements() {
    }

    /**
     * Whether the mod changes this cube mob: it's on in the config, the mob is in the affected tag, and it isn't a magma
     * cube while magma cubes are turned off. Since Minecraft 26.2, magma cubes are no longer a kind of slime: slimes,
     * magma cubes and sulfur cubes are all cube mobs. Sulfur cubes are left alone unless a datapack adds them.
     */
    public static boolean isAffected(AbstractCubeMob slime) {
        final ImprovedSlimesConfig config = ImprovedSlimes.config();
        return config.enabled && slime.typeHolder().is(AFFECTED) && (!(slime instanceof MagmaCube) || config.affectMagmaCubes);
    }

    /**
     * Called whenever a slime is added to a level: on spawn, when it splits off a bigger slime, and every time its chunk
     * loads. Only a slime that just spawned can become a rare slime, so this is the only place that rolls for it.
     */
    public static void onAdded(AbstractCubeMob slime) {
        if (isAffected(slime) && !slime.entityTags().contains(IMPROVED_TAG) && spawnedNaturally(slime)) {
            final ImprovedSlimesConfig config = ImprovedSlimes.config();
            if (rollRareSlime(slime, config)) {
                makeRare(slime, config);
            }
        }
        apply(slime);
    }

    /**
     * Called before {@link #onAdded} for a slime that comes from a save. Forge and NeoForge save why a mob spawned, so
     * without this a slime from before the mod was installed or turned on could still become a rare slime.
     */
    public static void onLoaded(AbstractCubeMob slime) {
        if (isAffected(slime)) {
            slime.addTag(IMPROVED_TAG);
        }
    }

    /**
     * Brings a slime's boosts up to date. Called whenever a slime is added to a level, and for every loaded slime when
     * the config or the datapacks are reloaded.
     */
    public static void apply(AbstractCubeMob slime) {
        final float oldMaxHealth = slime.getMaxHealth();
        final float healthShare = oldMaxHealth > 0 ? Math.clamp(slime.getHealth() / oldMaxHealth, 0.0F, 1.0F) : 1;

        if (isAffected(slime)) {
            // Whatever happens next, it's not a new slime anymore, so it can't become a rare slime.
            slime.addTag(IMPROVED_TAG);
            applyModifiers(slime, ImprovedSlimes.config());
        } else {
            removeModifiers(slime);
        }

        // Keep the slime's share of its health when its max health changes. A new slime, or one fresh from a split,
        // is at full health, so it starts at its full boosted health. A config change shouldn't leave slimes hurt
        // (they don't heal), and turning the mod off shouldn't leave them with more health than they can have.
        final float maxHealth = slime.getMaxHealth();
        if (maxHealth != oldMaxHealth) {
            slime.setHealth(healthShare * maxHealth);
        }
    }

    /**
     * Called when a slime dies, before it splits. The game copies a slime's tags to the slimes it splits into, so
     * without this Bob's children would count as rare slimes too. They still inherit his name. This is also when a rare
     * slime leaves its extra drops, if the config gives it any.
     */
    public static void onDeath(AbstractCubeMob slime) {
        if (isRare(slime) && isAffected(slime)) {
            dropExtras(slime, ImprovedSlimes.config());
        }
        slime.removeTag(RARE_TAG);
    }

    private static void dropExtras(AbstractCubeMob slime, ImprovedSlimesConfig config) {
        final int count = Math.clamp(config.rareSlime.extraDrops, 0, MAX_EXTRA_DROPS);
        if (count > 0 && slime.level() instanceof ServerLevel level && level.getGameRules().get(GameRules.MOB_DROPS)) {
            final Item item = slime instanceof MagmaCube ? Items.MAGMA_CREAM : Items.SLIME_BALL;
            slime.spawnAtLocation(level, new ItemStack(item, count));
        }
    }

    /**
     * Damage the slime is weak to is multiplied, damage it resists is divided by its resistance, and anything else
     * (drowning, cactus, wither and the like) is left alone. Magic from other mods does what the game's own magic does, and
     * physical damage from other mods does what the game's own attacks do. Damage that is both counts as magic first,
     * because weaknesses go before resistances.
     */
    public static float adjustDamage(AbstractCubeMob slime, DamageSource source, float amount) {
        final Stats stats = Stats.of(slime, ImprovedSlimes.config());
        if (isIn(stats.weaknesses(), slime, source)) {
            return amount * (float) Math.max(0, stats.weakness());
        }

        // Leave /kill and the void alone, even if a datapack adds them to the resistances.
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !isIn(RESISTANCES, slime, source)) {
            return amount;
        }

        return amount / (float) Math.max(MIN_FACTOR, stats.damageResistance());
    }

    /** Whether the damage is in the tag, or is magic or an attack from another mod while the game's own is in the tag. */
    private static boolean isIn(TagKey<DamageType> tag, AbstractCubeMob slime, DamageSource source) {
        return source.is(tag)
                || isModded(MODDED_MAGIC, source) && slime.damageSources().magic().is(tag)
                || isModded(MODDED_PHYSICAL, source) && slime.damageSources().mobAttack(slime).is(tag);
    }

    private static boolean isModded(TagKey<DamageType> tag, DamageSource source) {
        return source.is(tag) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && source.typeHolder().unwrapKey()
                .filter(key -> !key.identifier().getNamespace().equals("minecraft"))
                .isPresent();
    }

    public static boolean isRare(AbstractCubeMob slime) {
        return slime.entityTags().contains(RARE_TAG);
    }

    /**
     * Only slimes the game spawned on its own can become rare. Spawn eggs, spawners, commands and slimes that split
     * off a bigger slime keep the size they were given.
     */
    private static boolean spawnedNaturally(AbstractCubeMob slime) {
        final EntitySpawnReason reason = ImprovedSlimes.spawnReason(slime);
        return reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
    }

    private static boolean rollRareSlime(AbstractCubeMob slime, ImprovedSlimesConfig config) {
        final double chance = Math.clamp(config.rareSlime.chance, 0, 100);
        return chance > 0 && slime.getRandom().nextDouble() * 100 < chance;
    }

    private static void makeRare(AbstractCubeMob slime, ImprovedSlimesConfig config) {
        if (!resizeToFit(slime, rareSize(config))) {
            return;
        }

        slime.addTag(RARE_TAG);
        if (!slime.hasCustomName()) {
            // The fallback is shown to players who don't have the mod installed.
            slime.setCustomName(Component.translatableWithFallback(RARE_SLIME_NAME_KEY, RARE_SLIME_NAME_FALLBACK));
        }
    }

    /** How big rare slimes are when there's room for them. */
    private static int rareSize(ImprovedSlimesConfig config) {
        return Math.clamp(config.rareSlime.size, AbstractCubeMob.MIN_SIZE, AbstractCubeMob.MAX_SIZE);
    }

    /**
     * Grows the slime to the target size, or to the biggest size below it that fits where the slime stands: slimes
     * spawn in caves, and the game only checked that the slime fits at its normal size. Returns false, and leaves the
     * slime as it was, if it wouldn't fit at any size bigger than it already is.
     */
    private static boolean resizeToFit(AbstractCubeMob slime, int targetSize) {
        final int originalSize = slime.getSize();
        if (targetSize <= originalSize) {
            slime.setSize(targetSize, true);
            return true;
        }

        for (int size = targetSize; size > originalSize; size--) {
            slime.setSize(size, true);
            if (slime.level().noCollision(slime)) {
                return true;
            }
        }

        slime.setSize(originalSize, true);
        return false;
    }

    private static void applyModifiers(AbstractCubeMob slime, ImprovedSlimesConfig config) {
        final Stats stats = Stats.of(slime, config);
        final double sizeHealth = slime.getSize() >= LARGE_SLIME_SIZE ? stats.largeHealth() : stats.smallHealth();
        final double health;
        if (!isRare(slime)) {
            health = sizeHealth;
        } else if (slime.getSize() < rareSize(config)) {
            // It was made smaller to fit. It shouldn't be weaker than an ordinary slime of the same size.
            health = Math.max(config.health.rareSlimes, sizeHealth);
        } else {
            health = config.health.rareSlimes;
        }

        setMultiplier(slime, Attributes.MAX_HEALTH, HEALTH_BOOST, Math.max(MIN_FACTOR, health));
        final double strength = Math.max(0, stats.strength());
        setMultiplier(slime, Attributes.ATTACK_DAMAGE, ATTACK_BOOST, strength);
        // The multiplier can't reach the extra damage of a magma cube, so its share is added to the attribute. The
        // multiplier above scales what's added here too, which is why it's divided by the strength.
        final double flatBoost = strength > 0 ? stats.extraDamage() * (strength - 1) / strength : 0;
        setModifier(slime, Attributes.ATTACK_DAMAGE, FLAT_ATTACK_BOOST, flatBoost, AttributeModifier.Operation.ADD_VALUE);

        // Knockback is scaled by (1 - knockback resistance), so dividing it by k means a resistance of 1 - 1/k.
        final double knockbackDivisor = Math.max(1, stats.knockbackResistance());
        final double knockbackResistance = 1 - 1 / knockbackDivisor;
        setModifier(slime, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, knockbackResistance, AttributeModifier.Operation.ADD_VALUE);
        // Explosions, wind charges included, only look at an attribute of their own.
        setModifier(slime, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, EXPLOSION_KNOCKBACK_RESISTANCE, knockbackResistance, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void removeModifiers(AbstractCubeMob slime) {
        setModifier(slime, Attributes.MAX_HEALTH, HEALTH_BOOST, 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setModifier(slime, Attributes.ATTACK_DAMAGE, ATTACK_BOOST, 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        setModifier(slime, Attributes.ATTACK_DAMAGE, FLAT_ATTACK_BOOST, 0, AttributeModifier.Operation.ADD_VALUE);
        setModifier(slime, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE, 0, AttributeModifier.Operation.ADD_VALUE);
        setModifier(slime, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, EXPLOSION_KNOCKBACK_RESISTANCE, 0, AttributeModifier.Operation.ADD_VALUE);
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

    /** The numbers for one kind of cube mob. Magma cubes have their own; every other one uses the slime numbers. */
    private record Stats(double smallHealth, double largeHealth, double damageResistance, double knockbackResistance,
                         double strength, double extraDamage, double weakness, TagKey<DamageType> weaknesses) {

        static Stats of(AbstractCubeMob slime, ImprovedSlimesConfig config) {
            if (slime instanceof MagmaCube) {
                final ImprovedSlimesConfig.MagmaCubes magma = config.magmaCubes;
                return new Stats(magma.smallHealth, magma.largeHealth, magma.damageResistance, magma.knockbackResistance,
                        magma.strength, MAGMA_CUBE_EXTRA_DAMAGE, magma.weakness, MAGMA_CUBE_WEAKNESSES);
            }

            return new Stats(config.health.smallSlimes, config.health.largeSlimes, config.resistance.damage,
                    config.resistance.knockback, config.boost.strength, 0, config.boost.weakness, SLIME_WEAKNESSES);
        }
    }
}
