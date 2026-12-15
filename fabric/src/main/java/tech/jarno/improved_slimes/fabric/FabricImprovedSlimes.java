package tech.jarno.improved_slimes.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import tech.jarno.improved_slimes.ImprovedSlimes;

public class FabricImprovedSlimes implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(ImprovedSlimes.MOD_ID, EmptyLoadContext.INSTANCE, new ImprovedSlimes());
    }
}
