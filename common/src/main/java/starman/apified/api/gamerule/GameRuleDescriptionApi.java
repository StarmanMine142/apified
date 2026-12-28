package starman.apified.api.gamerule;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.gamerules.GameRule;
import starman.apified.PlatformEnv;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

@SuppressWarnings("unused")
public final class GameRuleDescriptionApi {
    private static final Map<String, UnaryOperator<MutableComponent>> BY_KEY = new ConcurrentHashMap<>();
    private static final Map<GameRule<?>, String> KEYS_BY_RULE = new ConcurrentHashMap<>();

    private GameRuleDescriptionApi() {}

    public static void bindDescriptionKey(GameRule<?> rule, String translationKey) {
        KEYS_BY_RULE.put(rule, translationKey);
    }

    public static void registerClient(GameRule<?> rule, Supplier<UnaryOperator<MutableComponent>> formatterSupplier) {
        if (!PlatformEnv.isClient()) {
            return;
        }
        String key = KEYS_BY_RULE.get(rule);
        if (key != null) {
            BY_KEY.put(key, formatterSupplier.get());
        }
    }

    public static void registerByKey(String translationKey, UnaryOperator<MutableComponent> formatter) {
        BY_KEY.put(translationKey, formatter);
    }

    public static MutableComponent format(String translationKey, MutableComponent base) {
        UnaryOperator<MutableComponent> formatter = BY_KEY.get(translationKey);
        return formatter != null ? formatter.apply(base) : base;
    }
}