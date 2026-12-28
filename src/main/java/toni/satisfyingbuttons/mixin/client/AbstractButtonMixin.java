package toni.satisfyingbuttons.mixin.client;

import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import toni.satisfyingbuttons.ButtonEffects;
import toni.satisfyingbuttons.HoverTracked;

// The state of every button. The game draws them in AbstractWidget (AbstractWidgetMixin).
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
    public boolean satisfying_buttons$hovered() {
        return this.isHovered;
    }

    @Override
    public float satisfying_buttons$alpha() {
        return this.alpha;
    }
}
