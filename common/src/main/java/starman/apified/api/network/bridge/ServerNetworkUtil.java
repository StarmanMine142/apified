package starman.apified.api.network.bridge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

@SuppressWarnings("unused")
public final class ServerNetworkUtil {
    @FunctionalInterface
    public interface ServerBridge {
        void send(ServerPlayer player, CustomPacketPayload payload);
    }

    private static ServerBridge bridge;

    private ServerNetworkUtil() {}

    public static void setBridge(ServerBridge b) {
        if (bridge != null) {
            throw new IllegalStateException("Server network bridge already set");
        }
        bridge = b;
    }

    public static boolean isAvailable() {
        return bridge != null;
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        if (bridge == null) {
            throw new IllegalStateException("Server network bridge is not initialized");
        }
        bridge.send(player, payload);
    }

    public static void trySend(ServerPlayer player, CustomPacketPayload payload) {
        if (bridge != null && player != null) {
            bridge.send(player, payload);
        }
    }
}