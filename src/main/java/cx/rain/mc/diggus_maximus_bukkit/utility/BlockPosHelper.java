package cx.rain.mc.diggus_maximus_bukkit.utility;

import net.minecraft.core.BlockPos;
import org.bukkit.Location;

public class BlockPosHelper {
    public static BlockPos toBlockPos(Location location) {
        return new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public static Location toLocation(BlockPos pos) {
        return new Location(null, pos.getX(), pos.getY(), pos.getZ());
    }
}
