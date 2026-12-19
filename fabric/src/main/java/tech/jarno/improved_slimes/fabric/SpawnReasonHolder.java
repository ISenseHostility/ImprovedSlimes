package tech.jarno.improved_slimes.fabric;

import net.minecraft.world.entity.EntitySpawnReason;
import org.jspecify.annotations.Nullable;

/** Added to every mob by {@link tech.jarno.improved_slimes.fabric.mixin.MobMixin}. */
public interface SpawnReasonHolder {
    /** Why the mob spawned, as the game told it in {@code finalizeSpawn}, or null if it didn't. Not saved. */
    @Nullable EntitySpawnReason improved_slimes$getSpawnReason();
}
