package starman.apified.api.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@SuppressWarnings("unused")
@FunctionalInterface
public interface LivingEntityDeathCallback {
    List<LivingEntityDeathCallback> CALLBACKS = new CopyOnWriteArrayList<>();

    static void register(LivingEntityDeathCallback callback) {
        CALLBACKS.add(callback);
    }

    static void invoker(LivingEntity entity, ServerLevel level, DamageSource source) {
        for (LivingEntityDeathCallback callback : CALLBACKS) {
            callback.onDeath(entity, level, source);
        }
    }

    void onDeath(LivingEntity entity, ServerLevel level, DamageSource source);
}