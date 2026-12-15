package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/** Applies race effects on join/respawn and handles race combat bonuses and GUI clicks. */
public final class RaceListener implements Listener {
    private final Main plugin;
    private final RaceManager raceManager;

    public RaceListener(Main plugin, RaceManager raceManager) {
        this.plugin = plugin;
        this.raceManager = raceManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        raceManager.applyRace(event.getPlayer());
        Race race = raceManager.getRace(event.getPlayer().getUniqueId());
        if (race != null) {
            event.getPlayer().sendMessage(Component.text("Your race: " + race.displayName(), NamedTextColor.GREEN));
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        plugin.getServer().getScheduler().runTask(plugin, () -> raceManager.applyRace(event.getPlayer()));
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        Race race = raceManager.getRace(player.getUniqueId());
        if (race != null && race.ignoresFallDamage()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        Race race = raceManager.getRace(attacker.getUniqueId());
        if (race != null && race.bonusMeleeDamage() > 0) {
            event.setDamage(event.getDamage() + race.bonusMeleeDamage());
        }
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof Player)) return;
        if (!event.getView().title().equals(Component.text(RaceMenu.TITLE))) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        int[] slots = {10, 11, 12, 14, 15, 16};
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != event.getRawSlot()) continue;
            Race race = Race.values()[i];
            raceManager.setRace(player.getUniqueId(), race);
            raceManager.applyRace(player);
            player.closeInventory();
            player.sendMessage(Component.text("You are now a " + race.displayName() + "! " + race.ability(), NamedTextColor.GREEN));
            return;
        }
    }
}
