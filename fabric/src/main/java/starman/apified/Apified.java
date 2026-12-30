package starman.apified;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.InteractionResult;
import starman.apified.api.registration.CommandRegistration;
import starman.apified.api.event.UseOnBlockCallback;
import starman.apified.api.event.UseOnEntityCallback;
import starman.apified.api.gamerule.GameRuleRegistry;
import starman.apified.api.network.NetworkRegistry;
import starman.apified.api.network.bridge.ServerNetworkUtil;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.api.registration.EntityRegistration;
import starman.apified.api.registration.ItemRegistration;
import starman.apified.api.registration.SoundRegistration;
import starman.apified.impl.rule_sync.RuleSyncBridgeRegistry;

public final class Apified implements ModInitializer {
    @Override
    public void onInitialize() {
        GameRuleRegistry.fire();
        SoundRegistration.fire();
        EntityRegistration.fire();
        ItemRegistration.fire();

        ServerNetworkUtil.setBridge(ServerPlayNetworking::send);

        PayloadTypeRegistry.clientboundPlay().register(RuleSyncPayload.TYPE, RuleSyncPayload.STREAM_CODEC);
        RuleSyncBridgeRegistry.setSender(ServerPlayNetworking::send);

        NetworkRegistry.setServerRegistrar(new NetworkRegistry.ServerRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void register(NetworkRegistry.ServerEntry<T> entry) {
                PayloadTypeRegistry.serverboundPlay().register(entry.type(), entry.codec());
                ServerPlayNetworking.registerGlobalReceiver(entry.type(), (payload, context) ->
                        context.server().execute(() -> {
                            if (context.player() instanceof ServerPlayer player) {
                                entry.handler().handle(player, payload);
                            }
                        }));
            }
        });

        NetworkRegistry.setClientRegistrar(new NetworkRegistry.ClientRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void register(NetworkRegistry.ClientEntry<T> entry) {
                PayloadTypeRegistry.clientboundPlay().register(entry.type(), entry.codec());
            }
        });

        ApifiedCommon.onInitialize();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                CommandRegistration.fire(dispatcher, registryAccess, environment.includeDedicated));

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
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                ApifiedCommon.blockTransformsId(),
                ApifiedCommon.blockTransformsReloadListener()
        );

        ApifiedCommon.LOGGER.info("Apified Initialized!");
    }
}