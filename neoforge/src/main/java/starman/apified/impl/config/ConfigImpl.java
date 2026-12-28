package starman.apified.impl.config;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import starman.apified.api.config.integration.ConfigIntegration;

import java.util.function.BooleanSupplier;

public final class ConfigImpl {
    private ConfigImpl() {}

    public static void registerAll() {
        BooleanSupplier isDev = () -> !FMLEnvironment.isProduction();
        ConfigIntegration.factories(isDev).forEach((modId, factory) ->
                ModList.get().getModContainerById(modId).ifPresent(container ->
                        container.registerExtensionPoint(
                                IConfigScreenFactory.class,
                                (modContainer, parent) -> factory.create(parent)
                        )
                )
        );
    }
}