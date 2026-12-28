package starman.apified.api.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
@FunctionalInterface
public interface LivingEntityHurtCallback {
    List<LivingEntityHurtCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    static void register(LivingEntityHurtCallback callback) {
        CALLBACKS.add(callback);
    }

    static boolean allowDamage(LivingEntity entity, ServerLevel level, DamageSource source, float amount) {
        for (LivingEntityHurtCallback callback : CALLBACKS) {
            if (!callback.onHurt(entity, level, source, amount)) {
                return false;
            }
        }
        return true;
    }

    boolean onHurt(LivingEntity entity, ServerLevel level, DamageSource source, float amount);
}