package starman.apified.api.credits;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class CreditEntry {
    private final Identifier id;
    private final int priority;
    private final Component title;
    private final Supplier<List<Component>> linesSupplier;
    private final TextAlignment alignment;
    private final @Nullable CustomContentRenderer customRenderer;

    private CreditEntry(
            Identifier id,
            int priority,
            Component title,
            Supplier<List<Component>> linesSupplier,
            TextAlignment alignment,
            @Nullable CustomContentRenderer customRenderer
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.priority = priority;
        this.title = Objects.requireNonNull(title, "title");
        this.linesSupplier = Objects.requireNonNull(linesSupplier, "linesSupplier");
        this.alignment = Objects.requireNonNull(alignment, "alignment");
        this.customRenderer = customRenderer;
    }

    public static CreditEntry ofLines(Identifier id, int priority, Component title, List<Component> lines) {
        return ofLines(id, priority, title, lines, TextAlignment.LEFT);
    }

    public static CreditEntry ofLines(
            Identifier id,
            int priority,
            Component title,
            List<Component> lines,
            TextAlignment alignment
    ) {
        List<Component> snapshot = List.copyOf(Objects.requireNonNull(lines, "lines"));
        return new CreditEntry(id, priority, title, () -> snapshot, alignment, null);
    }

    public static CreditEntry ofDynamicLines(
            Identifier id,
            int priority,
            Component title,
            Supplier<List<Component>> linesSupplier
    ) {
        return ofDynamicLines(id, priority, title, linesSupplier, TextAlignment.LEFT);
    }

    public static CreditEntry ofDynamicLines(
            Identifier id,
            int priority,
            Component title,
            Supplier<List<Component>> linesSupplier,
            TextAlignment alignment
    ) {
        return new CreditEntry(id, priority, title, linesSupplier, alignment, null);
    }

    public static CreditEntry ofText(Identifier id, int priority, Component title, Component formattedText) {
        return ofText(id, priority, title, formattedText, TextAlignment.LEFT);
    }

    public static CreditEntry ofText(
            Identifier id,
            int priority,
            Component title,
            Component formattedText,
            TextAlignment alignment
    ) {
        return ofLines(id, priority, title, List.of(formattedText), alignment);
    }

    public static CreditEntry custom(
            Identifier id,
            int priority,
            Component title,
            List<Component> fallbackLines,
            CustomContentRenderer renderer
    ) {
        return custom(id, priority, title, fallbackLines, TextAlignment.LEFT, renderer);
    }

    public static CreditEntry custom(
            Identifier id,
            int priority,
            Component title,
            List<Component> fallbackLines,
            TextAlignment alignment,
            CustomContentRenderer renderer
    ) {
        List<Component> snapshot = List.copyOf(Objects.requireNonNull(fallbackLines, "fallbackLines"));
        return new CreditEntry(
                id,
                priority,
                title,
                () -> snapshot,
                alignment,
                Objects.requireNonNull(renderer, "renderer")
        );
    }

    public Identifier id() {
        return this.id;
    }

    public int priority() {
        return this.priority;
    }

    public Component title() {
        return this.title;
    }

    public List<Component> lines() {
        return List.copyOf(this.linesSupplier.get());
    }

    public TextAlignment alignment() {
        return this.alignment;
    }

    public @Nullable CustomContentRenderer customRenderer() {
        return this.customRenderer;
    }

    @FunctionalInterface
    public interface CustomContentRenderer {
        int render(
                @Nullable GuiGraphicsExtractor graphics,
                int left,
                int top,
                int width,
                int mouseX,
                int mouseY,
                float partialTick
        );
    }
}