package tech.jarno.improved_slimes.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

@Mod(ImprovedSlimes.MOD_ID)
public class ForgeImprovedSlimes {
    public ForgeImprovedSlimes(FMLJavaModLoadingContext context) {
        Balm.initializeMod(ImprovedSlimes.MOD_ID, new ForgeLoadContext(context.getModBusGroup()), new ImprovedSlimes(false, Mob::getSpawnReason));
        LivingDamageEvent.BUS.addListener(ForgeImprovedSlimes::onLivingDamage);
        EntityJoinLevelEvent.BUS.addListener(Priority.HIGHEST, ForgeImprovedSlimes::onEntityJoinLevel);
        OnDatapackSyncEvent.BUS.addListener(ForgeImprovedSlimes::onDatapackSync);
    }

    /** Fires after armor, like Balm's damage event on Fabric and LivingDamageEvent.Pre on NeoForge. */
    private static void onLivingDamage(LivingDamageEvent event) {
        event.setAmount(GameEvents.onLivingDamage(event.getEntity(), event.getSource(), event.getAmount()));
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
