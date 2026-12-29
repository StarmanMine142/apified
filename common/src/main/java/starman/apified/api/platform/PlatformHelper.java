package starman.apified.api.platform;

import java.nio.file.Path;

public interface PlatformHelper {
    Path getConfigDir();

    default Path getGameDir() {
        return getConfigDir().getParent();
    }

    default boolean isClient() {
        return true;
    }

    default boolean isDevelopmentEnvironment() {
        return false;
    }

    default boolean isModLoaded(String modId) {
        return false;
    }
}