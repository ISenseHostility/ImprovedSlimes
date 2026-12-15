package tech.jarno.improved_slimes;

import net.blay09.mods.balm.api.config.BalmConfig;
import net.blay09.mods.balm.api.event.BalmEvents;
import net.blay09.mods.balm.api.event.EntityAddedEvent;
import net.blay09.mods.balm.api.event.LivingDamageEvent;
import net.blay09.mods.balm.api.module.BalmModule;
import net.minecraft.resources.ResourceLocation;
import tech.jarno.improved_slimes.event.GameEvents;

public class ImprovedSlimes implements BalmModule {

    public static final String MOD_ID = "improved_slimes";

    /** Balm's config registry, handed to us in {@link #registerConfig}. Works the same on every Balm version. */
    private static BalmConfig balmConfig;

    // Forge 47.4 marks this constructor for removal, but it's the only way to make one on vanilla 1.20.1.
    @SuppressWarnings("removal")
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static ImprovedSlimesConfig config() {
        return balmConfig.getActiveConfig(ImprovedSlimesConfig.class);
    }

    @Override
    public ResourceLocation getId() {
        return id("common");
    }

    @Override
    public void registerConfig(BalmConfig config) {
        balmConfig = config;
        config.registerConfig(ImprovedSlimesConfig.class);
    }

    @Override
    public void registerEvents(BalmEvents events) {
        events.onEvent(EntityAddedEvent.class, GameEvents::onEntityAdded);
        events.onEvent(LivingDamageEvent.class, GameEvents::onLivingDamage);
    }
}
