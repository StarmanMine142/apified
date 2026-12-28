package starman.apified.impl.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import starman.apified.api.gamerule.GameRuleDescriptionApi;

@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.AbstractGameRulesScreen$RuleList$1")
public abstract class AbstractGameRulesScreenMixin {

    @WrapOperation(
            method = "addEntry",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"
            )
    )
    private MutableComponent apified$formatGameRuleDescription(
            String key,
            Operation<MutableComponent> original
    ) {
        MutableComponent base = original.call(key);
        return GameRuleDescriptionApi.format(key, base);
    }
}