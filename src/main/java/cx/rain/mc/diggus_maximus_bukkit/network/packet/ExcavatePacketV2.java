package cx.rain.mc.diggus_maximus_bukkit.network.packet;

import cx.rain.mc.diggus_maximus_bukkit.PluginConstants;
import cx.rain.mc.diggus_maximus_bukkit.excavator.Shape;
import cx.rain.mc.diggus_maximus_bukkit.utility.BlockPosHelper;
import cx.rain.mc.diggus_maximus_bukkit.utility.DirectionHelper;
import cx.rain.mc.diggus_maximus_bukkit.utility.IdentifierHelper;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;

public record ExcavatePacketV2(Location pos, NamespacedKey blockId, Shape shape, BlockFace hitFace,
                               boolean stopBeforeToolBroken,
                               boolean stopAfterToolBroken) implements CustomPacketPayload {
    public static final NamespacedKey KEY = new NamespacedKey(PluginConstants.MOD_ID, "excavate");
    public static final String ID = KEY.asString();

    public static final Type<ExcavatePacketV2> TYPE = new Type<>(IdentifierHelper.toIdentifier(KEY));

    public static final StreamCodec<FriendlyByteBuf, ExcavatePacketV2> STREAM_CODEC =
        StreamCodec.of(ExcavatePacketV2::write, ExcavatePacketV2::read);

    @SuppressWarnings("deprecation")
    private static ExcavatePacketV2 read(FriendlyByteBuf buf) {
        var pos = BlockPosHelper.toLocation(buf.readBlockPos());
        var blockId = IdentifierHelper.toNamespacedKey(buf.readIdentifier());
        var shape = buf.readEnum(Shape.class);
        var hitFace = DirectionHelper.toBlockFace(buf.readEnum(Direction.class));
        var stopBeforeToolBroken = buf.readBoolean();
        var stopAfterToolBroken = buf.readBoolean();
        return new ExcavatePacketV2(pos, blockId, shape, hitFace, stopBeforeToolBroken, stopAfterToolBroken);
    }

    @SuppressWarnings("deprecation")
    private static void write(FriendlyByteBuf buf, ExcavatePacketV2 packet) {
        buf.writeBlockPos(BlockPosHelper.toBlockPos(packet.pos));
        buf.writeIdentifier(IdentifierHelper.toIdentifier(packet.blockId));
        buf.writeEnum(packet.shape);
        buf.writeEnum(DirectionHelper.toDirection(packet.hitFace));
        buf.writeBoolean(packet.stopBeforeToolBroken);
        buf.writeBoolean(packet.stopAfterToolBroken);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
