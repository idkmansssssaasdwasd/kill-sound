package me.server.killsound;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ThreadLocalRandom;

public final class KillSoundPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    // PlayerDeathEvent only fires when a PLAYER dies, so mobs dying never trigger this.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (getConfig().getBoolean("require-player-killer", true)) {
            Player killer = event.getEntity().getKiller();
            if (killer == null) return;
        }

        double chance = getConfig().getDouble("chance-percent", 30.0);
        if (ThreadLocalRandom.current().nextDouble() * 100.0 >= chance) return;

        Sound sound = Sound.sound(
                Key.key(getConfig().getString("sound.key", "minecraft:entity.wither.spawn")),
                Sound.Source.MASTER,
                (float) getConfig().getDouble("sound.volume", 1.0),
                (float) getConfig().getDouble("sound.pitch", 1.0)
        );

        // Plays at each listener's own position, so everyone hears it at full volume (global).
        Bukkit.getServer().playSound(sound);
    }
}
