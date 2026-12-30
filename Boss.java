package dev.greekgods;

import java.util.*;
import java.util.function.IntConsumer;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/** One living god: health bar, phases, ability choice, minions and scheduled effects. */
public class Boss {
    public final GreekGodsPlugin plugin;
    public final God god;
    public final Mob entity;
    public int phase = 1;
    final Set<UUID> fighters = new HashSet<>();
    public long counterUntil, busyUntil, ticks;
    private final BossBar bar;
    private final Map<Ability, Long> readyAt = new EnumMap<>(Ability.class);
    private final List<Entity> minions = new ArrayList<>();
    private final List<BukkitTask> tasks = new ArrayList<>();
    private final Random random = new Random();

    public Boss(GreekGodsPlugin plugin, God god, Location at) {
        this.plugin = plugin;
        this.god = god;
        entity = (Mob) at.getWorld().spawnEntity(at, god.body);
        entity.setCustomName(ChatColor.GOLD + god.display + ChatColor.GRAY + " - " + god.title);
        entity.setCustomNameVisible(true);
        entity.setRemoveWhenFarAway(false);
        entity.setPersistent(false);
        entity.addScoreboardTag(GreekGodsPlugin.TAG);
        set(Attribute.MAX_HEALTH, god.health);
        set(Attribute.SCALE, 1.6);
        set(Attribute.ATTACK_DAMAGE, 12);
        set(Attribute.KNOCKBACK_RESISTANCE, 1);
        entity.setHealth(god.health);
        entity.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, PotionEffect.INFINITE_DURATION, 0));
        if (entity.getEquipment() != null) {
            entity.getEquipment().setItemInMainHand(new ItemStack(god.weapon));
            entity.getEquipment().setItemInMainHandDropChance(0);
        }
        if (entity instanceof Zombie zombie) zombie.setAdult();
        entity.leaveVehicle();
        dress();
        bar = Bukkit.createBossBar("", BarColor.YELLOW, BarStyle.SEGMENTED_20);
        sound(at, "entity.wither.spawn", 0.6f);
        busyUntil = 60;
        repeat(1, 5, Integer.MAX_VALUE, i -> tick());
        repeat(20, 240, Integer.MAX_VALUE, i -> custom(entity.getLocation(), "theme"));
    }

    private void dress() {
        if (entity.getEquipment() == null) return;
        entity.getEquipment().setArmorContents(new ItemStack[] {
            dyed(Material.LEATHER_BOOTS), dyed(Material.LEATHER_LEGGINGS), dyed(Material.LEATHER_CHESTPLATE),
            new ItemStack(god == God.HADES ? Material.NETHERITE_HELMET : Material.GOLDEN_HELMET)});
        entity.getEquipment().setHelmetDropChance(0);
        entity.getEquipment().setChestplateDropChance(0);
        entity.getEquipment().setLeggingsDropChance(0);
        entity.getEquipment().setBootsDropChance(0);
    }

    private ItemStack dyed(Material material) {
        ItemStack item = new ItemStack(material);
        LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
        meta.setColor(god.color);
        item.setItemMeta(meta);
        return item;
    }

    /** A sound from the resource pack; silent for players without it. */
    public void custom(Location at, String kind) {
        at.getWorld().playSound(at, "greekgods:" + god.name().toLowerCase(Locale.ROOT) + "." + kind, 2f, 1f);
    }

    private void set(Attribute attribute, double value) {
        if (entity.getAttribute(attribute) != null) entity.getAttribute(attribute).setBaseValue(value);
    }

    private void tick() {
        ticks += 5;
        if (!entity.isValid() || entity.isDead()) { plugin.remove(this); return; }
        double health = entity.getHealth() / god.health;
        bar.setTitle(god.display + " - " + god.title + "  [Phase " + phase + "]");
        bar.setProgress(Math.max(0, Math.min(1, health)));
        for (Player p : entity.getWorld().getPlayers()) {
            if (p.getLocation().distanceSquared(entity.getLocation()) < 3600) bar.addPlayer(p);
            else bar.removePlayer(p);
        }
        entity.getWorld().spawnParticle(Particle.DUST, entity.getLocation().add(0, 1.4, 0), 4 * phase, 0.6, 1, 0.6, new Particle.DustOptions(god.color, 1.2f));
        List<Player> targets = targets(40);
        if (targets.isEmpty()) return;
        if (entity.getTarget() == null) entity.setTarget(targets.get(0));
        if (phase == 1 && health <= 0.65) enterPhase(2);
        else if (phase == 2 && health <= 0.25) { enterPhase(3); cast(Ability.values()[god.ordinal() * 6 + 5]); return; }
        if (ticks < busyUntil) return;
        List<Ability> ready = new ArrayList<>();
        for (Ability a : Ability.values()) {
            boolean unlocked = a.slot() < (phase == 1 ? 3 : phase == 2 ? 5 : 6);
            if (a.god == god && unlocked && ticks >= readyAt.getOrDefault(a, 0L)) ready.add(a);
        }
        if (!ready.isEmpty()) cast(ready.get(random.nextInt(ready.size())));
    }

    private void enterPhase(int next) {
        phase = next;
        set(Attribute.MOVEMENT_SPEED, next == 2 ? 0.34 : 0.4);
        set(Attribute.SCALE, next == 2 ? 1.8 : 2.1);
        entity.getWorld().strikeLightningEffect(entity.getLocation());
        sound(entity.getLocation(), "entity.ender_dragon.growl", next == 2 ? 0.8f : 0.6f);
        for (Player p : targets(40)) p.sendTitle(ChatColor.GOLD + god.display, next == 2 ? "Divine Rage" : "Godly Ascension", 5, 40, 10);
    }

    public void cast(Ability ability) {
        readyAt.put(ability, ticks + ability.cooldown * 20L);
        busyUntil = ticks + (ability.ultimate() ? 160 : 120 - phase * 20);
        entity.swingMainHand();
        custom(entity.getLocation(), "cast");
        if (ability.ultimate()) {
            for (Player p : targets(40)) p.sendTitle(ChatColor.DARK_RED + ability.display(), "", 5, 30, 10);
        }
        Abilities.cast(this, ability);
    }

    public List<Player> targets(double range) {
        List<Player> list = new ArrayList<>();
        for (Player p : entity.getWorld().getPlayers()) {
            boolean playing = p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE;
            if (playing && !p.isDead() && p.getLocation().distanceSquared(entity.getLocation()) <= range * range) list.add(p);
        }
        list.sort(Comparator.comparingDouble(p -> p.getLocation().distanceSquared(entity.getLocation())));
        return list;
    }

    public void sound(Location at, String key, float pitch) {
        at.getWorld().playSound(at, "minecraft:" + key, 2f, pitch);
    }

    /** Runs fn(0..times-1); stops early when the boss is removed. */
    public void repeat(long delay, long period, int times, IntConsumer fn) {
        tasks.removeIf(BukkitTask::isCancelled);
        tasks.add(new BukkitRunnable() {
            int i;
            @Override public void run() {
                if (i >= times) { cancel(); return; }
                fn.accept(i++);
            }
        }.runTaskTimer(plugin, delay, period));
    }

    public void later(long delay, Runnable fn) { repeat(delay, 1, 1, i -> fn.run()); }

    public void summon(EntityType type, int count, String name, double health) {
        minions.removeIf(e -> !e.isValid());
        for (int i = 0; i < count && minions.size() < 12; i++) {
            Location at = entity.getLocation().add(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
            Mob mob = (Mob) at.getWorld().spawnEntity(at, type);
            mob.setCustomName(ChatColor.GRAY + name);
            mob.setPersistent(false);
            mob.addScoreboardTag(GreekGodsPlugin.TAG);
            if (mob.getAttribute(Attribute.MAX_HEALTH) != null) {
                mob.getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
                mob.setHealth(health);
            }
            List<Player> targets = targets(40);
            if (!targets.isEmpty()) mob.setTarget(targets.get(random.nextInt(targets.size())));
            at.getWorld().spawnParticle(Particle.SOUL, at, 20, 0.4, 0.8, 0.4, 0.02);
            minions.add(mob);
        }
    }

    public void cleanup() {
        tasks.forEach(BukkitTask::cancel);
        tasks.clear();
        for (Player p : entity.getWorld().getPlayers()) p.stopSound("greekgods:" + god.name().toLowerCase(Locale.ROOT) + ".theme");
        minions.forEach(Entity::remove);
        bar.removeAll();
    }
}
