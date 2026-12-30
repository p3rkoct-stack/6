package dev.greekgods;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

/** The six relic powers. They never hurt other players. */
final class Relics {
    private Relics() {}

    static void use(God god, Player p) {
        World w = p.getWorld();
        Location me = p.getLocation();
        Vector look = p.getEyeLocation().getDirection();
        w.playSound(me, "greekgods:" + god.name().toLowerCase(java.util.Locale.ROOT) + ".impact", 1.5f, 1f);
        switch (god) {
            case HADES -> { // Soul harvest: sweep around you and heal per soul taken
                burst(w, me, Particle.SOUL_FIRE_FLAME, 5);
                int hits = 0;
                for (Entity e : w.getNearbyEntities(me, 5, 3, 5)) if (strike(p, e, 14)) hits++;
                p.setHealth(Math.min(p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue(), p.getHealth() + hits * 3));
            }
            case ZEUS -> { // Chain lightning: up to five enemies where you aim
                var block = p.getTargetBlockExact(30);
                Location at = block != null ? block.getLocation() : me.clone().add(look.clone().multiply(20));
                w.strikeLightningEffect(at);
                int count = 0;
                for (Entity e : w.getNearbyEntities(at, 8, 5, 8)) {
                    if (count < 5 && strike(p, e, 18)) { w.strikeLightningEffect(e.getLocation()); count++; }
                }
            }
            case POSEIDON -> { // Tidal surge: throws everything in front of you
                Vector flat = look.clone().setY(0).normalize();
                for (int i = 1; i <= 10; i++) w.spawnParticle(Particle.SPLASH, me.clone().add(flat.clone().multiply(i)), 60, i * 0.25, 0.5, i * 0.25);
                for (Entity e : w.getNearbyEntities(me, 10, 4, 10)) {
                    Vector to = e.getLocation().toVector().subtract(me.toVector()).setY(0);
                    if (to.lengthSquared() > 0.1 && to.normalize().dot(flat) > 0.6 && strike(p, e, 12)) e.setVelocity(flat.clone().multiply(1.8).setY(0.7));
                }
            }
            case ARES -> { // War frenzy: a slam, then strength and speed
                burst(w, me, Particle.FLAME, 4);
                for (Entity e : w.getNearbyEntities(me, 4, 3, 4)) strike(p, e, 12);
                p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 160, 1));
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 160, 1));
            }
            case ATHENA -> { // Aegis: near-immunity and a shield bash
                burst(w, me, Particle.WAX_OFF, 2);
                p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 3));
                p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 200, 1));
                for (Entity e : w.getNearbyEntities(me, 3, 2, 3)) {
                    if (strike(p, e, 6)) e.setVelocity(e.getLocation().toVector().subtract(me.toVector()).setY(0.4).normalize());
                }
            }
            case APOLLO -> { // Sun lance: a piercing beam
                java.util.Set<java.util.UUID> done = new java.util.HashSet<>();
                for (int i = 1; i <= 30; i++) {
                    Location at = p.getEyeLocation().add(look.clone().multiply(i));
                    if (!at.getBlock().isPassable()) break;
                    w.spawnParticle(Particle.END_ROD, at, 4, 0.1, 0.1, 0.1, 0.01);
                    for (Entity e : w.getNearbyEntities(at, 1.2, 1.2, 1.2)) {
                        if (done.add(e.getUniqueId()) && strike(p, e, 20)) e.setFireTicks(100);
                    }
                }
            }
        }
    }

    private static boolean strike(Player source, Entity target, double damage) {
        if (target instanceof Player || !(target instanceof LivingEntity living)) return false;
        living.damage(damage, source);
        return true;
    }

    private static void burst(World w, Location c, Particle particle, double radius) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            w.spawnParticle(particle, c.clone().add(Math.cos(a) * radius, 0.4, Math.sin(a) * radius), 3, 0.1, 0.2, 0.1, 0);
        }
    }
}
