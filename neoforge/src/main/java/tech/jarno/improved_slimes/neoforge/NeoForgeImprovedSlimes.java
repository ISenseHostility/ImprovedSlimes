package tech.jarno.improved_slimes.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

@Mod(ImprovedSlimes.MOD_ID)
public class NeoForgeImprovedSlimes {
    public NeoForgeImprovedSlimes(ModContainer modContainer, IEventBus modEventBus) {
        Balm.initializeMod(ImprovedSlimes.MOD_ID, new NeoForgeLoadContext(modContainer, modEventBus), new ImprovedSlimes(false));
        NeoForge.EVENT_BUS.addListener(NeoForgeImprovedSlimes::onIncomingDamage);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        event.setAmount(GameEvents.onLivingDamage(event.getEntity(), event.getSource(), event.getAmount()));
    }
}
