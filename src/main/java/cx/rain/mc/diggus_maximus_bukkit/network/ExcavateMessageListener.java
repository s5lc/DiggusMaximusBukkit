package cx.rain.mc.diggus_maximus_bukkit.network;

import cx.rain.mc.diggus_maximus_bukkit.DiggusMaximusBukkit;
import cx.rain.mc.diggus_maximus_bukkit.network.packet.ExcavatePacketV2;
import cx.rain.mc.diggus_maximus_bukkit.network.v1.ExcavatePacketV1;
import cx.rain.mc.diggus_maximus_bukkit.utility.PayloadHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ExcavateMessageListener implements PluginMessageListener {
    private final DiggusMaximusBukkit plugin;

    private final Set<UUID> warnedPlayers = new HashSet<>();

    public ExcavateMessageListener(DiggusMaximusBukkit plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte @NotNull [] message) {
        if (channel.equals(ExcavatePacketV2.ID)) {
            var packet = decode(ExcavatePacketV2.STREAM_CODEC, channel, player, message);
            if (packet != null) {
                plugin.getExcavationService().request(player, packet.pos(), packet.shape(), packet.hitFace(),
                    packet.stopBeforeToolBroken(), packet.stopAfterToolBroken());
            }
        } else if (channel.equals(ExcavatePacketV1.ID)) {
            var packet = decode(ExcavatePacketV1.STREAM_CODEC, channel, player, message);
            if (packet != null) {
                var config = plugin.getConfigManager();
                var hitFace = packet.facing() != null ? packet.facing() : BlockFace.NORTH;
                plugin.getExcavationService().request(player, packet.pos(), packet.shape(), hitFace,
                    config.shouldDontBreakTool(), config.shouldStopAfterToolBreak());
            }
        }
    }

    private <T> @Nullable T decode(StreamCodec<? super FriendlyByteBuf, T> codec, String channel, Player player,
                                   byte[] message) {
        try {
            return PayloadHelper.decode(codec, message);
        } catch (RuntimeException ex) {
            if (warnedPlayers.add(player.getUniqueId())) {
                plugin.getSLF4JLogger().warn("Malformed payload from {} in channel {}", player.getName(), channel, ex);
            }
            return null;
        }
    }
}
