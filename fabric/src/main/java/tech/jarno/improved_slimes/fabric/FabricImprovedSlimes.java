package tech.jarno.improved_slimes.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import tech.jarno.improved_slimes.ImprovedSlimes;

public class FabricImprovedSlimes implements ModInitializer {
    @Override
    public void onInitialize() {
        // Fabric API has no event for why a mob spawned, so MobMixin remembers it.
        Balm.initializeMod(ImprovedSlimes.MOD_ID, EmptyLoadContext.INSTANCE,
                new ImprovedSlimes(mob -> ((SpawnReasonHolder) mob).improved_slimes$getSpawnReason()));
    }
}
