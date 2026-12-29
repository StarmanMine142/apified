package starman.apified.api.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
public final class NetworkRegistry {
    private static final List<ServerEntry<?>> SERVERBOUND = new CopyOnWriteArrayList<>();
    private static final List<ClientEntry<?>> CLIENTBOUND = new CopyOnWriteArrayList<>();

    private static final Set<CustomPacketPayload.Type<?>> REGISTERED_SERVER_TYPES = ConcurrentHashMap.newKeySet();
    private static final Set<CustomPacketPayload.Type<?>> REGISTERED_CLIENT_TYPES = ConcurrentHashMap.newKeySet();

    private static volatile ServerRegistrar serverRegistrar;
    private static volatile ClientRegistrar clientRegistrar;

    private NetworkRegistry() {}

    @FunctionalInterface
    public interface ServerHandler<T extends CustomPacketPayload> {
        void handle(ServerPlayer player, T payload);
    }

    @FunctionalInterface
    public interface ClientHandler<T extends CustomPacketPayload> {
        void handle(T payload);
    }

    @FunctionalInterface
    public interface ServerRegistrar {
        <T extends CustomPacketPayload> void register(ServerEntry<T> entry);
    }

    @FunctionalInterface
    public interface ClientRegistrar {
        <T extends CustomPacketPayload> void register(ClientEntry<T> entry);
    }

    public record ServerEntry<T extends CustomPacketPayload>(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            ServerHandler<T> handler
    ) {}

    public record ClientEntry<T extends CustomPacketPayload>(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            ClientHandler<T> handler
    ) {}

    public static <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            ServerHandler<T> handler
    ) {
        ServerEntry<T> entry = new ServerEntry<>(
                Objects.requireNonNull(type, "type"),
                Objects.requireNonNull(codec, "codec"),
                Objects.requireNonNull(handler, "handler")
        );
        SERVERBOUND.add(entry);
        dispatchServer(entry);
    }

    public static <T extends CustomPacketPayload> void registerClientbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            ClientHandler<T> handler
    ) {
        ClientEntry<T> entry = new ClientEntry<>(
                Objects.requireNonNull(type, "type"),
                Objects.requireNonNull(codec, "codec"),
                Objects.requireNonNull(handler, "handler")
        );
        CLIENTBOUND.add(entry);
        dispatchClient(entry);
    }

    public static void setServerRegistrar(ServerRegistrar registrar) {
        serverRegistrar = Objects.requireNonNull(registrar, "registrar");
        for (ServerEntry<?> entry : SERVERBOUND) {
            dispatchServer(entry);
        }
    }

    public static void setClientRegistrar(ClientRegistrar registrar) {
        clientRegistrar = Objects.requireNonNull(registrar, "registrar");
        for (ClientEntry<?> entry : CLIENTBOUND) {
            dispatchClient(entry);
        }
    }

    private static <T extends CustomPacketPayload> void dispatchServer(ServerEntry<T> entry) {
        ServerRegistrar registrar = serverRegistrar;
        if (registrar != null && REGISTERED_SERVER_TYPES.add(entry.type())) {
            registrar.register(entry);
        }
    }

    private static <T extends CustomPacketPayload> void dispatchClient(ClientEntry<T> entry) {
        ClientRegistrar registrar = clientRegistrar;
        if (registrar != null && REGISTERED_CLIENT_TYPES.add(entry.type())) {
            registrar.register(entry);
        }
    }

    public static List<ServerEntry<?>> serverbound() {
        return List.copyOf(SERVERBOUND);
    }

    public static List<ClientEntry<?>> clientbound() {
        return List.copyOf(CLIENTBOUND);
    }
}