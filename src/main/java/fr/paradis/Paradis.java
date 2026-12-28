package fr.paradis;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;

public class Paradis implements ClientModInitializer {
    private KeyBinding panel, zoom;
    private int fovBeforeZoom = -1;
    private boolean gaveVision;

    @Override
    public void onInitializeClient() {
        panel = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.paradis.panel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F6, "category.paradis"));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.paradis.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.paradis"));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudRenderCallback.EVENT.register((ctx, counter) -> Hud.render(ctx));
    }

    private void tick(MinecraftClient mc) {
        while (panel.wasPressed()) mc.setScreen(new PanelScreen());
        if (zoom.isPressed() && fovBeforeZoom < 0) {
            fovBeforeZoom = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
        } else if (!zoom.isPressed() && fovBeforeZoom >= 0) {
            mc.options.getFov().setValue(fovBeforeZoom);
            fovBeforeZoom = -1;
        }
        if (mc.world == null || mc.player == null) { gaveVision = false; return; }
        Config c = Config.get();
        if (Config.TIMES[c.time] >= 0) mc.world.setTimeOfDay(Config.TIMES[c.time]);
        if (c.clearWeather) { mc.world.setRainGradient(0); mc.world.setThunderGradient(0); }
        if (c.fullbright) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (gaveVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }
    }
}
