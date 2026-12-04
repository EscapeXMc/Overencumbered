package com.xryloth.overencumbered.command;

import com.xryloth.overencumbered.Overencumbered;
import com.xryloth.overencumbered.util.Text;
import com.xryloth.overencumbered.weight.Tier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class WeightCommand
implements CommandExecutor,
TabCompleter {
    private final Overencumbered plugin;

    public WeightCommand(Overencumbered plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub;
        switch (sub = args.length == 0 ? "self" : args[0].toLowerCase(Locale.ROOT)) {
            case "self": {
                if (!(sender instanceof Player)) {
                    this.msg(sender, "&7Usage: /" + label + " check <player>");
                    return true;
                }
                Player player = (Player)sender;
                this.show(sender, player);
                break;
            }
            case "check": {
                if (args.length < 2) {
                    if (sender instanceof Player) {
                        Player player = (Player)sender;
                        this.show(sender, player);
                    } else {
                        this.msg(sender, "&7Usage: /" + label + " check <player>");
                    }
                    return true;
                }
                if (!sender.hasPermission("overencumbered.admin") && !args[1].equalsIgnoreCase(sender.getName())) {
                    this.msg(sender, "&cYou may only check your own weight.");
                    return true;
                }
                Player target = Bukkit.getPlayerExact((String)args[1]);
                if (target == null) {
                    this.msg(sender, "&cPlayer &f" + args[1] + " &cis not online.");
                    return true;
                }
                this.show(sender, target);
                break;
            }
            case "top": {
                this.top(sender);
                break;
            }
            case "reload": {
                if (!sender.hasPermission("overencumbered.admin")) {
                    this.msg(sender, "&cYou lack overencumbered.admin.");
                    return true;
                }
                this.plugin.reload();
                this.msg(sender, "&aConfiguration reloaded.");
                break;
            }
            default: {
                if (sender instanceof Player) {
                    Player player = (Player)sender;
                    this.show(sender, player);
                    break;
                }
                this.msg(sender, "&7Usage: /" + label + " <check|top|reload>");
            }
        }
        return true;
    }

    private void show(CommandSender sender, Player target) {
        double weight = this.plugin.refresh(target);
        double capacity = this.plugin.capacityFor(target);
        double ratio = capacity <= 0.0 ? 0.0 : weight / capacity;
        Tier tier = Tier.of(ratio, this.plugin.settings().overburdenedThreshold, this.plugin.settings().crushedThreshold);
        this.msg(sender, "&7" + target.getName() + " &8| " + tier.color() + tier.label() + " &8| " + tier.color() + WeightCommand.fmt(weight) + " &7/ &f" + WeightCommand.fmt(capacity) + this.plugin.settings().unit + " &8(" + tier.color() + Math.round(ratio * 100.0) + "%&8)");
    }

    private void top(CommandSender sender) {
        List<Map.Entry<String, Double>> ranked = this.plugin.topWeights(10);
        if (ranked.isEmpty()) {
            this.msg(sender, "&7No players online.");
            return;
        }
        this.msg(sender, "&6Heaviest players:");
        int rank = 1;
        for (Map.Entry<String, Double> entry : ranked) {
            this.msg(sender, "&7" + rank++ + ". &f" + entry.getKey() + " &8- &f" + WeightCommand.fmt(entry.getValue()) + this.plugin.settings().unit);
        }
    }

    private void msg(CommandSender sender, String text) {
        sender.sendMessage(Text.of(this.plugin.settings().prefix + text));
    }

    private static String fmt(double value) {
        return String.format("%.0f", value);
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            ArrayList<String> options = new ArrayList<String>(List.of("check", "top"));
            if (sender.hasPermission("overencumbered.admin")) {
                options.add("reload");
            }
            return WeightCommand.filter(options, args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("check")) {
            ArrayList<String> names = new ArrayList<String>();
            for (Player online : Bukkit.getOnlinePlayers()) {
                names.add(online.getName());
            }
            return WeightCommand.filter(names, args[1]);
        }
        return List.of();
    }

    private static List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        ArrayList<String> out = new ArrayList<String>();
        for (String option : options) {
            if (!option.toLowerCase(Locale.ROOT).startsWith(lower)) continue;
            out.add(option);
        }
        return out;
    }
}

