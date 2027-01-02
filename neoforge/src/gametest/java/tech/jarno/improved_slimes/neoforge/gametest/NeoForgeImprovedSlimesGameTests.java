package tech.jarno.improved_slimes.neoforge.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.gametest.ImprovedSlimesGameTests;

/**
 * Registers the shared game tests on NeoForge. Only part of the gametest source set, so never shipped. The holder's
 * namespace and the unprefixed template name make the structure improved_slimes:empty.
 */
@GameTestHolder(ImprovedSlimes.MOD_ID)
@PrefixGameTestTemplate(false)
public class NeoForgeImprovedSlimesGameTests {

    private static final String STRUCTURE = "empty";
    private static final int MAX_TICKS = ImprovedSlimesGameTests.MAX_TICKS;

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
