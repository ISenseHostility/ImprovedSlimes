package tech.jarno.improved_slimes.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tech.jarno.improved_slimes.ImprovedSlimes;
import tech.jarno.improved_slimes.event.GameEvents;

@Mod(ImprovedSlimes.MOD_ID)
public class ForgeImprovedSlimes {
    public ForgeImprovedSlimes(FMLJavaModLoadingContext context) {
        Balm.initializeMod(ImprovedSlimes.MOD_ID, new ForgeLoadContext(context.getModBusGroup()), new ImprovedSlimes(false));
        LivingDamageEvent.BUS.addListener(ForgeImprovedSlimes::onLivingDamage);
    }

    private static void onLivingDamage(LivingDamageEvent event) {
        event.setAmount(GameEvents.onLivingDamage(event.getEntity(), event.getSource(), event.getAmount()));
    }
}
