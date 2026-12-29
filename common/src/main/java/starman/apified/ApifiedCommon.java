package starman.apified;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.InteractionResult;
import starman.apified.api.event.UseOnEntityCallback;
import starman.apified.api.network.rule_sync.RuleSyncRegistry;
import starman.apified.api.network.rule_sync.RuleSyncServer;
import starman.apified.api.transform.EntityTransformManager;

import java.util.concurrent.CompletableFuture;

public final class ApifiedCommon {
    private ApifiedCommon() {}

    public static void onInitialize() {
        UseOnEntityCallback.register((player, level, hand, entity) -> {
            InteractionResult result = EntityTransformManager.tryTransform(entity, player, hand);
            return result instanceof InteractionResult.Success ? result : InteractionResult.PASS;
        });
    }

    public static Identifier entityTransformsId() {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, "entity_transforms");
    }

    public static PreparableReloadListener entityTransformsReloadListener() {
        return (currentReload, taskExecutor, preparationBarrier, reloadExecutor) ->
                CompletableFuture.supplyAsync(currentReload::resourceManager, taskExecutor)
                        .thenCompose(preparationBarrier::wait)
                        .thenAcceptAsync(EntityTransformManager::reload, reloadExecutor);
    }

    public static void syncRulesOnJoin(ServerPlayer player) {
        RuleSyncRegistry.all().forEach(entry ->
                RuleSyncServer.sync(player, entry.ruleId(), entry.rule()));
    }

    public static void syncRulesOnDimensionChange(ServerPlayer player) {
        RuleSyncRegistry.all().forEach(entry -> {
            if (entry.syncOnDimensionChange()) {
                RuleSyncServer.sync(player, entry.ruleId(), entry.rule());
            }
        });
    }

    public static void syncRulesOnTick(MinecraftServer server) {
        long tick = server.getTickCount();
        for (RuleSyncRegistry.Entry entry : RuleSyncRegistry.all()) {
            if (tick % entry.syncIntervalTicks() == 0) {
                RuleSyncServer.syncAllPlayers(server, entry.ruleId(), entry.rule(), entry.syncIntervalTicks());
            }
        }
    }
}