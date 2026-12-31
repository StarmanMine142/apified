package starman.apified.impl.credits;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import starman.apified.api.credits.CreditEntry;
import starman.apified.api.credits.TextAlignment;

import java.util.ArrayList;
import java.util.List;

public final class CreditsViewScreen extends Screen {
    private static final int HEADER_HEIGHT = 44;
    private static final int FOOTER_HEIGHT = 44;
    private static final int SCROLLBAR_WIDTH = 6;

    private final Screen parent;
    private final CreditEntry entry;

    private double scrollAmount;
    private int contentHeight;
    private boolean draggingScrollbar;

    public CreditsViewScreen(Screen parent, CreditEntry entry) {
        super(entry.title());
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_BACK, btn -> this.onClose())
                        .bounds((this.width - 200) / 2, this.height - 32, 200, 20)
                        .build()
        );
        this.contentHeight = computeContentHeight();
        clampScroll();
    }

    private int viewportTop() {
        return HEADER_HEIGHT;
    }

    private int viewportBottom() {
        return this.height - FOOTER_HEIGHT;
    }

    private int viewportHeight() {
        return Math.max(1, viewportBottom() - viewportTop());
    }

    private int contentWidth() {
        return Math.min(640, this.width - 48);
    }

    private int maxScroll() {
        return Math.max(0, this.contentHeight - viewportHeight());
    }

    private void clampScroll() {
        this.scrollAmount = Mth.clamp(this.scrollAmount, 0.0, maxScroll());
    }

    private int computeContentHeight() {
        if (this.entry.customRenderer() != null) {
            return Math.max(this.contentHeight, viewportHeight());
        }
        int total = 0;
        for (Component line : this.entry.lines()) {
            List<FormattedCharSequence> wrapped = this.font.split(line, contentWidth());
            total += Math.max(1, wrapped.size()) * (this.font.lineHeight + 2) + 4;
        }
        return total;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xC8000000);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFFFF);

        int top = viewportTop();
        int bottom = viewportBottom();
        int left = (this.width - contentWidth()) / 2;
        int width = contentWidth();

        graphics.enableScissor(left - 4, top, left + width + 4, bottom);

        int drawY = top - (int) Math.round(this.scrollAmount);
        if (this.entry.customRenderer() != null) {
            this.contentHeight = this.entry.customRenderer().render(
                    graphics, left, drawY, width, mouseX, mouseY, partialTick
            );
        } else {
            List<RenderedLine> allLines = new ArrayList<>();
            for (Component line : this.entry.lines()) {
                List<FormattedCharSequence> wrapped = this.font.split(line, width);
                for (FormattedCharSequence seq : wrapped) {
                    allLines.add(new RenderedLine(seq, this.font.width(seq)));
                }
                allLines.add(new RenderedLine(FormattedCharSequence.EMPTY, 0));
            }
            TextAlignment alignment = this.entry.alignment();
            for (RenderedLine rendered : allLines) {
                if (drawY + this.font.lineHeight >= top && drawY <= bottom) {
                    int x = alignment.resolveX(left, width, rendered.width());
                    graphics.text(this.font, rendered.sequence(), x, drawY, 0xFFFFFFFF, true);
                }
                drawY += this.font.lineHeight + 2;
            }
            this.contentHeight = Math.max(0, (drawY + (int) Math.round(this.scrollAmount)) - top);
        }

        graphics.disableScissor();
        clampScroll();

        renderScrollbar(graphics, top, bottom);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private record RenderedLine(FormattedCharSequence sequence, int width) {}

    private void renderScrollbar(GuiGraphicsExtractor graphics, int top, int bottom) {
        int max = maxScroll();
        if (max <= 0) {
            return;
        }
        int trackHeight = bottom - top;
        int barX = this.width - 14;
        int barHeight = Mth.clamp((int) ((trackHeight / (double) this.contentHeight) * trackHeight), 24, trackHeight);
        int barY = top + (int) ((this.scrollAmount / max) * (trackHeight - barHeight));

        graphics.fill(barX, top, barX + SCROLLBAR_WIDTH, bottom, 0x55000000);
        graphics.fill(barX, barY, barX + SCROLLBAR_WIDTH, barY + barHeight, 0xCCFFFFFF);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll() > 0) {
            this.scrollAmount -= scrollY * 24.0;
            clampScroll();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && maxScroll() > 0) {
            int barX = this.width - 14;
            int top = viewportTop();
            int bottom = viewportBottom();
            if (event.x() >= barX - 2 && event.x() <= barX + SCROLLBAR_WIDTH + 2
                    && event.y() >= top && event.y() <= bottom) {
                this.draggingScrollbar = true;
                this.setDragging(true);
                updateScrollFromMouse(event.y(), top, bottom);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.draggingScrollbar && event.button() == 0) {
            updateScrollFromMouse(event.y(), viewportTop(), viewportBottom());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && this.draggingScrollbar) {
            this.draggingScrollbar = false;
            this.setDragging(false);
            return true;
        }
        return super.mouseReleased(event);
    }

    private void updateScrollFromMouse(double mouseY, int top, int bottom) {
        int max = maxScroll();
        if (max <= 0) {
            return;
        }
        int trackHeight = bottom - top;
        int barHeight = Mth.clamp((int) ((trackHeight / (double) this.contentHeight) * trackHeight), 24, trackHeight);
        double ratio = Mth.clamp((mouseY - top - barHeight / 2.0) / Math.max(1, trackHeight - barHeight), 0.0, 1.0);
        this.scrollAmount = ratio * max;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}