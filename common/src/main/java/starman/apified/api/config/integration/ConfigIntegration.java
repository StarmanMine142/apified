package starman.apified.api.config.integration;

import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

@SuppressWarnings("unused")
public final class ConfigIntegration {
    private static final Map<String, Entry> ENTRIES = new ConcurrentHashMap<>();

    private ConfigIntegration() {}

    @FunctionalInterface
    public interface ScreenFactory {
        @Nullable
        Screen create(Screen parent);
    }

    private record Entry(ScreenFactory factory, boolean devOnly) {}

    public static void register(String modId, ScreenFactory factory) {
        register(modId, false, factory);
    }

    public static void registerDevOnly(String modId, ScreenFactory factory) {
        register(modId, true, factory);
    }

    public static void register(String modId, boolean devOnly, ScreenFactory factory) {
        ENTRIES.put(
                Objects.requireNonNull(modId, "modId"),
                new Entry(Objects.requireNonNull(factory, "factory"), devOnly)
        );
    }

    public static Map<String, ScreenFactory> factories(BooleanSupplier isDevEnvironment) {
        boolean isDev = isDevEnvironment.getAsBoolean();
        Map<String, ScreenFactory> result = new ConcurrentHashMap<>();
        ENTRIES.forEach((modId, entry) -> {
            if (!entry.devOnly() || isDev) result.put(modId, entry.factory());
        });
        return Map.copyOf(result);
    }

    @Nullable
    public static Screen create(String modId, Screen parent, BooleanSupplier isDevEnvironment) {
        Entry entry = ENTRIES.get(modId);
        if (entry == null || (entry.devOnly() && !isDevEnvironment.getAsBoolean())) return null;
        return entry.factory().create(parent);
    }
}