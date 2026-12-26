package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import org.bukkit.block.BlockFace;
import org.bukkit.util.BlockVector;

import java.util.List;

public class OneByTwoSpreadStrategy implements ISpreadStrategy {
    private static final List<BlockVector> ABOVE = List.of(new BlockVector(0, 1, 0));
    private static final List<BlockVector> BELOW = List.of(new BlockVector(0, -1, 0));

    @Override
    public List<BlockVector> getExtraBlocks(BlockFace hitFace) {
        return hitFace == BlockFace.DOWN ? ABOVE : BELOW;
    }
}
