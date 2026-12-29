package starman.apified.api.platform;

import java.nio.file.Path;
import java.util.Objects;
import java.util.ServiceLoader;

@SuppressWarnings("unused")
public final class Platform {
    private static volatile PlatformHelper helper;

    private Platform() {}

    public static PlatformHelper get() {
        PlatformHelper current = helper;
        if (current == null) {
            current = ServiceLoader.load(PlatformHelper.class, PlatformHelper.class.getClassLoader())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "No PlatformHelper implementation found. " +
                                    "Check META-INF/services/starman.apified.api.platform.PlatformHelper"
                    ));
            helper = current;
        }
        return current;
    }

    public static Path getConfigDir() {
        return get().getConfigDir();
    }

    public static Path getGameDir() {
        return get().getGameDir();
    }

    public static boolean isClient() {
        return get().isClient();
    }

    public static boolean isDevelopmentEnvironment() {
        return get().isDevelopmentEnvironment();
    }

    public static boolean isModLoaded(String modId) {
        return get().isModLoaded(Objects.requireNonNull(modId, "modId"));
    }
}