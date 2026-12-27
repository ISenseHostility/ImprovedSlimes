package tech.jarno.improved_slimes.forge.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.gametest.ImprovedSlimesGameTests;

/**
 * A test-only mod that hooks the shared GameTests into Forge. Forge only registers test functions, so the tests
 * themselves are declared as data in data/improved_slimes/test_instance, one file per entry in
 * {@link ImprovedSlimesGameTests#TESTS}.
 */
@Mod(ForgeImprovedSlimesGameTests.MOD_ID)
public final class ForgeImprovedSlimesGameTests {

    public static final String MOD_ID = "improved_slimes_gametest";

    public ForgeImprovedSlimesGameTests(FMLJavaModLoadingContext context) {
        RegisterEvent.getBus(context.getModBusGroup()).addListener(event ->
                event.register(Registries.TEST_FUNCTION, helper -> {
                    for (ImprovedSlimesGameTests.TestCase test : ImprovedSlimesGameTests.TESTS) {
                        helper.register(ImprovedSlimes.id(test.name()), test.function());
                    }
                }));
    }
}
