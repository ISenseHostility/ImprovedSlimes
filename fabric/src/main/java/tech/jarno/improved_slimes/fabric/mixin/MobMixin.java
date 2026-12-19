package tech.jarno.improved_slimes.fabric.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.improved_slimes.fabric.SpawnReasonHolder;

/** Remembers why a mob spawned, like Forge does on its own. Fabric API has no event for it. */
@Mixin(Mob.class)
public abstract class MobMixin implements SpawnReasonHolder {

    @Unique
    private MobSpawnType improved_slimes$spawnReason;

    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void improved_slimes$rememberSpawnReason(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason,
                                                    SpawnGroupData groupData, CompoundTag tag, CallbackInfoReturnable<SpawnGroupData> callback) {
        this.improved_slimes$spawnReason = spawnReason;
    }

    @Override
    public MobSpawnType improved_slimes$getSpawnReason() {
        return this.improved_slimes$spawnReason;
    }
}
