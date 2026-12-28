package starman.apified.api.network.bridge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;

@SuppressWarnings("unused")
public final class ServerNetworkUtil {
    @FunctionalInterface
    public interface ServerBridge {
        void send(ServerPlayer player, CustomPacketPayload payload);
    }

    private static volatile ServerBridge bridge;

    private ServerNetworkUtil() {}

    public static void setBridge(ServerBridge serverBridge) {
        Objects.requireNonNull(serverBridge, "serverBridge");
        if (bridge != null) {
            throw new IllegalStateException("Server network bridge already set");
        }
        bridge = serverBridge;
    }

    public static boolean isAvailable() {
        return bridge != null;
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(payload, "payload");
        ServerBridge current = bridge;
        if (current == null) {
            throw new IllegalStateException("Server network bridge is not initialized");
        }
        current.send(player, payload);
    }

    public static void trySend(ServerPlayer player, CustomPacketPayload payload) {
        ServerBridge current = bridge;
        if (current != null && player != null && payload != null) {
            current.send(player, payload);
        }
    }
}