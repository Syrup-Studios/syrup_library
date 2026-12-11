package net.syrupstudios.syruplibrary.mixin;

//? if fabric && >=1.20.2 && <1.20.5 {
/*import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class CommandMixinSelector implements IMixinConfigPlugin {
    private static final String INT_MIXIN = "net.syrupstudios.syruplibrary.mixin.CommandsExecuteMixin";
    private static final String VOID_MIXIN = "CommandsExecuteVoidMixin";
    private final boolean returnsInt = FabricLoader.getInstance().getModContainer("minecraft")
            .orElseThrow().getMetadata().getVersion().getFriendlyString().equals("1.20.2");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return !mixinClassName.equals(INT_MIXIN) || returnsInt;
    }

    @Override
    public List<String> getMixins() {
        return returnsInt ? List.of() : List.of(VOID_MIXIN);
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() { return null; }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
*///?}
