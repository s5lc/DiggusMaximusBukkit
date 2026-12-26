package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import org.bukkit.block.BlockFace;
import org.bukkit.util.BlockVector;

import java.util.List;

public interface ISpreadStrategy {
    default List<BlockVector> getNextSpreadCores(BlockFace hitFace, BlockFace playerFacing) {
        return List.of();
    }

    default List<BlockVector> getExtraBlocks(BlockFace hitFace) {
        return List.of();
    }

    default boolean canContinueSpread(boolean coreMined, int extraBlocksMined, int totalExtraBlocks) {
        return coreMined;
    }
}
