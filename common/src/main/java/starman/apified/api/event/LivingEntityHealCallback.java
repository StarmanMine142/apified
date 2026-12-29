package starman.apified.api.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
@FunctionalInterface
public interface LivingEntityHealCallback {
    List<LivingEntityHealCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    static void register(LivingEntityHealCallback callback) {
        CALLBACKS.add(Objects.requireNonNull(callback, "callback"));
    }

    static boolean allowHeal(LivingEntity entity, ServerLevel level, float amount) {
        for (LivingEntityHealCallback callback : CALLBACKS) {
            if (!callback.onHeal(entity, level, amount)) {
                return false;
            }
        }
        return true;
    }

    boolean onHeal(LivingEntity entity, ServerLevel level, float amount);
}