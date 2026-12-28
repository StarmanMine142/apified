package starman.apified.api.config.screen;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.*;

@SuppressWarnings("unused")
public class VanillaConfigScreen extends Screen {
    private static final int DEFAULT_OPTION_WIDTH = 220;
    private static final int OPTION_HEIGHT = 20;
    private static final int OPTION_GAP = 26;
    private static final int COLUMN_GAP = 8;
    private static final int LABEL_PADDING_X = 6;
    private static final int LABEL_FIELD_GAP = 6;
    private static final int TITLE_Y = 16;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int LABEL_COLOR = 0xFFE0E0E0;
    private static final int WARNING_COLOR = 0xFFFF5555;
    private static final int ROW_BG_COLOR = 0x66000000;

    private final @Nullable Screen parent;
    private final List<ConfigOption> options;
    private final Map<ConfigOption, List<ConfigDependency>> optionDependencies;
    private final @Nullable Runnable onSave;
    private final Component saveButtonLabel;
    private final Component unsavedWarning;
    private final boolean unsaveWarn;
    private final List<RowLabel> rowLabels = new ArrayList<>();

    private int optionWidth = DEFAULT_OPTION_WIDTH;
    private int configuredColumns = 1;
    private boolean hasUnsavedChanges = false;
    private boolean showWarning = false;

    private VanillaConfigScreen(
            Component title,
            @Nullable Screen parent,
            List<ConfigOption> options,
            Map<ConfigOption, List<ConfigDependency>> optionDependencies,
            @Nullable Runnable onSave,
            Component saveButtonLabel,
            Component unsavedWarning,
            boolean unsaveWarn
    ) {
        super(title);
        this.parent = parent;
        this.options = options;
        this.optionDependencies = optionDependencies;
        this.onSave = onSave;
        this.saveButtonLabel = saveButtonLabel;
        this.unsavedWarning = unsavedWarning;
        this.unsaveWarn = unsaveWarn;
    }

    public static Builder builder(Component title) {
        return new Builder(title);
    }

    public static <T> ConfigOption.Range<T> interval(T min, T max) {
        return new ConfigOption.Range<>(min, max);
    }

    protected int columnsPerRow() {
        return configuredColumns;
    }

    private int resolvedColumnsPerRow() {
        int cols = columnsPerRow();
        if (cols <= 1) {
            return 1;
        }
        return Math.min(3, cols);
    }

    private @Nullable Component resolveTooltip(ConfigOption option, boolean prependFullTitle) {
        Component base = option.tooltip();
        List<ConfigDependency> deps = optionDependencies.get(option);
        Component defaultVal = option.defaultValueText();

        boolean hasDeps = deps != null && !deps.isEmpty();
        if (!prependFullTitle && base == null && !hasDeps && defaultVal == null) {
            return null;
        }

        MutableComponent result = Component.empty();
        boolean hasContent = false;

        if (prependFullTitle) {
            result.append(option.key().copy().withStyle(ChatFormatting.BOLD));
            hasContent = true;
        }

        if (base != null) {
            if (hasContent) {
                result.append(Component.literal("\n"));
            }
            result.append(base);
            hasContent = true;
        }

        if (defaultVal != null) {
            if (hasContent) {
                result.append(Component.literal("\n"));
            }
            result.append(
                    Component.translatable("editGamerule.default", defaultVal)
                            .withStyle(ChatFormatting.GRAY)
            );
            hasContent = true;
        }

        if (hasDeps) {
            for (ConfigDependency dep : deps) {
                if (hasContent) {
                    result.append(Component.literal("\n\n"));
                }
                result.append(dep.toTooltipLine());
                hasContent = true;
            }
        }
        return result;
    }

    private void attachResolvedTooltip(ConfigOption option, AbstractWidget widget) {
        attachResolvedTooltip(option, widget, false);
    }

    private void attachResolvedTooltip(ConfigOption option, AbstractWidget widget, boolean prependFullTitle) {
        Component resolved = resolveTooltip(option, prependFullTitle);
        if (resolved != null) {
            widget.setTooltip(Tooltip.create(resolved));
        }
    }

    @Override
    protected void init() {
        rowLabels.clear();

        List<ConfigOption.BooleanOption> boolOptions = new ArrayList<>();
        List<ConfigOption.NumberFieldOption> numberOptions = new ArrayList<>();
        for (ConfigOption option : options) {
            if (option instanceof ConfigOption.BooleanOption boolOption) {
                boolOptions.add(boolOption);
            } else if (option instanceof ConfigOption.NumberFieldOption numberOption) {
                numberOptions.add(numberOption);
            }
        }

        int centerX = this.width / 2;
        int y = this.height / 6 + 24;

        if (!boolOptions.isEmpty()) {
            int cols = resolvedColumnsPerRow();
            int rowLeft = centerX - optionWidth / 2;
            int gapsWidth = COLUMN_GAP * (cols - 1);
            int availableWidth = Math.max(cols, optionWidth - gapsWidth);
            int baseCellWidth = availableWidth / cols;
            int remainder = availableWidth % cols;

            int x = rowLeft;
            for (int i = 0; i < boolOptions.size(); i++) {
                ConfigOption.BooleanOption option = boolOptions.get(i);
                int col = i % cols;
                int cellWidth = baseCellWidth + (col < remainder ? 1 : 0);

                AbstractWidget widget = option.createWidget(x, y, cellWidth, OPTION_HEIGHT, this::markChanged);
                attachResolvedTooltip(option, widget);
                this.addRenderableWidget(widget);

                if (col == cols - 1 || i == boolOptions.size() - 1) {
                    y += OPTION_GAP;
                    x = rowLeft;
                } else {
                    x += cellWidth + COLUMN_GAP;
                }
            }
        }

        int numberX = centerX - optionWidth / 2;
        for (ConfigOption.NumberFieldOption option : numberOptions) {
            int fieldWidth = Math.min(90, Math.max(50, optionWidth / 3));
            int labelX = numberX + LABEL_PADDING_X;
            int labelY = y + (OPTION_HEIGHT - 8) / 2;
            int maxLabelWidth = Math.max(0, optionWidth - fieldWidth - LABEL_PADDING_X - LABEL_FIELD_GAP);

            boolean truncated = this.font.width(option.key()) > maxLabelWidth;
            Component labelText = ellipsize(option.key(), maxLabelWidth);

            AbstractWidget widget = option.createWidget(numberX, y, optionWidth, OPTION_HEIGHT, this::markChanged);
            attachResolvedTooltip(option, widget, truncated);
            this.addRenderableWidget(widget);

            rowLabels.add(new RowLabel(
                    labelText,
                    numberX,
                    y,
                    optionWidth,
                    OPTION_HEIGHT,
                    labelX,
                    labelY
            ));

            y += OPTION_GAP;
        }

        this.addRenderableWidget(
                Button.builder(saveButtonLabel, btn -> saveAndClose())
                        .bounds(centerX - 100, this.height - 28, 200, OPTION_HEIGHT)
                        .build()
        );
    }

    public void markChanged() {
        this.hasUnsavedChanges = true;
        this.showWarning = false;
    }

    private void saveAndClose() {
        for (ConfigOption option : options) {
            option.apply();
        }
        if (onSave != null) {
            onSave.run();
        }
        this.hasUnsavedChanges = false;
        this.showWarning = false;
        this.minecraft.setScreen(this.parent);
    }

    private Component ellipsize(Component text, int maxWidth) {
        if (maxWidth <= 0) {
            return Component.empty();
        }
        if (this.font.width(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int ellipsisWidth = this.font.width(ellipsis);
        int targetWidth = Math.max(0, maxWidth - ellipsisWidth);

        String raw = text.getString();
        int end = raw.length();
        while (end > 0 && this.font.width(raw.substring(0, end)) > targetWidth) {
            end--;
        }
        return Component.literal(raw.substring(0, end) + ellipsis);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        for (RowLabel label : rowLabels) {
            graphics.fill(
                    label.bgX(),
                    label.bgY(),
                    label.bgX() + label.bgWidth(),
                    label.bgY() + label.bgHeight(),
                    ROW_BG_COLOR
            );
        }

        super.extractRenderState(graphics, mouseX, mouseY, a);

        int titleX = (this.width - this.font.width(this.title)) / 2;
        graphics.text(this.font, this.title, titleX, TITLE_Y, TITLE_COLOR, true);

        for (RowLabel label : rowLabels) {
            graphics.text(this.font, label.text().getVisualOrderText(), label.textX(), label.textY(), LABEL_COLOR, true);
        }

        if (this.showWarning) {
            int warnX = (this.width - this.font.width(this.unsavedWarning)) / 2;
            int warnY = this.height - 28 - 14;
            graphics.text(this.font, this.unsavedWarning, warnX, warnY, WARNING_COLOR, true);
        }
    }

    @Override
    public void onClose() {
        boolean dirty = hasUnsavedChanges || options.stream().anyMatch(ConfigOption::isDirty);
        if (dirty) {
            if (this.unsaveWarn && !this.showWarning) {
                this.showWarning = true;
                return;
            }
            for (ConfigOption option : options) {
                option.revert();
            }
        }
        this.minecraft.setScreen(this.parent);
    }

    private record RowLabel(
            Component text,
            int bgX,
            int bgY,
            int bgWidth,
            int bgHeight,
            int textX,
            int textY
    ) {}

    public static final class Builder {
        private final Component title;
        private final List<ConfigOption> options = new ArrayList<>();
        private final Map<ConfigOption, List<ConfigDependency>> optionDependencies = new IdentityHashMap<>();
        private @Nullable Screen parent;
        private @Nullable Runnable onSave;
        private int optionWidth = DEFAULT_OPTION_WIDTH;
        private int columnsPerRow = 1;
        private Component saveButtonLabel = Component.translatable("config.save");
        private Component unsavedWarning = Component.translatable("config.unsaved")
                .withStyle(ChatFormatting.RED);
        private boolean unsaveWarn = true;

        public Builder(Component title) {
            this.title = title;
        }

        public Builder parent(@Nullable Screen parent) {
            this.parent = parent;
            return this;
        }

        public Builder optionWidth(int optionWidth) {
            this.optionWidth = optionWidth;
            return this;
        }

        public Builder columnsPerRow(int columnsPerRow) {
            this.columnsPerRow = columnsPerRow;
            return this;
        }

        public Builder onSave(@Nullable Runnable onSave) {
            this.onSave = onSave;
            return this;
        }

        public Builder saveButtonLabel(Component label) {
            this.saveButtonLabel = label;
            return this;
        }

        public Builder saveButtonKey(String translationKey, Object... args) {
            this.saveButtonLabel = Component.translatable(translationKey, args);
            return this;
        }

        public Builder unsavedWarning(Component warning) {
            this.unsavedWarning = warning;
            return this;
        }

        public Builder unsavedWarningKey(String translationKey, Object... args) {
            this.unsavedWarning = Component.translatable(translationKey, args).withStyle(ChatFormatting.RED);
            return this;
        }

        public Builder unsaveWarn(boolean unsaveWarn) {
            this.unsaveWarn = unsaveWarn;
            return this;
        }

        public Builder dependsOn(ConfigDependency dependency) {
            if (options.isEmpty()) {
                throw new IllegalStateException("Cannot attach dependency before adding an option");
            }
            ConfigOption last = options.getLast();
            optionDependencies.computeIfAbsent(last, k -> new ArrayList<>()).add(dependency);
            return this;
        }

        public Builder dependsOnOption(String fieldOrOptionName) {
            return dependsOn(ConfigDependency.option(fieldOrOptionName));
        }

        public Builder dependsOnOption(Component optionName) {
            return dependsOn(ConfigDependency.option(optionName));
        }

        public Builder dependsOnOption(Setting<?> setting, String fieldName) {
            return dependsOn(ConfigDependency.option(setting, fieldName));
        }

        public Builder dependsOnOption(boolean value, String fieldName) {
            return dependsOn(ConfigDependency.option(value, fieldName));
        }

        public Builder dependsOnGameRule(String ruleId) {
            return dependsOn(ConfigDependency.gameRule(ruleId));
        }

        public Builder dependsOnGameRule(Identifier ruleId) {
            return dependsOn(ConfigDependency.gameRule(ruleId));
        }

        public Builder bool(Component key, @Nullable Component tooltip, Setting.Bool setting) {
            options.add(new ConfigOption.BooleanOption(key, tooltip, setting));
            return this;
        }

        public Builder bool(
                Component key,
                String tooltipTranslationKey,
                Setting.Bool setting,
                Object... tooltipArgs
        ) {
            Component tooltip = Component.translatable(tooltipTranslationKey, tooltipArgs);
            options.add(new ConfigOption.BooleanOption(key, tooltip, setting));
            return this;
        }

        public Builder bool(
                Component key,
                @Nullable Component tooltip,
                Supplier<Boolean> getter,
                Consumer<Boolean> setter
        ) {
            options.add(new ConfigOption.BooleanOption(key, tooltip, getter, setter));
            return this;
        }

        public Builder intValue(Component key, @Nullable Component tooltip, Setting.Int setting, ConfigOption.Range<Integer> range) {
            options.add(new ConfigOption.IntOption(key, tooltip, setting, range));
            return this;
        }

        public Builder intValue(
                Component key,
                @Nullable Component tooltip,
                IntSupplier getter,
                IntConsumer setter,
                ConfigOption.Range<Integer> range
        ) {
            options.add(new ConfigOption.IntOption(key, tooltip, getter, setter, range));
            return this;
        }

        public Builder longValue(Component key, @Nullable Component tooltip, Setting.Long setting, ConfigOption.Range<Long> range) {
            options.add(new ConfigOption.LongOption(key, tooltip, setting, range));
            return this;
        }

        public Builder longValue(
                Component key,
                @Nullable Component tooltip,
                LongSupplier getter,
                LongConsumer setter,
                ConfigOption.Range<Long> range
        ) {
            options.add(new ConfigOption.LongOption(key, tooltip, getter, setter, range));
            return this;
        }

        public Builder floatValue(
                Component key,
                @Nullable Component tooltip,
                Setting.Float setting,
                ConfigOption.Range<Float> range
        ) {
            options.add(new ConfigOption.FloatOption(key, tooltip, setting, range));
            return this;
        }

        public Builder floatValue(
                Component key,
                @Nullable Component tooltip,
                Supplier<Float> getter,
                Consumer<Float> setter,
                ConfigOption.Range<Float> range
        ) {
            options.add(new ConfigOption.FloatOption(key, tooltip, getter, setter, range));
            return this;
        }

        public Builder doubleValue(
                Component key,
                @Nullable Component tooltip,
                Setting.Double setting,
                ConfigOption.Range<Double> range
        ) {
            options.add(new ConfigOption.DoubleOption(key, tooltip, setting, range));
            return this;
        }

        public Builder doubleValue(
                Component key,
                @Nullable Component tooltip,
                DoubleSupplier getter,
                DoubleConsumer setter,
                ConfigOption.Range<Double> range
        ) {
            options.add(new ConfigOption.DoubleOption(key, tooltip, getter, setter, range));
            return this;
        }

        public Screen build() {
            Map<ConfigOption, List<ConfigDependency>> copiedDeps = new IdentityHashMap<>();
            for (Map.Entry<ConfigOption, List<ConfigDependency>> entry : optionDependencies.entrySet()) {
                copiedDeps.put(entry.getKey(), List.copyOf(entry.getValue()));
            }

            VanillaConfigScreen screen = new VanillaConfigScreen(
                    title,
                    parent,
                    List.copyOf(options),
                    copiedDeps,
                    onSave,
                    saveButtonLabel,
                    unsavedWarning,
                    unsaveWarn
            );
            screen.optionWidth = this.optionWidth;
            screen.configuredColumns = this.columnsPerRow;
            return screen;
        }
    }
}