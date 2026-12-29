package starman.apified.api.misc;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import starman.apified.impl.mixin.client.accessor.AbstractContainerScreenAccessor;

@SuppressWarnings("unused")
public final class Access {
    private Access() {}

    public static final class ContainerScreen {
        private ContainerScreen() {}

        public static int getLeftPos(AbstractContainerScreen<?> screen) {
            return ((AbstractContainerScreenAccessor) screen).apified$getLeftPos();
        }

        public static int getTopPos(AbstractContainerScreen<?> screen) {
            return ((AbstractContainerScreenAccessor) screen).apified$getTopPos();
        }
    }
}
