package tech.jarno.improved_slimes.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.level.Level;
import tech.jarno.improved_slimes.util.SlimeImprovements;

public class GameEvents {

    public static void onEntityAdded(Level level, Entity entity) {
        if (level.isClientSide() || !(entity instanceof AbstractCubeMob slime) || !SlimeImprovements.isSlime(slime)) {
            return;
        }

        SlimeImprovements.apply(slime);
    }

    public static float onLivingDamage(LivingEntity entity, DamageSource source, float amount) {
        if (!(entity instanceof AbstractCubeMob slime) || !SlimeImprovements.isSlime(slime)
                || slime.level().isClientSide() || !SlimeImprovements.isAffected(slime)) {
            return amount;
        }

        return SlimeImprovements.adjustDamage(source, amount);
    }

    public static boolean onLivingDeath(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof AbstractCubeMob slime && SlimeImprovements.isSlime(slime) && !slime.level().isClientSide()) {
            SlimeImprovements.onDeath(slime);
        }

        // Never stops the death, only watches it.
        return true;
    }
}
