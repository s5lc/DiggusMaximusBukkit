package cx.rain.mc.diggus_maximus_bukkit.utility;

import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class PayloadHelper {
    public static <T> T decode(StreamCodec<? super FriendlyByteBuf, T> codec, byte[] data) {
        return codec.decode(new FriendlyByteBuf(Unpooled.wrappedBuffer(data)));
    }

    public static <T> byte[] encode(StreamCodec<? super FriendlyByteBuf, T> codec, T value) {
        var buf = new FriendlyByteBuf(Unpooled.buffer());
        codec.encode(buf, value);
        return ByteBufUtil.getBytes(buf);
    }
}
