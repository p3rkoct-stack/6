package dev.greekgods;

import java.util.List;
import java.util.Random;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

/** All 36 abilities. Every damaging hit is telegraphed so players can dodge. */
final class Abilities {
    private static final Random RANDOM = new Random();

    private Abilities() {}

    static void cast(Boss b, Ability a) {
        Location me = b.entity.getLocation();
        List<Player> targets = b.targets(40);
        if (targets.isEmpty()) return;
        Player one = targets.get(RANDOM.nextInt(targets.size()));
        switch (a) {
            case SOUL_REAPER -> { b.sound(me, "entity.wither.shoot", 0.5f); wave(b, one, Particle.SOUL_FIRE_FLAME, 14, 3.0); }
            case SOUL_CHAINS -> targets.stream().limit(3).forEach(p -> hold(b, p, 50, 2, "block.chain.place"));
            case UNDERWORLD_ARMY -> { b.sound(me, "entity.wither.ambient", 0.6f); b.summon(EntityType.WITHER_SKELETON, 2, "Undead Warrior", 30); b.summon(EntityType.SKELETON, 3, "Skeleton Knight", 24); }
            case DEATHS_GRASP -> blast(b, one.getLocation(), 3.5, 30, 14, Particle.SQUID_INK, "entity.warden.attack_impact");
            case SHADOW_TELEPORT -> {
                b.entity.getWorld().spawnParticle(Particle.REVERSE_PORTAL, me, 60, 0.5, 1, 0.5, 0.1);
                Location behind = one.getLocation().subtract(one.getLocation().getDirection().setY(0).normalize().multiply(2.5));
                behind.setY(one.getLocation().getY());
                if (behind.getBlock().isPassable()) b.entity.teleport(behind);
                b.sound(behind, "entity.enderman.teleport", 0.5f);
                blast(b, b.entity.getLocation(), 4, 15, 12, Particle.SWEEP_ATTACK, "entity.player.attack.sweep");
            }
            case ETERNAL_DEATH -> {
                targets.forEach(p -> p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 160, 0)));
                b.summon(EntityType.WITHER_SKELETON, 5, "Damned Soul", 30);
                rain(b, 24, 6, 3, 14, Particle.SOUL_FIRE_FLAME, "entity.generic.explode");
            }
            case DIVINE_LIGHTNING -> bolt(b, one.getLocation(), 2.5, 25, 14);
            case THUNDERSTORM -> b.repeat(1, 8, 14, i -> bolt(b, around(b, 14), 2.5, 16, 10));
            case SKY_JUDGMENT -> b.repeat(1, 14, 5, i -> b.targets(40).forEach(p -> bolt(b, p.getLocation(), 2, 18, 9)));
            case WIND_OF_OLYMPUS -> {
                b.sound(me, "item.elytra.flying", 1.5f);
                ring(b, me, 10, Particle.CLOUD);
                b.later(20, () -> b.targets(10).forEach(p -> { hit(b, p, 6); p.setVelocity(new Vector(0, 1.3, 0)); }));
            }
            case THUNDER_SPEAR -> line(b, one, Particle.ELECTRIC_SPARK, at -> blast(b, at, 4, 8, 16, Particle.EXPLOSION, "entity.lightning_bolt.impact"));
            case WRATH_OF_OLYMPUS -> {
                targets.forEach(p -> p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 140, 0)));
                b.repeat(30, 5, 24, i -> bolt(b, around(b, 18), 3, 18, 14));
            }
            case TIDAL_CRUSH -> { b.sound(me, "entity.elder_guardian.curse", 0.7f); wave(b, one, Particle.SPLASH, 12, 5.0); }
            case TRIDENT_STORM -> b.repeat(1, 8, 6, i -> line(b, one, Particle.BUBBLE_POP, at -> blast(b, at, 2, 1, 9, Particle.SPLASH, "item.trident.hit_ground")));
            case OCEAN_PRISON -> hold(b, one, 60, 3, "block.bubble_column.upwards_ambient");
            case SEAQUAKE -> {
                blockDust(b, me, Material.PRISMARINE);
                ring(b, me, 12, Particle.SPLASH);
                b.later(30, () -> b.targets(12).forEach(p -> { if (p.isOnGround()) { hit(b, p, 14); p.setVelocity(new Vector(0, 0.6, 0)); } }));
                b.sound(me, "entity.warden.sonic_boom", 0.5f);
            }
            case LEVIATHAN_SUMMON -> { b.summon(EntityType.GUARDIAN, 1, "Spawn of Leviathan", 80); rain(b, 6, 8, 4, 12, Particle.BUBBLE_POP, "entity.elder_guardian.hurt"); }
            case WRATH_OF_THE_DEEP -> {
                b.sound(me, "entity.elder_guardian.curse", 0.5f);
                b.repeat(1, 40, 3, i -> b.targets(40).stream().findAny().ifPresent(p -> wave(b, p, Particle.SPLASH, 18, 8.0)));
                b.summon(EntityType.ELDER_GUARDIAN, 1, "Sea Serpent", 150);
            }
            case BLOOD_RAGE -> {
                int level = b.entity.getHealth() < b.god.health / 2 ? 1 : 0;
                buff(b, PotionEffectType.SPEED, level);
                buff(b, PotionEffectType.STRENGTH, level);
                b.sound(me, "entity.ravager.roar", 0.8f);
            }
            case WAR_CRY -> {
                ring(b, me, 9, Particle.CRIT);
                b.sound(me, "event.raid.horn", 0.8f);
                b.later(30, () -> b.targets(9).forEach(p -> { hit(b, p, 10); push(b, p, 1.6); }));
            }
            case DIVINE_CLEAVE -> blast(b, me.clone().add(me.getDirection().setY(0).normalize().multiply(3)), 4, 20, 18, Particle.EXPLOSION, "item.mace.smash_ground_heavy");
            case ARMY_OF_WAR -> { b.sound(me, "event.raid.horn", 0.6f); b.summon(EntityType.VINDICATOR, 4, "Elite Hoplite", 40); }
            case BERSERKER_CHARGE -> {
                Vector dir = one.getLocation().toVector().subtract(me.toVector()).setY(0).normalize();
                b.sound(me, "entity.ravager.roar", 1.2f);
                b.later(20, () -> {
                    b.entity.setVelocity(dir.clone().multiply(2).setY(0.3));
                    b.repeat(1, 2, 6, i -> {
                        b.entity.getWorld().spawnParticle(Particle.FLAME, b.entity.getLocation(), 12, 0.5, 0.5, 0.5, 0.02);
                        b.targets(3).forEach(p -> { hit(b, p, 14); push(b, p, 1.2); });
                    });
                });
            }
            case GOD_OF_WAR -> {
                buff(b, PotionEffectType.STRENGTH, 2);
                buff(b, PotionEffectType.SPEED, 1);
                b.summon(EntityType.VINDICATOR, 6, "Divine Warrior", 40);
                rain(b, 16, 8, 3, 14, Particle.FLAME, "entity.generic.explode");
            }
            case DIVINE_COUNTER -> {
                b.counterUntil = b.ticks + 60;
                b.sound(me, "item.shield.block", 0.6f);
                b.repeat(1, 4, 15, i -> ring(b, b.entity.getLocation(), 1.6, Particle.WAX_OFF));
            }
            case SPEAR_OF_WISDOM -> line(b, one, Particle.END_ROD, at -> blast(b, at, 1.8, 3, 20, Particle.CRIT, "item.trident.hit"));
            case TACTICAL_TRAP -> {
                for (Player p : targets) {
                    Location trap = p.getLocation().add(p.getLocation().getDirection().setY(0).multiply(3));
                    boolean[] sprung = {false};
                    b.repeat(20, 5, 60, i -> {
                        if (sprung[0]) return;
                        if (i % 4 == 0) ring(b, trap, 1.2, Particle.WAX_OFF);
                        if (b.targets(40).stream().anyMatch(q -> q.getLocation().distanceSquared(trap) < 2.5)) {
                            sprung[0] = true;
                            blast(b, trap, 2.5, 8, 16, Particle.EXPLOSION, "block.stone_pressure_plate.click_on");
                        }
                    });
                }
            }
            case GOLDEN_GUARDIANS -> { b.sound(me, "block.beacon.activate", 0.8f); b.summon(EntityType.IRON_GOLEM, 2, "Temple Guardian", 60); }
            case WAR_STRATEGY -> targets.forEach(p -> {
                // Lead the target: aim where the player is heading.
                Location then = p.getLocation().add(p.getVelocity().setY(0).multiply(15));
                blast(b, p.getLocation(), 2, 20, 10, Particle.WAX_OFF, "block.anvil.land");
                blast(b, then.add(p.getLocation().getDirection().setY(0).multiply(3)), 2.5, 32, 14, Particle.END_ROD, "block.anvil.land");
            });
            case DIVINE_CONQUEST -> {
                b.summon(EntityType.IRON_GOLEM, 4, "Conquest Guardian", 60);
                b.repeat(20, 25, 5, i -> b.targets(40).forEach(p -> line(b, p, Particle.END_ROD, at -> blast(b, at, 2, 4, 14, Particle.CRIT, "item.trident.thunder"))));
            }
            case SOLAR_ARROW -> line(b, one, Particle.FLAME, at -> blast(b, at, 2.5, 4, 17, Particle.END_ROD, "entity.firework_rocket.blast"));
            case SUNBURST -> {
                b.sound(me, "block.beacon.power_select", 1.4f);
                b.repeat(1, 8, 6, i -> ring(b, me, 2 + i * 2, Particle.FLAME));
                b.later(48, () -> b.targets(12).forEach(p -> { hit(b, p, 15); p.setFireTicks(60); }));
            }
            case SOLAR_RAIN -> rain(b, 20, 3, 2.5, 10, Particle.FLAME, "entity.blaze.shoot");
            case LIGHT_DASH -> b.repeat(1, 14, Math.min(4, targets.size() + 2), i -> {
                List<Player> now = b.targets(40);
                if (now.isEmpty()) return;
                Player p = now.get(i % now.size());
                ring(b, p.getLocation(), 2.5, Particle.END_ROD);
                Location to = p.getLocation();
                b.later(10, () -> { b.entity.teleport(to); b.sound(to, "entity.breeze.wind_burst", 1.6f); b.targets(2.5).forEach(q -> hit(b, q, 10)); });
            });
            case SOLAR_PRISON -> {
                Location center = one.getLocation();
                b.sound(center, "item.firecharge.use", 0.6f);
                b.repeat(1, 5, 20, i -> {
                    ring(b, center, 4, Particle.FLAME);
                    // The rim burns: players inside stay safe only if they stay inside.
                    b.targets(40).forEach(p -> {
                        double d = p.getLocation().distance(center);
                        if (i > 3 && d > 3.3 && d < 4.8) { hit(b, p, 5); p.setFireTicks(40); }
                    });
                });
            }
            case SUPERNOVA -> {
                Location sun = me.clone().add(0, 8, 0);
                b.sound(sun, "block.beacon.ambient", 0.5f);
                b.repeat(1, 5, 20, i -> sun.getWorld().spawnParticle(Particle.FLAME, sun, 40 + i * 10, 0.2 + i * 0.1, 0.2 + i * 0.1, 0.2 + i * 0.1, 0.01));
                // Counterplay: break line of sight behind a pillar.
                b.later(100, () -> {
                    sun.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, sun, 6, 4, 1, 4);
                    b.sound(sun, "entity.generic.explode", 0.5f);
                    b.targets(30).stream().filter(b.entity::hasLineOfSight).forEach(p -> { hit(b, p, 28); p.setFireTicks(100); });
                });
            }
        }
    }

    private static void hit(Boss b, Player p, double damage) { p.damage(damage, b.entity); }

    private static void buff(Boss b, PotionEffectType type, int level) {
        b.entity.addPotionEffect(new PotionEffect(type, 200, level));
    }

    private static void push(Boss b, Player p, double power) {
        Vector v = p.getLocation().toVector().subtract(b.entity.getLocation().toVector()).setY(0);
        if (v.lengthSquared() > 0.01) p.setVelocity(v.normalize().multiply(power).setY(0.45));
    }

    private static Location around(Boss b, int radius) {
        return b.entity.getLocation().add(RANDOM.nextDouble() * 2 * radius - radius, 0, RANDOM.nextDouble() * 2 * radius - radius);
    }

    private static void ring(Boss b, Location c, double radius, Particle particle) {
        for (int i = 0; i < 40; i++) {
            double angle = Math.PI * 2 * i / 40;
            c.getWorld().spawnParticle(particle, c.clone().add(Math.cos(angle) * radius, 0.2, Math.sin(angle) * radius), 1, 0, 0, 0, 0);
        }
    }

    private static void blockDust(Boss b, Location c, Material m) {
        c.getWorld().spawnParticle(Particle.BLOCK, c, 200, 6, 0.2, 6, m.createBlockData());
    }

    /** Warning ring, then damage inside it after `delay` ticks. */
    private static void blast(Boss b, Location at, double radius, int delay, double damage, Particle burst, String sound) {
        ring(b, at, radius, Particle.CRIT);
        b.later(delay, () -> {
            at.getWorld().spawnParticle(burst, at.clone().add(0, 0.5, 0), burst == Particle.EXPLOSION ? 2 : 30, radius / 3, 0.5, radius / 3);
            b.sound(at, sound, 0.8f);
            b.custom(at, "impact");
            b.targets(60).stream().filter(p -> p.getLocation().distanceSquared(at) <= radius * radius).forEach(p -> hit(b, p, damage));
        });
    }

    private static void bolt(Boss b, Location at, double radius, int delay, double damage) {
        ring(b, at, radius, Particle.ELECTRIC_SPARK);
        b.later(delay, () -> {
            at.getWorld().strikeLightningEffect(at);
            b.targets(60).stream().filter(p -> p.getLocation().distanceSquared(at) <= radius * radius).forEach(p -> hit(b, p, damage));
        });
    }

    private static void rain(Boss b, int count, int period, double radius, double damage, Particle particle, String sound) {
        b.repeat(1, period, count, i -> {
            List<Player> now = b.targets(40);
            Location at = i % 3 == 0 && !now.isEmpty() ? now.get(i % now.size()).getLocation() : around(b, 14);
            b.repeat(0, 2, 8, step -> at.getWorld().spawnParticle(particle, at.clone().add(0, 12 - step * 1.5, 0), 6, 0.1, 0.3, 0.1, 0));
            blast(b, at, radius, 18, damage, particle, sound);
        });
    }

    /** Aim line first, then a fast projectile along it. */
    private static void line(Boss b, Player target, Particle particle, java.util.function.Consumer<Location> end) {
        Location from = b.entity.getEyeLocation();
        Location to = target.getLocation().add(0, 0.8, 0);
        Vector step = to.toVector().subtract(from.toVector()).multiply(0.1);
        for (int i = 1; i <= 10; i++) from.getWorld().spawnParticle(Particle.CRIT, from.clone().add(step.clone().multiply(i)), 1, 0, 0, 0, 0);
        b.repeat(15, 1, 10, i -> {
            Location at = from.clone().add(step.clone().multiply(i + 1));
            at.getWorld().spawnParticle(particle, at, 12, 0.15, 0.15, 0.15, 0);
            if (i == 9) end.accept(to.clone().subtract(0, 0.8, 0));
        });
    }

    /** A crescent-fronted wave travelling toward the target; jump or sidestep it. */
    private static void wave(Boss b, Player target, Particle particle, double damage, double halfWidth) {
        Location from = b.entity.getLocation();
        Vector dir = target.getLocation().toVector().subtract(from.toVector()).setY(0).normalize();
        Vector side = new Vector(-dir.getZ(), 0, dir.getX());
        java.util.Set<java.util.UUID> done = new java.util.HashSet<>();
        b.repeat(20, 2, 22, i -> {
            Location front = from.clone().add(dir.clone().multiply(i + 1));
            for (double s = -halfWidth; s <= halfWidth; s += 0.5) {
                from.getWorld().spawnParticle(particle, front.clone().add(side.clone().multiply(s)).add(0, 0.4, 0), 2, 0.1, 0.3, 0.1, 0);
            }
            for (Player p : b.targets(60)) {
                Vector rel = p.getLocation().toVector().subtract(front.toVector());
                if (Math.abs(rel.dot(dir)) < 1 && Math.abs(rel.dot(side)) <= halfWidth && rel.getY() < 1 && done.add(p.getUniqueId())) {
                    hit(b, p, damage);
                    p.setVelocity(dir.clone().multiply(1.1).setY(0.4));
                }
            }
        });
    }

    /** Roots a player in place with a circling effect. */
    private static void hold(Boss b, Player p, int duration, double damage, String sound) {
        Location spot = p.getLocation();
        ring(b, spot, 1.5, Particle.CRIT);
        b.later(20, () -> {
            if (p.getLocation().distanceSquared(spot) > 2.25) return; // dodged
            b.sound(spot, sound, 0.8f);
            p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, duration, 6));
            b.repeat(0, 10, duration / 10, i -> {
                ring(b, p.getLocation().add(0, i % 3 * 0.6, 0), 1, b.god == God.HADES ? Particle.SOUL_FIRE_FLAME : Particle.BUBBLE_POP);
                hit(b, p, damage);
            });
        });
    }
}
