package cx.rain.mc.diggus_maximus_bukkit.listener;

import cx.rain.mc.diggus_maximus_bukkit.DiggusMaximusBukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityExhaustionEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;

public class ExcavationListener implements Listener {
    private final DiggusMaximusBukkit plugin;

    public ExcavationListener(DiggusMaximusBukkit plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onItemDamage(PlayerItemDamageEvent event) {
        if (!plugin.getExcavationService().isExcavating(event.getPlayer())) {
            return;
        }

        if (!plugin.getConfigManager().willDamageTool()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onExhaustion(EntityExhaustionEvent event) {
        if (event.getExhaustionReason() != EntityExhaustionEvent.ExhaustionReason.BLOCK_MINED) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)
                || !plugin.getExcavationService().isExcavating(player)) {
            return;
        }

        var config = plugin.getConfigManager();
        if (!config.causePlayerExhaustion()) {
            event.setCancelled(true);
            return;
        }
        event.setExhaustion(event.getExhaustion() * config.getExhaustionMultiplier());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        plugin.getExcavationService().handleBreak(event.getPlayer(), event.getBlock());
    }
}
