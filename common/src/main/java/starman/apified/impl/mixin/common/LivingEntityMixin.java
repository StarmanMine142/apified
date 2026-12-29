package starman.apified.impl.mixin.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import starman.apified.api.event.LivingEntityDeathCallback;
import starman.apified.api.event.LivingEntityHealCallback;
import starman.apified.api.event.LivingEntityHurtCallback;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void apified$onHurtServer(
            ServerLevel level,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (!LivingEntityHurtCallback.allowDamage(living, level, source, amount)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "heal", at = @At("HEAD"), cancellable = true)
    private void apified$onHeal(float amount, CallbackInfo ci) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (living.level() instanceof ServerLevel serverLevel
                && !LivingEntityHealCallback.allowHeal(living, serverLevel, amount)) {
            ci.cancel();
        }
    }

    @Inject(method = "die", at = @At("TAIL"))
    private void apified$onDeath(DamageSource source, CallbackInfo ci) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (living.level() instanceof ServerLevel serverLevel) {
            LivingEntityDeathCallback.invoker(living, serverLevel, source);
        }
    }
}