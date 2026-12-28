package starman.apified.impl.platform;

import net.fabricmc.loader.api.FabricLoader;
import starman.apified.api.platform.PlatformHelper;

import java.nio.file.Path;

@SuppressWarnings("unused")
public final class LoaderPlatformHelper implements PlatformHelper {
    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }
}