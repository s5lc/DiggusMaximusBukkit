package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import cx.rain.mc.diggus_maximus_bukkit.utility.DirectionHelper;
import org.bukkit.Axis;
import org.bukkit.block.BlockFace;
import org.bukkit.util.BlockVector;

import java.util.List;

public final class OneByTwoTunnelSpreadStrategy extends OneByTwoSpreadStrategy {
    @Override
    public List<BlockVector> getNextSpreadCores(BlockFace hitFace, BlockFace playerFacing) {
        var face = DirectionHelper.getAxis(hitFace) == Axis.Y ? playerFacing : hitFace.getOppositeFace();
        return List.of(face.getDirection().toBlockVector());
    }
}
