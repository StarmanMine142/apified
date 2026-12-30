package starman.apified;

import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;
import starman.apified.api.registration.CommandRegistration;
import starman.apified.api.event.UseOnBlockCallback;
import starman.apified.api.event.UseOnEntityCallback;
import starman.apified.api.gamerule.GameRuleRegistry;
import starman.apified.api.network.NetworkRegistry;
import starman.apified.api.network.bridge.ServerNetworkUtil;
import starman.apified.api.network.rule_sync.ClientRuleState;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.api.registration.EntityRegistration;
import starman.apified.api.registration.ItemRegistration;
import starman.apified.api.registration.SoundRegistration;
import starman.apified.impl.config.ConfigImpl;
import starman.apified.impl.rule_sync.RuleSyncBridgeRegistry;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Mod(ApifiedCommon.MOD_ID)
public final class Apified {
    private static final Set<CustomPacketPayload.Type<?>> REGISTERED_SERVER = ConcurrentHashMap.newKeySet();
    private static final Set<CustomPacketPayload.Type<?>> REGISTERED_CLIENT = ConcurrentHashMap.newKeySet();

    public Apified(IEventBus modEventBus) {
        ServerNetworkUtil.setBridge(PacketDistributor::sendToPlayer);
        RuleSyncBridgeRegistry.setSender(PacketDistributor::sendToPlayer);

        ApifiedCommon.onInitialize();

        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                CommandRegistration.fire(
                        event.getDispatcher(),
                        event.getBuildContext(),
                        event.getCommandSelection() == Commands.CommandSelection.DEDICATED
                ));

        if (FMLEnvironment.getDist().isClient()) {
            modEventBus.addListener(this::onClientSetup);
        }

        NeoForge.EVENT_BUS.addListener(this::onAddServerReloadListeners);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(this::onPlayerChangedDimension);
        NeoForge.EVENT_BUS.addListener(this::onServerTickPost);
        NeoForge.EVENT_BUS.addListener(this::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(this::onEntityInteract);
        modEventBus.addListener(this::onRegister);
        modEventBus.addListener(this::onRegisterPayloads);

        ApifiedCommon.LOGGER.info("Apified Initialized!");
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ConfigImpl::registerAll);
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                RuleSyncPayload.TYPE,
                RuleSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        ClientRuleState.set(payload.ruleId(), payload.enabled()))
        );

        NetworkRegistry.setServerRegistrar(new NetworkRegistry.ServerRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void register(NetworkRegistry.ServerEntry<T> entry) {
                registerPlayToServer(registrar, entry);
            }
        });
        NetworkRegistry.setClientRegistrar(new NetworkRegistry.ClientRegistrar() {
            @Override
            public <T extends CustomPacketPayload> void register(NetworkRegistry.ClientEntry<T> entry) {
                registerPlayToClient(registrar, entry);
            }
        });
    }

    private static <T extends CustomPacketPayload> void registerPlayToServer(
            PayloadRegistrar registrar,
            NetworkRegistry.ServerEntry<T> entry
    ) {
        if (!REGISTERED_SERVER.add(entry.type())) {
            return;
        }
        registrar.playToServer(entry.type(), entry.codec(), (payload, context) ->
                context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        entry.handler().handle(player, payload);
                    }
                }));
    }

    private static <T extends CustomPacketPayload> void registerPlayToClient(
            PayloadRegistrar registrar,
            NetworkRegistry.ClientEntry<T> entry
    ) {
        if (!REGISTERED_CLIENT.add(entry.type())) {
            return;
        }
        registrar.playToClient(entry.type(), entry.codec(), (payload, context) ->
                context.enqueueWork(() -> entry.handler().handle(payload)));
    }

    private void onAddServerReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(
                ApifiedCommon.entityTransformsId(),
                ApifiedCommon.entityTransformsReloadListener()
        );
        event.addListener(
                ApifiedCommon.blockTransformsId(),
                ApifiedCommon.blockTransformsReloadListener()
        );
    }

    private void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ApifiedCommon.syncRulesOnJoin(player);
        }
    }

    private void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ApifiedCommon.syncRulesOnDimensionChange(player);
        }
    }

    private void onServerTickPost(ServerTickEvent.Post event) {
        ApifiedCommon.syncRulesOnTick(event.getServer());
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        InteractionResult result = UseOnBlockCallback.invoker(
                event.getEntity(),
                serverLevel,
                event.getHand(),
                event.getPos()
        );
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    private void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        InteractionResult result = UseOnEntityCallback.invoker(
                event.getEntity(),
                event.getLevel(),
                event.getHand(),
                event.getTarget()
        );
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    public void onRegister(RegisterEvent event) {
        var key = event.getRegistryKey();
        if (key.equals(Registries.GAME_RULE)) {
            GameRuleRegistry.fire();
        } else if (key.equals(Registries.ENTITY_TYPE)) {
            EntityRegistration.fire();
        } else if (key.equals(Registries.ITEM)) {
            ItemRegistration.fire();
        } else if (key.equals(Registries.SOUND_EVENT)) {
            SoundRegistration.fire();
        }
    }
}