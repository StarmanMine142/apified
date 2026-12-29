package starman.apified.api.keymapping;

import net.minecraft.client.KeyMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@SuppressWarnings("unused")
public final class KeyMappingRegistry {
    @FunctionalInterface
    public interface Registrar {
        void register(KeyMapping mapping);
    }

    private static final Object LOCK = new Object();
    private static final List<KeyMapping> PENDING = new ArrayList<>();
    private static volatile Registrar registrar;

    private KeyMappingRegistry() {}

    public static void setRegistrar(Registrar keyRegistrar) {
        Objects.requireNonNull(keyRegistrar, "keyRegistrar");
        List<KeyMapping> toFlush;
        synchronized (LOCK) {
            if (registrar != null) {
                throw new IllegalStateException("KeyMapping registrar already set");
            }
            registrar = keyRegistrar;
            toFlush = List.copyOf(PENDING);
            PENDING.clear();
        }
        for (KeyMapping mapping : toFlush) {
            keyRegistrar.register(mapping);
        }
    }

    public static boolean isAvailable() {
        return registrar != null;
    }

    public static void register(KeyMapping mapping) {
        Objects.requireNonNull(mapping, "mapping");
        Registrar current = registrar;
        if (current != null) {
            current.register(mapping);
            return;
        }
        synchronized (LOCK) {
            current = registrar;
            if (current != null) {
                current.register(mapping);
                return;
            }
            if (!PENDING.contains(mapping)) {
                PENDING.add(mapping);
            }
        }
    }
}