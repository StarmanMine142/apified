package starman.apified;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import starman.apified.api.network.rule_sync.ClientRuleState;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ApifiedClient {
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientRuleState.clearAll();

        Constants.LOGGER.info("Apified Client Initialized!");
    }
}