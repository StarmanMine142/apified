package starman.apified.api.network.bridge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

@SuppressWarnings("unused")
public final class ClientNetworkUtil {
    public interface Bridge {
        void send(CustomPacketPayload payload);
    }

    private static Bridge bridge;

    private ClientNetworkUtil() {}

    public static void setBridge(Bridge b) {
        if (bridge != null) {
            throw new IllegalStateException("Bridge already set");
        }
        bridge = b;
    }

    public static void send(CustomPacketPayload payload) {
        if (bridge == null) {
            throw new IllegalStateException("Network bridge is not initialized");
        }
        bridge.send(payload);
    }
}
