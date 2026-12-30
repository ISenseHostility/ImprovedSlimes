package tech.jarno.improved_slimes.event;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import tech.jarno.improved_slimes.util.SlimeImprovements;

import java.util.ArrayList;
import java.util.List;

public class GameEvents {

    /**
     * Every cube mob goes through {@link SlimeImprovements#onAdded}, also ones the mod leaves alone, so a mob that was
     * taken out of the affected tag loses its boosts.
     */
    public static void onEntityAdded(Level level, Entity entity) {
        if (level.isClientSide() || !(entity instanceof AbstractCubeMob slime)) {
            return;
        }

        SlimeImprovements.onAdded(slime);
    }

    /**
     * Called on Forge and NeoForge when an entity comes from a save, before it's added to the level. Fabric doesn't need
     * it: there, a slime from a save doesn't know why it spawned.
     */
    public static void onEntityLoaded(Entity entity) {
        if (entity instanceof AbstractCubeMob slime && !slime.level().isClientSide()) {
            SlimeImprovements.onLoaded(slime);
        }
    }

    /**
     * Brings every loaded slime up to date with a reloaded config, so changes don't wait for chunks to reload. Forge
     * and NeoForge reload the config from their file watcher's thread and config screens save on the client's thread,
     * so the slimes are changed on the server's thread. Without a server (a client playing on someone else's server),
     * there's nothing to do.
     */
    public static void onConfigReloaded(@Nullable MinecraftServer server) {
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

    private static void updateLoadedSlimes(MinecraftServer server) {
        final List<AbstractCubeMob> slimes = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof AbstractCubeMob slime && slime.isAlive()) {
                    slimes.add(slime);
                }
            }
        }

        slimes.forEach(SlimeImprovements::apply);
    }

    public static float onLivingDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof AbstractCubeMob slime) || slime.level().isClientSide() || !SlimeImprovements.isAffected(slime)) {
            return amount;
        }

        return SlimeImprovements.adjustDamage(slime, source, amount);
    }

    public static boolean onLivingDeath(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof AbstractCubeMob slime && !slime.level().isClientSide()) {
            SlimeImprovements.onDeath(slime);
        }

        // Never stops the death, only watches it.
        return true;
    }
}
