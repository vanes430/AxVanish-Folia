package com.artillexstudios.axvanish;

import com.artillexstudios.axapi.AxPlugin;
import com.artillexstudios.axapi.metrics.AxMetrics;
import com.artillexstudios.axapi.utils.AsyncUtils;
import com.artillexstudios.axapi.utils.featureflags.FeatureFlags;
import com.artillexstudios.axvanish.command.AxVanishCommand;
import com.artillexstudios.axvanish.config.Config;
import com.artillexstudios.axvanish.config.Groups;
import com.artillexstudios.axvanish.config.Language;
import com.artillexstudios.axvanish.database.DataHandler;
import com.artillexstudios.axvanish.listeners.PlayerListener;
import com.artillexstudios.axvanish.placeholders.PlaceholderRegistry;
import com.artillexstudios.axvanish.utils.Permissions;
import com.artillexstudios.axvanish.utils.VanishStateManagerFactory;
import org.bukkit.Bukkit;

public final class AxVanishPlugin extends AxPlugin {

    private static AxVanishPlugin instance;
    private AxMetrics metrics;
    private VanishStateManagerFactory stateManagerFactory;
    private AxVanishCommand command;

    @Override
    public void updateFlags() {
        FeatureFlags.PLACEHOLDER_API_HOOK.set(true);
        FeatureFlags.PLACEHOLDER_API_IDENTIFIER.set("axvanish");
        FeatureFlags.ASYNC_UTILS_POOL_SIZE.set(Config.asyncUtilsThreadCount);
        FeatureFlags.ENABLE_PACKET_LISTENERS.set(true);
    }

    @Override
    public void load() {
        instance = this;

        Config.reload();
        Language.reload();
        DataHandler.setup();

        this.metrics = new AxMetrics(this, 40);
        this.metrics.start();
    }

    @Override
    public void enable() {
        Permissions.register();
        this.stateManagerFactory = new VanishStateManagerFactory(this);
        this.command = new AxVanishCommand(this);
        this.command.register();
        Groups.reload();

        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        PlaceholderRegistry.INSTANCE.register();
    }

    @Override
    public void disable() {
        if (this.metrics != null) {
            this.metrics.cancel();
        }
        AsyncUtils.stop();
    }

    public VanishStateManagerFactory stateManagerFactory() {
        return this.stateManagerFactory;
    }

    public static AxVanishPlugin instance() {
        return instance;
    }
}
