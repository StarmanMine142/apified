package starman.apified.platform;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ServiceLoader;

public final class Platform {
    private static PlatformHelper helper;

    public static final String MOD_ID = "apified";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private Platform() {}

    public static PlatformHelper get() {
        if (helper == null) {
            helper = ServiceLoader.load(PlatformHelper.class)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "No PlatformHelper implementation found. " +
                                    "Check META-INF/services/starman.apified.platform.PlatformHelper"));
        }
        return helper;
    }
}