package starman.apified.impl.mixin.client.modmenu;

import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

public class ApifiedMixinPlugin implements IMixinConfigPlugin {

    private boolean modMenuLoaded;

    @Override
    public void onLoad(String mixinPackage) {
        modMenuLoaded = FabricLoader.getInstance().isModLoaded("modmenu");
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if ("starman.apified.impl.mixin.client.modmenu.FabricModMixin".equals(mixinClassName)) {
            return modMenuLoaded;
        }
        return true;
    }
}