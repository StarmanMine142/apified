package starman.apified.api.platform;

import java.nio.file.Path;
import java.util.ServiceLoader;

public final class Platform {
    private static volatile PlatformHelper helper;

    private Platform() {}

    public static PlatformHelper get() {
        PlatformHelper current = helper;
        if (current == null) {
            current = ServiceLoader.load(PlatformHelper.class)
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
}