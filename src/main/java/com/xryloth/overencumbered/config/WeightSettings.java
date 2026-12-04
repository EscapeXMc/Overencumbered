package com.xryloth.overencumbered.config;

import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public final class WeightSettings {
    public String prefix = "&8[&6Weight&8] &r";
    public double capacity = 1000.0;
    public final Map<String, Double> capacityOverrides = new LinkedHashMap<String, Double>();
    public String unit = "kg";
    public double defaultWeight = 0.5;
    public final Map<String, Double> weights = new LinkedHashMap<String, Double>();
    public final Map<String, Double> tags = new LinkedHashMap<String, Double>();
    public boolean weighInventory = true;
    public boolean weighArmor = true;
    public boolean weighOffhand = true;
    public boolean weighEnderChest = false;
    public boolean weighShulkerContents = true;
    public double shulkerContentsFactor = 0.5;
    public int shulkerNesting = 1;
    public double overburdenedThreshold = 0.5;
    public double crushedThreshold = 0.8;
    public int overburdenedSlowness = 0;
    public float overburdenedExhaustion = 0.02f;
    public int crushedSlowness = 1;
    public float crushedExhaustion = 0.05f;
    public boolean crushedBlockSprint = true;
    public boolean crushedBlockJump = true;
    public double crushedDamage = 2.0;
    public int crushedDamageIntervalSeconds = 5;
    public boolean actionBar = true;
    public int updateIntervalTicks = 10;
    public String bypassPermission = "overencumbered.bypass";

    public static WeightSettings from(FileConfiguration c) {
        ConfigurationSection tags;
        WeightSettings s = new WeightSettings();
        s.prefix = c.getString("prefix", s.prefix);
        s.capacity = c.getDouble("capacity", s.capacity);
        s.unit = c.getString("unit", s.unit);
        ConfigurationSection overrides = c.getConfigurationSection("capacity-overrides");
        if (overrides != null) {
            for (Object key : overrides.getKeys(false)) {
                s.capacityOverrides.put((String)key, overrides.getDouble((String)key));
            }
        }
        s.defaultWeight = c.getDouble("default-weight", s.defaultWeight);
        ConfigurationSection weights = c.getConfigurationSection("weights");
        if (weights != null) {
            for (String key : weights.getKeys(false)) {
                s.weights.put(key, weights.getDouble(key));
            }
        }
        if ((tags = c.getConfigurationSection("tags")) != null) {
            for (String key : tags.getKeys(false)) {
                s.tags.put(key, tags.getDouble(key));
            }
        }
        s.weighInventory = c.getBoolean("weigh.inventory", s.weighInventory);
        s.weighArmor = c.getBoolean("weigh.armor", s.weighArmor);
        s.weighOffhand = c.getBoolean("weigh.offhand", s.weighOffhand);
        s.weighEnderChest = c.getBoolean("weigh.ender-chest", s.weighEnderChest);
        s.weighShulkerContents = c.getBoolean("weigh.shulker-contents", s.weighShulkerContents);
        s.shulkerContentsFactor = c.getDouble("weigh.shulker-contents-factor", s.shulkerContentsFactor);
        s.shulkerNesting = c.getInt("weigh.shulker-nesting", s.shulkerNesting);
        s.overburdenedThreshold = c.getDouble("tiers.overburdened", s.overburdenedThreshold);
        s.crushedThreshold = c.getDouble("tiers.crushed", s.crushedThreshold);
        s.overburdenedSlowness = c.getInt("effects.overburdened.slowness-amplifier", s.overburdenedSlowness);
        s.overburdenedExhaustion = (float)c.getDouble("effects.overburdened.exhaustion", (double)s.overburdenedExhaustion);
        s.crushedSlowness = c.getInt("effects.crushed.slowness-amplifier", s.crushedSlowness);
        s.crushedExhaustion = (float)c.getDouble("effects.crushed.exhaustion", (double)s.crushedExhaustion);
        s.crushedBlockSprint = c.getBoolean("effects.crushed.block-sprint", s.crushedBlockSprint);
        s.crushedBlockJump = c.getBoolean("effects.crushed.block-jump", s.crushedBlockJump);
        s.crushedDamage = c.getDouble("effects.crushed.damage", s.crushedDamage);
        s.crushedDamageIntervalSeconds = c.getInt("effects.crushed.damage-interval-seconds", s.crushedDamageIntervalSeconds);
        s.actionBar = c.getBoolean("hud.action-bar", s.actionBar);
        s.updateIntervalTicks = Math.max(1, c.getInt("hud.update-interval-ticks", s.updateIntervalTicks));
        return s;
    }
}

