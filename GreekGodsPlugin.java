package dev.greekgods;

import java.util.*;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class GreekGodsPlugin extends JavaPlugin implements Listener {
    static final String TAG = "greekgods";
    private final Map<UUID, Boss> bosses = new HashMap<>();
    private final Map<UUID, Long> relicReady = new HashMap<>();

    private Stats stats;

    @Override public void onEnable() {
        stats = new Stats(getDataFolder());
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, stats::save, 6000, 6000);
    }

    @Override public void onDisable() {
        removeAll();
        stats.save();
    }

    private void removeAll() {
        for (Boss b : List.copyOf(bosses.values())) { b.entity.remove(); remove(b); }
    }

    void remove(Boss b) {
        b.cleanup();
        bosses.remove(b.entity.getUniqueId());
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Run this in game."); return true; }
        if (args.length == 0) return false;
        try {
            String arg = args.length > 1 ? args[1].toUpperCase(Locale.ROOT) : "";
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "spawn" -> {
                    Boss b = new Boss(this, God.valueOf(arg), p.getLocation().add(p.getLocation().getDirection().setY(0).multiply(5)));
                    bosses.put(b.entity.getUniqueId(), b);
                }
                case "domain" -> p.teleport(new Location(Arena.get(God.valueOf(arg)), 0.5, Arena.Y + 1, 10.5, 180, 0));
                case "cast" -> {
                    Ability a = Ability.valueOf(arg);
                    bosses.values().stream().filter(b -> b.god == a.god && b.entity.getWorld() == p.getWorld()).findFirst()
                        .ifPresentOrElse(b -> b.cast(a), () -> p.sendMessage("Spawn " + a.god.display + " first."));
                }
                case "icons" -> {
                    // /gg icons [god] - one god per page keeps the inventory readable.
                    for (Ability a : Ability.values()) if (arg.isEmpty() || a.god.name().equals(arg)) p.getInventory().addItem(Items.icon(a));
                }
                case "relic" -> p.getInventory().addItem(Items.relic(this, God.valueOf(arg)));
                case "stop" -> removeAll();
                case "stats" -> showStats(p);
                default -> { return false; }
            }
        } catch (IllegalArgumentException e) {
            p.sendMessage(ChatColor.RED + "Unknown god or ability. Gods: " + Arrays.toString(God.values()));
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        Boss b = bosses.get(event.getEntity().getUniqueId());
        if (b == null || b.ticks >= b.counterUntil) return;
        Entity source = event.getDamager();
        if (source instanceof Projectile shot && shot.getShooter() instanceof Entity shooter) source = shooter;
        event.setCancelled(true);
        if (source instanceof Player p) p.damage(Math.min(12, event.getDamage()), b.entity);
    }

    @EventHandler(ignoreCancelled = true)
    public void onFriendlyHit(EntityDamageByEntityEvent event) {
        Entity source = event.getDamager();
        if (source instanceof Projectile shot && shot.getShooter() instanceof Entity shooter) source = shooter;
        if (source.getScoreboardTags().contains(TAG) && event.getEntity().getScoreboardTags().contains(TAG)) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetEvent event) {
        if (event.getTarget() != null && event.getEntity().getScoreboardTags().contains(TAG)
                && event.getTarget().getScoreboardTags().contains(TAG)) event.setCancelled(true);
    }

    @EventHandler public void onDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Player) && event.getEntity().getScoreboardTags().contains(TAG)) {
            event.getDrops().clear(); // no loot farming from minions
        }
        Boss b = bosses.get(event.getEntity().getUniqueId());
        if (b == null) return;
        for (UUID id : b.fighters) stats.add(id, "kills." + b.god.name(), 1);
        stats.save();
        event.getDrops().clear();
        event.getDrops().add(Items.relic(this, b.god));
        event.setDroppedExp(2000);
        Location at = event.getEntity().getLocation();
        at.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, at, 4, 1, 1, 1);
        b.sound(at, "ui.toast.challenge_complete", 0.8f);
        Bukkit.broadcastMessage(ChatColor.GOLD + b.god.display + " has been defeated!");
        remove(b);
    }

    @EventHandler public void onUse(PlayerInteractEvent event) {
        Player p = event.getPlayer();
        if (!p.isSneaking() || !event.getAction().name().startsWith("RIGHT") || event.getItem() == null || !event.getItem().hasItemMeta()) return;
        String name = event.getItem().getItemMeta().getPersistentDataContainer().get(new NamespacedKey(this, "relic"), PersistentDataType.STRING);
        if (name == null) return;
        long now = System.currentTimeMillis();
        if (now < relicReady.getOrDefault(p.getUniqueId(), 0L)) { p.sendMessage(ChatColor.RED + "The relic is still recharging."); return; }
        relicReady.put(p.getUniqueId(), now + 15_000);
        Relics.use(God.valueOf(name), p);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void recordDamage(EntityDamageByEntityEvent event) {
        Boss b = bosses.get(event.getEntity().getUniqueId());
        if (b == null) return;
        Entity source = event.getDamager();
        if (source instanceof Projectile shot && shot.getShooter() instanceof Entity shooter) source = shooter;
        if (!(source instanceof Player p)) return;
        double dealt = Math.min(event.getFinalDamage(), b.entity.getHealth());
        b.fighters.add(p.getUniqueId());
        stats.add(p.getUniqueId(), "damage", dealt);
        stats.max(p.getUniqueId(), "highest_hit", dealt);
    }

    @EventHandler public void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getEntity().getLastDamageCause() instanceof EntityDamageByEntityEvent cause
                && cause.getDamager().getScoreboardTags().contains(TAG)) {
            stats.add(event.getEntity().getUniqueId(), "deaths", 1);
        }
    }

    /** Domain worlds only hold what the plugin puts there. */
    @EventHandler public void onSpawn(CreatureSpawnEvent event) {
        var reason = event.getSpawnReason();
        if (event.getLocation().getWorld().getName().startsWith("gg_")
                && (reason == CreatureSpawnEvent.SpawnReason.NATURAL || reason == CreatureSpawnEvent.SpawnReason.REINFORCEMENTS)) {
            event.setCancelled(true);
        }
    }

    private void showStats(Player p) {
        UUID id = p.getUniqueId();
        for (God god : God.values()) p.sendMessage(ChatColor.GOLD + god.display + " kills: " + ChatColor.WHITE + (int) stats.get(id, "kills." + god.name()));
        p.sendMessage(ChatColor.GRAY + "Boss damage: " + Math.round(stats.get(id, "damage")) + ", highest hit: "
                + Math.round(stats.get(id, "highest_hit")) + ", deaths: " + (int) stats.get(id, "deaths"));
    }
}
