package starman.apified.impl.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import starman.apified.ApifiedCommon;
import starman.apified.api.config.integration.ConfigIntegration;

import java.util.HashMap;
import java.util.Map;

public final class ConfigImpl implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> ConfigIntegration.create(ApifiedCommon.MOD_ID, parent);
    }

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        Map<String, ConfigIntegration.ScreenFactory> factories = ConfigIntegration.factories();
        Map<String, ConfigScreenFactory<?>> result = new HashMap<>(factories.size());
        factories.forEach((modId, factory) -> result.put(modId, factory::create));
        return result;
    }
}