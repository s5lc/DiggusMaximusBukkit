package cx.rain.mc.diggus_maximus_bukkit.network.v1;

import cx.rain.mc.diggus_maximus_bukkit.PluginConstants;
import cx.rain.mc.diggus_maximus_bukkit.excavator.Shape;
import cx.rain.mc.diggus_maximus_bukkit.utility.BlockPosHelper;
import cx.rain.mc.diggus_maximus_bukkit.utility.DirectionHelper;
import cx.rain.mc.diggus_maximus_bukkit.utility.IdentifierHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record ExcavatePacketV1(Location pos, NamespacedKey blockId, @Nullable BlockFace facing, Shape shape)
    implements CustomPacketPayload {
    public static final NamespacedKey KEY = new NamespacedKey(PluginConstants.MOD_ID, "start_excavate_packet");
    public static final String ID = KEY.asString();

    public static final Type<ExcavatePacketV1> TYPE = new Type<>(IdentifierHelper.toIdentifier(KEY));

    public static final StreamCodec<FriendlyByteBuf, ExcavatePacketV1> STREAM_CODEC =
        StreamCodec.of(ExcavatePacketV1::write, ExcavatePacketV1::read);

    private static final int NO_FACING = -1;

    private static ExcavatePacketV1 read(FriendlyByteBuf buf) {
        var pos = BlockPosHelper.toLocation(buf.readBlockPos());
        var blockId = IdentifierHelper.toNamespacedKey(buf.readIdentifier());
        var facing = DirectionHelper.fromId(buf.readInt());
        var shape = V1ShapeHelper.getShape(buf.readInt());
        return new ExcavatePacketV1(pos, blockId, facing, shape);
    }

    private static void write(FriendlyByteBuf buf, ExcavatePacketV1 packet) {
        buf.writeBlockPos(BlockPosHelper.toBlockPos(packet.pos));
        buf.writeIdentifier(IdentifierHelper.toIdentifier(packet.blockId));
        buf.writeInt(packet.facing == null ? NO_FACING : DirectionHelper.toDirection(packet.facing).get3DDataValue());
        buf.writeInt(V1ShapeHelper.getShapeId(packet.shape));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
