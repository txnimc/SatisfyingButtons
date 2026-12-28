package toni.satisfyingbuttons.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Adds the FancyMenu mixins when FancyMenu is installed (they are not in the generated mixin list). Runs before the
 * game's classes may be loaded: nothing here may touch a Minecraft class or one of ours that does.
 */
public final class SatisfyingButtonsMixinPlugin implements IMixinConfigPlugin {
    /** FancyMenu's buttons are hooked, for the log and the playtests. */
    public static volatile boolean fancyMenu;

    private static boolean present(String className) {
        return SatisfyingButtonsMixinPlugin.class.getClassLoader().getResource(className.replace('.', '/') + ".class") != null;
    }

    @Override
    public List<String> getMixins() {
        List<String> mixins = new ArrayList<>();
        // net.minecraft.client.main.Main has that name on every loader, and no dedicated server has it
        if (present("net.minecraft.client.main.Main") && present("de.keksuccino.fancymenu.util.rendering.ui.widget.button.ExtendedButton")) {
            mixins.add("compat.FancyMenuButtonMixin");
            mixins.add("compat.FancyMenuWidgetMixin");
            fancyMenu = true;
        }
        return mixins;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
