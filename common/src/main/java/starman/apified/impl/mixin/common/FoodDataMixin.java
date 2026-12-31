package starman.apified.impl.mixin.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import starman.apified.api.event.LivingEntityHealCallback;

@Mixin(FoodData.class)
public abstract class FoodDataMixin {
    @Shadow private int foodLevel;
    @Shadow private float saturationLevel;
    @Shadow private float exhaustionLevel;
    @Shadow private int tickTimer;

    @Unique private int apified$prevFood;
    @Unique private float apified$prevSaturation;
    @Unique private float apified$prevExhaustion;
    @Unique private int apified$prevTickTimer;
    @Unique private float apified$prevHealth;
    @Unique private boolean apified$tracking;

    @Inject(method = "tick", at = @At("HEAD"))
    private void apified$beforeTick(ServerPlayer player, CallbackInfo ci) {
        this.apified$tracking = false;
        player.level();
        if (player.getHealth() < player.getMaxHealth() && this.foodLevel >= 18) {
            this.apified$prevFood = this.foodLevel;
            this.apified$prevSaturation = this.saturationLevel;
            this.apified$prevExhaustion = this.exhaustionLevel;
            this.apified$prevTickTimer = this.tickTimer;
            this.apified$prevHealth = player.getHealth();
            this.apified$tracking = true;
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void apified$afterTick(ServerPlayer player, CallbackInfo ci) {
        if (!this.apified$tracking) {
            return;
        }
        this.apified$tracking = false;
        ServerLevel level = player.level();
        if (player.getHealth() <= this.apified$prevHealth
                && this.exhaustionLevel != this.apified$prevExhaustion
                && !LivingEntityHealCallback.allowHeal(player, level, 1.0F)) {
            this.foodLevel = this.apified$prevFood;
            this.saturationLevel = this.apified$prevSaturation;
            this.exhaustionLevel = this.apified$prevExhaustion;
            this.tickTimer = this.apified$prevTickTimer;
        }
    }
}