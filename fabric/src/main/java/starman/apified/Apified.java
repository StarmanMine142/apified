package starman.apified;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.InteractionResult;
import starman.apified.api.event.UseOnBlockCallback;
import starman.apified.api.event.UseOnEntityCallback;
import starman.apified.api.network.bridge.ServerNetworkUtil;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.impl.gamerule.GameRules;
import starman.apified.impl.rule_sync.RuleSyncBridgeRegistry;

public class Apified implements ModInitializer {
    @Override
    public void onInitialize() {
        PlatformEnv.setClientCheck(() -> FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT);
        PlatformEnv.setDevCheck(() -> FabricLoader.getInstance().isDevelopmentEnvironment());

        GameRules.initialize();

        ServerNetworkUtil.setBridge(ServerPlayNetworking::send);

        PayloadTypeRegistry.clientboundPlay().register(RuleSyncPayload.TYPE, RuleSyncPayload.STREAM_CODEC);
        RuleSyncBridgeRegistry.setSender(ServerPlayNetworking::send);

        ApifiedCommon.onInitialize();

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ApifiedCommon.syncRulesOnJoin(handler.player));

        ServerTickEvents.END_SERVER_TICK.register(ApifiedCommon::syncRulesOnTick);

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
                UseOnEntityCallback.invoker(player, world, hand, entity));

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!(world instanceof ServerLevel serverLevel)) {
                return InteractionResult.PASS;
            }
            return UseOnBlockCallback.invoker(player, serverLevel, hand, hitResult.getBlockPos());
        });

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                ApifiedCommon.entityTransformsId(),
                ApifiedCommon.entityTransformsReloadListener()
        );

        Constants.LOGGER.info("Apified Initialized!");
    }
}