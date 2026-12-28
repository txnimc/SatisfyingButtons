package toni.satisfyingbuttons.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import ol1v3.comparator.api.CheckSet;
import toni.lib.utils.VersionUtils;
import toni.satisfyingbuttons.ButtonEffects;
import toni.satisfyingbuttons.HoverTracked;
import toni.satisfyingbuttons.SatisfyingButtons;
import toni.satisfyingbuttons.foundation.config.AllConfigs;
import toni.satisfyingbuttons.mixin.SatisfyingButtonsMixinPlugin;

/** Satisfying Buttons' playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    private static TestScreen screen;
    private static int markHover, markUnhover, markLate;

    /** A screen with one button, drawn with a mouse position the script sets: the real mouse is never used. */
    private static final class TestScreen extends Screen {
        Button button, disabled, fancy;
        boolean over;

        TestScreen() {
            super(Component.literal("Satisfying Buttons test"));
        }

        private <T extends Button> T add(T button) {
            //? if >=1.17 {
            return addRenderableWidget(button);
            //?} else {
            /*return addButton(button);
            *///?}
        }

        @Override
        protected void init() {
            button = add(new Button(width / 2 - 100, height / 2 - 24, 200, 20, Component.literal("Hover me"), b -> { }));
            disabled = add(new Button(width / 2 - 100, height / 2 + 4, 200, 20, Component.literal("Disabled"), b -> { }));
            disabled.active = false;
            // with FancyMenu installed: one of its own buttons, in its default look
            try {
                for (var constructor : Class.forName("de.keksuccino.fancymenu.util.rendering.ui.widget.button.ExtendedButton").getConstructors()) {
                    Class<?>[] types = constructor.getParameterTypes();
                    if (types.length != 6 || types[4] != String.class) continue;
                    Button.OnPress nothing = b -> { };
                    fancy = add((Button) constructor.newInstance(width / 2 - 100, height / 2 + 32, 200, 20, "FancyMenu button", nothing));
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                fancy = null;
            }
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
            int x = over ? target().x + 30 : 2, y = over ? target().y + 10 : 2;
            super.render(pose, x, y, partialTick);
        }
    }

    private static boolean fancyTarget;

    /** The button the mouse and the checks are about: the plain one, or FancyMenu's after `java sb_target fancy`. */
    private static Button target() {
        return fancyTarget ? screen.fancy : screen.button;
    }

    private static ButtonEffects.State state() {
        return ((HoverTracked) target()).satisfying_buttons$state();
    }

    @Override
    public void register() {
        // the sounds are in the resource packs (sounds.json and the .ogg files) and not in the sound registry
        ol1v3.comparator.api.Checks.register("sb_sound_assets", () -> {
            var minecraft = Minecraft.getInstance();
            StringBuilder detail = new StringBuilder();
            boolean ok = true;
            for (Identifier id : new Identifier[] {ButtonEffects.HOVER_ID, ButtonEffects.UNHOVER_ID}) {
                boolean event = minecraft.getSoundManager().getSoundEvent(id) != null;
                Identifier file = VersionUtils.resource(SatisfyingButtons.MOD_ID, "sounds/" + id.getPath() + ".ogg");
                boolean ogg = hasResource(file);
                boolean registered = BuiltInRegistries.SOUND_EVENT.containsKey(id);
                ok &= event && ogg && !registered;
                detail.append(id).append(": sounds.json ").append(event).append(", ogg ").append(ogg).append(", in registry ").append(registered).append("; ");
            }
            return ol1v3.comparator.api.Checks.result(ok, detail.toString());
        });
        ol1v3.comparator.api.Checks.register("sb_open", () -> {
            screen = new TestScreen();
            fancyTarget = false;
            Minecraft.getInstance().setScreen(screen);
            markHover = ButtonEffects.hoverSounds;
            markUnhover = ButtonEffects.unhoverSounds;
            markLate = ButtonEffects.lateFrames;
            return ol1v3.comparator.api.Checks.result(true, "opened");
        });
        // `java sb_mouse over|away`
        ol1v3.comparator.api.Checks.registerWithArgument("sb_mouse", argument -> {
            if (screen == null) return ol1v3.comparator.api.Checks.result(false, "no test screen");
            screen.over = argument.trim().equals("over");
            return ol1v3.comparator.api.Checks.result(true, "mouse " + (screen.over ? "over the button" : "away"));
        });
        // `java sb_sounds <hover> <unhover>`: sounds played since the screen was opened. A busy machine makes frames of
        // over half a second, after which the button counts as new and is heard again: those are taken off
        ol1v3.comparator.api.Checks.registerWithArgument("sb_sounds", argument -> {
            String[] parts = argument.trim().split("\\s+");
            int hover = ButtonEffects.hoverSounds - markHover, unhover = ButtonEffects.unhoverSounds - markUnhover;
            int late = ButtonEffects.lateFrames - markLate;
            boolean ok = hover - late == Integer.parseInt(parts[0]) && unhover == Integer.parseInt(parts[1]);
            return ol1v3.comparator.api.Checks.result(ok, hover + " hover, " + unhover + " unhover, " + late + " late frames");
        });
        // `java sb_drawn <highlight> <darken>`, each none|partial|full: what is on the screen, worked out from the pixels
        // of the last frame. While the mod's animations are on it also has to be what the mod says it drew
        ol1v3.comparator.api.Checks.registerWithArgument("sb_drawn", argument -> {
            if (screen == null) return ol1v3.comparator.api.Checks.result(false, "no test screen");
            String[] parts = argument.trim().split("\\s+");
            ButtonEffects.State state = state();
            ButtonEffects.State other = ((HoverTracked) screen.disabled).satisfying_buttons$state();
            float[] seen = seen(target());
            boolean ok = level(seen[0]).equals(parts[0]) && level(seen[1]).equals(parts[1])
                && other.lastHighlight == 0 && other.lastDarken == 0 && state.hovered == screen.over;
            if (AllConfigs.client().AnimationEnabled.get())
                ok &= Math.abs(seen[0] - state.lastHighlight) < 0.06F && Math.abs(seen[1] - state.lastDarken) < 0.06F;
            return ol1v3.comparator.api.Checks.result(ok, "on screen: highlight " + seen[0] + ", darken " + seen[1] + " (border " + (int) seen[2]
                + ", inside " + (int) seen[3] + "); the mod: highlight " + state.lastHighlight + ", darken " + state.lastDarken
                + ", hovered " + state.hovered + ", disabled button " + other.lastHighlight + "/" + other.lastDarken);
        });
        // `java sb_target fancy|plain`: FancyMenu's own button, which only exists with FancyMenu installed
        ol1v3.comparator.api.Checks.registerWithArgument("sb_target", argument -> {
            if (screen == null) return ol1v3.comparator.api.Checks.result(false, "no test screen");
            fancyTarget = argument.trim().equals("fancy");
            screen.over = false;
            boolean ok = !fancyTarget || screen.fancy != null;
            return ol1v3.comparator.api.Checks.result(ok, ok ? "target " + target().getClass().getName() : "no FancyMenu button on the screen");
        });
        // `java sb_config <fade millis> <animation true|false> <sound true|false>`
        ol1v3.comparator.api.Checks.registerWithArgument("sb_config", argument -> {
            String[] parts = argument.trim().split("\\s+");
            var config = AllConfigs.client();
            config.FadeInVanillaWidgetTextureOnHoverTime.set(Integer.parseInt(parts[0]));
            config.DarkenButtonOnHoverTime.set(Integer.parseInt(parts[0]));
            config.AnimationEnabled.set(Boolean.parseBoolean(parts[1]));
            config.SoundEnabled.set(Boolean.parseBoolean(parts[2]));
            return ol1v3.comparator.api.Checks.result(true, argument.trim());
        });
        // `java sb_fancymenu yes|no`: the FancyMenu mixin was added
        ol1v3.comparator.api.Checks.registerWithArgument("sb_fancymenu", argument ->
            ol1v3.comparator.api.Checks.result(SatisfyingButtonsMixinPlugin.fancyMenu == argument.trim().equals("yes"), "hooked " + SatisfyingButtonsMixinPlugin.fancyMenu));
    }

    private static boolean hasResource(Identifier file) {
        //? if >=1.19 {
        return Minecraft.getInstance().getResourceManager().getResource(file).isPresent();
        //?} else {
        /*return Minecraft.getInstance().getResourceManager().hasResource(file);
        *///?}
    }

    /**
     * How much of the highlighted texture and of the dark overlay is on the screen, 0 to 1 each, then the two pixels it
     * comes from: one on the button's border and one inside, left of the label. Both are
     * (plain + (highlighted - plain) * highlight) * (1 - overlay), with the texture's own colors: two equations for the two.
     */
    private static float[] seen(Button button) {
        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        double scale = window.getGuiScale();
        float border, inside;
        //? if >=1.17 {
        try (NativeImage image = Screenshot.takeScreenshot(minecraft.getMainRenderTarget())) {
        //?} else {
        /*try (NativeImage image = Screenshot.takeScreenshot(window.getWidth(), window.getHeight(), minecraft.getMainRenderTarget())) {
        *///?}
            int y = (int) ((button.y + 10.5) * scale);
            border = image.getPixelRGBA((int) ((button.x + 0.5) * scale), y) & 0xFF;
            inside = image.getPixelRGBA((int) ((button.x + 20.5) * scale), y) & 0xFF;
        }
        //? if >=1.19 {
        try (var stream = minecraft.getResourceManager().getResource(AbstractWidget.WIDGETS_LOCATION).get().open(); NativeImage texture = NativeImage.read(stream)) {
        //?} else {
        /*try (var stream = minecraft.getResourceManager().getResource(AbstractWidget.WIDGETS_LOCATION).getInputStream(); NativeImage texture = NativeImage.read(stream)) {
        *///?}
            float plainBorder = texture.getPixelRGBA(0, 76) & 0xFF, plainInside = texture.getPixelRGBA(20, 76) & 0xFF;
            float moreBorder = (texture.getPixelRGBA(0, 96) & 0xFF) - plainBorder, moreInside = (texture.getPixelRGBA(20, 96) & 0xFF) - plainInside;
            float ratio = border / Math.max(inside, 1);
            float highlight = (ratio * plainInside - plainBorder) / (moreBorder - ratio * moreInside);
            float overlay = 1 - inside / (plainInside + moreInside * highlight);
            return new float[] {highlight, overlay / ((AllConfigs.client().DarkenButtonColor.get() >>> 24) / 255F), border, inside};
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** With room for the rounding of the pixels' colors. */
    private static String level(float value) {
        return value <= 0.04F ? "none" : value >= 0.96F ? "full" : "partial";
    }
}
