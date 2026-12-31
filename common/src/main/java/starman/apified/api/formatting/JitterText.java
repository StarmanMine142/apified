package starman.apified.api.formatting;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;

@SuppressWarnings("unused")
public final class JitterText {
    private static final RandomSource RANDOM = RandomSource.create();

    private JitterText() {}

    public static void draw(
            GuiGraphicsExtractor graphics,
            Font font,
            Component text,
            int x,
            int y,
            int color,
            boolean dropShadow,
            float amplitudeX,
            float amplitudeY
    ) {
        draw(graphics, font, text.getVisualOrderText(), x, y, color, dropShadow, amplitudeX, amplitudeY);
    }

    public static void draw(
            GuiGraphicsExtractor graphics,
            Font font,
            FormattedCharSequence sequence,
            int x,
            int y,
            int color,
            boolean dropShadow,
            float amplitudeX,
            float amplitudeY
    ) {
        double jitterX = (RANDOM.nextDouble() * 2.0 - 1.0) * amplitudeX;
        double jitterY = (RANDOM.nextDouble() * 2.0 - 1.0) * amplitudeY;

        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate((float) (x + jitterX), (float) (y + jitterY));
        graphics.text(font, sequence, 0, 0, color, dropShadow);
        pose.popMatrix();
    }

    public static void drawPerChar(
            GuiGraphicsExtractor graphics,
            Font font,
            String text,
            int x,
            int y,
            int color,
            boolean dropShadow,
            float amplitudeX,
            float amplitudeY
    ) {
        var pose = graphics.pose();
        int cursorX = x;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            int charWidth = font.width(ch);
            if (!ch.isBlank()) {
                double dx = (RANDOM.nextDouble() * 2.0 - 1.0) * amplitudeX;
                double dy = (RANDOM.nextDouble() * 2.0 - 1.0) * amplitudeY;
                pose.pushMatrix();
                pose.translate((float) (cursorX + dx), (float) (y + dy));
                graphics.text(font, ch, 0, 0, color, dropShadow);
                pose.popMatrix();
            }
            cursorX += charWidth;
        }
    }
}