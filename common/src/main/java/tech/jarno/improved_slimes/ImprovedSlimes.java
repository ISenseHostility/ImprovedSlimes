package tech.jarno.improved_slimes;

import net.blay09.mods.balm.platform.config.BalmConfig;
import net.blay09.mods.balm.platform.event.callback.EntityCallback;
import net.blay09.mods.balm.platform.event.callback.LivingEntityCallback;
import net.blay09.mods.balm.platform.module.BalmModule;
import net.minecraft.resources.Identifier;
import tech.jarno.improved_slimes.event.GameEvents;

public class ImprovedSlimes implements BalmModule {

    public static final String MOD_ID = "improved_slimes";

    /** Balm's config registry, handed to us in {@link #registerConfig}. */
    private static BalmConfig balmConfig;

    private final boolean useBalmDamageEvent;

    /**
     * @param useBalmDamageEvent whether damage is changed through Balm's damage event. Forge and NeoForge pass false and
     *                           call {@link GameEvents#onLivingDamage} from their own damage event instead. Balm's builds
     *                           for Minecraft 26.1 and 26.1.1 drop the changed amount on those loaders, and the loader's
     *                           own event does the same job on every version.
     */
    public ImprovedSlimes(boolean useBalmDamageEvent) {
        this.useBalmDamageEvent = useBalmDamageEvent;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static ImprovedSlimesConfig config() {
        final ImprovedSlimesConfig config = balmConfig.getActiveConfig(ImprovedSlimesConfig.class);
        // Balm loads the config as soon as it's registered, so this only happens if that failed.
        return config != null ? config : new ImprovedSlimesConfig();
    }

    @Override
    public Identifier getId() {
        return id("common");
    }

    @Override
    public void registerConfig(BalmConfig config) {
        balmConfig = config;
        config.registerConfig(ImprovedSlimesConfig.class);
    }

    @Override
    public void initialize() {
        EntityCallback.AddedToLevel.EVENT.register(GameEvents::onEntityAdded);
        if (useBalmDamageEvent) {
            LivingEntityCallback.Damage.Before.EVENT.register(GameEvents::onLivingDamage);
        }
    }
}
