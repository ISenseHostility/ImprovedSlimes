package tech.jarno.improved_slimes.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

@Mod(ImprovedSlimes.MOD_ID)
public class ForgeImprovedSlimes {
    // FMLJavaModLoadingContext.get() works on every Forge 47 build; the constructor parameter replacing it doesn't.
    @SuppressWarnings("removal")
    public ForgeImprovedSlimes() {
        final var context = new ForgeLoadContext(FMLJavaModLoadingContext.get().getModEventBus());
        Balm.initializeMod(ImprovedSlimes.MOD_ID, context, new ImprovedSlimes(Mob::getSpawnType));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ForgeImprovedSlimes::onEntityJoinLevel);
        MinecraftForge.EVENT_BUS.addListener(ForgeImprovedSlimes::onDatapackSync);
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
