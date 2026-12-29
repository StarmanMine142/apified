package starman.apified.impl.config;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import starman.apified.api.config.integration.ConfigIntegration;

public final class ConfigImpl {
    private ConfigImpl() {}

    public static void registerAll() {
        ConfigIntegration.factories().forEach((modId, factory) ->
                ModList.get().getModContainerById(modId).ifPresent(container ->
                        container.registerExtensionPoint(
                                IConfigScreenFactory.class,
                                (modContainer, parent) -> factory.create(parent)
                        )
                )
        );
    }
}