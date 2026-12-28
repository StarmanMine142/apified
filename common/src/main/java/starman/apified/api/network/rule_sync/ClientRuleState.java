package starman.apified.api.network.rule_sync;

import net.minecraft.resources.Identifier;
import starman.apified.impl.rule_sync.ClientRuleStateRegistry;

import java.util.function.BooleanSupplier;

@SuppressWarnings("unused")
public final class ClientRuleState {
    private ClientRuleState() {}

    public static boolean isEnabled(Identifier ruleId, boolean defaultValue) {
        return ClientRuleStateRegistry.getOrDefault(ruleId, defaultValue);
    }

    public static boolean isEnabled(Identifier ruleId, boolean defaultValue, BooleanSupplier clientConfigEnabled) {
        return clientConfigEnabled.getAsBoolean() && isEnabled(ruleId, defaultValue);
    }

    public static void set(Identifier ruleId, boolean enabled) {
        ClientRuleStateRegistry.set(ruleId, enabled);
    }

    public static void clear(Identifier ruleId) {
        ClientRuleStateRegistry.clear(ruleId);
    }

    public static void clearAll() {
        ClientRuleStateRegistry.clearAll();
    }
}