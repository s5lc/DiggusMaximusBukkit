package cx.rain.mc.diggus_maximus_bukkit.utility;

import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.Arrays;

public class BlockFaceHelper {
    private static final BlockFace[] CARTESIAN_FACES = Arrays.stream(BlockFace.values())
        .filter(BlockFace::isCartesian)
        .toArray(BlockFace[]::new);

    public static BlockFace getNearest(Vector direction) {
        var result = BlockFace.NORTH;
        var max = Double.NEGATIVE_INFINITY;
        for (var candidate : CARTESIAN_FACES) {
            var dot = direction.dot(candidate.getDirection());
            if (dot > max) {
                max = dot;
                result = candidate;
            }
        }
        return result;
    }
}
