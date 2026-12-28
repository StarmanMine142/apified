package starman.apified.api.network.rule_sync;

import net.minecraft.resources.Identifier;

import java.util.Objects;

@SuppressWarnings("unused")
public record RuleSyncHandle(Identifier ruleId, boolean defaultValue) {
    public RuleSyncHandle {
        Objects.requireNonNull(ruleId, "ruleId");
    }

    public boolean isEnabled() {
        return ClientRuleState.isEnabled(ruleId, defaultValue);
    }

    public void set(boolean enabled) {
        ClientRuleState.set(ruleId, enabled);
    }

    public void clear() {
        ClientRuleState.clear(ruleId);
    }
}