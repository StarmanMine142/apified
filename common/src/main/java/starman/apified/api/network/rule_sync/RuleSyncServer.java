package starman.apified.api.network.rule_sync;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRule;
import starman.apified.impl.rule_sync.RuleSyncBridgeRegistry;

@SuppressWarnings("unused")
public final class RuleSyncServer {
    private RuleSyncServer() {}

    public static void send(ServerPlayer player, Identifier ruleId, boolean enabled) {
        RuleSyncBridgeRegistry.send(player, new RuleSyncPayload(ruleId, enabled));
    }

    public static void sync(ServerPlayer player, Identifier ruleId, GameRule<Boolean> rule) {
        if (rule == null || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        send(player, ruleId, level.getGameRules().get(rule));
    }

    public static void syncAllPlayers(MinecraftServer server, Identifier ruleId, GameRule<Boolean> rule, int intervalTicks) {
        if (rule == null || server.getTickCount() % intervalTicks != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            sync(player, ruleId, rule);
        }
    }
}