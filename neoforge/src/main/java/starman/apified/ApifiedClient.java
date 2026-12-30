package starman.apified;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import starman.apified.api.event.ContainerMouseClickRegistration;
import starman.apified.api.event.ItemTooltipRegistration;
import starman.apified.api.keymapping.KeyMappingRegistry;
import starman.apified.api.misc.Access;
import starman.apified.api.model_renderer.ModelRendererRegistration;
import starman.apified.api.network.bridge.ClientNetworkUtil;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@EventBusSubscriber(modid = ApifiedCommon.MOD_ID, value = Dist.CLIENT)
public final class ApifiedClient {
    private static final List<KeyMapping> PENDING_MAPPINGS = new CopyOnWriteArrayList<>();
    private static volatile RegisterKeyMappingsEvent activeEvent;

    private ApifiedClient() {}

    @SubscribeEvent
    public static void onInitializeClient(FMLClientSetupEvent event) {
        ApifiedClientCommon.onInitializeClient();

        event.enqueueWork(() -> {
            if (!ClientNetworkUtil.isAvailable()) {
                ClientNetworkUtil.setBridge(ClientPacketDistributor::sendToServer);
            }
            if (!KeyMappingRegistry.isAvailable()) {
                KeyMappingRegistry.setRegistrar(mapping -> {
                    RegisterKeyMappingsEvent keyEvent = activeEvent;
                    if (keyEvent != null) {
                        keyEvent.register(mapping);
                    } else {
                        PENDING_MAPPINGS.add(mapping);
                    }
                });
            }
        });

        ApifiedCommon.LOGGER.info("Apified Client Initialized!");
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        activeEvent = event;
        for (KeyMapping mapping : PENDING_MAPPINGS) {
            event.register(mapping);
        }
        PENDING_MAPPINGS.clear();
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ApifiedClientCommon.onClientDisconnect();
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemTooltipRegistration.fire(
                event.getItemStack(),
                event.getContext(),
                event.getFlags(),
                event.getToolTip()
        );
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> containerScreen)) {
            return;
        }

        boolean consumed = ContainerMouseClickRegistration.fire(
                containerScreen,
                event.getMouseX(),
                event.getMouseY(),
                event.getButton(),
                event.getMouseButtonEvent().hasShiftDown(),
                Access.ContainerScreen.getLeftPos(containerScreen),
                Access.ContainerScreen.getTopPos(containerScreen)
        );
        if (consumed) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ModelRendererRegistration.fireLayers(event::registerLayerDefinition
        );
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ModelRendererRegistration.fireRenderers(event::registerEntityRenderer);
    }
}