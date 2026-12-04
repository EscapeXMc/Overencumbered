package com.xryloth.overencumbered.weight;

import com.xryloth.overencumbered.config.WeightSettings;
import com.xryloth.overencumbered.weight.WeightTable;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;

public final class WeightCalculator {
    private final WeightSettings settings;
    private final WeightTable table;

    public WeightCalculator(WeightSettings settings, WeightTable table) {
        this.settings = settings;
        this.table = table;
    }

    public double total(Player player) {
        double weight = 0.0;
        PlayerInventory inventory = player.getInventory();
        if (this.settings.weighInventory) {
            weight += this.sum(inventory.getContents(), 0);
        }
        if (this.settings.weighArmor) {
            weight += this.sum(inventory.getArmorContents(), 0);
        }
        if (this.settings.weighOffhand) {
            weight += this.of(inventory.getItemInOffHand(), 0);
        }
        if (this.settings.weighEnderChest) {
            weight += this.sum(player.getEnderChest().getContents(), 0);
        }
        return weight;
    }

    public double of(ItemStack stack) {
        return this.of(stack, 0);
    }

    private double sum(ItemStack[] contents, int depth) {
        if (contents == null) {
            return 0.0;
        }
        double weight = 0.0;
        for (ItemStack stack : contents) {
            weight += this.of(stack, depth);
        }
        return weight;
    }

    private double of(ItemStack stack, int depth) {
        if (stack == null || stack.getType().isAir()) {
            return 0.0;
        }
        Material material = stack.getType();
        double weight = this.table.weightOf(material) * (double)stack.getAmount();
        if (this.settings.weighShulkerContents && depth < this.settings.shulkerNesting && material.name().endsWith("SHULKER_BOX")) {
            weight += this.shulkerContents(stack, depth) * this.settings.shulkerContentsFactor;
        }
        return weight;
    }

    private double shulkerContents(ItemStack stack, int depth) {
        BlockStateMeta blockMeta;
        BlockState blockState;
        ItemMeta meta = stack.getItemMeta();
        if (meta instanceof BlockStateMeta && (blockState = (blockMeta = (BlockStateMeta)meta).getBlockState()) instanceof ShulkerBox) {
            ShulkerBox box = (ShulkerBox)blockState;
            return this.sum(box.getInventory().getContents(), depth + 1);
        }
        return 0.0;
    }
}

