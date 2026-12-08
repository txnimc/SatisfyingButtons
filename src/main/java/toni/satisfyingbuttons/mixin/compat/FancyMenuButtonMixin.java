package toni.satisfyingbuttons.mixin.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.satisfyingbuttons.ButtonEffects;
import toni.satisfyingbuttons.HoverTracked;

// FancyMenu's own button class draws itself. Where it draws the game's default button background (no custom or
// colored background set in FancyMenu), it gets the same effects. Everything here is optional (require = 0): a
// FancyMenu update that changes this class switches the effects off for its buttons and nothing else.
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin when FancyMenu is installed
@Mixin(targets = "de.keksuccino.fancymenu.util.rendering.ui.widget.button.ExtendedButton", remap = false)
public class FancyMenuButtonMixin {
    // FancyMenu resets the draw color right after it has drawn the default background: the first of two such calls
    @Inject(method = {"extractBackground", "renderBackground"}, require = 0, remap = false,
        at = @At(value = "INVOKE", ordinal = 0, remap = false, target = "Lde/keksuccino/fancymenu/util/rendering/RenderingUtils;resetShaderColor"))
    private void satisfying_buttons$effects(GuiGraphicsExtractor graphics, float partialTick, CallbackInfo ci) {
        AbstractButton button = (AbstractButton) (Object) this;
        HoverTracked tracked = (HoverTracked) this;
        ButtonEffects.apply(graphics, button, tracked.satisfying_buttons$state(), button.isHovered(), button.isHovered() || button.isFocused(), tracked.satisfying_buttons$alpha());
    }

    //? if >=1.21 {
    @ModifyArg(method = {"extractBackground", "renderBackground"}, index = 1, require = 0, remap = false,
        at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/client/gui/components/WidgetSprites;get(ZZ)Lnet/minecraft/resources/Identifier;"))
    private boolean satisfying_buttons$plainSprite(boolean highlighted) {
        return highlighted && !ButtonEffects.fadesHighlight();
    }
    //?} else {
    /*// FancyMenu's copy of the game's private getTextureY (named as on Fabric, and as on Forge)
    @Inject(method = {"getTextureY", "m_274533_"}, at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void satisfying_buttons$plainTexture(CallbackInfoReturnable<Integer> cir) {
        if (((AbstractButton) (Object) this).active && ButtonEffects.fadesHighlight()) cir.setReturnValue(66);
    }
    *///?}
}
