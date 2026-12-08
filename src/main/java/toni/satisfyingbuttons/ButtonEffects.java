package toni.satisfyingbuttons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import toni.lib.utils.VersionUtils;
import toni.satisfyingbuttons.foundation.config.AllConfigs;
import toni.satisfyingbuttons.foundation.config.CClient;

/**
 * The hover effects: a sound when the mouse enters and leaves a button, the highlighted button texture fading in
 * instead of switching, and a dark overlay fading in under the label. Called once a frame for each button, right
 * after the game has drawn the button's own background (mixin/client/AbstractButtonMixin; mixin/compat for FancyMenu).
 */
public final class ButtonEffects {
    /**
     * The sounds are only ever played on this client as UI sounds, which the game looks up by id in the sounds.json
     * of the resource packs. So they are plain objects and not registry entries: a registry entry would have to exist
     * on the server too, and that is what made servers without the mod refuse the client.
     */
    public static final Identifier HOVER_ID = VersionUtils.resource(SatisfyingButtons.MOD_ID, "button_hover");
    public static final Identifier UNHOVER_ID = VersionUtils.resource(SatisfyingButtons.MOD_ID, "button_hover_reverse");
    public static final SoundEvent HOVER = SoundEvent.createVariableRangeEvent(HOVER_ID);
    public static final SoundEvent UNHOVER = SoundEvent.createVariableRangeEvent(UNHOVER_ID);

    //? if >=1.21 {
    private static final Identifier HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/button_highlighted");
    //?}

    /** A button that was not drawn for this long is taken as new: no leave sound for a screen that was closed. */
    private static final long STALE_MILLIS = 500;

    /** How many sounds were played, for the playtests. */
    public static int hoverSounds, unhoverSounds;

    private ButtonEffects() {
    }

    /** One button's state. */
    public static final class State {
        private boolean hovered, highlighted;
        private long hoverStart, highlightStart, lastFrame;
        /** What the last frame drew: the highlighted texture's opacity and the overlay's (0 to 1), for the playtests. */
        public float lastHighlight, lastDarken;
    }

    private static long now() {
        return System.nanoTime() / 1_000_000L;
    }

    /** The game should draw the plain texture for a highlighted button, because the highlighted one is faded in over it. */
    public static boolean fadesHighlight() {
        CClient config = AllConfigs.client();
        return config != null && config.AnimationEnabled.get() && config.FadeInVanillaWidgetTexture.get();
    }

    /**
     * @param hovered     the mouse is over the button
     * @param highlighted the game would draw the button highlighted (hovered, or focused with the keyboard)
     * @param alpha       the button's own opacity
     */
    public static void apply(GuiGraphicsExtractor graphics, AbstractWidget button, State state, boolean hovered, boolean highlighted, float alpha) {
        CClient config = AllConfigs.client();
        state.lastHighlight = 0;
        state.lastDarken = 0;
        if (config == null || !button.active) return;

        long now = now();
        if (now - state.lastFrame > STALE_MILLIS) {
            state.hovered = false;
            state.highlighted = false;
        }
        state.lastFrame = now;

        if (hovered != state.hovered) {
            state.hovered = hovered;
            state.hoverStart = now;
            if (config.SoundEnabled.get() && (hovered || config.ButtonUnhoverSoundEnabled.get())) {
                play(hovered ? HOVER : UNHOVER, config);
                if (hovered) hoverSounds++; else unhoverSounds++;
            }
        }
        if (highlighted != state.highlighted) {
            state.highlighted = highlighted;
            state.highlightStart = now;
        }

        if (!config.AnimationEnabled.get()) return;
        int x = button.getX(), y = button.getY(), width = button.getWidth(), height = button.getHeight();

        if (highlighted && config.FadeInVanillaWidgetTexture.get()) {
            float opacity = progress(now - state.highlightStart, config.FadeInVanillaWidgetTextureOnHoverTime.get());
            state.lastHighlight = opacity;
            //? if >=26.1 {
            graphics.blitSprite(net.minecraft.client.gui.GuiPipeline.TEXTURED, HIGHLIGHTED_SPRITE, x, y, width, height,
                net.minecraft.util.ARGB.white(opacity * alpha));
            //?} elif >=1.21 {
            /*graphics.setColor(1.0F, 1.0F, 1.0F, opacity * alpha);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            graphics.blitSprite(HIGHLIGHTED_SPRITE, x, y, width, height);
            graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
            *///?} else {
            /*graphics.setColor(1.0F, 1.0F, 1.0F, opacity * alpha);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            graphics.blitNineSliced(AbstractWidget.WIDGETS_LOCATION, x, y, width, height, 20, 4, 200, 20, 0, 86);
            graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
            *///?}
        }

        if (hovered && config.DarkenButtonOnHover.get()) {
            float opacity = progress(now - state.hoverStart, config.DarkenButtonOnHoverTime.get());
            state.lastDarken = opacity;
            int color = config.DarkenButtonColor.get();
            int overlayAlpha = Math.round((color >>> 24) * opacity * alpha);
            if (overlayAlpha > 0) graphics.fill(x, y, x + width, y + height, overlayAlpha << 24 | color & 0xFFFFFF);
        }
    }

    private static float progress(long elapsed, int duration) {
        if (duration <= 0 || elapsed >= duration) return 1;
        return elapsed <= 0 ? 0 : (float) elapsed / duration;
    }

    private static void play(SoundEvent sound, CClient config) {
        float pitch = config.ButtonSoundPitch.get().floatValue(), volume = config.ButtonSoundVolume.get().floatValue();
        //? if >=26.4 {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(sound), pitch, volume));
        //?} else {
        /*Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
        *///?}
    }
}
