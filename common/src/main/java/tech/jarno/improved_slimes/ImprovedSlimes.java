package tech.jarno.improved_slimes;

import net.blay09.mods.balm.api.config.BalmConfig;
import net.blay09.mods.balm.api.config.LoadedConfig;
import net.blay09.mods.balm.api.event.BalmEvents;
import net.blay09.mods.balm.api.event.ConfigReloadedEvent;
import net.blay09.mods.balm.api.event.EntityAddedEvent;
import net.blay09.mods.balm.api.event.LivingDamageEvent;
import net.blay09.mods.balm.api.event.LivingDeathEvent;
import net.blay09.mods.balm.api.module.BalmModule;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import tech.jarno.improved_slimes.event.GameEvents;

import java.util.function.Function;

public class ImprovedSlimes implements BalmModule {

    public static final String MOD_ID = "improved_slimes";

    /** Balm's config registry, handed to us in {@link #registerConfig}. Works the same on every Balm version. */
    private static BalmConfig balmConfig;
    /** The id of our config, to tell its reloads apart from other mods'. */
    private static ResourceLocation configId;
    /** How the loader tells why a mob spawned, handed to us by the loader's entrypoint. */
    private static Function<Mob, MobSpawnType> spawnReasons = mob -> null;

    /**
     * @param spawnReasons why a mob spawned, as the game told it in {@code finalizeSpawn}, or null if it didn't. Forge
     *                     keeps track of it itself; on Fabric a mixin does.
     */
    public ImprovedSlimes(Function<Mob, MobSpawnType> spawnReasons) {
        ImprovedSlimes.spawnReasons = spawnReasons;
    }

    // Forge 47.4 marks this constructor for removal, but it's the only way to make one on vanilla 1.20.1.
    @SuppressWarnings("removal")
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static ImprovedSlimesConfig config() {
        return balmConfig.getActiveConfig(ImprovedSlimesConfig.class);
    }

    /** The settings as Balm keeps them. Balm makes a new object each time they change, from whatever side. */
    public static LoadedConfig loadedConfig() {
        return balmConfig.getActiveConfig(configId);
    }

    public static MobSpawnType spawnReason(Mob mob) {
        return spawnReasons.apply(mob);
    }

    @Override
    public ResourceLocation getId() {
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
    public void registerEvents(BalmEvents events) {
        events.onEvent(EntityAddedEvent.class, GameEvents::onEntityAdded);
        events.onEvent(LivingDamageEvent.class, GameEvents::onLivingDamage);
        events.onEvent(LivingDeathEvent.class, GameEvents::onLivingDeath);
        events.onEvent(ConfigReloadedEvent.class, event -> GameEvents.onConfigReloaded(event, configId));
    }
}
