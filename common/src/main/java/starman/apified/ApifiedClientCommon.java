package starman.apified;

import starman.apified.api.config.integration.ConfigIntegration;
import starman.apified.api.network.rule_sync.ClientRuleState;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.test.ConfigTestScreens;

public final class ApifiedClientCommon {
    private ApifiedClientCommon() {}

    public static void onInitializeClient() {
        ConfigIntegration.registerDevOnly(ApifiedCommon.MOD_ID, ConfigTestScreens::createHubScreen);
    }

    public static void onRuleSyncPayload(RuleSyncPayload payload) {
        ClientRuleState.set(payload.ruleId(), payload.enabled());
    }

    public static void onClientDisconnect() {
        ClientRuleState.clearAll();
    }
}