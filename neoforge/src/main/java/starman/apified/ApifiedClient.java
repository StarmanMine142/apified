package starman.apified;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import starman.apified.api.keymapping.KeyMappingRegistry;
import starman.apified.api.network.bridge.ClientNetworkUtil;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@EventBusSubscriber(modid = ApifiedCommon.MOD_ID, value = Dist.CLIENT)
public class ApifiedClient {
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
}