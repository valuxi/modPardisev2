package fr.paradis;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class Hud {
    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        Config c = Config.get();
        int accent = Config.ACCENTS[c.accent];
        List<String> lines = new ArrayList<>();
        if (c.fps) lines.add("FPS : " + mc.getCurrentFps());
        if (c.coords) lines.add("XYZ : " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
        if (c.direction) lines.add("Direction : " + mc.player.getHorizontalFacing().asString());
        if (c.biome) lines.add("Biome : " + mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?"));
        if (c.speed) {
            double dx = mc.player.getX() - mc.player.prevX, dz = mc.player.getZ() - mc.player.prevZ;
            lines.add(String.format("Vitesse : %.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20));
        }
        if (c.ping && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) lines.add("Ping : " + entry.getLatency() + " ms");
        }
        if (c.clock) lines.add("Heure : " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));

        int y = c.hudY;
        for (String line : lines) {
            if (c.hudBackground) {
                ctx.fill(c.hudX, y, c.hudX + mc.textRenderer.getWidth(line) + 10, y + 13, 0x90101828);
                ctx.fill(c.hudX, y, c.hudX + 2, y + 13, accent);
            }
            ctx.drawTextWithShadow(mc.textRenderer, line, c.hudX + 6, y + 3, 0xFFFFFFFF);
            y += 14;
        }
        if (c.armor) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, c.hudX, y);
                ctx.drawItemInSlot(mc.textRenderer, stack, c.hudX, y);
                y += 18;
            }
        }
        if (c.crosshair > 0 && mc.options.getPerspective().isFirstPerson()) {
            int x = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
            if (c.crosshair == 1) ctx.fill(x - 1, cy - 1, x + 1, cy + 1, accent);
            else ctx.drawBorder(x - 6, cy - 6, 12, 12, accent);
        }
    }
}
