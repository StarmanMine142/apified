package starman.apified.api.keymapping;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
@FunctionalInterface
public interface ContainerScreenKeyCallback {
    List<ContainerScreenKeyCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    static void register(ContainerScreenKeyCallback callback) {
        CALLBACKS.add(callback);
    }

    static boolean onKeyPressed(
            AbstractContainerScreen<?> screen,
            KeyEvent event,
            double mouseX,
            double mouseY,
            int leftPos,
            int topPos
    ) {
        for (ContainerScreenKeyCallback callback : CALLBACKS) {
            if (callback.handle(screen, event, mouseX, mouseY, leftPos, topPos)) {
                return true;
            }
        }
        return false;
    }

    boolean handle(
            AbstractContainerScreen<?> screen,
            KeyEvent event,
            double mouseX,
            double mouseY,
            int leftPos,
            int topPos
    );
}