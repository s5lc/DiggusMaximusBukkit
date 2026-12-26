package cx.rain.mc.diggus_maximus_bukkit.utility;

import net.minecraft.core.Direction;
import org.bukkit.Axis;
import org.bukkit.block.BlockFace;

public class DirectionHelper {
    public static Direction toDirection(BlockFace face) {
        return switch (face) {
            case DOWN -> Direction.DOWN;
            case UP -> Direction.UP;
            case NORTH -> Direction.NORTH;
            case SOUTH -> Direction.SOUTH;
            case WEST -> Direction.WEST;
            case EAST -> Direction.EAST;
            default -> throw new IllegalArgumentException("Not a cartesian face: " + face);
        };
    }

    public static BlockFace toBlockFace(Direction direction) {
        return switch (direction) {
            case DOWN -> BlockFace.DOWN;
            case UP -> BlockFace.UP;
            case NORTH -> BlockFace.NORTH;
            case SOUTH -> BlockFace.SOUTH;
            case WEST -> BlockFace.WEST;
            case EAST -> BlockFace.EAST;
        };
    }

    public static Axis getAxis(BlockFace face) {
        return switch (face) {
            case EAST, WEST -> Axis.X;
            case UP, DOWN -> Axis.Y;
            case NORTH, SOUTH -> Axis.Z;
            default -> throw new IllegalArgumentException("Not a cartesian face: " + face);
        };
    }

    public static BlockFace fromId(int id) {
        if (id == -1) {
            return null;
        }
        if (id < 0 || id >= Direction.values().length) {
            throw new IllegalArgumentException("Unknown facing id: " + id);
        }
        return toBlockFace(Direction.from3DDataValue(id));
    }
}
