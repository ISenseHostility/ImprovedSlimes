package tech.jarno.improved_slimes.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

@Mod(ImprovedSlimes.MOD_ID)
public class NeoForgeImprovedSlimes {
    public NeoForgeImprovedSlimes(IEventBus modEventBus) {
        Balm.initializeMod(ImprovedSlimes.MOD_ID, new NeoForgeLoadContext(modEventBus), new ImprovedSlimes(Mob::getSpawnType));
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, NeoForgeImprovedSlimes::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(NeoForgeImprovedSlimes::onDatapackSync);
    }

    /**
     * Fires for every entity that is added to a level, and tells which ones come from a save. This listener goes first, so
     * it's ahead of Balm's.
     */
    private static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk()) {
            GameEvents.onEntityLoaded(event.getEntity());
        }
    }

    /** Fires for every player who joins, and once without a player after /reload. */
    private static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            GameEvents.onDatapacksReloaded(event.getPlayerList().getServer());
        }
    }
}
