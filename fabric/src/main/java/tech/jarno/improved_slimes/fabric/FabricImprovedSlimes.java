package tech.jarno.improved_slimes.fabric;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

public class FabricImprovedSlimes implements ModInitializer {
    @Override
    public void onInitialize() {
        // Fabric API has no event to change damage, so this uses Balm's. The spawn reason comes from MobMixin.
        Balm.initializeMod(ImprovedSlimes.MOD_ID, FabricLoadContext.INSTANCE,
                new ImprovedSlimes(true, mob -> ((SpawnReasonHolder) mob).improved_slimes$getSpawnReason()));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            // The slimes are updated after this, so they get the new settings right away.
            ImprovedSlimes.reloadConfigFile();
            GameEvents.onDatapacksReloaded(server);
        });
    }
}
