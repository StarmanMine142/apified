package starman.apified.impl.mixin.invoker;

import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRules.class)
public interface GameRulesInvoker {
    @Invoker("registerBoolean")
    static GameRule<Boolean> apified$registerBoolean(String id, GameRuleCategory category, boolean defaultValue) {
        throw new AssertionError();
    }
}