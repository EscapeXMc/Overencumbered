package com.xryloth.overencumbered.listener;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import com.xryloth.overencumbered.Overencumbered;
import com.xryloth.overencumbered.weight.Tier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.plugin.Plugin;

public final class WeightListener
implements Listener {
    private final Overencumbered plugin;

    public WeightListener(Overencumbered plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onSprint(PlayerToggleSprintEvent event) {
        if (!event.isSprinting() || !this.plugin.settings().crushedBlockSprint) {
            return;
        }
        Player player = event.getPlayer();
        if (player.hasPermission(this.plugin.settings().bypassPermission)) {
            return;
        }
        if (this.plugin.tierOf(player.getUniqueId()) == Tier.CRUSHED) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onJump(PlayerJumpEvent event) {
        if (!this.plugin.settings().crushedBlockJump) {
            return;
        }
        Player player = event.getPlayer();
        if (player.hasPermission(this.plugin.settings().bypassPermission)) {
            return;
        }
        if (this.plugin.tierOf(player.getUniqueId()) == Tier.CRUSHED) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> this.plugin.refresh(event.getPlayer()), 5L);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.plugin.forget(event.getPlayer().getUniqueId());
    }
}

