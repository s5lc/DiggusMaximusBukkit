package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import cx.rain.mc.diggus_maximus_bukkit.DiggusMaximusBukkit;
import org.bukkit.block.BlockFace;
import org.bukkit.util.BlockVector;

import java.util.List;

public class NoShapeSpreadStrategy implements ISpreadStrategy {
    private static final List<BlockVector> STANDARD = List.of(
        new BlockVector(0, 1, 0),
        new BlockVector(0, 0, 1),
        new BlockVector(0, -1, 0),
        new BlockVector(1, 0, 0),
        new BlockVector(0, 0, -1),
        new BlockVector(-1, 0, 0)
    );

    private static final List<BlockVector> STANDARD_DIAGONALLY = List.of(
        new BlockVector(-1, -1, -1),
        new BlockVector(0, -1, -1),
        new BlockVector(1, -1, -1),
        new BlockVector(-1, 0, -1),
        new BlockVector(0, 0, -1),
        new BlockVector(1, 0, -1),
        new BlockVector(-1, 1, -1),
        new BlockVector(0, 1, -1),
        new BlockVector(1, 1, -1),
        new BlockVector(-1, -1, 0),
        new BlockVector(0, -1, 0),
        new BlockVector(1, -1, 0),
        new BlockVector(-1, 0, 0),
        new BlockVector(1, 0, 0),
        new BlockVector(-1, 1, 0),
        new BlockVector(0, 1, 0),
        new BlockVector(1, 1, 0),
        new BlockVector(-1, -1, 1),
        new BlockVector(0, -1, 1),
        new BlockVector(1, -1, 1),
        new BlockVector(-1, 0, 1),
        new BlockVector(0, 0, 1),
        new BlockVector(1, 0, 1),
        new BlockVector(-1, 1, 1),
        new BlockVector(0, 1, 1),
        new BlockVector(1, 1, 1)
    );

    @Override
    public List<BlockVector> getNextSpreadCores(BlockFace hitFace, BlockFace playerFacing) {
        return getNextSpreadCores(DiggusMaximusBukkit.getInstance().getConfigManager().isDiagonallyMine());
    }

    public static List<BlockVector> getNextSpreadCores(boolean diagonally) {
        return diagonally ? STANDARD_DIAGONALLY : STANDARD;
    }
}
