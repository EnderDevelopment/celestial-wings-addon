package com.enderdevelopment.plugin;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

import java.util.UUID;

/** Stores and applies the race of every player, persisted in the plugin config. */
public final class RaceManager {
    private final Main plugin;

    public RaceManager(Main plugin) {
        this.plugin = plugin;
    }

    public Race getRace(UUID playerId) {
        return Race.fromName(plugin.getConfig().getString("players." + playerId));
    }

    public void setRace(UUID playerId, Race race) {
        plugin.getConfig().set("players." + playerId, race == null ? null : race.name());
        plugin.saveConfig();
    }

    /** Removes all race effects and attributes, then applies the current race. */
    public void applyRace(Player player) {
        clearRaceEffects(player);
        Race race = getRace(player.getUniqueId());
        if (race == null) return;
        for (var effect : race.effects()) {
            player.addPotionEffect(effect);
        }
        if (race == Race.BEAR) {
            AttributeInstance attribute = player.getAttribute(Attribute.MAX_HEALTH);
            if (attribute != null) {
                attribute.setBaseValue(24.0);
            }
        }
    }

    /** Removes every effect and attribute any race could have granted. */
    public void clearRaceEffects(Player player) {
        for (Race race : Race.values()) {
            for (var effect : race.effects()) {
                player.removePotionEffect(effect.getType());
            }
        }
        AttributeInstance attribute = player.getAttribute(Attribute.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(20.0);
        }
    }
}
