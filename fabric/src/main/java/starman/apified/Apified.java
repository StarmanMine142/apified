package starman.apified;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.InteractionResult;
import starman.apified.api.transform.EntityTransformManager;
import starman.apified.impl.gamerule.GameRules;
import starman.apified.platform.Platform;

import java.util.concurrent.CompletableFuture;

public class Apified implements ModInitializer {
    @Override
    public void onInitialize() {
        GameRules.initialize();

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            InteractionResult result = EntityTransformManager.tryTransform(entity, player, hand);
            if (result instanceof InteractionResult.Success) {
                return result;
            }
            return InteractionResult.PASS;
        });

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                Identifier.fromNamespaceAndPath(Platform.MOD_ID, "entity_transforms"),
                (currentReload, taskExecutor, preparationBarrier, reloadExecutor) ->
                        CompletableFuture.supplyAsync(currentReload::resourceManager, taskExecutor)
                                .thenCompose(preparationBarrier::wait)
                                .thenAcceptAsync(EntityTransformManager::reload, reloadExecutor)
        );

        Platform.LOGGER.info("Apified Initialized!");
    }
}