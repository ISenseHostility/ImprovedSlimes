package tech.jarno.improved_slimes.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import tech.jarno.improved_slimes.ImprovedSlimes;

@Mod(ImprovedSlimes.MOD_ID)
public class NeoForgeImprovedSlimes {
    public NeoForgeImprovedSlimes(IEventBus modEventBus) {
        Balm.initializeMod(ImprovedSlimes.MOD_ID, new NeoForgeLoadContext(modEventBus), new ImprovedSlimes(Mob::getSpawnType));
    }
}
