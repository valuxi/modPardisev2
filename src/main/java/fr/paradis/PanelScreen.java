package fr.paradis;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.option.*;
import net.minecraft.text.Text;
import java.util.function.*;

public class PanelScreen extends Screen {
    private static final String[] TABS = {"Ambiance", "HUD", "Graphismes", "Confort", "Outils"};
    private static int tab = 0;
    private int left, top, row;
    private long openedAt = System.currentTimeMillis();

    public PanelScreen() { super(Text.literal("Paradis")); }

    @Override
    protected void init() {
        left = width / 2 - 155;
        top = Math.max(4, height / 2 - 112);
        row = 0;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            ButtonWidget b = ButtonWidget.builder(Text.literal(TABS[i]), x -> { tab = index; clearAndInit(); })
                    .dimensions(left + 5 + i * 60, top + 24, 58, 18).build();
            b.active = i != tab;
            addDrawableChild(b);
        }
        Config c = Config.get();
        GameOptions o = client.options;
        switch (tab) {
            case 0 -> {
                cycle("Ciel", Config.SKY_NAMES, () -> c.sky, v -> c.sky = v);
                cycle("Heure (visuel)", Config.TIME_NAMES, () -> c.time, v -> c.time = v);
                toggle("Toujours beau temps", () -> c.clearWeather, v -> c.clearWeather = v);
                toggle("Tout éclairé", () -> c.fullbright, v -> c.fullbright = v);
                cycle("Couleur d'accent", Config.ACCENT_NAMES, () -> c.accent, v -> c.accent = v);
                slider("Luminosité", 0, 100, (int) Math.round(o.getGamma().getValue() * 100), v -> o.getGamma().setValue(v / 100.0));
            }
            case 1 -> {
                toggle("FPS", () -> c.fps, v -> c.fps = v);
                toggle("Coordonnées", () -> c.coords, v -> c.coords = v);
                toggle("Direction", () -> c.direction, v -> c.direction = v);
                toggle("Biome", () -> c.biome, v -> c.biome = v);
                toggle("Vitesse", () -> c.speed, v -> c.speed = v);
                toggle("Ping", () -> c.ping, v -> c.ping = v);
                toggle("Heure réelle", () -> c.clock, v -> c.clock = v);
                toggle("Armure et objet", () -> c.armor, v -> c.armor = v);
                toggle("Fond du HUD", () -> c.hudBackground, v -> c.hudBackground = v);
                cycle("Repère central", new String[]{"Aucun", "Point", "Carré"}, () -> c.crosshair, v -> c.crosshair = v);
                slider("Position X", 0, 600, c.hudX, v -> c.hudX = v);
                slider("Position Y", 0, 350, c.hudY, v -> c.hudY = v);
            }
            case 2 -> {
                slider("Champ de vision", 30, 110, o.getFov().getValue(), v -> o.getFov().setValue(v));
                slider("Distance de rendu", 2, 32, o.getViewDistance().getValue(), v -> o.getViewDistance().setValue(v));
                slider("Distance de simulation", 5, 32, o.getSimulationDistance().getValue(), v -> o.getSimulationDistance().setValue(v));
                slider("FPS maximum", 3, 26, o.getMaxFps().getValue() / 10, v -> o.getMaxFps().setValue(v * 10), v -> "" + v * 10);
                cycle("Nuages", new String[]{"Non", "Rapides", "Détaillés"}, () -> o.getCloudRenderMode().getValue().ordinal(), v -> o.getCloudRenderMode().setValue(CloudRenderMode.values()[v]));
                cycle("Particules", new String[]{"Toutes", "Réduites", "Minimales"}, () -> o.getParticles().getValue().ordinal(), v -> o.getParticles().setValue(ParticlesMode.values()[v]));
                toggle("Ombres", () -> o.getEntityShadows().getValue(), v -> o.getEntityShadows().setValue(v));
                toggle("VSync", () -> o.getEnableVsync().getValue(), v -> o.getEnableVsync().setValue(v));
            }
            case 3 -> {
                toggle("Balancement de la vue", () -> o.getBobView().getValue(), v -> o.getBobView().setValue(v));
                toggle("Sprint à bascule", () -> o.getSprintToggled().getValue(), v -> o.getSprintToggled().setValue(v));
                toggle("Accroupi à bascule", () -> o.getSneakToggled().getValue(), v -> o.getSneakToggled().setValue(v));
                slider("Effet de FOV %", 0, 100, (int) Math.round(o.getFovEffectScale().getValue() * 100), v -> o.getFovEffectScale().setValue(v / 100.0));
                slider("Flou des menus", 0, 10, o.getMenuBackgroundBlurriness().getValue(), v -> o.getMenuBackgroundBlurriness().setValue(v));
                slider("Secousse de dégâts %", 0, 100, (int) Math.round(o.getDamageTiltStrength().getValue() * 100), v -> o.getDamageTiltStrength().setValue(v / 100.0));
            }
            default -> {
                toggle("Hitboxes", () -> client.getEntityRenderDispatcher().shouldRenderHitboxes(), v -> client.getEntityRenderDispatcher().setRenderHitboxes(v));
                button("Bordures de chunks", () -> client.debugRenderer.toggleShowChunkBorder());
                button("Packs de textures", () -> client.setScreen(new PackScreen(client.getResourcePackManager(), manager -> {
                    client.options.refreshResourcePacks(manager);
                    client.setScreen(this);
                }, client.getResourcePackDir(), Text.literal("Packs"))));
                button("Toutes les options du jeu", () -> client.setScreen(new OptionsScreen(this, client.options)));
                button("Recharger les textures", () -> client.reloadResources());
                button("Réinitialiser le panneau", () -> { Config.reset(); clearAndInit(); });
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Fermer"), b -> close()).dimensions(width / 2 - 50, top + 200, 100, 18).build());
    }

    private int[] next() {
        int[] pos = {left + 5 + (row % 2) * 152, top + 50 + (row / 2) * 23};
        row++;
        return pos;
    }

    private void button(String label, Runnable action) {
        int[] p = next();
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(p[0], p[1], 148, 20).build());
    }

    private void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        int[] p = next();
        Supplier<Text> text = () -> Text.literal(label + " : " + (get.getAsBoolean() ? "§aOUI" : "§cNON"));
        addDrawableChild(ButtonWidget.builder(text.get(), b -> { set.accept(!get.getAsBoolean()); b.setMessage(text.get()); })
                .dimensions(p[0], p[1], 148, 20).build());
    }

    private void cycle(String label, String[] names, IntSupplier get, IntConsumer set) {
        int[] p = next();
        Supplier<Text> text = () -> Text.literal(label + " : " + names[get.getAsInt()]);
        addDrawableChild(ButtonWidget.builder(text.get(), b -> { set.accept((get.getAsInt() + 1) % names.length); b.setMessage(text.get()); })
                .dimensions(p[0], p[1], 148, 20).build());
    }

    private void slider(String label, int min, int max, int value, IntConsumer set) {
        slider(label, min, max, value, set, v -> "" + v);
    }

    private void slider(String label, int min, int max, int value, IntConsumer set, IntFunction<String> format) {
        int[] p = next();
        double start = Math.max(0, Math.min(1, (value - min) / (double) (max - min)));
        addDrawableChild(new SliderWidget(p[0], p[1], 148, 20, Text.literal(label + " : " + format.apply(value)), start) {
            private int current() { return min + (int) Math.round(this.value * (max - min)); }
            @Override protected void updateMessage() { setMessage(Text.literal(label + " : " + format.apply(current()))); }
            @Override protected void applyValue() { set.accept(current()); }
        });
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        int accent = Config.ACCENTS[Config.get().accent];
        float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 220f);
        int half = (int) (158 * (1 - (1 - t) * (1 - t)));
        ctx.fillGradient(width / 2 - half, top, width / 2 + half, top + 224, 0xE6122038, 0xE6251C40);
        ctx.fill(width / 2 - half, top, width / 2 + half, top + 2, accent);
        ctx.drawCenteredTextWithShadow(textRenderer, "✦ PARADIS ✦", width / 2, top + 9, accent);
    }

    @Override
    public void close() {
        Config.save();
        client.options.write();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
