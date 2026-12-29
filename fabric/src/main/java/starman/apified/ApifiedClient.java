package starman.apified;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import starman.apified.api.keymapping.KeyMappingRegistry;
import starman.apified.api.network.bridge.ClientNetworkUtil;
import starman.apified.api.network.rule_sync.RuleSyncPayload;

public class ApifiedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientNetworkUtil.setBridge(ClientPlayNetworking::send);
        ApifiedClientCommon.onInitializeClient();

        KeyMappingRegistry.setRegistrar(KeyMappingHelper::registerKeyMapping);

        ClientPlayNetworking.registerGlobalReceiver(
                RuleSyncPayload.TYPE,
                (payload, ctx) -> ctx.client().execute(() -> ApifiedClientCommon.onRuleSyncPayload(payload))
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(ApifiedClientCommon::onClientDisconnect));

        ApifiedCommon.LOGGER.info("Apified Client Initialized!");
    }
}