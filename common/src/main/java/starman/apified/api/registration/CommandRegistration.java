package starman.apified.api.registration;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
public final class CommandRegistration {
    private static final List<Callback> CALLBACKS = new CopyOnWriteArrayList<>();

    private CommandRegistration() {}

    @FunctionalInterface
    public interface Callback {
        void register(CommandDispatcher<CommandSourceStack> dispatcher,
                      CommandBuildContext buildContext,
                      boolean dedicated);
    }

    @FunctionalInterface
    public interface SimpleCallback {
        void register(CommandDispatcher<CommandSourceStack> dispatcher);
    }

    public static void register(Callback callback) {
        CALLBACKS.add(Objects.requireNonNull(callback, "callback"));
    }

    public static void register(SimpleCallback callback) {
        Objects.requireNonNull(callback, "callback");
        CALLBACKS.add((dispatcher, buildContext, dedicated) -> callback.register(dispatcher));
    }

    public static void fire(CommandDispatcher<CommandSourceStack> dispatcher,
                            CommandBuildContext buildContext,
                            boolean dedicated) {
        for (Callback callback : CALLBACKS) {
            callback.register(dispatcher, buildContext, dedicated);
        }
    }
}