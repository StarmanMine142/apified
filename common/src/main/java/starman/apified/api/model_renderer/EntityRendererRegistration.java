package starman.apified.api.model_renderer;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

@SuppressWarnings("unused")
public final class EntityRendererRegistration {
    private static final List<Callback> CALLBACKS = new CopyOnWriteArrayList<>();
    private static final AtomicBoolean FIRED = new AtomicBoolean(false);

    private EntityRendererRegistration() {}

    @FunctionalInterface
    public interface Callback {
        void register();
    }

    public static void register(Callback callback) {
        Objects.requireNonNull(callback, "callback");
        CALLBACKS.add(callback);
        if (FIRED.get()) {
            callback.register();
        }
    }

    public static void fire() {
        if (!FIRED.compareAndSet(false, true)) {
            return;
        }
        for (Callback callback : CALLBACKS) {
            callback.register();
        }
    }
}