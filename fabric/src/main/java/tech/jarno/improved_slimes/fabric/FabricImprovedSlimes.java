package tech.jarno.improved_slimes.fabric;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import tech.jarno.improved_slimes.ImprovedSlimes;

public class FabricImprovedSlimes implements ModInitializer {
    @Override
    public void onInitialize() {
        // Fabric API has no event to change damage, so this uses Balm's. The spawn reason comes from MobMixin.
        Balm.initializeMod(ImprovedSlimes.MOD_ID, FabricLoadContext.INSTANCE,
                new ImprovedSlimes(true, mob -> ((SpawnReasonHolder) mob).improved_slimes$getSpawnReason()));
    }
}
