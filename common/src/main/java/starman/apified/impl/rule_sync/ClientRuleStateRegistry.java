package starman.apified.impl.rule_sync;

import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientRuleStateRegistry {
    private static final Map<Identifier, Boolean> STATES = new ConcurrentHashMap<>();

    private ClientRuleStateRegistry() {}

    public static boolean getOrDefault(Identifier ruleId, boolean defaultValue) {
        Objects.requireNonNull(ruleId, "ruleId");
        Boolean value = STATES.get(ruleId);
        return value != null ? value : defaultValue;
    }

    public static void set(Identifier ruleId, boolean enabled) {
        Objects.requireNonNull(ruleId, "ruleId");
        STATES.put(ruleId, enabled);
    }

    public static void clear(Identifier ruleId) {
        Objects.requireNonNull(ruleId, "ruleId");
        STATES.remove(ruleId);
    }

    public static void clearAll() {
        STATES.clear();
    }
}