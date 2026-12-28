package starman.apified.api.network.bridge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.Objects;

@SuppressWarnings("unused")
public final class ClientNetworkUtil {
    @FunctionalInterface
    public interface ClientBridge {
        void send(CustomPacketPayload payload);
    }

    private static volatile ClientBridge bridge;

    private ClientNetworkUtil() {}

    public static void setBridge(ClientBridge clientBridge) {
        Objects.requireNonNull(clientBridge, "clientBridge");
        if (bridge != null) {
            throw new IllegalStateException("Client network bridge already set");
        }
        bridge = clientBridge;
    }

    public static boolean isAvailable() {
        return bridge != null;
    }

    public static void send(CustomPacketPayload payload) {
        Objects.requireNonNull(payload, "payload");
        ClientBridge current = bridge;
        if (current == null) {
            throw new IllegalStateException("Client network bridge is not initialized");
        }
        current.send(payload);
    }

    public static void trySend(CustomPacketPayload payload) {
        ClientBridge current = bridge;
        if (current != null && payload != null) {
            current.send(payload);
        }
    }
}