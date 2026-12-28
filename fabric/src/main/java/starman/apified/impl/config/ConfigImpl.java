package starman.apified.impl.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import starman.apified.Constants;
import starman.apified.api.config.integration.ConfigIntegration;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

public final class ConfigImpl implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        BooleanSupplier isDev = FabricLoader.getInstance()::isDevelopmentEnvironment;
        return parent -> ConfigIntegration.create(Constants.MOD_ID, parent, isDev);
    }

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        BooleanSupplier isDev = FabricLoader.getInstance()::isDevelopmentEnvironment;
        Map<String, ConfigIntegration.ScreenFactory> factories = ConfigIntegration.factories(isDev);
        Map<String, ConfigScreenFactory<?>> result = new HashMap<>(factories.size());
        factories.forEach((modId, factory) -> result.put(modId, factory::create));
        return result;
    }
}