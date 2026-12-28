package toni.satisfyingbuttons.mixin.compat;

//? if >=1.17 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.satisfyingbuttons.ButtonEffects;
import toni.satisfyingbuttons.HoverTracked;
import toni.satisfyingbuttons.legacy.GuiGraphics;

// FancyMenu 3's own button class draws itself. Where it draws the game's default button background (no custom or
// colored background set in FancyMenu), it gets the same effects. Everything here is optional (require = 0): a
// FancyMenu update that changes this class switches the effects off for its buttons and nothing else.
// FancyMenu 2 (1.16.5) has no button class of this kind.
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin when FancyMenu is installed
@Mixin(targets = "de.keksuccino.fancymenu.util.rendering.ui.widget.button.ExtendedButton", remap = false)
public class FancyMenuButtonMixin {
    @Unique
    private PoseStack satisfying_buttons$pose;

    // renderButton: named as in dev runs, as on Fabric, and as on Forge. renderBackground below gets FancyMenu's own
    // GuiGraphics, and other arguments in other FancyMenu versions, so the PoseStack is taken here
    @Inject(method = {"renderButton", "method_25359", "m_6303_"}, at = @At("HEAD"), require = 0, remap = false)
    private void satisfying_buttons$keepPose(PoseStack pose, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        satisfying_buttons$pose = pose;
    }

    // FancyMenu resets the draw color right after it has drawn the default background: the first of two such calls
    @Inject(method = "renderBackground", require = 0, remap = false,
        at = @At(value = "INVOKE", ordinal = 0, remap = false, target = "Lde/keksuccino/fancymenu/util/rendering/RenderingUtils;resetShaderColor"))
    private void satisfying_buttons$effects(CallbackInfo ci) {
        if (satisfying_buttons$pose == null) return;
        AbstractButton button = (AbstractButton) (Object) this;
        HoverTracked tracked = (HoverTracked) this;
        ButtonEffects.apply(new GuiGraphics(satisfying_buttons$pose), button, tracked.satisfying_buttons$state(), tracked.satisfying_buttons$hovered(),
            button.isHoveredOrFocused(), tracked.satisfying_buttons$alpha());
    }

    // FancyMenu's copy of 1.20's private getTextureY
    @Inject(method = "getTextureY", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void satisfying_buttons$plainTexture(CallbackInfoReturnable<Integer> cir) {
        if (((AbstractButton) (Object) this).active && ButtonEffects.fadesHighlight()) cir.setReturnValue(66);
    }
}
//?}
