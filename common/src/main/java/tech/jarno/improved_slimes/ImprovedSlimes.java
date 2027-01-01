package tech.jarno.improved_slimes;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.BalmConfig;
import net.blay09.mods.balm.platform.event.callback.ConfigCallback;
import net.blay09.mods.balm.platform.event.callback.EntityCallback;
import net.blay09.mods.balm.platform.event.callback.LivingEntityCallback;
import net.blay09.mods.balm.platform.module.BalmModule;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import tech.jarno.improved_slimes.event.GameEvents;

import java.util.function.Function;

public class ImprovedSlimes implements BalmModule {

    public static final String MOD_ID = "improved_slimes";

    /** Balm's config registry, handed to us in {@link #registerConfig}. */
    private static BalmConfig balmConfig;
    /** The id of our config, to tell its reloads apart from other mods'. */
    private static @Nullable Identifier configId;
    /** How the loader tells why a mob spawned, handed to us by the loader's entrypoint. */
    private static Function<Mob, @Nullable EntitySpawnReason> spawnReasons = mob -> null;

    private final boolean useBalmDamageEvent;

    /**
     * @param useBalmDamageEvent whether damage is changed through Balm's damage event. Forge and NeoForge pass false and
     *                           call {@link GameEvents#onLivingDamage} from their own damage event instead. Balm's builds
     *                           for Minecraft 26.1 and 26.1.1 drop the changed amount on those loaders, and the loader's
     *                           own event does the same job on every version.
     * @param spawnReasons       why a mob spawned, as the game told it in {@code finalizeSpawn}, or null if it didn't.
     *                           Forge and NeoForge keep track of it themselves; on Fabric a mixin does.
     */
    public ImprovedSlimes(boolean useBalmDamageEvent, Function<Mob, @Nullable EntitySpawnReason> spawnReasons) {
        this.useBalmDamageEvent = useBalmDamageEvent;
        ImprovedSlimes.spawnReasons = spawnReasons;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static ImprovedSlimesConfig config() {
        final ImprovedSlimesConfig config = balmConfig.getActiveConfig(ImprovedSlimesConfig.class);
        // Balm loads the config as soon as it's registered, so this only happens if that failed.
        return config != null ? config : new ImprovedSlimesConfig();
    }

    public static @Nullable EntitySpawnReason spawnReason(Mob mob) {
        return spawnReasons.apply(mob);
    }

    @Override
    public Identifier getId() {
        return id("common");
    }

    @Override
    public void registerConfig(BalmConfig config) {
        balmConfig = config;
        configId = config.registerConfig(ImprovedSlimesConfig.class).identifier();
    }

    /**
     * Reads the config file again. Only for Fabric, where Balm reads the file each time a config is registered and
     * nothing else notices that it changed. Forge and NeoForge watch the file themselves.
     */
    public static void reloadConfigFile() {
        balmConfig.registerConfig(balmConfig.getSchema(ImprovedSlimesConfig.class));
    }

    @Override
    public void initialize() {
        EntityCallback.AddedToLevel.EVENT.register(GameEvents::onEntityAdded);
        LivingEntityCallback.Death.Before.EVENT.register(GameEvents::onLivingDeath);
        ConfigCallback.Reloaded.EVENT.register(schema -> {
            if (schema.identifier().equals(configId)) {
                GameEvents.onConfigReloaded(Balm.platform().server());
            }
        });
        if (useBalmDamageEvent) {
            LivingEntityCallback.Damage.Before.EVENT.register(GameEvents::onLivingDamage);
        }
    }
}
