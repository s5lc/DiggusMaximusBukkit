package cx.rain.mc.diggus_maximus_bukkit.excavator;

import cx.rain.mc.diggus_maximus_bukkit.DiggusMaximusBukkit;
import cx.rain.mc.diggus_maximus_bukkit.config.ConfigManager;
import cx.rain.mc.diggus_maximus_bukkit.utility.BlockPosHelper;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftItem;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;

import java.util.ArrayDeque;
import java.util.Deque;

public class Excavator {
    private final DiggusMaximusBukkit plugin;
    private final ExcavationService service;
    private final Player player;
    private final StartBlock start;
    private final Shape shape;
    private final BlockFace hitFace;
    private final BlockFace playerFacing;
    private final boolean stopBeforeToolBroken;
    private final boolean stopAfterToolBroken;

    private final Deque<Location> spreadCores = new ArrayDeque<>();
    private int mined = 0;

    public Excavator(DiggusMaximusBukkit plugin, ExcavationService service, Player player, StartBlock start,
                     Shape shape, BlockFace hitFace, boolean stopBeforeToolBroken, boolean stopAfterToolBroken) {
        this.plugin = plugin;
        this.service = service;
        this.player = player;
        this.start = start;
        this.shape = shape;
        this.hitFace = hitFace;
        this.playerFacing = start.facing();
        this.stopBeforeToolBroken = stopBeforeToolBroken;
        this.stopAfterToolBroken = stopAfterToolBroken;
    }

    public void start() {
        if (!player.getWorld().equals(start.world())) {
            return;
        }

        if (start.pos().getBlock().getBlockData().equals(start.data())) {
            return;
        }

        service.beginExcavating(player);
        try {
            onExcavatedAt(start.pos());

            processSpreadCore(start.pos(), true);
            while (!spreadCores.isEmpty()) {
                var core = spreadCores.removeFirst();
                processSpreadCore(core, tryExcavateAt(core));
            }
        } finally {
            service.endExcavating(player);
        }
    }

    private void processSpreadCore(Location current, boolean coreMined) {
        var strategy = shape.getSpreadStrategy();
        var extraBlocks = strategy.getExtraBlocks(hitFace);
        int extraBlocksMined = 0;

        if (coreMined) {
            for (var offset : extraBlocks) {
                if (tryExcavateAt(current.clone().add(offset))) {
                    extraBlocksMined++;
                }
            }
        }

        if (!strategy.canContinueSpread(coreMined, extraBlocksMined, extraBlocks.size())) {
            return;
        }

        for (var offset : strategy.getNextSpreadCores(hitFace, playerFacing)) {
            spreadCores.addLast(current.clone().add(offset));
        }
    }

    private boolean tryExcavateAt(Location pos) {
        if (mined >= getConfig().getMaxMineCount()) {
            return false;
        }

        if (!isValid(pos)) {
            return false;
        }

        var block = pos.getBlock();
        if (!player.breakBlock(block)) {
            return false;
        }

        onExcavatedAt(pos);
        return true;
    }

    private void onExcavatedAt(Location pos) {
        mined++;
        if (getConfig().isAutoPickup()) {
            pickupDrops(pos);
        }
    }

    private void pickupDrops(Location pos) {
        for (var entity : start.world().getNearbyEntities(BoundingBox.of(pos.getBlock()))) {
            if (!(entity instanceof CraftItem item) || !item.isValid()
                || item.getTicksLived() > 1 || !item.canPlayerPickup()) {
                continue;
            }

            item.setPickupDelay(0);
            item.getHandle().playerTouch(((CraftPlayer) player).getHandle());
        }
    }

    private boolean isValid(Location pos) {
        if (!isWithinDistance(pos)) {
            return false;
        }

        if (!isBlockLoaded(pos)) {
            return false;
        }

        var block = pos.getBlock();
        var type = block.getType();

        if (getConfig().isBlockDisallowed(type)) {
            return false;
        }

        if (!isBreakableBlock(block)) {
            return false;
        }

        if (!isSameBlock(block)) {
            return false;
        }

        if (!mayInteract(pos)) {
            return false;
        }

        return checkTool(block);
    }

    private boolean isWithinDistance(Location pos) {
        double maxDistance = getConfig().getMaxMineDistance();
        return pos.distanceSquared(start.pos()) < maxDistance * maxDistance;
    }

    private boolean isBlockLoaded(Location pos) {
        var world = start.world();
        if (pos.getBlockY() < world.getMinHeight() || pos.getBlockY() >= world.getMaxHeight()) {
            return false;
        }
        return pos.isChunkLoaded();
    }

    private boolean isBreakableBlock(Block block) {
        var type = block.getType();
        if (type.isAir() || block.isLiquid()) {
            return false;
        }
        return type.getHardness() >= 0;
    }

    private boolean mayInteract(Location pos) {
        var level = ((CraftWorld) start.world()).getHandle();
        return level.mayInteract(((CraftPlayer) player).getHandle(), BlockPosHelper.toBlockPos(pos));
    }

    private boolean isSameBlock(Block block) {
        var config = getConfig();
        if (shape != Shape.NONE && config.shouldShapeIgnoresBlockMismatch()) {
            return true;
        }

        var type = block.getType();
        if (type == start.type()) {
            if (config.shouldMatchBlockState(start.type())) {
                return start.data().equals(block.getBlockData());
            }
            return true;
        }

        return config.isInSameGroup(start.type(), type);
    }

    private boolean checkTool(Block block) {
        var config = getConfig();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return true;
        }

        var held = player.getInventory().getItemInMainHand();
        if (config.willDamageTool() && stopBeforeToolBroken && isAboutToBreak(held)) {
            return false;
        }

        boolean toolChanged = !start.tool().isAir() && held.getType() != start.tool();
        if (toolChanged && (stopAfterToolBroken || config.requireToolMatches())) {
            return false;
        }

        if (config.requireToolMatches()) {
            return config.isCustomMatchedTool(held.getType(), block.getType())
                || block.isPreferredTool(held);
        }
        return true;
    }

    private boolean isAboutToBreak(ItemStack stack) {
        var tool = stack.getData(DataComponentTypes.TOOL);
        if (tool == null || stack.hasData(DataComponentTypes.UNBREAKABLE)) {
            return false;
        }
        var maxDamage = stack.getData(DataComponentTypes.MAX_DAMAGE);
        if (maxDamage == null) {
            return false;
        }
        int damage = stack.getDataOrDefault(DataComponentTypes.DAMAGE, 0);
        return damage + tool.damagePerBlock() >= maxDamage;
    }

    private ConfigManager getConfig() {
        return plugin.getConfigManager();
    }
}
