package starman.apified.impl.credits;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public final class TitleScreenCreditsOverlay {
    private static final int MARGIN_X = 3;
    private static final int MARGIN_Y = 3;

    private TitleScreenCreditsOverlay() {}

    public static void extractRenderState(TitleScreen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Component label = Component.translatable("credits.apified");
        Font font = Minecraft.getInstance().font;
        int textWidth = font.width(label);
        int x = screen.width - textWidth - MARGIN_X;
        int y = MARGIN_Y;
        boolean hovered = isHovered(screen, label, mouseX, mouseY);

        int color = hovered ? 0xFFFFFF55 : 0xFFFFFFFF;
        graphics.text(font, label, x, y, color, true);
        if (hovered) {
            graphics.fill(x, y + font.lineHeight, x + textWidth, y + font.lineHeight + 1, color);
        }
    }

    public static boolean mouseClicked(TitleScreen screen, MouseButtonEvent event) {
        Component label = Component.translatable("credits.apified");
        if (event.button() != 0 || !isHovered(screen, label, event.x(), event.y())) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        mc.setScreen(new CreditsListScreen(screen));
        return true;
    }

    private static boolean isHovered(TitleScreen screen, Component label, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        int textWidth = font.width(label);
        int x = screen.width - textWidth - MARGIN_X;
        int y = MARGIN_Y;
        return mouseX >= x && mouseX <= x + textWidth && mouseY >= y && mouseY <= y + font.lineHeight;
    }
}