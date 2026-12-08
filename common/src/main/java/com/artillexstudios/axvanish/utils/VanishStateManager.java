package com.artillexstudios.axvanish.utils;

import com.artillexstudios.axapi.scheduler.Scheduler;
import com.artillexstudios.axapi.utils.logging.LogUtils;
import com.artillexstudios.axvanish.api.AxVanishAPI;
import com.artillexstudios.axvanish.api.users.User;
import com.artillexstudios.axvanish.config.Config;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

public final class VanishStateManager {

    private static final Runnable RETIRED = () -> {
        // Player logged out before the scheduled visibility task ran.
    };

    private final JavaPlugin plugin;
    private final User user;

    public VanishStateManager(JavaPlugin plugin, User user) {
        this.plugin = plugin;
        this.user = user;
    }

    public void updateViewers(boolean current) {
        Player player = this.user.onlinePlayer();
        if (player == null) {
            return;
        }

        if (Config.debug) {
            LogUtils.debug("Called updateViewers for user {}, current: {}", player.getName(), current);
        }

        if (current ^ !player.isVisibleByDefault()) {
            if (Config.debug) {
                LogUtils.debug("Vanish state changed!");
            }
            if (current) {
                player.setMetadata("vanished", new FixedMetadataValue(this.plugin, true));
            } else {
                player.removeMetadata("vanished", this.plugin);
            }
            player.setVisibleByDefault(!current);
            try {
                player.setCollidable(!current);
            } catch (NoSuchMethodError ignored) {
            }
            try {
                player.setAffectsSpawning(!current);
            } catch (NoSuchMethodError ignored) {
            }
        }

        for (User online : AxVanishAPI.instance().online()) {
            Player onlinePlayer = online.onlinePlayer();
            if (onlinePlayer == null) {
                continue;
            }

            if (Config.debug) {
                LogUtils.debug("Can {} see {}: {}", onlinePlayer.getName(), player.getName(), online.canSee(this.user));
            }
            // Visibility is mutated on the viewer's own region thread.
            if (online.canSee(this.user)) {
                Scheduler.get().run(onlinePlayer, task -> onlinePlayer.showPlayer(this.plugin, player), RETIRED);
            } else {
                Scheduler.get().run(onlinePlayer, task -> onlinePlayer.hidePlayer(this.plugin, player), RETIRED);
            }

            if (Config.debug) {
                LogUtils.debug("Can {} see {}: {}", player.getName(), onlinePlayer.getName(), this.user.canSee(online));
            }
            if (this.user.canSee(online)) {
                Scheduler.get().run(player, task -> player.showPlayer(this.plugin, onlinePlayer), RETIRED);
            } else {
                Scheduler.get().run(player, task -> player.hideEntity(this.plugin, onlinePlayer), RETIRED);
            }
        }
    }
}
