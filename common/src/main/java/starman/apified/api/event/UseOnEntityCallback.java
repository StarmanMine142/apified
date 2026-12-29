package starman.apified.api.event;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
@FunctionalInterface
public interface UseOnEntityCallback {
    List<UseOnEntityCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    static void register(UseOnEntityCallback callback) {
        CALLBACKS.add(callback);
    }

    static InteractionResult invoker(Player player, Level level, InteractionHand hand, Entity entity) {
        for (UseOnEntityCallback callback : CALLBACKS) {
            InteractionResult result = callback.onUseEntity(player, level, hand, entity);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        return InteractionResult.PASS;
    }

    InteractionResult onUseEntity(Player player, Level level, InteractionHand hand, Entity entity);
}