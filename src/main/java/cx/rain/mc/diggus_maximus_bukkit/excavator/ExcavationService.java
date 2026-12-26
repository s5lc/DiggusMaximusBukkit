package cx.rain.mc.diggus_maximus_bukkit.excavator;

import cx.rain.mc.diggus_maximus_bukkit.DiggusMaximusBukkit;
import cx.rain.mc.diggus_maximus_bukkit.PluginConstants;
import cx.rain.mc.diggus_maximus_bukkit.network.packet.ExcavateFailedPacket;
import cx.rain.mc.diggus_maximus_bukkit.utility.BlockFaceHelper;
import cx.rain.mc.diggus_maximus_bukkit.utility.PayloadHelper;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ExcavationService {
    private final DiggusMaximusBukkit plugin;

    private final Set<UUID> excavating = new HashSet<>();

    public ExcavationService(DiggusMaximusBukkit plugin) {
        this.plugin = plugin;
    }

    public void request(Player player, Location pos, Shape shape, BlockFace hitFace,
                        boolean stopBeforeToolBroken, boolean stopAfterToolBroken) {
        var config = plugin.getConfigManager();
        if (!config.isEnabled() || !player.hasPermission(PluginConstants.PERMISSION)) {
            sendFailed(player, ExcavateFailedPacket.Reason.NOT_ENABLED);
            return;
        }

        if (shape != Shape.NONE && !config.isEnableShape()) {
            sendFailed(player, ExcavateFailedPacket.Reason.SHAPE_NOT_ENABLED);
            return;
        }

        var block = player.getWorld().getBlockAt(pos.getBlockX(), pos.getBlockY(), pos.getBlockZ());
        schedule(player, block, shape, hitFace, stopBeforeToolBroken, stopAfterToolBroken);
    }

    public void handleBreak(Player player, Block block) {
        if (isExcavating(player)) {
            return;
        }

        if (canSneakToExcavate(player)) {
            var config = plugin.getConfigManager();
            schedule(player, block, Shape.NONE, BlockFace.NORTH,
                config.shouldDontBreakTool(), config.shouldStopAfterToolBreak());
        }
    }

    public boolean isExcavating(Player player) {
        return excavating.contains(player.getUniqueId());
    }

    void beginExcavating(Player player) {
        excavating.add(player.getUniqueId());
    }

    void endExcavating(Player player) {
        excavating.remove(player.getUniqueId());
    }

    private boolean canSneakToExcavate(Player player) {
        var config = plugin.getConfigManager();
        return config.isSneakToExcavate() && player.isSneaking()
            && config.isEnabled() && player.hasPermission(PluginConstants.PERMISSION);
    }

    private void schedule(Player player, Block block, Shape shape, BlockFace hitFace,
                          boolean stopBeforeToolBroken, boolean stopAfterToolBroken) {
        var start = captureStart(player, block);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            new Excavator(plugin, this, player, start, shape, hitFace,
                stopBeforeToolBroken, stopAfterToolBroken).start();
        });
    }

    private StartBlock captureStart(Player player, Block block) {
        var tool = player.getInventory().getItemInMainHand().getType();
        var direction = player.getLocation().getDirection();
        var facing = BlockFaceHelper.getNearest(direction);
        return new StartBlock(block.getWorld(), block.getLocation(), block.getType(), block.getBlockData(), tool, facing);
    }

    private void sendFailed(Player player, ExcavateFailedPacket.Reason reason) {
        var data = PayloadHelper.encode(ExcavateFailedPacket.STREAM_CODEC, new ExcavateFailedPacket(reason));
        player.sendPluginMessage(plugin, ExcavateFailedPacket.ID, data);
    }
}
