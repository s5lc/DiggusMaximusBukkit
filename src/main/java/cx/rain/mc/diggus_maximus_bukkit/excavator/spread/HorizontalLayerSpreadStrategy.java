package cx.rain.mc.diggus_maximus_bukkit.excavator.spread;

import org.bukkit.Axis;
import org.bukkit.block.BlockFace;

public class HorizontalLayerSpreadStrategy extends LayerSpreadStrategy {
    @Override
    protected Axis getNormalAxis(BlockFace hitFace) {
        return Axis.Y;
    }
}
