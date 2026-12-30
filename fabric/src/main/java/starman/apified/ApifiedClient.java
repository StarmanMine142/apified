package starman.apified;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import starman.apified.api.event.ContainerMouseClickRegistration;
import starman.apified.api.event.ItemTooltipRegistration;
import starman.apified.api.keymapping.KeyMappingRegistry;
import starman.apified.api.misc.Access;
import starman.apified.api.model_renderer.ModelRendererRegistration;
import starman.apified.api.network.NetworkRegistry;
import starman.apified.api.network.bridge.ClientNetworkUtil;
import starman.apified.api.network.rule_sync.RuleSyncPayload;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ApifiedClient implements ClientModInitializer {
    private static final Set<CustomPacketPayload.Type<?>> REGISTERED_RECEIVERS = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitializeClient() {
        ClientNetworkUtil.setBridge(ClientPlayNetworking::send);
        ApifiedClientCommon.onInitializeClient();
        ItemTooltipCallback.EVENT.register(ItemTooltipRegistration::fire);

        for (NetworkRegistry.ClientEntry<?> entry : NetworkRegistry.clientbound()) {
            registerClientReceiver(entry);
        }

        NetworkRegistry.setClientRegistrar(new NetworkRegistry.ClientRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void register(NetworkRegistry.ClientEntry<T> entry) {
                registerClientType(entry);
                registerClientReceiver(entry);
            }
        });

        KeyMappingRegistry.setRegistrar(KeyMappingHelper::registerKeyMapping);

        ClientPlayNetworking.registerGlobalReceiver(
                RuleSyncPayload.TYPE,
                (payload, ctx) -> ctx.client().execute(() -> ApifiedClientCommon.onRuleSyncPayload(payload))
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(ApifiedClientCommon::onClientDisconnect));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof AbstractContainerScreen<?> containerScreen)) {
                return;
            }
            ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> {
                boolean consumed = ContainerMouseClickRegistration.fire(
                        containerScreen,
                        event.x(),
                        event.y(),
                        event.button(),
                        event.hasShiftDown(),
                        Access.ContainerScreen.getLeftPos(containerScreen),
                        Access.ContainerScreen.getTopPos(containerScreen)
                );
                return !consumed;
            });
        });

        ModelRendererRegistration.fireLayers((location, definition) ->
                ModelLayerRegistry.registerModelLayer(location, definition::get)
        );

        ModelRendererRegistration.fireRenderers(EntityRenderers::register);

        ApifiedCommon.LOGGER.info("Apified Client Initialized!");
    }

    private static <T extends CustomPacketPayload> void registerClientType(NetworkRegistry.ClientEntry<T> entry) {
        try {
            PayloadTypeRegistry.clientboundPlay()
                    .register(entry.type(), entry.codec());
        } catch (IllegalArgumentException ignored) {
        }
    }

    private static <T extends CustomPacketPayload> void registerClientReceiver(NetworkRegistry.ClientEntry<T> entry) {
        if (!REGISTERED_RECEIVERS.add(entry.type())) {
            return;
        }
        ClientPlayNetworking.registerGlobalReceiver(entry.type(), (payload, ctx) ->
                ctx.client().execute(() -> entry.handler().handle(payload)));
    }
}