package tech.jarno.improved_slimes.forge.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.GameTestPrefix;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.gametest.ImprovedSlimesGameTests;

/**
 * A test-only mod that registers the shared game tests on Forge. Only part of the gametest source set, so never
 * shipped. Templates with a namespace, like improved_slimes:empty, are used as they are. The prefix makes the test
 * names start with improved_slimes, which is what forge.enabledGameTestNamespaces lets through.
 */
@Mod(ForgeImprovedSlimesGameTests.MOD_ID)
@GameTestPrefix(ImprovedSlimes.MOD_ID)
public class ForgeImprovedSlimesGameTests {

    public static final String MOD_ID = "improved_slimes_gametest";
    private static final String STRUCTURE = ImprovedSlimesGameTests.STRUCTURE;
    private static final int MAX_TICKS = ImprovedSlimesGameTests.MAX_TICKS;

    public ForgeImprovedSlimesGameTests(FMLJavaModLoadingContext context) {
        context.getModEventBus().addListener((RegisterGameTestsEvent event) -> event.register(ForgeImprovedSlimesGameTests.class));
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void healthDependsOnSize(GameTestHelper helper) {
        ImprovedSlimesGameTests.healthDependsOnSize(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void slimesHitHarder(GameTestHelper helper) {
        ImprovedSlimesGameTests.slimesHitHarder(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void knockbackIsHalved(GameTestHelper helper) {
        ImprovedSlimesGameTests.knockbackIsHalved(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void explosionKnockbackIsHalved(GameTestHelper helper) {
        ImprovedSlimesGameTests.explosionKnockbackIsHalved(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void physicalDamageIsResisted(GameTestHelper helper) {
        ImprovedSlimesGameTests.physicalDamageIsResisted(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void fireAndMagicHurtMore(GameTestHelper helper) {
        ImprovedSlimesGameTests.fireAndMagicHurtMore(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void moddedMagicHurtsMore(GameTestHelper helper) {
        ImprovedSlimesGameTests.moddedMagicHurtsMore(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void moddedWeaponsAreResisted(GameTestHelper helper) {
        ImprovedSlimesGameTests.moddedWeaponsAreResisted(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void poisonHurtsMore(GameTestHelper helper) {
        ImprovedSlimesGameTests.poisonHurtsMore(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void otherDamageIsNormal(GameTestHelper helper) {
        ImprovedSlimesGameTests.otherDamageIsNormal(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void tagsDecideWhatChanges(GameTestHelper helper) {
        ImprovedSlimesGameTests.tagsDecideWhatChanges(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void magmaCubesGetTheSameBoosts(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesGetTheSameBoosts(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void magmaCubesHitHarder(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesHitHarder(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void magmaCubesHaveTheirOwnSettings(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesHaveTheirOwnSettings(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void magmaCubesCanBeLeftAlone(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesCanBeLeftAlone(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void naturalSlimesBecomeBob(GameTestHelper helper) {
        ImprovedSlimesGameTests.naturalSlimesBecomeBob(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void onlyNaturalSlimesBecomeBob(GameTestHelper helper) {
        ImprovedSlimesGameTests.onlyNaturalSlimesBecomeBob(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void oldSlimesNeverBecomeBob(GameTestHelper helper) {
        ImprovedSlimesGameTests.oldSlimesNeverBecomeBob(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void bobIsMadeToFit(GameTestHelper helper) {
        ImprovedSlimesGameTests.bobIsMadeToFit(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void smallerBobsAreNotWeaker(GameTestHelper helper) {
        ImprovedSlimesGameTests.smallerBobsAreNotWeaker(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void bobsChildrenAreOrdinary(GameTestHelper helper) {
        ImprovedSlimesGameTests.bobsChildrenAreOrdinary(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void rareSlimesCanDropExtras(GameTestHelper helper) {
        ImprovedSlimesGameTests.rareSlimesCanDropExtras(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void boostsNeverStack(GameTestHelper helper) {
        ImprovedSlimesGameTests.boostsNeverStack(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void turningTheModOffRemovesEverything(GameTestHelper helper) {
        ImprovedSlimesGameTests.turningTheModOffRemovesEverything(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void configReloadUpdatesSlimes(GameTestHelper helper) {
        ImprovedSlimesGameTests.configReloadUpdatesSlimes(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void datapackReloadUpdatesSlimes(GameTestHelper helper) {
        ImprovedSlimesGameTests.datapackReloadUpdatesSlimes(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public static void configScreenHasNames(GameTestHelper helper) {
        ImprovedSlimesGameTests.configScreenHasNames(helper);
    }
}
