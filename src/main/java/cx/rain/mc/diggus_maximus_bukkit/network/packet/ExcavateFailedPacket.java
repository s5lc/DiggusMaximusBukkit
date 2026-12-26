package cx.rain.mc.diggus_maximus_bukkit.network.packet;

import cx.rain.mc.diggus_maximus_bukkit.PluginConstants;
import cx.rain.mc.diggus_maximus_bukkit.utility.IdentifierHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

public record ExcavateFailedPacket(Reason reason) implements CustomPacketPayload {
    public static final NamespacedKey KEY = new NamespacedKey(PluginConstants.MOD_ID, "excavate_failed");
    public static final String ID = KEY.asString();

    public static final Type<ExcavateFailedPacket> TYPE = new Type<>(IdentifierHelper.toIdentifier(KEY));

    public static final StreamCodec<FriendlyByteBuf, ExcavateFailedPacket> STREAM_CODEC =
        StreamCodec.of(ExcavateFailedPacket::write, ExcavateFailedPacket::read);

    @SuppressWarnings("deprecation")
    private static ExcavateFailedPacket read(FriendlyByteBuf buf) {
        return new ExcavateFailedPacket(buf.readEnum(Reason.class));
    }

    @SuppressWarnings("deprecation")
    private static void write(FriendlyByteBuf buf, ExcavateFailedPacket packet) {
        buf.writeEnum(packet.reason);
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public enum Reason {
        NOT_ENABLED,
        SHAPE_NOT_ENABLED,
    }
}
