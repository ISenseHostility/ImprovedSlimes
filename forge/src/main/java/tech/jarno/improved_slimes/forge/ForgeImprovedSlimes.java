package tech.jarno.improved_slimes.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tech.jarno.improved_slimes.ImprovedSlimes;

@Mod(ImprovedSlimes.MOD_ID)
public class ForgeImprovedSlimes {
    // FMLJavaModLoadingContext.get() works on every Forge 47 build; the constructor parameter replacing it doesn't.
    @SuppressWarnings("removal")
    public ForgeImprovedSlimes() {
        final var context = new ForgeLoadContext(FMLJavaModLoadingContext.get().getModEventBus());
        Balm.initializeMod(ImprovedSlimes.MOD_ID, context, new ImprovedSlimes(Mob::getSpawnType));
    }
}
