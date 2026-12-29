package starman.apified.api.event;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
public final class ItemTooltipRegistration {
    private static final List<Callback> CALLBACKS = new CopyOnWriteArrayList<>();

    private ItemTooltipRegistration() {}

    @FunctionalInterface
    public interface Callback {
        void appendTooltip(
                ItemStack stack,
                Item.TooltipContext context,
                TooltipFlag type,
                List<Component> lines
        );
    }

    @FunctionalInterface
    public interface SimpleCallback {
        void appendTooltip(ItemStack stack, List<Component> lines);
    }

    public static void register(Callback callback) {
        CALLBACKS.add(Objects.requireNonNull(callback, "callback"));
    }

    public static void register(SimpleCallback callback) {
        Objects.requireNonNull(callback, "callback");
        CALLBACKS.add((stack, context, type, lines) -> callback.appendTooltip(stack, lines));
    }

    public static void fire(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipFlag type,
            List<Component> lines
    ) {
        for (Callback callback : CALLBACKS) {
            callback.appendTooltip(stack, context, type, lines);
        }
    }
}