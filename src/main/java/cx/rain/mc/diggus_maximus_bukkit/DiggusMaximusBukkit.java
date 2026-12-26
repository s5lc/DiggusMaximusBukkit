package cx.rain.mc.diggus_maximus_bukkit;

import cx.rain.mc.diggus_maximus_bukkit.config.ConfigManager;
import cx.rain.mc.diggus_maximus_bukkit.excavator.ExcavationService;
import cx.rain.mc.diggus_maximus_bukkit.listener.ExcavationListener;
import cx.rain.mc.diggus_maximus_bukkit.network.ExcavateMessageListener;
import cx.rain.mc.diggus_maximus_bukkit.network.packet.ExcavateFailedPacket;
import cx.rain.mc.diggus_maximus_bukkit.network.packet.ExcavatePacketV2;
import cx.rain.mc.diggus_maximus_bukkit.network.v1.ExcavatePacketV1;
import lombok.Getter;
import net.kyori.adventure.key.KeyPattern;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public final class DiggusMaximusBukkit extends JavaPlugin {
    private static DiggusMaximusBukkit INSTANCE;

    @Getter
    private ConfigManager configManager;

    @Getter
    private ExcavationService excavationService;

    public DiggusMaximusBukkit() {
        INSTANCE = this;
    }

    public static DiggusMaximusBukkit getInstance() {
        return INSTANCE;
    }

    @KeyPattern.Namespace
    @Override
    public @NotNull String namespace() {
        return PluginConstants.MOD_ID;
    }

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        excavationService = new ExcavationService(this);

        var messenger = getServer().getMessenger();
        var messageListener = new ExcavateMessageListener(this);
        messenger.registerIncomingPluginChannel(this, ExcavatePacketV2.ID, messageListener);
        messenger.registerIncomingPluginChannel(this, ExcavatePacketV1.ID, messageListener);
        messenger.registerOutgoingPluginChannel(this, ExcavateFailedPacket.ID);

        getServer().getPluginManager().registerEvents(new ExcavationListener(this), this);
    }

    @Override
    public void onDisable() {
        var messenger = getServer().getMessenger();
        messenger.unregisterIncomingPluginChannel(this);
        messenger.unregisterOutgoingPluginChannel(this);
    }
}
