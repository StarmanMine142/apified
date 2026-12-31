package starman.apified.api.formatting;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

@SuppressWarnings("unused")
public final class RainbowText {
    private RainbowText() {}

    public static MutableComponent staticRainbow(Component text) {
        return staticRainbow(text, 0.0F, 1.0F);
    }

    public static MutableComponent staticRainbow(Component text, float hueOffset, float saturation) {
        return buildRainbow(text.getString(), hueOffset, saturation, 1.0F, text.getStyle());
    }

    public static MutableComponent staticRainbow(String text) {
        return staticRainbow(text, 0.0F, 1.0F);
    }

    public static MutableComponent staticRainbow(String text, float hueOffset, float saturation) {
        return buildRainbow(text, hueOffset, saturation, 1.0F, Style.EMPTY);
    }

    public static MutableComponent animatedRainbow(Component text) {
        return animatedRainbow(text, 0.75F, 8.0F);
    }

    public static MutableComponent animatedRainbow(Component text, float speedCyclesPerSecond, float wavelengthChars) {
        return animatedRainbow(text.getString(), speedCyclesPerSecond, wavelengthChars, 1.0F, text.getStyle());
    }

    public static MutableComponent animatedRainbow(String text, float speedCyclesPerSecond, float wavelengthChars) {
        return animatedRainbow(text, speedCyclesPerSecond, wavelengthChars, 1.0F, Style.EMPTY);
    }

    public static MutableComponent animatedRainbow(
            String text,
            float speedCyclesPerSecond,
            float wavelengthChars,
            float saturation,
            Style baseStyle
    ) {
        double seconds = Util.getMillis() / 1000.0;
        float phase = (float) (seconds * speedCyclesPerSecond);
        float safeWavelength = Math.max(1.0F, wavelengthChars);

        MutableComponent root = Component.empty();
        int visibleIndex = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isWhitespace(ch)) {
                root.append(Component.literal(String.valueOf(ch)).withStyle(baseStyle));
                continue;
            }
            float hue = (phase - (visibleIndex / safeWavelength)) % 1.0F;
            if (hue < 0.0F) {
                hue += 1.0F;
            }
            int rgb = hsvToRgb(hue, saturation, 1.0F);
            root.append(Component.literal(String.valueOf(ch)).withStyle(baseStyle.withColor(rgb)));
            visibleIndex++;
        }
        return root;
    }

    private static MutableComponent buildRainbow(
            String text,
            float hueOffset,
            float saturation,
            float brightness,
            Style baseStyle
    ) {
        MutableComponent root = Component.empty();
        int visibleCount = 0;
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isWhitespace(text.charAt(i))) {
                visibleCount++;
            }
        }
        if (visibleCount == 0) {
            return Component.literal(text).withStyle(baseStyle);
        }

        int index = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isWhitespace(ch)) {
                root.append(Component.literal(String.valueOf(ch)).withStyle(baseStyle));
                continue;
            }
            float hue = ((hueOffset + (index / (float) visibleCount)) % 1.0F + 1.0F) % 1.0F;
            int rgb = hsvToRgb(hue, saturation, brightness);
            root.append(Component.literal(String.valueOf(ch)).withStyle(baseStyle.withColor(rgb)));
            index++;
        }
        return root;
    }

    public static int hsvToRgb(float h, float s, float v) {
        float hue = (h % 1.0F + 1.0F) % 1.0F;
        float sat = Mth.clamp(s, 0.0F, 1.0F);
        float val = Mth.clamp(v, 0.0F, 1.0F);

        int i = (int) Math.floor(hue * 6.0F);
        float f = hue * 6.0F - i;
        float p = val * (1.0F - sat);
        float q = val * (1.0F - f * sat);
        float t = val * (1.0F - (1.0F - f) * sat);

        float r;
        float g;
        float b;
        switch (i % 6) {
            case 0 -> { r = val; g = t; b = p; }
            case 1 -> { r = q; g = val; b = p; }
            case 2 -> { r = p; g = val; b = t; }
            case 3 -> { r = p; g = q; b = val; }
            case 4 -> { r = t; g = p; b = val; }
            default -> { r = val; g = p; b = q; }
        }

        int ri = Math.round(r * 255.0F);
        int gi = Math.round(g * 255.0F);
        int bi = Math.round(b * 255.0F);
        return (ri << 16) | (gi << 8) | bi;
    }
}