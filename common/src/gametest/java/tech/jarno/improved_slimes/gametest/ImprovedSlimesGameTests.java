package tech.jarno.improved_slimes.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.schema.BalmConfigSchema;
import net.blay09.mods.balm.platform.config.schema.ConfiguredProperty;
import net.blay09.mods.balm.platform.config.schema.builder.ConfigCategory;
import net.blay09.mods.balm.platform.config.util.ConfigLocalization;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.ImprovedSlimesConfig;
import tech.jarno.improved_slimes.event.GameEvents;
import tech.jarno.improved_slimes.util.SlimeImprovements;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Game tests for everything the mod changes about slimes. Every loader registers the tests in {@link #TESTS} from its
 * gametest source set. Run them all with {@code ./gradlew runGameTestServer}.
 * <p>
 * The running tests share one config, so each test does all of its work within one tick: {@link #with} changes the
 * settings, and puts them back before any other test can notice.
 */
public final class ImprovedSlimesGameTests {

    public record TestCase(String name, Consumer<GameTestHelper> function) {
    }

    /** An empty 5x5x5 structure: the tests place everything themselves. */
    public static final Identifier STRUCTURE = ImprovedSlimes.id("empty");
    public static final int MAX_TICKS = 100;

    public static final List<TestCase> TESTS = List.of(
            new TestCase("health_depends_on_size", ImprovedSlimesGameTests::healthDependsOnSize),
            new TestCase("slimes_hit_harder", ImprovedSlimesGameTests::slimesHitHarder),
            new TestCase("knockback_is_halved", ImprovedSlimesGameTests::knockbackIsHalved),
            new TestCase("explosion_knockback_is_halved", ImprovedSlimesGameTests::explosionKnockbackIsHalved),
            new TestCase("physical_damage_is_resisted", ImprovedSlimesGameTests::physicalDamageIsResisted),
            new TestCase("fire_and_magic_hurt_more", ImprovedSlimesGameTests::fireAndMagicHurtMore),
            new TestCase("modded_magic_hurts_more", ImprovedSlimesGameTests::moddedMagicHurtsMore),
            new TestCase("modded_weapons_are_resisted", ImprovedSlimesGameTests::moddedWeaponsAreResisted),
            new TestCase("poison_hurts_more", ImprovedSlimesGameTests::poisonHurtsMore),
            new TestCase("other_damage_is_normal", ImprovedSlimesGameTests::otherDamageIsNormal),
            new TestCase("tags_decide_what_changes", ImprovedSlimesGameTests::tagsDecideWhatChanges),
            new TestCase("magma_cubes_get_the_same_boosts", ImprovedSlimesGameTests::magmaCubesGetTheSameBoosts),
            new TestCase("magma_cubes_hit_harder", ImprovedSlimesGameTests::magmaCubesHitHarder),
            new TestCase("magma_cubes_have_their_own_settings", ImprovedSlimesGameTests::magmaCubesHaveTheirOwnSettings),
            new TestCase("magma_cubes_can_be_left_alone", ImprovedSlimesGameTests::magmaCubesCanBeLeftAlone),
            new TestCase("natural_slimes_become_bob", ImprovedSlimesGameTests::naturalSlimesBecomeBob),
            new TestCase("only_natural_slimes_become_bob", ImprovedSlimesGameTests::onlyNaturalSlimesBecomeBob),
            new TestCase("old_slimes_never_become_bob", ImprovedSlimesGameTests::oldSlimesNeverBecomeBob),
            new TestCase("bob_is_made_to_fit", ImprovedSlimesGameTests::bobIsMadeToFit),
            new TestCase("smaller_bobs_are_not_weaker", ImprovedSlimesGameTests::smallerBobsAreNotWeaker),
            new TestCase("bobs_children_are_ordinary", ImprovedSlimesGameTests::bobsChildrenAreOrdinary),
            new TestCase("rare_slimes_can_drop_extras", ImprovedSlimesGameTests::rareSlimesCanDropExtras),
            new TestCase("boosts_never_stack", ImprovedSlimesGameTests::boostsNeverStack),
            new TestCase("turning_the_mod_off_removes_everything", ImprovedSlimesGameTests::turningTheModOffRemovesEverything),
            new TestCase("config_reload_updates_slimes", ImprovedSlimesGameTests::configReloadUpdatesSlimes),
            new TestCase("datapack_reload_updates_slimes", ImprovedSlimesGameTests::datapackReloadUpdatesSlimes),
            new TestCase("config_screen_has_names", ImprovedSlimesGameTests::configScreenHasNames));

    private static final EntityType<? extends AbstractCubeMob> SLIME = EntityTypes.SLIME;
    private static final EntityType<? extends AbstractCubeMob> MAGMA_CUBE = EntityTypes.MAGMA_CUBE;

    private static final List<Holder<Attribute>> BOOSTED = List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.KNOCKBACK_RESISTANCE,
            Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);

    private static final List<ResourceKey<DamageType>> PHYSICAL = List.of(DamageTypes.PLAYER_ATTACK, DamageTypes.MOB_ATTACK,
            DamageTypes.MOB_ATTACK_NO_AGGRO, DamageTypes.STING, DamageTypes.ARROW, DamageTypes.TRIDENT, DamageTypes.EXPLOSION,
            DamageTypes.PLAYER_EXPLOSION, DamageTypes.FALLING_ANVIL, DamageTypes.FALLING_BLOCK, DamageTypes.FALLING_STALACTITE);
    private static final List<ResourceKey<DamageType>> FIRE = List.of(DamageTypes.IN_FIRE, DamageTypes.ON_FIRE, DamageTypes.LAVA,
            DamageTypes.HOT_FLOOR, DamageTypes.FIREBALL);
    private static final List<ResourceKey<DamageType>> MAGIC = List.of(DamageTypes.MAGIC, DamageTypes.INDIRECT_MAGIC);
    private static final List<ResourceKey<DamageType>> OTHER = List.of(DamageTypes.DROWN, DamageTypes.CACTUS, DamageTypes.WITHER,
            DamageTypes.FREEZE, DamageTypes.GENERIC, DamageTypes.FELL_OUT_OF_WORLD);

    /** Magic from another mod, in the magic tag of Fabric, NeoForge or Forge. They're in the gametest resources. */
    private static final List<ResourceKey<DamageType>> MODDED_MAGIC = List.of(testDamage("c_magic"), testDamage("neoforge_magic"),
            testDamage("forge_magic"));
    /** Weapons from another mod, in the physical damage tag of Fabric, NeoForge or Forge. */
    private static final List<ResourceKey<DamageType>> MODDED_PHYSICAL = List.of(testDamage("c_physical"), testDamage("neoforge_physical"),
            testDamage("forge_physical"));
    /** Is in both a magic and a physical tag, like a magic sword. */
    private static final ResourceKey<DamageType> MODDED_MAGIC_WEAPON = testDamage("magic_weapon");
    /** Is in a magic tag and a physical tag too, but is meant to kill anything, like /kill. */
    private static final ResourceKey<DamageType> MODDED_KILL = testDamage("kill_magic");

    /** The middle of the structure, one block up. A size 6 slime (3.12 blocks) fits there. */
    private static final BlockPos MIDDLE = new BlockPos(2, 1, 2);

    // Slimes have size x size health and deal their size in damage without the mod.

    public static void healthDependsOnSize(GameTestHelper helper) {
        with(config -> {
        }, () -> {
            checkHealth(helper, spawn(helper, SLIME, 1), 1 * 2);
            checkHealth(helper, spawn(helper, SLIME, 2), 4 * 2);
            checkHealth(helper, spawn(helper, SLIME, 3), 9 * 1.5);
            checkHealth(helper, spawn(helper, SLIME, 4), 16 * 1.5);
        });
        with(config -> {
            config.health.smallSlimes = 3;
            config.health.largeSlimes = 0.5;
        }, () -> {
            checkHealth(helper, spawn(helper, SLIME, 2), 4 * 3);
            checkHealth(helper, spawn(helper, SLIME, 4), 16 * 0.5);
        });
        finish(helper);
    }

    public static void slimesHitHarder(GameTestHelper helper) {
        with(config -> {
        }, () -> {
            checkAttribute(helper, spawn(helper, SLIME, 1), Attributes.ATTACK_DAMAGE, 1.35);
            checkAttribute(helper, spawn(helper, SLIME, 4), Attributes.ATTACK_DAMAGE, 4 * 1.35);
        });
        with(config -> config.boost.strength = 2,
                () -> checkAttribute(helper, spawn(helper, SLIME, 4), Attributes.ATTACK_DAMAGE, 4 * 2));
        finish(helper);
    }

    public static void knockbackIsHalved(GameTestHelper helper) {
        with(config -> config.enabled = false, () -> check(helper, "knockback without the mod", knockBack(spawn(helper, SLIME, 4)), 1));
        with(config -> {
        }, () -> check(helper, "knockback", knockBack(spawn(helper, SLIME, 4)), 0.5));
        with(config -> config.resistance.knockback = 4, () -> check(helper, "knockback divided by 4", knockBack(spawn(helper, SLIME, 4)), 0.25));
        with(config -> config.resistance.knockback = 1, () -> check(helper, "knockback divided by 1", knockBack(spawn(helper, SLIME, 4)), 1));
        finish(helper);
    }

    /** Explosions have a knockback resistance of their own, which wind charges use too. */
    public static void explosionKnockbackIsHalved(GameTestHelper helper) {
        for (EntityType<? extends AbstractCubeMob> type : List.of(SLIME, MAGMA_CUBE)) {
            checkExplosionKnockBack(helper, type, new ExplosionDamageCalculator());
            checkExplosionKnockBack(helper, type, AbstractWindCharge.EXPLOSION_DAMAGE_CALCULATOR);
        }
        finish(helper);
    }

    private static void checkExplosionKnockBack(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, ExplosionDamageCalculator explosion) {
        final double[] normal = new double[1];
        with(config -> config.enabled = false, () -> normal[0] = explosionKnockBack(helper, type, explosion));
        check(helper, normal[0] > 0.1, "an explosion should push a slime away");
        with(config -> {
        }, () -> check(helper, "explosion knockback", explosionKnockBack(helper, type, explosion), normal[0] / 2));
        with(config -> {
            config.resistance.knockback = 4;
            config.magmaCubes.knockbackResistance = 4;
        }, () -> check(helper, "explosion knockback divided by 4", explosionKnockBack(helper, type, explosion), normal[0] / 4));
        with(config -> {
            config.resistance.knockback = 1;
            config.magmaCubes.knockbackResistance = 1;
        }, () -> check(helper, "explosion knockback divided by 1", explosionKnockBack(helper, type, explosion), normal[0]));
    }

    public static void physicalDamageIsResisted(GameTestHelper helper) {
        with(config -> {
        }, () -> PHYSICAL.forEach(type -> checkDamage(helper, SLIME, type, 6, 4)));
        with(config -> config.resistance.damage = 3, () -> checkDamage(helper, SLIME, DamageTypes.MOB_ATTACK, 6, 2));
        finish(helper);
    }

    public static void fireAndMagicHurtMore(GameTestHelper helper) {
        with(config -> {
        }, () -> {
            FIRE.forEach(type -> checkDamage(helper, SLIME, type, 6, 6 * 1.3));
            MAGIC.forEach(type -> checkDamage(helper, SLIME, type, 6, 6 * 1.3));
        });
        with(config -> config.boost.weakness = 2, () -> checkDamage(helper, SLIME, DamageTypes.ON_FIRE, 6, 12));
        finish(helper);
    }

    /** The game's own damage types in the loaders' magic tags, like the wither effect, stay normal: see {@link #OTHER}. */
    public static void moddedMagicHurtsMore(GameTestHelper helper) {
        with(config -> {
        }, () -> {
            for (ResourceKey<DamageType> type : MODDED_MAGIC) {
                checkDamage(helper, SLIME, type, 6, 6 * 1.3);
            }
            checkDamage(helper, SLIME, MODDED_KILL, 6, 6);

            final DamageSource magic = damageSource(helper.getLevel(), MODDED_MAGIC.get(0));
            check(helper, "modded magic on a magma cube", SlimeImprovements.adjustDamage(spawn(helper, MAGMA_CUBE, 4), magic, 6), 6 * 1.3);
        });
        with(config -> config.boost.weakness = 2, () -> checkDamage(helper, SLIME, MODDED_MAGIC.get(0), 6, 12));
        with(config -> config.enabled = false, () -> checkDamage(helper, SLIME, MODDED_MAGIC.get(0), 6, 6));
        finish(helper);
    }

    /** The game's own damage types in the loaders' physical tags, like cactus, stay normal: see {@link #OTHER}. */
    public static void moddedWeaponsAreResisted(GameTestHelper helper) {
        with(config -> {
        }, () -> {
            for (ResourceKey<DamageType> type : MODDED_PHYSICAL) {
                checkDamage(helper, SLIME, type, 6, 4);
            }
            checkDamage(helper, SLIME, MODDED_MAGIC_WEAPON, 6, 6 * 1.3);
            checkDamage(helper, SLIME, MODDED_KILL, 6, 6);
        });
        with(config -> {
            config.resistance.damage = 3;
            config.magmaCubes.damageResistance = 2;
        }, () -> {
            checkDamage(helper, SLIME, MODDED_PHYSICAL.get(0), 6, 2);
            final DamageSource physical = damageSource(helper.getLevel(), MODDED_PHYSICAL.get(0));
            check(helper, "a modded weapon on a magma cube", SlimeImprovements.adjustDamage(spawn(helper, MAGMA_CUBE, 4), physical, 6), 3);
        });
        with(config -> config.enabled = false, () -> checkDamage(helper, SLIME, MODDED_PHYSICAL.get(0), 6, 6));
        finish(helper);
    }

    /** Uses the effect itself instead of a damage type, because NeoForge gives poison a damage type of its own. */
    public static void poisonHurtsMore(GameTestHelper helper) {
        for (EntityType<? extends AbstractCubeMob> type : List.of(SLIME, MAGMA_CUBE)) {
            with(config -> config.enabled = false, () -> check(helper, "poison damage without the mod", poisonDamage(helper, type), 1));
            with(config -> {
            }, () -> check(helper, "poison damage", poisonDamage(helper, type), 1.3));
        }
        finish(helper);
    }

    public static void otherDamageIsNormal(GameTestHelper helper) {
        with(config -> {
        }, () -> OTHER.forEach(type -> checkDamage(helper, SLIME, type, 6, 6)));
        finish(helper);
    }

    /** Goes through every damage type in the game, and checks that the tags alone decide what happens to it. */
    public static void tagsDecideWhatChanges(GameTestHelper helper) {
        with(config -> {
        }, () -> {
            final AbstractCubeMob slime = spawn(helper, SLIME, 4);
            final AbstractCubeMob magmaCube = spawn(helper, MAGMA_CUBE, 4);
            helper.getLevel().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).listElements().forEach(type -> {
                final boolean resisted = (type.is(SlimeImprovements.RESISTANCES) || MODDED_PHYSICAL.contains(type.key()))
                        && !type.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
                final double normal = resisted ? 6 / 1.5 : 6;
                final boolean moddedMagic = MODDED_MAGIC.contains(type.key()) || MODDED_MAGIC_WEAPON.equals(type.key());
                final DamageSource source = new DamageSource(type);
                check(helper, type.key() + " on a slime", SlimeImprovements.adjustDamage(slime, source, 6),
                        type.is(SlimeImprovements.SLIME_WEAKNESSES) || moddedMagic ? 6 * 1.3 : normal);
                check(helper, type.key() + " on a magma cube", SlimeImprovements.adjustDamage(magmaCube, source, 6),
                        type.is(SlimeImprovements.MAGMA_CUBE_WEAKNESSES) || moddedMagic ? 6 * 1.3 : normal);
            });

            check(helper, SlimeImprovements.isAffected(slime), "slimes should be in the affected tag");
            check(helper, SlimeImprovements.isAffected(magmaCube), "magma cubes should be in the affected tag");

            // Sulfur cubes are cube mobs too, but they're not in the tag.
            final AbstractCubeMob sulfurCube = spawn(helper, EntityTypes.SULFUR_CUBE, 2);
            check(helper, !SlimeImprovements.isAffected(sulfurCube), "sulfur cubes shouldn't be in the affected tag");
            checkNoBoosts(helper, sulfurCube);
        });
        finish(helper);
    }

    public static void magmaCubesGetTheSameBoosts(GameTestHelper helper) {
        // Armor takes some of the damage first, so what they take is compared to what they take without the mod.
        final float[] normal = new float[1];
        with(config -> config.enabled = false, () -> normal[0] = damageTaken(helper, MAGMA_CUBE, DamageTypes.MOB_ATTACK, 12));
        check(helper, normal[0] > 0, "a magma cube should be hurt by an attack");
        with(config -> {
        }, () -> {
            checkHealth(helper, spawn(helper, MAGMA_CUBE, 2), 4 * 2);
            checkHealth(helper, spawn(helper, MAGMA_CUBE, 4), 16 * 1.5);
            check(helper, "a hit", hitDamage(helper, MAGMA_CUBE, 4), 6 * 1.35);
            check(helper, "knockback", knockBack(spawn(helper, MAGMA_CUBE, 4)), 0.5);
            checkDamage(helper, MAGMA_CUBE, DamageTypes.MOB_ATTACK, 12, normal[0] / 1.5);
            MAGIC.forEach(type -> checkDamage(helper, MAGMA_CUBE, type, 6, 6 * 1.3));
            checkDamage(helper, MAGMA_CUBE, DamageTypes.LAVA, 6, 0);
        });
        finish(helper);
    }

    /** Lets magma cubes hit something: their hits do 2 more damage than their attack damage attribute says. */
    public static void magmaCubesHitHarder(GameTestHelper helper) {
        with(config -> config.enabled = false, () -> {
            check(helper, "a small magma cube's hit without the mod", hitDamage(helper, MAGMA_CUBE, 1), 3);
            check(helper, "a large magma cube's hit without the mod", hitDamage(helper, MAGMA_CUBE, 4), 6);
        });
        with(config -> {
        }, () -> {
            check(helper, "a small magma cube's hit", hitDamage(helper, MAGMA_CUBE, 1), 3 * 1.35);
            check(helper, "a medium magma cube's hit", hitDamage(helper, MAGMA_CUBE, 2), 4 * 1.35);
            check(helper, "a large magma cube's hit", hitDamage(helper, MAGMA_CUBE, 4), 6 * 1.35);
            check(helper, "a large slime's hit", hitDamage(helper, SLIME, 4), 4 * 1.35);
        });
        with(config -> config.magmaCubes.strength = 0.5, () -> check(helper, "half a hit", hitDamage(helper, MAGMA_CUBE, 4), 3));
        with(config -> config.magmaCubes.strength = 1, () -> check(helper, "a normal hit", hitDamage(helper, MAGMA_CUBE, 4), 6));
        with(config -> config.magmaCubes.strength = 2, () -> check(helper, "a double hit", hitDamage(helper, MAGMA_CUBE, 4), 12));
        // The part the game adds itself is always left.
        with(config -> config.magmaCubes.strength = 0, () -> check(helper, "the weakest hit", hitDamage(helper, MAGMA_CUBE, 4), 2));
        finish(helper);
    }

    public static void magmaCubesHaveTheirOwnSettings(GameTestHelper helper) {
        final float[] normal = new float[1];
        with(config -> config.enabled = false, () -> normal[0] = damageTaken(helper, MAGMA_CUBE, DamageTypes.MOB_ATTACK, 12));
        with(config -> {
            config.magmaCubes.smallHealth = 5;
            config.magmaCubes.largeHealth = 4;
            config.magmaCubes.damageResistance = 3;
            config.magmaCubes.knockbackResistance = 4;
            config.magmaCubes.strength = 2;
            config.magmaCubes.weakness = 1.5;
        }, () -> {
            checkHealth(helper, spawn(helper, MAGMA_CUBE, 2), 4 * 5);
            checkHealth(helper, spawn(helper, MAGMA_CUBE, 4), 16 * 4);
            check(helper, "a hit", hitDamage(helper, MAGMA_CUBE, 4), 6 * 2);
            check(helper, "knockback", knockBack(spawn(helper, MAGMA_CUBE, 4)), 0.25);
            checkDamage(helper, MAGMA_CUBE, DamageTypes.MOB_ATTACK, 12, normal[0] / 3);
            checkDamage(helper, MAGMA_CUBE, DamageTypes.MAGIC, 6, 9);

            // Slimes keep their own numbers.
            checkHealth(helper, spawn(helper, SLIME, 4), 16 * 1.5);
            checkAttribute(helper, spawn(helper, SLIME, 4), Attributes.ATTACK_DAMAGE, 4 * 1.35);
            check(helper, "knockback", knockBack(spawn(helper, SLIME, 4)), 0.5);
            checkDamage(helper, SLIME, DamageTypes.MOB_ATTACK, 6, 4);
            checkDamage(helper, SLIME, DamageTypes.MAGIC, 6, 6 * 1.3);
        });
        finish(helper);
    }

    public static void magmaCubesCanBeLeftAlone(GameTestHelper helper) {
        with(config -> {
            config.affectMagmaCubes = false;
            config.rareSlime.chance = 100;
        }, () -> {
            final AbstractCubeMob magmaCube = spawn(helper, MAGMA_CUBE, 4, EntitySpawnReason.NATURAL);
            checkHealth(helper, magmaCube, 16);
            checkNoBoosts(helper, magmaCube);
            checkNotBob(helper, magmaCube, 4);
            checkDamage(helper, MAGMA_CUBE, DamageTypes.MAGIC, 6, 6);
            checkHealth(helper, spawn(helper, SLIME, 4), 16 * 1.5);
        });
        finish(helper);
    }

    public static void naturalSlimesBecomeBob(GameTestHelper helper) {
        with(config -> config.rareSlime.chance = 100, () -> {
            for (EntitySpawnReason reason : List.of(EntitySpawnReason.NATURAL, EntitySpawnReason.CHUNK_GENERATION)) {
                final AbstractCubeMob bob = spawn(helper, SLIME, 1, reason);
                checkBob(helper, bob, 6);
                checkHealth(helper, bob, 36 * 1.25);
            }
            checkBob(helper, spawn(helper, MAGMA_CUBE, 1, EntitySpawnReason.NATURAL), 6);
        });
        with(config -> {
            config.rareSlime.chance = 100;
            config.rareSlime.size = 5;
            config.health.rareSlimes = 2;
        }, () -> {
            final AbstractCubeMob bob = spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL);
            checkBob(helper, bob, 5);
            checkHealth(helper, bob, 25 * 2);
        });
        with(config -> config.rareSlime.chance = 0,
                () -> checkNotBob(helper, spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL), 1));
        finish(helper);
    }

    public static void onlyNaturalSlimesBecomeBob(GameTestHelper helper) {
        with(config -> config.rareSlime.chance = 100, () -> {
            for (EntitySpawnReason reason : EntitySpawnReason.values()) {
                if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION) {
                    checkNotBob(helper, spawn(helper, SLIME, 2, reason), 2);
                }
            }

            // A slime that was there before the mod, or that was made without a reason.
            checkNotBob(helper, spawn(helper, SLIME, 2), 2);
        });
        finish(helper);
    }

    /** Slimes that spawned while the mod was off, or before it was installed, get the boosts, but never become Bob. */
    public static void oldSlimesNeverBecomeBob(GameTestHelper helper) {
        final AbstractCubeMob[] slimes = new AbstractCubeMob[2];
        with(config -> config.enabled = false, () -> {
            for (int i = 0; i < slimes.length; i++) {
                slimes[i] = spawn(helper, SLIME, 2, EntitySpawnReason.NATURAL);
            }
        });
        with(config -> config.rareSlime.chance = 100, () -> {
            // One is loaded while the mod is turned on.
            reloadConfig(helper);
            checkNotBob(helper, slimes[0], 2);
            checkHealth(helper, slimes[0], 4 * 2);
            GameEvents.onEntityAdded(helper.getLevel(), slimes[0]);
            checkNotBob(helper, slimes[0], 2);

            // The other one is loaded from the save later. Forge and NeoForge save why a mob spawned.
            final AbstractCubeMob loaded = saveAndLoad(helper, slimes[1]);
            checkNotBob(helper, loaded, 2);
            checkHealth(helper, loaded, 4 * 2);

            // New slimes still can.
            checkBob(helper, spawn(helper, SLIME, 2, EntitySpawnReason.NATURAL), 6);
        });
        with(config -> config.rareSlime.chance = 100, () -> {
            // Bob himself comes back as he was.
            final AbstractCubeMob bob = saveAndLoad(helper, spawn(helper, SLIME, 2, EntitySpawnReason.NATURAL));
            checkBob(helper, bob, 6);
            checkHealth(helper, bob, 36 * 1.25);
        });
        finish(helper);
    }

    public static void bobIsMadeToFit(GameTestHelper helper) {
        with(config -> config.rareSlime.chance = 100, () -> {
            // Stone walls around a room of 3 by 3 blocks: too small for size 6 (3.12 blocks), but not for size 5 (2.6).
            fillAround(helper, 1);
            checkBob(helper, spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL), 5);

            // A hole of one block: no size above 1 (0.52 blocks) fits, so the slime stays as it is.
            fillAround(helper, 0);
            final AbstractCubeMob slime = spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL);
            checkNotBob(helper, slime, 1);
            checkHealth(helper, slime, 2);
        });
        finish(helper);
    }

    /** A Bob who was made smaller to fit has at least the health of an ordinary slime of his size. */
    public static void smallerBobsAreNotWeaker(GameTestHelper helper) {
        // A room of 3 by 3 blocks that is 2 high: size 3 (1.56 blocks) is the biggest that fits.
        fillAround(helper, 1);
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, MIDDLE.getY() + 2, z), Blocks.STONE);
            }
        }
        with(config -> config.rareSlime.chance = 100, () -> {
            final AbstractCubeMob bob = spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL);
            checkBob(helper, bob, 3);
            checkHealth(helper, bob, 9 * 1.5);
        });
        with(config -> {
            config.rareSlime.chance = 100;
            config.health.rareSlimes = 3;
            config.magmaCubes.largeHealth = 4;
        }, () -> {
            checkHealth(helper, spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL), 9 * 3);
            checkHealth(helper, spawn(helper, MAGMA_CUBE, 1, EntitySpawnReason.NATURAL), 9 * 4);
        });
        finish(helper);
    }

    public static void bobsChildrenAreOrdinary(GameTestHelper helper) {
        with(config -> config.rareSlime.chance = 100, () -> {
            final AbstractCubeMob bob = spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL);
            checkBob(helper, bob, 6);
            hurt(bob, DamageTypes.GENERIC, 1000);
            check(helper, bob.isDeadOrDying(), "Bob should be dead");
            // What the game does once a slime's death animation is over.
            bob.remove(Entity.RemovalReason.KILLED);

            final List<AbstractCubeMob> children = helper.getLevel().getEntitiesOfClass(AbstractCubeMob.class,
                    bob.getBoundingBox().inflate(1), child -> child != bob && child.isAlive());
            check(helper, !children.isEmpty(), "Bob should split into smaller slimes");
            for (AbstractCubeMob child : children) {
                check(helper, !SlimeImprovements.isRare(child), "Bob's children shouldn't be rare");
                check(helper, "the size of Bob's children", child.getSize(), 3);
                checkHealth(helper, child, 9 * 1.5);
                child.discard();
            }
        });
        finish(helper);
    }

    public static void rareSlimesCanDropExtras(GameTestHelper helper) {
        with(config -> config.rareSlime.chance = 100,
                () -> check(helper, "drops by default", dropsOfRare(helper, SLIME, Items.SLIME_BALL), 0));
        with(config -> {
            config.rareSlime.chance = 100;
            config.rareSlime.extraDrops = 7;
        }, () -> {
            check(helper, "slimeballs from a rare slime", dropsOfRare(helper, SLIME, Items.SLIME_BALL), 7);
            // Size 2 has no drops of its own.
            check(helper, "slimeballs from an ordinary slime", dropsOf(helper, spawn(helper, SLIME, 2), Items.SLIME_BALL), 0);

            // Bob from before the mod was turned off.
            final AbstractCubeMob bob = spawn(helper, SLIME, 1, EntitySpawnReason.NATURAL);
            checkBob(helper, bob, 6);
            ImprovedSlimes.config().enabled = false;
            check(helper, "slimeballs with the mod turned off", dropsOf(helper, bob, Items.SLIME_BALL), 0);
            ImprovedSlimes.config().enabled = true;

            final ServerLevel level = helper.getLevel();
            level.getGameRules().set(GameRules.MOB_DROPS, false, level.getServer());
            try {
                check(helper, "slimeballs with mob drops turned off", dropsOfRare(helper, SLIME, Items.SLIME_BALL), 0);
            } finally {
                level.getGameRules().set(GameRules.MOB_DROPS, true, level.getServer());
            }
        });
        with(config -> {
            config.rareSlime.chance = 100;
            config.rareSlime.extraDrops = 7;
            // Magma cubes of size 1 have no drops of their own. Bigger ones sometimes drop magma cream.
            config.rareSlime.size = 1;
        }, () -> check(helper, "magma cream from a rare magma cube", dropsOfRare(helper, MAGMA_CUBE, Items.MAGMA_CREAM), 7));
        finish(helper);
    }

    public static void boostsNeverStack(GameTestHelper helper) {
        with(config -> {
        }, () -> {
            final AbstractCubeMob slime = spawn(helper, SLIME, 4);
            slime.setHealth(12);
            for (int i = 0; i < 5; i++) {
                // What happens every time a slime's chunk is loaded.
                GameEvents.onEntityAdded(helper.getLevel(), slime);
            }
            check(helper, "max health", slime.getMaxHealth(), 24);
            check(helper, "health", slime.getHealth(), 12);
            checkAttribute(helper, slime, Attributes.ATTACK_DAMAGE, 4 * 1.35);
            checkAttribute(helper, slime, Attributes.KNOCKBACK_RESISTANCE, 0.5);
        });
        finish(helper);
    }

    public static void turningTheModOffRemovesEverything(GameTestHelper helper) {
        for (EntityType<? extends AbstractCubeMob> type : List.of(SLIME, MAGMA_CUBE)) {
            final AbstractCubeMob[] slime = new AbstractCubeMob[1];
            with(config -> {
            }, () -> {
                slime[0] = spawn(helper, type, 4);
                checkHealth(helper, slime[0], 24);
                slime[0].setHealth(12);
            });
            with(config -> config.enabled = false, () -> {
                GameEvents.onEntityAdded(helper.getLevel(), slime[0]);
                checkNoBoosts(helper, slime[0]);
                check(helper, "max health", slime[0].getMaxHealth(), 16);
                check(helper, "health", slime[0].getHealth(), 8);
                checkAttribute(helper, slime[0], Attributes.ATTACK_DAMAGE, 4);
                check(helper, "knockback", knockBack(slime[0]), 1);
                checkDamage(helper, type, DamageTypes.MAGIC, 6, 6);
            });
        }
        with(config -> {
            config.enabled = false;
            config.rareSlime.chance = 100;
        }, () -> {
            checkDamage(helper, SLIME, DamageTypes.MOB_ATTACK, 6, 6);
            checkDamage(helper, SLIME, DamageTypes.ON_FIRE, 6, 6);
            final AbstractCubeMob slime = spawn(helper, SLIME, 2, EntitySpawnReason.NATURAL);
            checkNotBob(helper, slime, 2);
            checkHealth(helper, slime, 4);
        });
        finish(helper);
    }

    public static void configReloadUpdatesSlimes(GameTestHelper helper) {
        final AbstractCubeMob[] slime = new AbstractCubeMob[1];
        with(config -> {
        }, () -> {
            slime[0] = spawn(helper, SLIME, 4);
            slime[0].setHealth(12);
        });
        with(config -> {
            config.health.largeSlimes = 3;
            config.boost.strength = 2;
            config.resistance.knockback = 4;
        }, () -> {
            check(helper, "max health before the reload", slime[0].getMaxHealth(), 24);
            reloadConfig(helper);
            check(helper, "max health after the reload", slime[0].getMaxHealth(), 48);
            check(helper, "health after the reload", slime[0].getHealth(), 24);
            checkAttribute(helper, slime[0], Attributes.ATTACK_DAMAGE, 8);
            checkAttribute(helper, slime[0], Attributes.KNOCKBACK_RESISTANCE, 0.75);
        });
        with(config -> config.enabled = false, () -> {
            reloadConfig(helper);
            checkNoBoosts(helper, slime[0]);
            check(helper, "health after turning the mod off", slime[0].getHealth(), 8);
        });
        finish(helper);
    }

    /** Reloads the datapacks like /reload does. The slime picks up changed settings, so it's brought up to date. */
    public static void datapackReloadUpdatesSlimes(GameTestHelper helper) {
        final AbstractCubeMob[] slime = new AbstractCubeMob[1];
        with(config -> {
        }, () -> {
            slime[0] = spawn(helper, SLIME, 4);
            slime[0].setHealth(12);
        });
        with(config -> config.health.largeSlimes = 3, () -> {
            check(helper, "max health before the reload", slime[0].getMaxHealth(), 24);
            reloadDatapacks(helper);
            check(helper, "max health after the reload", slime[0].getMaxHealth(), 48);
            check(helper, "health after the reload", slime[0].getHealth(), 24);
        });
        with(config -> config.enabled = false, () -> {
            reloadDatapacks(helper);
            checkNoBoosts(helper, slime[0]);
            check(helper, "health after turning the mod off", slime[0].getHealth(), 8);
        });
        finish(helper);
    }

    /**
     * The test above for Fabric, where /reload also reads the config file again. So this changes the settings like a
     * player does, in the file, and nothing but the reload can bring them to the slime.
     */
    public static void datapackReloadReadsTheConfigFile(GameTestHelper helper, Path configFile) {
        final String original = read(configFile);
        final AbstractCubeMob slime = spawn(helper, SLIME, 4);
        try {
            check(helper, "max health with the default settings", slime.getMaxHealth(), 24);
            slime.setHealth(12);

            write(configFile, changed(helper, original, "largeSlimes = 1.5", "largeSlimes = 3.0"));
            check(helper, "max health before the reload", slime.getMaxHealth(), 24);
            reloadDatapacks(helper);
            check(helper, "max health after the reload", slime.getMaxHealth(), 48);
            check(helper, "health after the reload", slime.getHealth(), 24);

            write(configFile, changed(helper, original, "enabled = true", "enabled = false"));
            reloadDatapacks(helper);
            checkNoBoosts(helper, slime);
            check(helper, "health after turning the mod off", slime.getHealth(), 8);
        } finally {
            write(configFile, original);
            reloadDatapacks(helper);
        }
        check(helper, "max health after putting the file back", slime.getMaxHealth(), 24);
        check(helper, "health after putting the file back", slime.getHealth(), 12);
        finish(helper);
    }

    /** Config screens show the raw translation key of every name and tooltip that isn't in the language file. */
    public static void configScreenHasNames(GameTestHelper helper) {
        final BalmConfigSchema schema = Balm.config().getSchema(ImprovedSlimesConfig.class);
        final List<String> keys = new ArrayList<>(List.of(ConfigLocalization.forTitle(ImprovedSlimes.MOD_ID), ConfigLocalization.forTitle(schema),
                ConfigLocalization.forRootCategory(schema)));
        final List<ConfiguredProperty<?>> options = new ArrayList<>(schema.rootProperties());
        for (ConfigCategory category : schema.categories()) {
            keys.add(ConfigLocalization.forCategory(category));
            keys.add(ConfigLocalization.forCategory(category) + ".tooltip");
            options.addAll(category.properties());
        }
        check(helper, !schema.categories().isEmpty() && options.size() > schema.categories().size(), "the config should have sections and options");
        for (ConfiguredProperty<?> option : options) {
            keys.add(ConfigLocalization.forProperty(option));
            keys.add(ConfigLocalization.forPropertyTooltip(option));
        }

        final JsonObject names = languageFile();
        final List<String> missing = keys.stream().filter(key -> !names.has(key)).toList();
        check(helper, missing.isEmpty(), "the language file should have " + missing);
        helper.succeed();
    }

    private static JsonObject languageFile() {
        try (InputStream file = ImprovedSlimes.class.getResourceAsStream("/assets/improved_slimes/lang/en_us.json")) {
            return JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(file), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String changed(GameTestHelper helper, String config, String from, String to) {
        check(helper, config.contains(from), "the config file should have " + from);
        return config.replace(from, to);
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void write(Path file, String content) {
        try {
            Files.writeString(file, content);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Removes the test's slimes, so a config reload in another test has nothing to do with them. */
    private static void finish(GameTestHelper helper) {
        helper.getLevel().getEntitiesOfClass(AbstractCubeMob.class, new AABB(helper.absolutePos(MIDDLE)).inflate(2)).forEach(Entity::discard);
        helper.succeed();
    }

    /** What the mod does when Balm tells it that its config was reloaded. */
    private static void reloadConfig(GameTestHelper helper) {
        GameEvents.onConfigReloaded(helper.getLevel().getServer());
    }

    /** Spawns a slime of the given size without a spawn reason, like a slime from before the mod was installed. */
    private static AbstractCubeMob spawn(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, int size) {
        return spawn(helper, type, size, null);
    }

    private static AbstractCubeMob spawn(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, int size, EntitySpawnReason reason) {
        final ServerLevel level = helper.getLevel();
        final BlockPos pos = helper.absolutePos(MIDDLE);
        final AbstractCubeMob slime = type.create(level, reason != null ? reason : EntitySpawnReason.LOAD);
        check(helper, slime != null, "can't make a slime");
        slime.setNoAi(true);
        slime.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        if (reason != null) {
            slime.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), reason, null);
        }
        slime.setSize(size, true);
        check(helper, level.addFreshEntity(slime), "can't spawn a slime");
        return slime;
    }

    /** Saves the slime and loads it again, like when its chunk is unloaded and comes back. */
    private static AbstractCubeMob saveAndLoad(GameTestHelper helper, AbstractCubeMob slime) {
        final ServerLevel level = helper.getLevel();
        final TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        slime.saveWithoutId(output);
        slime.discard();
        final AbstractCubeMob loaded = (AbstractCubeMob) slime.getType().create(level, EntitySpawnReason.LOAD);
        check(helper, loaded != null, "can't make a slime");
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), output.buildResult()));
        level.addLegacyChunkEntities(Stream.of(loaded));
        return loaded;
    }

    /** Fills the structure with stone, except for a room of this many blocks around the middle. */
    private static void fillAround(GameTestHelper helper, int radius) {
        for (int x = 0; x < 5; x++) {
            for (int y = 0; y < 5; y++) {
                for (int z = 0; z < 5; z++) {
                    final boolean room = Math.abs(x - MIDDLE.getX()) <= radius && Math.abs(z - MIDDLE.getZ()) <= radius
                            && y >= MIDDLE.getY() && y <= MIDDLE.getY() + 2 * radius;
                    helper.setBlock(new BlockPos(x, y, z), room ? Blocks.AIR : Blocks.STONE);
                }
            }
        }
    }

    private static void hurt(AbstractCubeMob slime, ResourceKey<DamageType> type, float amount) {
        final ServerLevel level = (ServerLevel) slime.level();
        slime.hurtServer(level, damageSource(level, type), amount);
    }

    private static DamageSource damageSource(ServerLevel level, ResourceKey<DamageType> type) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type));
    }

    private static ResourceKey<DamageType> testDamage(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(ImprovedSlimes.MOD_ID + "_gametest", name));
    }

    /** How much health a fresh size 4 slime loses to this much damage, through all of the game's own steps. */
    private static float damageTaken(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, ResourceKey<DamageType> damage, float amount) {
        final AbstractCubeMob slime = spawn(helper, type, 4);
        final float health = slime.getHealth();
        hurt(slime, damage, amount);
        final float taken = health - slime.getHealth();
        slime.discard();
        return taken;
    }

    /** How much health an iron golem loses when a slime of this size bumps into it. */
    private static float hitDamage(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, int size) {
        final AbstractCubeMob slime = spawn(helper, type, size);
        final ServerLevel level = helper.getLevel();
        final IronGolem golem = EntityTypes.IRON_GOLEM.create(level, EntitySpawnReason.LOAD);
        check(helper, golem != null, "can't make an iron golem");
        golem.setNoAi(true);
        golem.setPos(slime.position());
        check(helper, level.addFreshEntity(golem), "can't spawn an iron golem");
        // Slimes without AI don't hurt anything.
        slime.setNoAi(false);
        final float health = golem.getHealth();
        slime.push(golem);
        final float lost = health - golem.getHealth();
        slime.discard();
        golem.discard();
        return lost;
    }

    private static int dropsOfRare(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, Item item) {
        final AbstractCubeMob bob = spawn(helper, type, 1, EntitySpawnReason.NATURAL);
        checkBob(helper, bob, ImprovedSlimes.config().rareSlime.size);
        return dropsOf(helper, bob, item);
    }

    /** Kills the slime, and counts how many of the item it drops. Takes everything it dropped away. */
    private static int dropsOf(GameTestHelper helper, AbstractCubeMob slime, Item item) {
        hurt(slime, DamageTypes.GENERIC, 1000);
        check(helper, slime.isDeadOrDying(), "the slime should be dead");
        int count = 0;
        for (ItemEntity drop : helper.getLevel().getEntitiesOfClass(ItemEntity.class, slime.getBoundingBox().inflate(1))) {
            if (drop.getItem().is(item)) {
                count += drop.getItem().getCount();
            }
            drop.discard();
        }
        slime.discard();
        return count;
    }

    /** How much health a fresh size 4 slime loses each time poison hurts it. */
    private static float poisonDamage(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type) {
        final AbstractCubeMob slime = spawn(helper, type, 4);
        final float health = slime.getHealth();
        MobEffects.POISON.value().applyEffectTick(helper.getLevel(), slime, 0);
        final float taken = health - slime.getHealth();
        slime.discard();
        return taken;
    }

    /** Runs the whole reload, with the loader's own events. On the server's thread, this returns when it's done. */
    private static void reloadDatapacks(GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        server.reloadResources(server.getPackRepository().getSelectedIds()).join();
    }

    /** How fast a hit with a strength of 1 pushes the slime away, from a standstill. */
    private static double knockBack(AbstractCubeMob slime) {
        slime.setDeltaMovement(Vec3.ZERO);
        slime.knockback(1, 1, 0, new DamageSource(slime.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(DamageTypes.MOB_ATTACK)), 1);
        return slime.getDeltaMovement().horizontalDistance();
    }

    /** How fast a small explosion right next to a size 4 slime pushes it away, from a standstill. */
    private static double explosionKnockBack(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, ExplosionDamageCalculator explosion) {
        final AbstractCubeMob slime = spawn(helper, type, 4);
        slime.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().explode(null, null, explosion, slime.getX() + 1, slime.getY(), slime.getZ(), 1, false, Level.ExplosionInteraction.NONE);
        final double speed = slime.getDeltaMovement().horizontalDistance();
        slime.discard();
        return speed;
    }

    private static void checkDamage(GameTestHelper helper, EntityType<? extends AbstractCubeMob> type, ResourceKey<DamageType> damage, float amount, double expected) {
        check(helper, amount + " " + damage + " damage", damageTaken(helper, type, damage, amount), expected);
    }

    /** Checks the slime's max health, and that it has all of it. */
    private static void checkHealth(GameTestHelper helper, AbstractCubeMob slime, double expected) {
        check(helper, "max health at size " + slime.getSize(), slime.getMaxHealth(), expected);
        check(helper, "health at size " + slime.getSize(), slime.getHealth(), expected);
    }

    private static void checkAttribute(GameTestHelper helper, AbstractCubeMob slime, Holder<Attribute> attribute, double expected) {
        check(helper, attribute.getRegisteredName() + " at size " + slime.getSize(), slime.getAttributeValue(attribute), expected);
    }

    private static void checkNoBoosts(GameTestHelper helper, AbstractCubeMob slime) {
        for (Holder<Attribute> attribute : BOOSTED) {
            check(helper, slime.getAttribute(attribute) == null || slime.getAttribute(attribute).getModifiers().isEmpty(),
                    attribute.getRegisteredName() + " should have no modifiers");
        }
    }

    private static void checkBob(GameTestHelper helper, AbstractCubeMob slime, int size) {
        check(helper, SlimeImprovements.isRare(slime), "the slime should be rare");
        check(helper, slime.getCustomName() != null && slime.getCustomName().getString().equals("Bob"), "the rare slime should be called Bob");
        check(helper, "the size of the rare slime", slime.getSize(), size);
    }

    private static void checkNotBob(GameTestHelper helper, AbstractCubeMob slime, int size) {
        check(helper, !SlimeImprovements.isRare(slime), "the slime shouldn't be rare");
        check(helper, slime.getCustomName() == null, "the slime shouldn't have a name");
        check(helper, "the size of the slime", slime.getSize(), size);
    }

    /** Runs the action with the default settings, changed by {@code settings}, and puts every setting back after it. */
    private static void with(Consumer<ImprovedSlimesConfig> settings, Runnable action) {
        final ImprovedSlimesConfig config = ImprovedSlimes.config();
        final ImprovedSlimesConfig saved = new ImprovedSlimesConfig();
        copySettings(config, saved);
        try {
            copySettings(new ImprovedSlimesConfig(), config);
            settings.accept(config);
            action.run();
        } finally {
            copySettings(saved, config);
        }
    }

    /** Copies every setting, and the settings in every section. */
    private static void copySettings(Object from, Object to) {
        try {
            for (Field setting : from.getClass().getFields()) {
                if (Modifier.isStatic(setting.getModifiers())) {
                    continue;
                }
                if (setting.getType().isPrimitive()) {
                    setting.set(to, setting.get(from));
                } else {
                    copySettings(setting.get(from), setting.get(to));
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void check(GameTestHelper helper, String what, double actual, double expected) {
        check(helper, Math.abs(actual - expected) < 0.001, what + " should be " + expected + ", not " + actual);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, Component.literal(message));
    }

    private ImprovedSlimesGameTests() {
    }
}
