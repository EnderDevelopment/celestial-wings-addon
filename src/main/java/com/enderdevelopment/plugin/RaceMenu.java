package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** The race selection GUI. */
public final class RaceMenu {
    public static final String TITLE = "Choose your race";

    private RaceMenu() { }

    public static void open(Player player, RaceManager manager) {
        Inventory inventory = Bukkit.createInventory(player, 27, net.kyori.adventure.text.Component.text(TITLE));
        Race current = manager.getRace(player.getUniqueId());
        int[] slots = {10, 11, 12, 14, 15, 16};
        Race[] races = Race.values();
        for (int i = 0; i < races.length; i++) {
            inventory.setItem(slots[i], iconFor(races[i], current == races[i]));
        }
        player.openInventory(inventory);
    }

    private static ItemStack iconFor(Race race, boolean selected) {
        ItemStack item = new ItemStack(race.icon());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(net.kyori.adventure.text.Component.text(race.displayName(),
                    selected ? net.kyori.adventure.text.format.NamedTextColor.YELLOW : net.kyori.adventure.text.format.NamedTextColor.GREEN));
            List<net.kyori.adventure.text.Component> lore = new ArrayList<>();
            lore.add(net.kyori.adventure.text.Component.text(race.role(), net.kyori.adventure.text.format.NamedTextColor.GRAY));
            lore.add(net.kyori.adventure.text.Component.text(race.ability(), net.kyori.adventure.text.format.NamedTextColor.WHITE));
            lore.add(net.kyori.adventure.text.Component.text(selected ? "Currently selected" : "Click to choose (permanent)",
                    net.kyori.adventure.text.format.NamedTextColor.AQUA));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
