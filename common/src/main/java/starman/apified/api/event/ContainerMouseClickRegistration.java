package starman.apified.api.event;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
public final class ContainerMouseClickRegistration {
    private static final List<Callback> CALLBACKS = new CopyOnWriteArrayList<>();

    private ContainerMouseClickRegistration() {}

    @FunctionalInterface
    public interface Callback {
        boolean onMouseClick(
                AbstractContainerScreen<?> screen,
                double mouseX,
                double mouseY,
                int button,
                boolean shiftDown,
                int leftPos,
                int topPos
        );
    }

    public static void register(Callback callback) {
        CALLBACKS.add(Objects.requireNonNull(callback, "callback"));
    }

    public static boolean fire(
            AbstractContainerScreen<?> screen,
            double mouseX,
            double mouseY,
            int button,
            boolean shiftDown,
            int leftPos,
            int topPos
    ) {
        for (Callback callback : CALLBACKS) {
            if (callback.onMouseClick(screen, mouseX, mouseY, button, shiftDown, leftPos, topPos)) {
                return true;
            }
        }
        return false;
    }
}