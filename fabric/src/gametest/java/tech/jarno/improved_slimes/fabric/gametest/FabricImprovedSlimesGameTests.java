package tech.jarno.improved_slimes.fabric.gametest;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import tech.jarno.improved_slimes.gametest.ImprovedSlimesGameTests;

/** Registers the shared game tests on Fabric. Only part of the gametest source set, so never shipped. */
public class FabricImprovedSlimesGameTests {

    private static final String STRUCTURE = ImprovedSlimesGameTests.STRUCTURE;
    private static final int MAX_TICKS = ImprovedSlimesGameTests.MAX_TICKS;

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void healthDependsOnSize(GameTestHelper helper) {
        ImprovedSlimesGameTests.healthDependsOnSize(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void slimesHitHarder(GameTestHelper helper) {
        ImprovedSlimesGameTests.slimesHitHarder(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void knockbackIsHalved(GameTestHelper helper) {
        ImprovedSlimesGameTests.knockbackIsHalved(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void explosionKnockbackIsHalved(GameTestHelper helper) {
        ImprovedSlimesGameTests.explosionKnockbackIsHalved(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void physicalDamageIsResisted(GameTestHelper helper) {
        ImprovedSlimesGameTests.physicalDamageIsResisted(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void fireAndMagicHurtMore(GameTestHelper helper) {
        ImprovedSlimesGameTests.fireAndMagicHurtMore(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void moddedMagicHurtsMore(GameTestHelper helper) {
        ImprovedSlimesGameTests.moddedMagicHurtsMore(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void moddedWeaponsAreResisted(GameTestHelper helper) {
        ImprovedSlimesGameTests.moddedWeaponsAreResisted(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void poisonHurtsMore(GameTestHelper helper) {
        ImprovedSlimesGameTests.poisonHurtsMore(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void otherDamageIsNormal(GameTestHelper helper) {
        ImprovedSlimesGameTests.otherDamageIsNormal(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void tagsDecideWhatChanges(GameTestHelper helper) {
        ImprovedSlimesGameTests.tagsDecideWhatChanges(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void magmaCubesGetTheSameBoosts(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesGetTheSameBoosts(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void magmaCubesHitHarder(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesHitHarder(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void magmaCubesHaveTheirOwnSettings(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesHaveTheirOwnSettings(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void magmaCubesCanBeLeftAlone(GameTestHelper helper) {
        ImprovedSlimesGameTests.magmaCubesCanBeLeftAlone(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void naturalSlimesBecomeBob(GameTestHelper helper) {
        ImprovedSlimesGameTests.naturalSlimesBecomeBob(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void onlyNaturalSlimesBecomeBob(GameTestHelper helper) {
        ImprovedSlimesGameTests.onlyNaturalSlimesBecomeBob(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void oldSlimesNeverBecomeBob(GameTestHelper helper) {
        ImprovedSlimesGameTests.oldSlimesNeverBecomeBob(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void bobIsMadeToFit(GameTestHelper helper) {
        ImprovedSlimesGameTests.bobIsMadeToFit(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void smallerBobsAreNotWeaker(GameTestHelper helper) {
        ImprovedSlimesGameTests.smallerBobsAreNotWeaker(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void bobsChildrenAreOrdinary(GameTestHelper helper) {
        ImprovedSlimesGameTests.bobsChildrenAreOrdinary(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void rareSlimesCanDropExtras(GameTestHelper helper) {
        ImprovedSlimesGameTests.rareSlimesCanDropExtras(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void boostsNeverStack(GameTestHelper helper) {
        ImprovedSlimesGameTests.boostsNeverStack(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void turningTheModOffRemovesEverything(GameTestHelper helper) {
        ImprovedSlimesGameTests.turningTheModOffRemovesEverything(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void configReloadUpdatesSlimes(GameTestHelper helper) {
        ImprovedSlimesGameTests.configReloadUpdatesSlimes(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void datapackReloadUpdatesSlimes(GameTestHelper helper) {
        ImprovedSlimesGameTests.datapackReloadReadsTheConfigFile(helper,
                FabricLoader.getInstance().getConfigDir().resolve("improved_slimes-common.toml"));
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void configScreenHasNames(GameTestHelper helper) {
        ImprovedSlimesGameTests.configScreenHasNames(helper);
    }

    @GameTest(template = STRUCTURE, timeoutTicks = MAX_TICKS)
    public void configScreenUpdatesSlimes(GameTestHelper helper) {
        ImprovedSlimesGameTests.configScreenUpdatesSlimes(helper,
                () -> ServerTickEvents.END_SERVER_TICK.invoker().onEndTick(helper.getLevel().getServer()));
    }
}
