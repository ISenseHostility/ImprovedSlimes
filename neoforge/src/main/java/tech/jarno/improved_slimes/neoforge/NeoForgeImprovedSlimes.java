package tech.jarno.improved_slimes.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

@Mod(ImprovedSlimes.MOD_ID)
public class NeoForgeImprovedSlimes {
    public NeoForgeImprovedSlimes(ModContainer modContainer, IEventBus modEventBus) {
        Balm.initializeMod(ImprovedSlimes.MOD_ID, new NeoForgeLoadContext(modContainer, modEventBus), new ImprovedSlimes(false, Mob::getSpawnType));
        NeoForge.EVENT_BUS.addListener(NeoForgeImprovedSlimes::onLivingDamage);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, NeoForgeImprovedSlimes::onEntityJoinLevel);
        NeoForge.EVENT_BUS.addListener(NeoForgeImprovedSlimes::onDatapackSync);
    }

    /**
     * Fires after armor, like Forge's LivingDamageEvent and Balm's damage event on Fabric, so armored mobs (magma
     * cubes) take the same damage on every loader.
     */
    private static void onLivingDamage(LivingDamageEvent.Pre event) {
        event.setNewDamage(GameEvents.onLivingDamage(event.getEntity(), event.getSource(), event.getNewDamage()));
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
