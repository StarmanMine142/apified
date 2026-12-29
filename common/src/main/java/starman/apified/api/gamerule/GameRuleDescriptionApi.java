package starman.apified.api.gamerule;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.gamerules.GameRule;
import starman.apified.api.platform.Platform;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@SuppressWarnings("unused")
public final class GameRuleDescriptionApi {
    private static final Map<String, UnaryOperator<MutableComponent>> BY_KEY = new ConcurrentHashMap<>();
    private static final Map<GameRule<?>, String> KEY_OVERRIDES = new ConcurrentHashMap<>();

    private GameRuleDescriptionApi() {}

    public static void registerClient(GameRule<?> rule, Supplier<UnaryOperator<MutableComponent>> formatterSupplier) {
        if (!Platform.isClient()) {
            return;
        }
        String key = resolveDescriptionKey(rule);
        BY_KEY.put(key, formatterSupplier.get());
    }

    public static void registerClient(
            GameRule<?> rule,
            String descriptionKey,
            Supplier<UnaryOperator<MutableComponent>> formatterSupplier
    ) {
        KEY_OVERRIDES.put(rule, descriptionKey);
        registerClient(rule, formatterSupplier);
    }

    public static void registerByKey(String translationKey, UnaryOperator<MutableComponent> formatter) {
        BY_KEY.put(translationKey, formatter);
    }

    public static MutableComponent format(String translationKey, MutableComponent base) {
        UnaryOperator<MutableComponent> formatter = BY_KEY.get(translationKey);
        return formatter != null ? formatter.apply(base) : base;
    }

    private static String resolveDescriptionKey(GameRule<?> rule) {
        String overridden = KEY_OVERRIDES.get(rule);
        if (overridden != null) {
            return overridden;
        }
        rule.getIdentifierWithFallback();
        return rule.getDescriptionId() + ".description";
    }
}