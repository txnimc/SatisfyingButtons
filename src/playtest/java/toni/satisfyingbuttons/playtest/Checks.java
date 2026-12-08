package toni.satisfyingbuttons.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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
    private static int markHover, markUnhover;

    /** A screen with one button, drawn with a mouse position the script sets: the real mouse is never used. */
    private static final class TestScreen extends Screen {
        Button button, disabled, fancy;
        boolean over;

        TestScreen() {
            super(Component.literal("Satisfying Buttons test"));
        }

        @Override
        protected void init() {
            button = addRenderableWidget(Button.builder(Component.literal("Hover me"), b -> { }).bounds(width / 2 - 100, height / 2 - 24, 200, 20).build());
            disabled = addRenderableWidget(Button.builder(Component.literal("Disabled"), b -> { }).bounds(width / 2 - 100, height / 2 + 4, 200, 20).build());
            disabled.active = false;
            // with FancyMenu installed: one of its own buttons, in its default look
            try {
                for (var constructor : Class.forName("de.keksuccino.fancymenu.util.rendering.ui.widget.button.ExtendedButton").getConstructors()) {
                    Class<?>[] types = constructor.getParameterTypes();
                    if (types.length != 6 || types[4] != String.class) continue;
                    Button.OnPress nothing = b -> { };
                    fancy = addRenderableWidget((Button) constructor.newInstance(width / 2 - 100, height / 2 + 32, 200, 20, "FancyMenu button", nothing));
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                fancy = null;
            }
        }

        //? if >=1.21 {
        @Override
        protected void setInitialFocus() {
        }
        //?}

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        //? if >=26.4 {
        // 26.4: the mouse position is part of the graphics object, so the scripted one is written into it
        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics) {
            int x = over ? target().getX() + 30 : 2, y = over ? target().getY() + 10 : 2;
            try {
                for (String name : new String[] {"mouseX", "mouseY"}) {
                    var field = GuiGraphicsExtractor.class.getDeclaredField(name);
                    field.setAccessible(true);
                    field.setInt(graphics, name.equals("mouseX") ? x : y);
                }
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            super.extractRenderState(graphics);
        }
        //?} else {
        /*@Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int x = over ? target().getX() + 30 : 2, y = over ? target().getY() + 10 : 2;
            super.extractRenderState(graphics, x, y, partialTick);
        }
        *///?}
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
                boolean ogg = minecraft.getResourceManager().getResource(file).isPresent();
                boolean registered = BuiltInRegistries.SOUND_EVENT.containsKey(id);
                ok &= event && ogg && !registered;
                detail.append(id).append(": sounds.json ").append(event).append(", ogg ").append(ogg).append(", in registry ").append(registered).append("; ");
            }
            return ol1v3.comparator.api.Checks.result(ok, detail.toString());
        });
        ol1v3.comparator.api.Checks.register("sb_open", () -> {
            screen = new TestScreen();
            fancyTarget = false;
            //? if >=26.3 {
            Minecraft.getInstance().gui.setScreen(screen);
            //?} else {
            /*Minecraft.getInstance().setScreen(screen);
            *///?}
            markHover = ButtonEffects.hoverSounds;
            markUnhover = ButtonEffects.unhoverSounds;
            return ol1v3.comparator.api.Checks.result(true, "opened");
        });
        // `java sb_mouse over|away`
        ol1v3.comparator.api.Checks.registerWithArgument("sb_mouse", argument -> {
            if (screen == null) return ol1v3.comparator.api.Checks.result(false, "no test screen");
            screen.over = argument.trim().equals("over");
            return ol1v3.comparator.api.Checks.result(true, "mouse " + (screen.over ? "over the button" : "away"));
        });
        // `java sb_sounds <hover> <unhover>`: sounds played since the screen was opened
        ol1v3.comparator.api.Checks.registerWithArgument("sb_sounds", argument -> {
            String[] parts = argument.trim().split("\\s+");
            int hover = ButtonEffects.hoverSounds - markHover, unhover = ButtonEffects.unhoverSounds - markUnhover;
            boolean ok = hover == Integer.parseInt(parts[0]) && unhover == Integer.parseInt(parts[1]);
            return ol1v3.comparator.api.Checks.result(ok, hover + " hover, " + unhover + " unhover");
        });
        // `java sb_drawn <highlight> <darken>`, each none|partial|full: what the last frame drew on the button
        ol1v3.comparator.api.Checks.registerWithArgument("sb_drawn", argument -> {
            if (screen == null) return ol1v3.comparator.api.Checks.result(false, "no test screen");
            String[] parts = argument.trim().split("\\s+");
            ButtonEffects.State state = state();
            ButtonEffects.State other = ((HoverTracked) screen.disabled).satisfying_buttons$state();
            boolean ok = level(state.lastHighlight).equals(parts[0]) && level(state.lastDarken).equals(parts[1])
                && other.lastHighlight == 0 && other.lastDarken == 0 && target().isHovered() == screen.over;
            return ol1v3.comparator.api.Checks.result(ok, "highlight " + state.lastHighlight + ", darken " + state.lastDarken
                + ", hovered " + target().isHovered() + ", disabled button " + other.lastHighlight + "/" + other.lastDarken);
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

    private static String level(float value) {
        return value <= 0 ? "none" : value >= 1 ? "full" : "partial";
    }
}
