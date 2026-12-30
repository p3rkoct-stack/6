package dev.greekgods;

import org.bukkit.*;
import org.bukkit.generator.ChunkGenerator;

/** One void world per god with a themed starter arena. */
final class Arena {
    static final int Y = 80;

    private Arena() {}

    static World get(God god) {
        String name = "gg_" + god.name().toLowerCase(java.util.Locale.ROOT);
        World world = Bukkit.getWorld(name);
        if (world != null) return world;
        world = new WorldCreator(name).generator(new ChunkGenerator() {}).createWorld();
        if (world.getBlockAt(0, Y, 0).getType() == Material.AIR) build(world, god);
        return world;
    }

    private static void build(World w, God god) {
        for (int x = -24; x <= 24; x++) {
            for (int z = -24; z <= 24; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > 24) continue;
                boolean trim = d > 22 || (d > 11 && d < 12);
                w.getBlockAt(x, Y, z).setType(trim ? Material.WAXED_CUT_COPPER : god.floor);
                if (d > 23) w.getBlockAt(x, Y + 1, z).setType(Material.WAXED_CUT_COPPER);
            }
        }
        for (int i = 0; i < 8; i++) {
            int x = (int) Math.round(Math.cos(i * Math.PI / 4) * 17);
            int z = (int) Math.round(Math.sin(i * Math.PI / 4) * 17);
            for (int y = 1; y <= 7; y++) w.getBlockAt(x, Y + y, z).setType(god.floor);
            w.getBlockAt(x, Y + 8, z).setType(Material.SHROOMLIGHT);
        }
        temple(w, god);
        islands(w, god);
    }

    /** A colonnaded temple and throne behind the arena. */
    private static void temple(World w, God god) {
        for (int x = -10; x <= 10; x++) {
            for (int z = -42; z <= -23; z++) w.getBlockAt(x, Y, z).setType(god.floor);
        }
        for (int z = -40; z <= -26; z += 7) {
            for (int x : new int[] {-9, 9}) {
                for (int y = 1; y <= 9; y++) w.getBlockAt(x, Y + y, z).setType(Material.QUARTZ_PILLAR);
            }
        }
        for (int x = -10; x <= 10; x++) {
            for (int z = -41; z <= -25; z++) {
                if (Math.abs(x) >= 8 || z <= -39 || z >= -27) w.getBlockAt(x, Y + 10, z).setType(Material.WAXED_CUT_COPPER);
            }
        }
        for (int x = -2; x <= 2; x++) {
            w.getBlockAt(x, Y + 1, -37).setType(Material.GOLD_BLOCK);
            if (Math.abs(x) == 2) w.getBlockAt(x, Y + 2, -37).setType(Material.GOLD_BLOCK);
            for (int y = 1; y <= 4; y++) w.getBlockAt(x, Y + y, -38).setType(Material.GILDED_BLACKSTONE);
        }
    }

    /** Themed islands floating around the arena. */
    private static void islands(World w, God god) {
        Material accent = switch (god) {
            case HADES -> Material.CRYING_OBSIDIAN;
            case ZEUS -> Material.GOLD_BLOCK;
            case POSEIDON -> Material.SEA_LANTERN;
            case ARES -> Material.MAGMA_BLOCK;
            case ATHENA -> Material.CHISELED_QUARTZ_BLOCK;
            case APOLLO -> Material.GLOWSTONE;
        };
        for (int i = 0; i < 6; i++) {
            int cx = (int) Math.round(Math.cos(i * Math.PI / 3) * 40);
            int cz = (int) Math.round(Math.sin(i * Math.PI / 3) * 40);
            int cy = Y + (i % 3) * 6 - 4;
            for (int depth = 0; depth < 4; depth++) {
                int r = 5 - depth;
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (x * x + z * z <= r * r) w.getBlockAt(cx + x, cy - depth, cz + z).setType(god.floor);
                    }
                }
            }
            for (int y = 1; y <= 3 + i % 3; y++) w.getBlockAt(cx, cy + y, cz).setType(accent);
        }
    }
}
