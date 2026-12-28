package starman.apified.api.config.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Objects;

public sealed interface ConfigDependency
        permits ConfigDependency.OptionDependency,
        ConfigDependency.GameRuleDependency {

    Component toTooltipLine();

    static ConfigDependency option(String fieldOrOptionName) {
        Objects.requireNonNull(fieldOrOptionName, "fieldOrOptionName");
        return new OptionDependency(Component.literal(fieldOrOptionName));
    }

    static ConfigDependency option(Component optionLabel) {
        return new OptionDependency(optionLabel);
    }

    static ConfigDependency option(Setting<?> setting, String fieldName) {
        Objects.requireNonNull(setting, "setting");
        Objects.requireNonNull(fieldName, "fieldName");
        return new OptionDependency(Component.literal(fieldName));
    }

    static ConfigDependency option(boolean value, String fieldName) {
        Objects.requireNonNull(fieldName, "fieldName");
        return new OptionDependency(Component.literal(fieldName));
    }

    static ConfigDependency gameRule(String ruleId) {
        return new GameRuleDependency(ruleId);
    }

    static ConfigDependency gameRule(Identifier ruleId) {
        return new GameRuleDependency(ruleId.toString());
    }

    record OptionDependency(Component optionLabel) implements ConfigDependency {
        public OptionDependency {
            Objects.requireNonNull(optionLabel, "optionLabel");
        }

        @Override
        public Component toTooltipLine() {
            return Component.translatable("config.apified.depends_on.option", optionLabel)
                    .withStyle(ChatFormatting.GRAY);
        }
    }

    record GameRuleDependency(String ruleId) implements ConfigDependency {
        public GameRuleDependency {
            Objects.requireNonNull(ruleId, "ruleId");
        }

        @Override
        public Component toTooltipLine() {
            return Component.translatable("config.apified.depends_on.gamerule", ruleId)
                    .withStyle(ChatFormatting.GRAY);
        }
    }
}