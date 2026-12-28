package starman.apified.test;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public class ConfigIntegration {
    public static void register(ModContainer container) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (IConfigScreenFactory) (modContainer, parent) -> {
                    if (!FMLEnvironment.isProduction()) {
                        return ConfigTestScreens.createHubScreen(parent);
                    }
                    return null;
                }
        );
    }
}