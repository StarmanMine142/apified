package starman.apified;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import starman.apified.api.transform.EntityTransformManager;
import starman.apified.impl.gamerule.GameRules;
import starman.apified.platform.Platform;

import java.util.concurrent.CompletableFuture;

@Mod(Platform.MOD_ID)
public class Apified {
    public Apified(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(this::onAddServerReloadListeners);
        modEventBus.addListener(this::onRegister);

        Platform.LOGGER.info("Apified Initialized!");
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
        event.addListener(Identifier.fromNamespaceAndPath(Platform.MOD_ID, "entity_transforms"), listener);
    }
}