package toni.satisfyingbuttons.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.satisfyingbuttons.ButtonEffects;
import toni.satisfyingbuttons.HoverTracked;
import toni.satisfyingbuttons.legacy.GuiGraphics;

// Buttons that draw the game's default button background get the hover effects, right after that background and
// before their label. Before 1.19.4 that drawing is in AbstractWidget, which sliders and text fields share: only
// buttons (HoverTracked) are touched. Buttons that draw themselves (icons, check boxes) are left alone.
@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    @Shadow
    public boolean active;

    @Shadow
    protected float alpha;

    //? if >=1.17 {
    @Shadow
    public abstract boolean isHoveredOrFocused();
    //?} else {
    /*@Shadow
    public abstract boolean isHovered();
    *///?}

    /** Where this frame's renderButton is: 0 not in it, 1 started, 2 it has asked for the default background's texture. */
    @Unique
    private int satisfying_buttons$stage;

    @Inject(method = "renderButton", at = @At("HEAD"))
    private void satisfying_buttons$start(PoseStack pose, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        satisfying_buttons$stage = this instanceof HoverTracked ? 1 : 0;
    }

    // only while renderButton runs: buttons that draw themselves may ask for this too
    @ModifyVariable(method = "getYImage", at = @At("HEAD"), argsOnly = true)
    private boolean satisfying_buttons$plainTexture(boolean highlighted) {
        if (satisfying_buttons$stage == 0) return highlighted;
        satisfying_buttons$stage = 2;
        return highlighted && !(this.active && ButtonEffects.fadesHighlight());
    }

    @Inject(method = "renderButton", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/AbstractWidget;renderBg(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/Minecraft;II)V"))
    private void satisfying_buttons$effects(PoseStack pose, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        satisfying_buttons$apply(pose);
    }

    // FancyMenu 2 draws every button with a copy of renderButton of its own, which also calls this between background
    // and label (and does not ask for the texture when it drew a custom background)
    @Inject(method = "renderBg", at = @At("HEAD"))
    private void satisfying_buttons$effectsFancyMenu(PoseStack pose, Minecraft minecraft, int mouseX, int mouseY, CallbackInfo ci) {
        satisfying_buttons$apply(pose);
    }

    @Unique
    private void satisfying_buttons$apply(PoseStack pose) {
        int stage = satisfying_buttons$stage;
        satisfying_buttons$stage = 0;
        if (stage != 2 || !(this instanceof HoverTracked tracked)) return;
        //? if >=1.17 {
        boolean highlighted = this.isHoveredOrFocused();
        //?} else {
        /*boolean highlighted = this.isHovered();
        *///?}
        GuiGraphics graphics = new GuiGraphics(pose);
        ButtonEffects.apply(graphics, (AbstractWidget) (Object) this, tracked.satisfying_buttons$state(), tracked.satisfying_buttons$hovered(), highlighted, this.alpha);
        // as the game left it, for buttons that draw something more here
        RenderSystem.enableBlend();
        graphics.bind(AbstractWidget.WIDGETS_LOCATION);
    }
}
