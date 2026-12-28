package starman.apified.api.config.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.*;

@SuppressWarnings("unused")
public sealed interface ConfigOption permits
        ConfigOption.BooleanOption,
        ConfigOption.NumberFieldOption {

    record Range<T>(T min, T max) {
        public Range {
            Objects.requireNonNull(min, "min");
            Objects.requireNonNull(max, "max");
        }
    }

    Component key();

    @Nullable Component tooltip();

    default @Nullable Component defaultValueText() {
        return null;
    }

    AbstractWidget createWidget(int x, int y, int width, int height);

    default AbstractWidget createWidget(int x, int y, int width, int height, @Nullable Runnable onChanged) {
        return createWidget(x, y, width, height);
    }

    void apply();

    void revert();

    boolean isDirty();

    final class BooleanOption implements ConfigOption {
        private final Component key;
        private final @Nullable Component tooltip;
        private final Supplier<Boolean> getter;
        private final Consumer<Boolean> setter;
        private final boolean initialValue;
        private boolean value;

        public BooleanOption(Component key, @Nullable Component tooltip, Setting.Bool setting) {
            this(key, tooltip, setting::get, setting::set);
        }

        public BooleanOption(
                Component key,
                @Nullable Component tooltip,
                Supplier<Boolean> getter,
                Consumer<Boolean> setter
        ) {
            this.key = key;
            this.tooltip = tooltip;
            this.getter = getter;
            this.setter = setter;
            this.value = Boolean.TRUE.equals(getter.get());
            this.initialValue = this.value;
        }

        @Override
        public Component key() {
            return key;
        }

        @Override
        public @Nullable Component tooltip() {
            return tooltip;
        }

        @Override
        public Component defaultValueText() {
            return Component.translatable(initialValue ? "options.on" : "options.off");
        }

        @Override
        public AbstractWidget createWidget(int x, int y, int width, int height) {
            return createWidget(x, y, width, height, null);
        }

        @Override
        public AbstractWidget createWidget(int x, int y, int width, int height, @Nullable Runnable onChanged) {
            Button.Builder builder = Button.builder(
                            label(),
                            btn -> {
                                this.value = !this.value;
                                btn.setMessage(label());
                                if (onChanged != null) {
                                    onChanged.run();
                                }
                            }
                    )
                    .bounds(x, y, width, height);

            if (tooltip != null) {
                builder.tooltip(Tooltip.create(tooltip));
            }
            return builder.build();
        }

        @Override
        public void apply() {
            setter.accept(value);
        }

        @Override
        public void revert() {
            this.value = this.initialValue;
        }

        @Override
        public boolean isDirty() {
            return this.value != this.initialValue;
        }

        private Component label() {
            Component state = value
                    ? Component.translatable("options.on")
                    : Component.translatable("options.off");
            return key.copy().append(": ").append(state);
        }
    }

    sealed abstract class NumberFieldOption implements ConfigOption
            permits IntOption, LongOption, FloatOption, DoubleOption {
        private static final int COLOR_VALID = 0xFFE0E0E0;
        private static final int COLOR_INVALID = 0xFFFF5555;

        protected final Component key;
        protected final @Nullable Component tooltip;
        protected boolean valid = true;

        protected NumberFieldOption(Component key, @Nullable Component tooltip) {
            this.key = key;
            this.tooltip = tooltip;
        }

        @Override
        public Component key() {
            return key;
        }

        @Override
        public @Nullable Component tooltip() {
            return tooltip;
        }

        @Override
        public Component defaultValueText() {
            return Component.literal(initialText());
        }

        protected abstract String initialText();

        protected abstract boolean tryParseAndStage(String text);

        @Override
        public AbstractWidget createWidget(int x, int y, int width, int height) {
            return createWidget(x, y, width, height, null);
        }

        @Override
        public AbstractWidget createWidget(int x, int y, int width, int height, @Nullable Runnable onChanged) {
            int fieldWidth = Math.min(90, Math.max(50, width / 3));
            EditBox box = new EditBox(
                    Minecraft.getInstance().font,
                    x + width - fieldWidth,
                    y,
                    fieldWidth,
                    height,
                    key
            );
            String initial = initialText();
            box.setValue(initial);
            box.setResponder(text -> {
                valid = tryParseAndStage(text);
                box.setTextColor(valid ? COLOR_VALID : COLOR_INVALID);
                if (onChanged != null && !text.equals(initial)) {
                    onChanged.run();
                }
            });
            if (tooltip != null) {
                box.setTooltip(Tooltip.create(tooltip));
            }
            return box;
        }
    }

    final class IntOption extends NumberFieldOption {
        private final IntConsumer setter;
        private final int min;
        private final int max;
        private final int initialValue;
        private int value;

        public IntOption(Component key, @Nullable Component tooltip, Setting.Int setting, Range<Integer> range) {
            this(key, tooltip, setting::get, setting::set, range);
        }

        public IntOption(
                Component key,
                @Nullable Component tooltip,
                IntSupplier getter,
                IntConsumer setter,
                Range<Integer> range
        ) {
            super(key, tooltip);
            Objects.requireNonNull(range, "range");
            this.setter = setter;
            this.min = Math.min(range.min(), range.max());
            this.max = Math.max(range.min(), range.max());
            this.value = clamp(getter.getAsInt());
            this.initialValue = this.value;
        }

        @Override
        protected String initialText() {
            return Integer.toString(initialValue);
        }

        @Override
        protected boolean tryParseAndStage(String text) {
            try {
                int parsed = Integer.parseInt(text.trim());
                if (parsed < min || parsed > max) {
                    return false;
                }
                this.value = parsed;
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        @Override
        public void apply() {
            if (valid) {
                setter.accept(clamp(value));
            }
        }

        @Override
        public void revert() {
            this.value = this.initialValue;
            this.valid = true;
        }

        @Override
        public boolean isDirty() {
            return !valid || this.value != this.initialValue;
        }

        private int clamp(int v) {
            return Math.max(min, Math.min(max, v));
        }
    }

    final class LongOption extends NumberFieldOption {
        private final LongConsumer setter;
        private final long min;
        private final long max;
        private final long initialValue;
        private long value;

        public LongOption(Component key, @Nullable Component tooltip, Setting.Long setting, Range<Long> range) {
            this(key, tooltip, setting::get, setting::set, range);
        }

        public LongOption(
                Component key,
                @Nullable Component tooltip,
                LongSupplier getter,
                LongConsumer setter,
                Range<Long> range
        ) {
            super(key, tooltip);
            Objects.requireNonNull(range, "range");
            this.setter = setter;
            this.min = Math.min(range.min(), range.max());
            this.max = Math.max(range.min(), range.max());
            this.value = clamp(getter.getAsLong());
            this.initialValue = this.value;
        }

        @Override
        protected String initialText() {
            return Long.toString(initialValue);
        }

        @Override
        protected boolean tryParseAndStage(String text) {
            try {
                long parsed = Long.parseLong(text.trim());
                if (parsed < min || parsed > max) {
                    return false;
                }
                this.value = parsed;
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        @Override
        public void apply() {
            if (valid) {
                setter.accept(clamp(value));
            }
        }

        @Override
        public void revert() {
            this.value = this.initialValue;
            this.valid = true;
        }

        @Override
        public boolean isDirty() {
            return !valid || this.value != this.initialValue;
        }

        private long clamp(long v) {
            return Math.max(min, Math.min(max, v));
        }
    }

    final class FloatOption extends NumberFieldOption {
        private final Consumer<Float> setter;
        private final float min;
        private final float max;
        private final float initialValue;
        private float value;

        public FloatOption(Component key, @Nullable Component tooltip, Setting.Float setting, Range<Float> range) {
            this(key, tooltip, setting::get, setting::set, range);
        }

        public FloatOption(
                Component key,
                @Nullable Component tooltip,
                Supplier<Float> getter,
                Consumer<Float> setter,
                Range<Float> range
        ) {
            super(key, tooltip);
            Objects.requireNonNull(range, "range");
            this.setter = setter;
            this.min = Math.min(range.min(), range.max());
            this.max = Math.max(range.min(), range.max());
            this.value = clamp(getter.get());
            this.initialValue = this.value;
        }

        @Override
        protected String initialText() {
            return Float.toString(initialValue);
        }

        @Override
        protected boolean tryParseAndStage(String text) {
            try {
                float parsed = Float.parseFloat(text.trim().replace(',', '.'));
                if (!Float.isFinite(parsed) || parsed < min || parsed > max) {
                    return false;
                }
                this.value = parsed;
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        @Override
        public void apply() {
            if (valid) {
                setter.accept(clamp(value));
            }
        }

        @Override
        public void revert() {
            this.value = this.initialValue;
            this.valid = true;
        }

        @Override
        public boolean isDirty() {
            return !valid || Float.compare(this.value, this.initialValue) != 0;
        }

        private float clamp(float v) {
            return Math.max(min, Math.min(max, v));
        }
    }

    final class DoubleOption extends NumberFieldOption {
        private final DoubleConsumer setter;
        private final double min;
        private final double max;
        private final double initialValue;
        private double value;

        public DoubleOption(Component key, @Nullable Component tooltip, Setting.Double setting, Range<Double> range) {
            this(key, tooltip, setting::get, setting::set, range);
        }

        public DoubleOption(
                Component key,
                @Nullable Component tooltip,
                DoubleSupplier getter,
                DoubleConsumer setter,
                Range<Double> range
        ) {
            super(key, tooltip);
            Objects.requireNonNull(range, "range");
            this.setter = setter;
            this.min = Math.min(range.min(), range.max());
            this.max = Math.max(range.min(), range.max());
            this.value = clamp(getter.getAsDouble());
            this.initialValue = this.value;
        }

        @Override
        protected String initialText() {
            return Double.toString(initialValue);
        }

        @Override
        protected boolean tryParseAndStage(String text) {
            try {
                double parsed = Double.parseDouble(text.trim().replace(',', '.'));
                if (!Double.isFinite(parsed) || parsed < min || parsed > max) {
                    return false;
                }
                this.value = parsed;
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        @Override
        public void apply() {
            if (valid) {
                setter.accept(clamp(value));
            }
        }

        @Override
        public void revert() {
            this.value = this.initialValue;
            this.valid = true;
        }

        @Override
        public boolean isDirty() {
            return !valid || Double.compare(this.value, this.initialValue) != 0;
        }

        private double clamp(double v) {
            return Math.max(min, Math.min(max, v));
        }
    }
}