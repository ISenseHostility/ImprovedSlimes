package tech.jarno.improved_slimes.event;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.ConfigReloadedEvent;
import net.blay09.mods.balm.api.event.EntityAddedEvent;
import net.blay09.mods.balm.api.event.LivingDamageEvent;
import net.blay09.mods.balm.api.event.LivingDeathEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Slime;
import tech.jarno.improved_slimes.util.SlimeImprovements;

import java.util.ArrayList;
import java.util.List;

public class GameEvents {

    /**
     * Every slime goes through {@link SlimeImprovements#onAdded}, also ones the mod leaves alone, so a mob that was taken
     * out of the affected tag loses its boosts.
     */
    public static void onEntityAdded(EntityAddedEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Slime slime)) {
            return;
        }

        SlimeImprovements.onAdded(slime);
    }

    /**
     * Called on Forge and NeoForge when an entity comes from a save, before it's added to the level. Fabric doesn't need
     * it: there, a slime from a save doesn't know why it spawned.
     */
    public static void onEntityLoaded(Entity entity) {
        if (entity instanceof Slime slime && !slime.level().isClientSide()) {
            SlimeImprovements.onLoaded(slime);
        }
    }

    /**
     * Brings every loaded slime up to date with a reloaded config, so changes don't wait for chunks to reload. Forge
     * and NeoForge reload the config from their file watcher's thread and config screens save on the client's thread,
     * so the slimes are changed on the server's thread. Without a server (a client playing on someone else's server),
     * there's nothing to do.
     *
     * @param configId the id of our config, to tell its reloads apart from other mods'
     */
    public static void onConfigReloaded(ConfigReloadedEvent event, ResourceLocation configId) {
        // Every Balm version names the config that was reloaded, but the event can be made without one.
        if (event.getSchema() != null && !event.getSchema().identifier().equals(configId)) {
            return;
        }

        final MinecraftServer server = Balm.getHooks().getServer();
        if (server == null) {
            return;
        }

        server.execute(() -> updateLoadedSlimes(server));
    }

    /**
     * Called on the server's thread after {@code /reload}, once the tags are up to date, so a change to the affected tag
     * doesn't wait for chunks to reload either. The loaders' entrypoints call this from their own events.
     */
    public static void onDatapacksReloaded(MinecraftServer server) {
        updateLoadedSlimes(server);
    }

    /**
     * Called on the server's thread when the settings changed without Balm's event for it. That's what happens on Fabric,
     * where a config screen saves the config without telling anyone.
     */
    public static void onSettingsChanged(MinecraftServer server) {
        updateLoadedSlimes(server);
    }

    private static void updateLoadedSlimes(MinecraftServer server) {
        final List<Slime> slimes = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof Slime slime && slime.isAlive()) {
                    slimes.add(slime);
                }
            }
        }

        slimes.forEach(SlimeImprovements::apply);
    }

    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Slime slime) || slime.level().isClientSide() || !SlimeImprovements.isAffected(slime)) {
            return;
        }

        event.setDamageAmount(SlimeImprovements.adjustDamage(slime, event.getDamageSource(), event.getDamageAmount()));
    }

    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Slime slime && !slime.level().isClientSide()) {
            SlimeImprovements.onDeath(slime);
        }
    }
}
