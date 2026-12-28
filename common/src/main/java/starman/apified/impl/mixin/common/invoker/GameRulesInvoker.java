package starman.apified.impl.mixin.common.invoker;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.Codec;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.ToIntFunction;

@Mixin(GameRules.class)
public interface GameRulesInvoker {
    @Invoker("registerBoolean")
    static GameRule<Boolean> apified$registerBoolean(
            String id,
            GameRuleCategory category,
            boolean defaultValue
    ) {
        throw new AssertionError();
    }

    @Invoker("registerInteger")
    static GameRule<Integer> apified$registerInteger(
            String id,
            GameRuleCategory category,
            int defaultValue,
            int min
    ) {
        throw new AssertionError();
    }

    @Invoker("registerInteger")
    static GameRule<Integer> apified$registerInteger(
            String id,
            GameRuleCategory category,
            int defaultValue,
            int min,
            int max
    ) {
        throw new AssertionError();
    }

    @Invoker("registerInteger")
    static GameRule<Integer> apified$registerInteger(
            String id,
            GameRuleCategory category,
            int defaultValue,
            int min,
            int max,
            FeatureFlagSet requiredFeatures
    ) {
        throw new AssertionError();
    }

    @Invoker("register")
    static <T> GameRule<T> apified$register(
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
        throw new AssertionError();
    }
}