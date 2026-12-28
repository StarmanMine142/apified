package starman.apified.api.gamerule;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.Codec;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRules;
import starman.apified.impl.mixin.common.invoker.GameRulesInvoker;

import java.util.function.ToIntFunction;

@SuppressWarnings("unused")
public final class GameRuleRegistry {
    private GameRuleRegistry() {}

    public static GameRule<Boolean> registerBoolean(
            String id,
            GameRuleCategory category,
            boolean defaultValue
    ) {
        return GameRulesInvoker.apified$registerBoolean(id, category, defaultValue);
    }

    public static GameRule<Integer> registerInteger(
            String id,
            GameRuleCategory category,
            int defaultValue,
            int min
    ) {
        return GameRulesInvoker.apified$registerInteger(id, category, defaultValue, min);
    }

    public static GameRule<Integer> registerInteger(
            String id,
            GameRuleCategory category,
            int defaultValue,
            int min,
            int max
    ) {
        return GameRulesInvoker.apified$registerInteger(id, category, defaultValue, min, max);
    }

    public static GameRule<Integer> registerInteger(
            String id,
            GameRuleCategory category,
            int defaultValue,
            int min,
            int max,
            FeatureFlagSet requiredFeatures
    ) {
        return GameRulesInvoker.apified$registerInteger(
                id,
                category,
                defaultValue,
                min,
                max,
                requiredFeatures
        );
    }

    public static <T> GameRule<T> register(
            String id,
            GameRuleCategory category,
            GameRuleType typeHint,
            ArgumentType<T> argumentType,
            Codec<T> codec,
            T defaultValue,
            FeatureFlagSet requiredFeatures,
            GameRules.VisitorCaller<T> visitorCaller,
            ToIntFunction<T> commandResultFunction
    ) {
        return GameRulesInvoker.apified$register(
                id,
                category,
                typeHint,
                argumentType,
                codec,
                defaultValue,
                requiredFeatures,
                visitorCaller,
                commandResultFunction
        );
    }
}