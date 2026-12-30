package dev.greekgods;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

public enum God {
    HADES("Hades", "God of the Underworld", EntityType.WITHER_SKELETON, 900, Color.fromRGB(150, 60, 220), Material.NETHERITE_HOE, Material.BLACKSTONE, "Scythe of Eternal Souls"),
    ZEUS("Zeus", "King of the Gods", EntityType.HUSK, 1000, Color.fromRGB(110, 200, 255), Material.TRIDENT, Material.QUARTZ_BLOCK, "Thunderbolt of Olympus"),
    POSEIDON("Poseidon", "God of the Seas", EntityType.HUSK, 950, Color.fromRGB(30, 150, 220), Material.TRIDENT, Material.PRISMARINE_BRICKS, "Trident of the Deep"),
    ARES("Ares", "God of War", EntityType.HUSK, 1000, Color.fromRGB(200, 30, 30), Material.NETHERITE_AXE, Material.RED_SANDSTONE, "Bloodrage Battleaxe"),
    ATHENA("Athena", "Goddess of Wisdom", EntityType.HUSK, 900, Color.fromRGB(245, 205, 80), Material.GOLDEN_SWORD, Material.SMOOTH_QUARTZ, "Shield of Divine Wisdom"),
    APOLLO("Apollo", "God of the Sun", EntityType.HUSK, 850, Color.fromRGB(255, 170, 30), Material.BOW, Material.CUT_SANDSTONE, "Bow of the Eternal Sun");

    public final String display, title, relic;
    public final EntityType body;
    public final double health;
    public final Color color;
    public final Material weapon, floor;

    God(String display, String title, EntityType body, double health, Color color, Material weapon, Material floor, String relic) {
        this.display = display; this.title = title; this.body = body; this.health = health;
        this.color = color; this.weapon = weapon; this.floor = floor; this.relic = relic;
    }
}
