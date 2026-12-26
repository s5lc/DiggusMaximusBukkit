package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import org.bukkit.block.BlockFace;
import org.bukkit.util.BlockVector;

import java.util.List;

public class HoleSpreadStrategy implements ISpreadStrategy {
    @Override
    public List<BlockVector> getNextSpreadCores(BlockFace hitFace, BlockFace playerFacing) {
        return List.of(hitFace.getOppositeFace().getDirection().toBlockVector());
    }
}
