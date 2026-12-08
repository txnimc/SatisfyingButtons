package toni.satisfyingbuttons;

/** Implemented by every button through the AbstractButton mixin: the button's hover state, and its opacity. */
public interface HoverTracked {
    ButtonEffects.State satisfying_buttons$state();

    float satisfying_buttons$alpha();
}
