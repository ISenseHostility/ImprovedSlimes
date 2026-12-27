package tech.jarno.improved_slimes.neoforge.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.gametest.ImprovedSlimesGameTests;
import tech.jarno.improved_slimes.gametest.ImprovedSlimesGameTests.TestCase;

/** Registers the shared game tests on NeoForge. Only part of the gametest source set, so never shipped. */
@EventBusSubscriber(modid = ImprovedSlimes.MOD_ID)
public class NeoForgeImprovedSlimesGameTests {

    @SubscribeEvent
    public static void registerTestFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> {
            for (TestCase test : ImprovedSlimesGameTests.TESTS) {
                registry.register(ImprovedSlimes.id(test.name()), test.function());
            }
        });
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(ImprovedSlimes.id("default"));
        for (TestCase test : ImprovedSlimesGameTests.TESTS) {
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, Level.OVERWORLD,
                    ImprovedSlimesGameTests.STRUCTURE, ImprovedSlimesGameTests.MAX_TICKS, 0, true, Rotation.NONE,
                    false, 1, 1, false, 0);
            event.registerTest(ImprovedSlimes.id(test.name()), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, ImprovedSlimes.id(test.name())), data));
        }
    }
}
