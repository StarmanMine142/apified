package starman.apified.impl.mixin.client.modmenu;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.terraformersmc.modmenu.util.mod.fabric.FabricMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import starman.apified.api.modmenu.ModMenuChild;

@Mixin(FabricMod.class)
public class FabricModMixin {

    @ModifyReturnValue(method = "getParent", at = @At("RETURN"))
    private String apified$applyDeclaredChildParent(String original) {
        if (original != null) {
            return original;
        }
        FabricMod self = (FabricMod) (Object) this;
        String adoptedParent = ModMenuChild.parentFor(self.getId());
        return adoptedParent != null ? adoptedParent : original;
    }
}