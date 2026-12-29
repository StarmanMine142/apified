package starman.apified;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;
import starman.apified.api.event.UseOnBlockCallback;
import starman.apified.api.event.UseOnEntityCallback;
import starman.apified.api.network.bridge.ServerNetworkUtil;
import starman.apified.api.network.rule_sync.ClientRuleState;
import starman.apified.api.network.rule_sync.RuleSyncPayload;
import starman.apified.impl.config.ConfigImpl;
import starman.apified.impl.gamerule.GameRules;
import starman.apified.impl.rule_sync.RuleSyncBridgeRegistry;

@Mod(Constants.MOD_ID)
public class Apified {
    public Apified(IEventBus modEventBus, ModContainer modContainer) {
        PlatformEnv.setClientCheck(() -> FMLEnvironment.getDist().isClient());
        PlatformEnv.setDevCheck(() -> !FMLEnvironment.isProduction());

        ServerNetworkUtil.setBridge(PacketDistributor::sendToPlayer);
        RuleSyncBridgeRegistry.setSender(PacketDistributor::sendToPlayer);

        ApifiedCommon.onInitialize();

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

        Constants.LOGGER.info("Apified Initialized!");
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
    }

    private void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.GAME_RULE)) {
            GameRules.initialize();
        }
    }

    private void onAddServerReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(
                ApifiedCommon.entityTransformsId(),
                ApifiedCommon.entityTransformsReloadListener()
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
}