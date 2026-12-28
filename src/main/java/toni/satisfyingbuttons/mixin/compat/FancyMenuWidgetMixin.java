package toni.satisfyingbuttons.mixin.compat;

//? if >=1.17 {
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.satisfyingbuttons.ButtonEffects;
import toni.satisfyingbuttons.HoverTracked;

// FancyMenu 3 leaves out both halves of the default background that the game draws in AbstractWidget.renderButton and
// draws it itself, with a texture row it works out from isHoveredOrFocused(): the row of getYImage (AbstractWidgetMixin)
// is not used, so without this the highlighted texture is there at once, under the one that fades in.
// The method is one that FancyMenu's own mixin (priority 1000) adds to AbstractWidget: only a mixin with a higher
// priority may change it. Optional like the rest (require = 0). FancyMenu 2 (1.16.5) uses getYImage.
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin when FancyMenu is installed
@Mixin(value = AbstractWidget.class, priority = 1500)
public class FancyMenuWidgetMixin {
    @Inject(method = "getTextureYFancyMenu", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void satisfying_buttons$plainTexture(CallbackInfoReturnable<Integer> cir) {
        if (this instanceof HoverTracked && ((AbstractWidget) (Object) this).active && ButtonEffects.fadesHighlight()) cir.setReturnValue(66);
    }
}
//?}
