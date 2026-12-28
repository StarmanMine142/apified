package starman.apified;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;
import starman.apified.api.config.integration.ConfigIntegration;
import starman.apified.api.network.rule_sync.ClientRuleState;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.api.transform.EntityTransformManager;
import starman.apified.impl.config.ConfigImpl;
import starman.apified.impl.gamerule.GameRules;
import starman.apified.impl.rule_sync.RuleSyncBridgeRegistry;
import starman.apified.test.ConfigTestScreens;

import java.util.concurrent.CompletableFuture;

@Mod(Constants.MOD_ID)
public class Apified {
    public Apified(IEventBus modEventBus, ModContainer modContainer) {
        PlatformEnv.setClientCheck(() -> FMLEnvironment.getDist().isClient());
        PlatformEnv.setDevCheck(() -> !FMLEnvironment.isProduction());

        RuleSyncBridgeRegistry.setSender(PacketDistributor::sendToPlayer);

        if (FMLEnvironment.getDist().isClient()) {
            modEventBus.addListener(this::onClientSetup);
        }

        NeoForge.EVENT_BUS.addListener(this::onAddServerReloadListeners);
        modEventBus.addListener(this::onRegister);
        modEventBus.addListener(this::onRegisterPayloads);

        Constants.LOGGER.info("Apified Initialized!");
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ConfigIntegration.registerDevOnly(Constants.MOD_ID, ConfigTestScreens::createHubScreen);
            ConfigImpl.registerAll();
        });
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                RuleSyncPayload.TYPE,
                RuleSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        ClientRuleState.set(payload.ruleId(), payload.enabled()))
        );
    }

    private void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.GAME_RULE)) {
            GameRules.initialize();
        }
    }

    private void onAddServerReloadListeners(AddServerReloadListenersEvent event) {
        PreparableReloadListener listener = (currentReload, taskExecutor, preparationBarrier, reloadExecutor) ->
                CompletableFuture.supplyAsync(currentReload::resourceManager, taskExecutor)
                        .thenCompose(preparationBarrier::wait)
                        .thenAcceptAsync(EntityTransformManager::reload, reloadExecutor);
        event.addListener(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "entity_transforms"), listener);
    }
}