package cx.rain.mc.diggus_maximus_bukkit.excavator;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;

public record StartBlock(World world, Location pos, Material type, BlockData data,
                         Material tool, BlockFace facing) {
}
