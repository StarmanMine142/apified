package starman.apified;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.InteractionResult;
import starman.apified.api.network.bridge.ServerNetworkUtil;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.api.network.rule_sync.RuleSyncRegistry;
import starman.apified.api.network.rule_sync.RuleSyncServer;
import starman.apified.api.transform.EntityTransformManager;
import starman.apified.impl.gamerule.GameRules;
import starman.apified.impl.rule_sync.RuleSyncBridgeRegistry;

import java.util.concurrent.CompletableFuture;

public class Apified implements ModInitializer {
    @Override
    public void onInitialize() {
        PlatformEnv.setClientCheck(() -> FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT);
        PlatformEnv.setDevCheck(() -> FabricLoader.getInstance().isDevelopmentEnvironment());

        GameRules.initialize();

        ServerNetworkUtil.setBridge(ServerPlayNetworking::send);

        PayloadTypeRegistry.clientboundPlay().register(RuleSyncPayload.TYPE, RuleSyncPayload.STREAM_CODEC);
        RuleSyncBridgeRegistry.setSender(ServerPlayNetworking::send);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                RuleSyncRegistry.all().forEach(entry ->
                        RuleSyncServer.sync(handler.player, entry.ruleId(), entry.rule())));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long tick = server.getTickCount();
            for (RuleSyncRegistry.Entry entry : RuleSyncRegistry.all()) {
                if (tick % entry.syncIntervalTicks() == 0) {
                    RuleSyncServer.syncAllPlayers(server, entry.ruleId(), entry.rule(), entry.syncIntervalTicks());
                }
            }
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            InteractionResult result = EntityTransformManager.tryTransform(entity, player, hand);
            if (result instanceof InteractionResult.Success) {
                return result;
            }
            return InteractionResult.PASS;
        });

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                Identifier.fromNamespaceAndPath(Constants.MOD_ID, "entity_transforms"),
                (currentReload, taskExecutor, preparationBarrier, reloadExecutor) ->
                        CompletableFuture.supplyAsync(currentReload::resourceManager, taskExecutor)
                                .thenCompose(preparationBarrier::wait)
                                .thenAcceptAsync(EntityTransformManager::reload, reloadExecutor)
        );

        Constants.LOGGER.info("Apified Initialized!");
    }
}