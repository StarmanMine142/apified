package starman.apified;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import starman.apified.api.config.integration.ConfigIntegration;
import starman.apified.api.network.bridge.ClientNetworkUtil;
import starman.apified.api.network.rule_sync.ClientRuleState;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.test.ConfigTestScreens;

public class ApifiedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientNetworkUtil.setBridge(ClientPlayNetworking::send);
        ConfigIntegration.registerDevOnly(Constants.MOD_ID, ConfigTestScreens::createHubScreen);

        ClientPlayNetworking.registerGlobalReceiver(
                RuleSyncPayload.TYPE,
                (payload, ctx) -> ctx.client().execute(() ->
                        ClientRuleState.set(payload.ruleId(), payload.enabled()))
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(ClientRuleState::clearAll));

        Constants.LOGGER.info("Apified Client Initialized!");
    }
}