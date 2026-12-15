package tech.jarno.improved_slimes.event;

import net.blay09.mods.balm.api.event.EntityAddedEvent;
import net.blay09.mods.balm.api.event.LivingDamageEvent;
import net.minecraft.world.entity.monster.Slime;
import tech.jarno.improved_slimes.util.SlimeImprovements;

public class GameEvents {

    public static void onEntityAdded(EntityAddedEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Slime slime)) {
            return;
        }

        SlimeImprovements.apply(slime);
    }

    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Slime slime) || slime.level().isClientSide() || !SlimeImprovements.isAffected(slime)) {
            return;
        }

        event.setDamageAmount(SlimeImprovements.adjustDamage(event.getDamageSource(), event.getDamageAmount()));
    }
}
