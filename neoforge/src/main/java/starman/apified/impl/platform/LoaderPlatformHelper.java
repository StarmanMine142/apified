package starman.apified.impl.platform;

import net.neoforged.fml.loading.FMLPaths;
import starman.apified.api.platform.PlatformHelper;

import java.nio.file.Path;

@SuppressWarnings("unused")
public final class LoaderPlatformHelper implements PlatformHelper {
    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }
}