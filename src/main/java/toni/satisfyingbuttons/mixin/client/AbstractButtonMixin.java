package toni.satisfyingbuttons.mixin.client;

import toni.satisfyingbuttons.legacy.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.satisfyingbuttons.ButtonEffects;
import toni.satisfyingbuttons.HoverTracked;

// Buttons that draw the game's default button background get the hover effects, right after that background and
// before their label. Buttons that draw themselves (icons, check boxes) are left alone.
@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin extends AbstractWidget implements HoverTracked {
    @Unique
    private final ButtonEffects.State satisfying_buttons$state = new ButtonEffects.State();

    private AbstractButtonMixin() {
        super(0, 0, 0, 0, null);
    }

    @Override
    public ButtonEffects.State satisfying_buttons$state() {
        return satisfying_buttons$state;
    }

    @Override
    public float satisfying_buttons$alpha() {
        return this.alpha;
    }

    @Inject(method = "getTextureY", at = @At("HEAD"), cancellable = true)
    private void satisfying_buttons$plainTexture(CallbackInfoReturnable<Integer> cir) {
        if (this.active && ButtonEffects.fadesHighlight()) cir.setReturnValue(66);
    }

    @Inject(method = "renderWidget", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
        target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitNineSliced(Lnet/minecraft/resources/Identifier;IIIIIIIIII)V"))
    private void satisfying_buttons$effects(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ButtonEffects.apply(graphics, this, satisfying_buttons$state, this.isHovered(), this.isHoveredOrFocused(), this.alpha);
    }
}
