package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import org.bukkit.block.BlockFace;
import org.bukkit.util.BlockVector;

import java.util.List;

public final class ThreeByThreeTunnelSpreadStrategy extends ThreeByThreeSpreadStrategy {
    @Override
    public List<BlockVector> getNextSpreadCores(BlockFace hitFace, BlockFace playerFacing) {
        return List.of(hitFace.getOppositeFace().getDirection().toBlockVector());
    }
}
