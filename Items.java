package dev.greekgods;

import java.util.List;
import org.bukkit.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

final class Items {
    private Items() {}

    /** The icon item used by menus; the model lives in the resource pack. */
    static ItemStack icon(Ability a) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setItemModel(new NamespacedKey("greekgods", a.id()));
        meta.setDisplayName(ChatColor.GOLD + a.display());
        meta.setLore(List.of(ChatColor.GRAY + a.god.display + (a.ultimate() ? " - Ultimate" : ""), ChatColor.DARK_GRAY + "Cooldown: " + a.cooldown + "s"));
        item.setItemMeta(meta);
        return item;
    }

    static ItemStack relic(GreekGodsPlugin plugin, God god) {
        ItemStack item = new ItemStack(god == God.ATHENA ? Material.SHIELD : god.weapon);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + god.relic);
        meta.setLore(List.of(ChatColor.GRAY + "Relic of " + god.display, ChatColor.YELLOW + "Sneak + right-click: divine power (15s)"));
        meta.setUnbreakable(true);
        meta.setItemModel(new NamespacedKey("greekgods", "relic_" + god.name().toLowerCase(java.util.Locale.ROOT)));
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "relic"), PersistentDataType.STRING, god.name());
        item.setItemMeta(meta);
        return item;
    }
}
