package tech.jarno.improved_slimes.fabric;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.config.LoadedConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

public class FabricImprovedSlimes implements ModInitializer {

    /** The settings the loaded slimes were last brought up to date with. */
    private LoadedConfig appliedConfig;

    @Override
    public void onInitialize() {
        // Fabric API has no event for why a mob spawned, so MobMixin remembers it.
        Balm.initializeMod(ImprovedSlimes.MOD_ID, EmptyLoadContext.INSTANCE,
                new ImprovedSlimes(mob -> ((SpawnReasonHolder) mob).improved_slimes$getSpawnReason()));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            // The slimes are updated after this, so they get the new settings right away.
            ImprovedSlimes.reloadConfigFile();
            GameEvents.onDatapacksReloaded(server);
        });
        ServerTickEvents.END_SERVER_TICK.register(this::onServerTick);
    }

    /** Balm has no event on Fabric for a config screen that saves the config, so this looks for new settings instead. */
    private void onServerTick(MinecraftServer server) {
        final LoadedConfig config = ImprovedSlimes.loadedConfig();
        if (config != appliedConfig) {
            appliedConfig = config;
            GameEvents.onSettingsChanged(server);
        }
    }
}
