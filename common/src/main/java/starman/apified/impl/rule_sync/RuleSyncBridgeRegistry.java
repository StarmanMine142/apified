package starman.apified.impl.rule_sync;

import net.minecraft.server.level.ServerPlayer;
import starman.apified.api.network.rule_sync.RuleSyncPayload;

import java.util.Objects;

public final class RuleSyncBridgeRegistry {
    @FunctionalInterface
    public interface ServerSender {
        void send(ServerPlayer player, RuleSyncPayload payload);
    }

    private static volatile ServerSender sender;

    private RuleSyncBridgeRegistry() {}

    public static void setSender(ServerSender serverSender) {
        sender = Objects.requireNonNull(serverSender, "serverSender");
    }

    public static void send(ServerPlayer player, RuleSyncPayload payload) {
        ServerSender current = sender;
        if (current != null && player != null) {
            current.send(player, payload);
        }
    }
}