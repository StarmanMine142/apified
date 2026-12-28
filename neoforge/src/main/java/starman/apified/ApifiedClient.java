package starman.apified;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import starman.apified.api.network.bridge.ClientNetworkUtil;
import starman.apified.api.network.rule_sync.ClientRuleState;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class ApifiedClient {
    private ApifiedClient() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            if (!ClientNetworkUtil.isAvailable()) {
                ClientNetworkUtil.setBridge(ClientPacketDistributor::sendToServer);
            }
        });
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientRuleState.clearAll();
    }
}