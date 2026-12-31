package starman.apified.api.formatting;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

@SuppressWarnings("unused")
public final class TextFormattingApi {
    private TextFormattingApi() {}

    public static MutableComponent rainbowStatic(Component text) {
        return RainbowText.staticRainbow(text);
    }

    public static MutableComponent rainbowStatic(String text) {
        return RainbowText.staticRainbow(text);
    }

    public static MutableComponent rainbowAnimated(Component text) {
        return RainbowText.animatedRainbow(text);
    }

    public static MutableComponent rainbowAnimated(Component text, float speedCyclesPerSecond, float wavelengthChars) {
        return RainbowText.animatedRainbow(text, speedCyclesPerSecond, wavelengthChars);
    }

    public static MutableComponent rainbowAnimated(String text) {
        return RainbowText.animatedRainbow(text, 0.75F, 8.0F);
    }

    public static MutableComponent rainbowAnimated(String text, float speedCyclesPerSecond, float wavelengthChars) {
        return RainbowText.animatedRainbow(text, speedCyclesPerSecond, wavelengthChars);
    }

    public static void drawJitter(
            GuiGraphicsExtractor graphics,
            Font font,
            Component text,
            int x,
            int y,
            int color,
            boolean dropShadow,
            float amplitude
    ) {
        JitterText.draw(graphics, font, text, x, y, color, dropShadow, amplitude, amplitude);
    }

    public static void drawJitter(
            GuiGraphicsExtractor graphics,
            Font font,
            Component text,
            int x,
            int y,
            int color,
            boolean dropShadow,
            float amplitude,
            Style style
    ) {
        Component styled = style == null || style == Style.EMPTY
                ? text
                : text.copy().withStyle(style);
        JitterText.draw(graphics, font, styled, x, y, color, dropShadow, amplitude, amplitude);
    }
}