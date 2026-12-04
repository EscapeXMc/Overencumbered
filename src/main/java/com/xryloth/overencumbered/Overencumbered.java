package com.xryloth.overencumbered;

import com.xryloth.overencumbered.command.WeightCommand;
import com.xryloth.overencumbered.config.WeightSettings;
import com.xryloth.overencumbered.listener.WeightListener;
import com.xryloth.overencumbered.util.Text;
import com.xryloth.overencumbered.weight.Tier;
import com.xryloth.overencumbered.weight.WeightCalculator;
import com.xryloth.overencumbered.weight.WeightTable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

public final class Overencumbered
extends JavaPlugin {
    private WeightSettings settings;
    private WeightTable table;
    private WeightCalculator calculator;
    private BukkitTask task;
    private final Map<UUID, Double> weights = new ConcurrentHashMap<UUID, Double>();
    private final Map<UUID, Tier> tiers = new ConcurrentHashMap<UUID, Tier>();
    private final Set<UUID> slowed = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Long> lastDamage = new ConcurrentHashMap<UUID, Long>();

    public void onEnable() {
        this.saveDefaultConfig();
        this.load();
        this.getServer().getPluginManager().registerEvents((Listener)new WeightListener(this), (Plugin)this);
        WeightCommand command = new WeightCommand(this);
        if (this.getCommand("overencumbered") != null) {
            this.getCommand("overencumbered").setExecutor((CommandExecutor)command);
            this.getCommand("overencumbered").setTabCompleter((TabCompleter)command);
        }
        this.getLogger().info("Overencumbered enabled - capacity " + Overencumbered.fmt(this.settings.capacity) + this.settings.unit + ", " + this.table.size() + " weight rules.");
    }

    public void onDisable() {
        this.stopTask();
        this.weights.clear();
        this.tiers.clear();
        this.slowed.clear();
        this.lastDamage.clear();
    }

    public void reload() {
        this.reloadConfig();
        this.load();
    }

    private void load() {
        this.settings = WeightSettings.from(this.getConfig());
        this.table = new WeightTable(this.settings);
        this.calculator = new WeightCalculator(this.settings, this.table);
        this.startTask();
    }

    private void startTask() {
        this.stopTask();
        this.task = this.getServer().getScheduler().runTaskTimer((Plugin)this, this::tick, 20L, (long)this.settings.updateIntervalTicks);
    }

    private void stopTask() {
        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }
    }

    private void tick() {
        for (Player player : this.getServer().getOnlinePlayers()) {
            if (player.hasPermission(this.settings.bypassPermission)) continue;
            this.refresh(player);
        }
    }

    public double refresh(Player player) {
        boolean exempt;
        double weight = this.calculator.total(player);
        UUID id = player.getUniqueId();
        this.weights.put(id, weight);
        double capacity = this.capacityFor(player);
        double ratio = capacity <= 0.0 ? 0.0 : weight / capacity;
        Tier tier = Tier.of(ratio, this.settings.overburdenedThreshold, this.settings.crushedThreshold);
        GameMode mode = player.getGameMode();
        boolean bl = exempt = mode == GameMode.CREATIVE || mode == GameMode.SPECTATOR;
        if (exempt) {
            tier = Tier.LIGHT;
        }
        this.tiers.put(id, tier);
        this.applyEffects(player, tier);
        if (this.settings.actionBar && !player.isDead()) {
            player.sendActionBar(this.hud(weight, capacity, ratio, tier));
        }
        return weight;
    }

    private void applyEffects(Player player, Tier tier) {
        UUID id = player.getUniqueId();
        switch (tier) {
            case LIGHT: {
                if (!this.slowed.remove(id)) break;
                player.removePotionEffect(PotionEffectType.SLOWNESS);
                break;
            }
            case OVERBURDENED: {
                this.slow(player, this.settings.overburdenedSlowness);
                this.drain(player, this.settings.overburdenedExhaustion);
                break;
            }
            case CRUSHED: {
                this.slow(player, this.settings.crushedSlowness);
                this.drain(player, this.settings.crushedExhaustion);
                this.maybeDamage(player);
            }
        }
    }

    private void slow(Player player, int amplifier) {
        int duration = this.settings.updateIntervalTicks + 40;
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, duration, amplifier, true, false, false));
        this.slowed.add(player.getUniqueId());
    }

    private void drain(Player player, float amount) {
        if (amount <= 0.0f) {
            return;
        }
        player.setExhaustion(Math.min(40.0f, player.getExhaustion() + amount));
    }

    private void maybeDamage(Player player) {
        if (this.settings.crushedDamage <= 0.0) {
            return;
        }
        UUID id = player.getUniqueId();
        long now = System.currentTimeMillis();
        long interval = (long)this.settings.crushedDamageIntervalSeconds * 1000L;
        long last = this.lastDamage.getOrDefault(id, 0L);
        if (now - last < interval) {
            return;
        }
        this.lastDamage.put(id, now);
        player.damage(this.settings.crushedDamage);
    }

    public Component hud(double weight, double capacity, double ratio, Tier tier) {
        String percent = Math.round(ratio * 100.0) + "%";
        return Text.of(tier.color() + "Weight &f" + Overencumbered.fmt(weight) + "&7/&f" + Overencumbered.fmt(capacity) + this.settings.unit + " &8(" + tier.color() + percent + "&8)");
    }

    public double capacityFor(Player player) {
        double capacity = this.settings.capacity;
        for (Map.Entry<String, Double> entry : this.settings.capacityOverrides.entrySet()) {
            if (!player.hasPermission(entry.getKey())) continue;
            capacity = Math.max(capacity, entry.getValue());
        }
        return capacity;
    }

    public Tier tierOf(UUID id) {
        return this.tiers.getOrDefault(id, Tier.LIGHT);
    }

    public double weightOf(UUID id) {
        return this.weights.getOrDefault(id, 0.0);
    }

    public void forget(UUID id) {
        this.weights.remove(id);
        this.tiers.remove(id);
        this.slowed.remove(id);
        this.lastDamage.remove(id);
    }

    public List<Map.Entry<String, Double>> topWeights(int limit) {
        ArrayList<Map.Entry<String, Double>> ranked = new ArrayList<Map.Entry<String, Double>>();
        for (Player player : this.getServer().getOnlinePlayers()) {
            ranked.add(Map.entry(player.getName(), this.weightOf(player.getUniqueId())));
        }
        ranked.sort(Comparator.comparingDouble((Map.Entry<String, Double> entry) -> entry.getValue()).reversed());
        if (ranked.size() > limit) {
            return ranked.subList(0, limit);
        }
        return ranked;
    }

    public WeightSettings settings() {
        return this.settings;
    }

    private static String fmt(double value) {
        return String.format("%.0f", value);
    }
}

