package starman.apified.impl.credits;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import starman.apified.api.credits.CreditEntry;
import starman.apified.api.credits.CreditsRegistry;

import java.util.List;

public final class CreditsListScreen extends Screen {
    private final Screen parent;

    public CreditsListScreen(Screen parent) {
        super(Component.translatable("credits.apified"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<CreditEntry> entries = CreditsRegistry.getSortedEntries();

        int buttonWidth = Math.min(300, this.width - 40);
        int buttonHeight = 20;
        int spacing = 6;
        int startY = 56;

        for (int i = 0; i < entries.size(); i++) {
            CreditEntry entry = entries.get(i);
            int y = startY + i * (buttonHeight + spacing);
            if (y + buttonHeight > this.height - 44) {
                break;
            }

            this.addRenderableWidget(
                    Button.builder(entry.title(), btn ->
                                    this.minecraft.setScreen(new CreditsViewScreen(this, entry)))
                            .bounds((this.width - buttonWidth) / 2, y, buttonWidth, buttonHeight)
                            .build()
            );
        }

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose())
                        .bounds((this.width - 200) / 2, this.height - 32, 200, 20)
                        .build()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xB0000000);
        graphics.centeredText(this.font, this.title, this.width / 2, 22, 0xFFFFFFFF);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}