package toni.satisfyingbuttons;

/** Implemented by every button through the AbstractButton mixin: the button's state for the effects, whether it is hovered, and its opacity. */
public interface HoverTracked {
    ButtonEffects.State satisfying_buttons$state();

    /** The mouse is over the button; the keyboard focus does not count. */
    boolean satisfying_buttons$hovered();

    float satisfying_buttons$alpha();
}
