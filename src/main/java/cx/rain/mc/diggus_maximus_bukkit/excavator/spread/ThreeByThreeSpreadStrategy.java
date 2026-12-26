package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import cx.rain.mc.diggus_maximus_bukkit.utility.DirectionHelper;
import org.bukkit.block.BlockFace;
import org.bukkit.util.BlockVector;

import java.util.List;

public class ThreeByThreeSpreadStrategy implements ISpreadStrategy {
    private static final List<BlockVector> X_NORMAL = List.of(
        new BlockVector(0, 1, 0),
        new BlockVector(0, -1, 0),
        new BlockVector(0, 0, 1),
        new BlockVector(0, 0, -1),
        new BlockVector(0, 1, 1),
        new BlockVector(0, 1, -1),
        new BlockVector(0, -1, 1),
        new BlockVector(0, -1, -1)
    );

    private static final List<BlockVector> Y_NORMAL = List.of(
        new BlockVector(1, 0, 0),
        new BlockVector(-1, 0, 0),
        new BlockVector(1, 0, 1),
        new BlockVector(-1, 0, 1),
        new BlockVector(0, 0, 1),
        new BlockVector(0, 0, -1),
        new BlockVector(1, 0, -1),
        new BlockVector(-1, 0, -1)
    );

    private static final List<BlockVector> Z_NORMAL = List.of(
        new BlockVector(0, 1, 0),
        new BlockVector(0, -1, 0),
        new BlockVector(1, 0, 0),
        new BlockVector(-1, 0, 0),
        new BlockVector(1, 1, 0),
        new BlockVector(-1, 1, 0),
        new BlockVector(1, -1, 0),
        new BlockVector(-1, -1, 0)
    );

    @Override
    public List<BlockVector> getExtraBlocks(BlockFace hitFace) {
        return switch (DirectionHelper.getAxis(hitFace)) {
            case X -> X_NORMAL;
            case Y -> Y_NORMAL;
            case Z -> Z_NORMAL;
        };
    }
}
