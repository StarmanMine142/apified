package starman.apified.impl.gamerule;

import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import starman.apified.impl.mixin.invoker.GameRulesInvoker;

public final class GameRules {
    private GameRules() {}

    public static GameRule<Boolean> ENABLE_ENTITY_INTERACTING;

    public static void initialize() {
        ENABLE_ENTITY_INTERACTING = GameRulesInvoker.apified$registerBoolean(
                "apified:enable_entity_interacting", GameRuleCategory.MOBS, true);
    }
}