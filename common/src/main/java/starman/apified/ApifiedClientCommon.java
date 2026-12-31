package starman.apified;

import starman.apified.api.config.integration.ConfigIntegration;
import starman.apified.api.network.rule_sync.ClientRuleState;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.impl.Credits;
import starman.apified.test.ConfigTestScreens;
import starman.apified.test.CreditsApiTest;

public final class ApifiedClientCommon {
    private ApifiedClientCommon() {}

    public static void onInitializeClient() {
        ConfigIntegration.registerDevOnly(ApifiedCommon.MOD_ID, ConfigTestScreens::createHubScreen);
        CreditsApiTest.registerTestEntries();
        Credits.register();
    }

    public static void onRuleSyncPayload(RuleSyncPayload payload) {
        ClientRuleState.set(payload.ruleId(), payload.enabled());
    }

    public static void onClientDisconnect() {
        ClientRuleState.clearAll();
    }
}