package starman.apified.api.keymapping;

import net.minecraft.client.KeyMapping;

import java.util.Objects;

@SuppressWarnings("unused")
public final class KeyMappingRegistry {
    @FunctionalInterface
    public interface Registrar {
        void register(KeyMapping mapping);
    }

    private static volatile Registrar registrar;

    private KeyMappingRegistry() {}

    public static void setRegistrar(Registrar keyRegistrar) {
        Objects.requireNonNull(keyRegistrar, "keyRegistrar");
        if (registrar != null) {
            throw new IllegalStateException("KeyMapping registrar already set");
        }
        registrar = keyRegistrar;
    }

    public static boolean isAvailable() {
        return registrar != null;
    }

    public static void register(KeyMapping mapping) {
        Objects.requireNonNull(mapping, "mapping");
        Registrar current = registrar;
        if (current == null) {
            throw new IllegalStateException("KeyMapping registrar is not initialized");
        }
        current.register(mapping);
    }
}