package com.xryloth.overencumbered.weight;

import com.xryloth.overencumbered.config.WeightSettings;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;

public final class WeightTable {
    private final double defaultWeight;
    private final Map<Material, Double> exact = new EnumMap<Material, Double>(Material.class);
    private final List<TagRule> tagRules = new ArrayList<TagRule>();

    public WeightTable(WeightSettings settings) {
        this.defaultWeight = settings.defaultWeight;
        for (Map.Entry<String, Double> entry : settings.weights.entrySet()) {
            Material material = Material.matchMaterial((String)entry.getKey());
            if (material == null) continue;
            this.exact.put(material, entry.getValue());
        }
        for (Map.Entry<String, Double> entry : settings.tags.entrySet()) {
            try {
                Tag tag = Bukkit.getTag((String)"items", (NamespacedKey)NamespacedKey.fromString((String)entry.getKey()), Material.class);
                if (tag == null) continue;
                this.tagRules.add(new TagRule((Tag<Material>)tag, entry.getValue()));
            }
            catch (Exception exception) {}
        }
    }

    public double weightOf(Material material) {
        if (material == null) {
            return 0.0;
        }
        Double direct = this.exact.get(material);
        if (direct != null) {
            return direct;
        }
        for (TagRule rule : this.tagRules) {
            if (!rule.tag().isTagged((Keyed)material)) continue;
            return rule.weight();
        }
        return this.defaultWeight;
    }

    public int size() {
        return this.exact.size() + this.tagRules.size();
    }

    private record TagRule(Tag<Material> tag, double weight) {
    }
}

