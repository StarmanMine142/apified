package starman.apified.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
@FunctionalInterface
public interface UseOnBlockCallback {
    List<starman.apified.api.event.UseOnBlockCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    static void register(starman.apified.api.event.UseOnBlockCallback callback) {
        CALLBACKS.add(callback);
    }

    static InteractionResult invoker(Player player, ServerLevel level, InteractionHand hand, BlockPos pos) {
        for (starman.apified.api.event.UseOnBlockCallback callback : CALLBACKS) {
            InteractionResult result = callback.onUseBlock(player, level, hand, pos);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        return InteractionResult.PASS;
    }

    InteractionResult onUseBlock(Player player, ServerLevel level, InteractionHand hand, BlockPos pos);
}