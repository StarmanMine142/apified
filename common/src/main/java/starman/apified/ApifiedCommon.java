package starman.apified;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.InteractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import starman.apified.api.event.UseOnBlockCallback;
import starman.apified.api.event.UseOnEntityCallback;
import starman.apified.api.network.rule_sync.RuleSyncRegistry;
import starman.apified.api.network.rule_sync.RuleSyncServer;
import starman.apified.api.transform.BlockTransform;
import starman.apified.api.transform.EntityTransform;

import java.util.concurrent.CompletableFuture;

public final class ApifiedCommon {
    public static final String MOD_ID = "apified";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    public static void onInitialize() {
        UseOnEntityCallback.register((player, level, hand, entity) -> {
            InteractionResult result = EntityTransform.tryTransform(entity, player, hand);
            return result instanceof InteractionResult.Success ? result : InteractionResult.PASS;
        });

        UseOnBlockCallback.register((player, level, hand, pos) -> {
            InteractionResult result = BlockTransform.tryTransform(level, pos, player, hand);
            return result instanceof InteractionResult.Success ? result : InteractionResult.PASS;
        });
    }

    public static Identifier blockTransformsId() {
        return Identifier.fromNamespaceAndPath(MOD_ID, "block_transforms");
    }

    public static PreparableReloadListener blockTransformsReloadListener() {
        return (currentReload, taskExecutor, preparationBarrier, reloadExecutor) ->
                CompletableFuture.supplyAsync(currentReload::resourceManager, taskExecutor)
                        .thenCompose(preparationBarrier::wait)
                        .thenAcceptAsync(BlockTransform::reload, reloadExecutor);
    }

    public static Identifier entityTransformsId() {
        return Identifier.fromNamespaceAndPath(MOD_ID, "entity_transforms");
    }

    public static PreparableReloadListener entityTransformsReloadListener() {
        return (currentReload, taskExecutor, preparationBarrier, reloadExecutor) ->
                CompletableFuture.supplyAsync(currentReload::resourceManager, taskExecutor)
                        .thenCompose(preparationBarrier::wait)
                        .thenAcceptAsync(EntityTransform::reload, reloadExecutor);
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