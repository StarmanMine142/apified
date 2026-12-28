package starman.apified.test;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import starman.apified.api.config.screen.Setting;
import starman.apified.api.config.screen.VanillaConfigScreen;

import static starman.apified.api.config.screen.VanillaConfigScreen.interval;

public final class ConfigTestScreens {
    private static final Setting.Bool BOOL_1 = Setting.ofBool(true);
    private static final Setting.Bool BOOL_2 = Setting.ofBool(false);
    private static final Setting.Bool BOOL_3 = Setting.ofBool(true);
    private static final Setting.Bool BOOL_4 = Setting.ofBool(false);
    private static final Setting.Bool BOOL_5 = Setting.ofBool(true);
    private static final Setting.Bool BOOL_6 = Setting.ofBool(false);

    private static final Setting.Int INT_VAL = Setting.ofInt(10);
    private static final Setting.Long LONG_VAL = Setting.ofLong(1000L);
    private static final Setting.Float FLOAT_VAL = Setting.ofFloat(1.5F);
    private static final Setting.Double DOUBLE_VAL = Setting.ofDouble(0.25D);

    private ConfigTestScreens() {}

    public static Screen createHubScreen(@Nullable Screen parent) {
        return new HubScreen(parent);
    }

    public static Screen createSingleColumnWarnScreen(@Nullable Screen parent) {
        return VanillaConfigScreen.builder(Component.literal("Test: 1 Col + Warn"))
                .parent(parent)
                .columnsPerRow(1)
                .optionWidth(220)
                .unsaveWarn(true)
                .bool(Component.literal("Bool A"), Component.literal("First boolean"), BOOL_1)
                .dependsOnGameRule(Identifier.fromNamespaceAndPath("nishtyaks", "enable_equip_in_ui"))
                .bool(Component.literal("Bool B"), Component.literal("Second boolean"), BOOL_2)
                .dependsOnOption("Bool A")
                .intValue(Component.literal("Int"), Component.literal("Integer field"), INT_VAL, interval(1, 100))
                .longValue(Component.literal("Long"), null, LONG_VAL, interval(0L, 100000L))
                .floatValue(Component.literal("Float"), Component.literal("Supports . and ,"), FLOAT_VAL, interval(0.0F, 10.0F))
                .doubleValue(Component.literal("Double"), null, DOUBLE_VAL, interval(0.0D, 1.0D))
                .saveButtonKey("config.save")
                .onSave(() -> {})
                .build();
    }

    public static Screen createTwoColumnsNoWarnScreen(@Nullable Screen parent) {
        return VanillaConfigScreen.builder(Component.literal("Test: 2 Cols + No Warn"))
                .parent(parent)
                .columnsPerRow(2)
                .optionWidth(260)
                .unsaveWarn(false)
                .bool(Component.literal("B1"), null, BOOL_1)
                .bool(Component.literal("B2"), null, BOOL_2)
                .bool(Component.literal("B3"), null, BOOL_3)
                .bool(Component.literal("B4"), null, BOOL_4)
                .intValue(Component.literal("Very Long Label For Number Field"), null, INT_VAL, interval(-50, 50))
                .onSave(() -> {})
                .build();
    }

    public static Screen createThreeColumnsScreen(@Nullable Screen parent) {
        return VanillaConfigScreen.builder(Component.literal("Test: 3 Cols"))
                .parent(parent)
                .columnsPerRow(3)
                .optionWidth(300)
                .unsaveWarn(true)
                .unsavedWarning(Component.literal("Custom unsaved warning!"))
                .bool(Component.literal("C1"), null, BOOL_1)
                .bool(Component.literal("C2"), null, BOOL_2)
                .bool(Component.literal("C3"), null, BOOL_3)
                .bool(Component.literal("C4"), null, BOOL_4)
                .bool(Component.literal("C5"), null, BOOL_5)
                .bool(Component.literal("C6"), null, BOOL_6)
                .floatValue(Component.literal("Ratio"), null, FLOAT_VAL, interval(0.1F, 5.0F))
                .onSave(() -> {})
                .build();
    }

    private static final class HubScreen extends Screen {
        private final @Nullable Screen parent;

        private HubScreen(@Nullable Screen parent) {
            super(Component.literal("Apified Config Test Hub"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int centerX = this.width / 2;
            int y = this.height / 4;

            this.addRenderableWidget(Button.builder(
                    Component.literal("1 Column + Warn (All Types)"),
                    btn -> this.minecraft.setScreen(createSingleColumnWarnScreen(this))
            ).bounds(centerX - 110, y, 220, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("2 Columns + No Warn"),
                    btn -> this.minecraft.setScreen(createTwoColumnsNoWarnScreen(this))
            ).bounds(centerX - 110, y + 26, 220, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("3 Columns + Custom Warning"),
                    btn -> this.minecraft.setScreen(createThreeColumnsScreen(this))
            ).bounds(centerX - 110, y + 52, 220, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.back"),
                    btn -> onClose()
            ).bounds(centerX - 100, this.height - 28, 200, 20).build());
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
            super.extractRenderState(graphics, mouseX, mouseY, a);
            graphics.text(
                    this.font,
                    this.title,
                    (this.width - this.font.width(this.title)) / 2,
                    16,
                    0xFFFFFFFF,
                    true
            );
        }

        @Override
        public void onClose() {
            this.minecraft.setScreen(this.parent);
        }
    }
}