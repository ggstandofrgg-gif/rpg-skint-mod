package com.example.rpgstats.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

public class HealthHudOverlay {
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.PLAYER_HEALTH.id(), "rpg_hp_bar",
                (gui, graphics, partialTick, screenWidth, screenHeight) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null || mc.options.hideGui) return;

                    float hp = mc.player.getHealth();
                    float maxHp = mc.player.getMaxHealth();
                    int barWidth = 120;
                    int barHeight = 8;
                    int x = screenWidth / 2 - barWidth / 2;
                    int y = screenHeight - 54;

                    RenderSystem.enableBlend();
                    graphics.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0xCC14110F);
                    int fill = (int) (barWidth * Math.max(0f, Math.min(1f, hp / maxHp)));
                    graphics.fill(x, y, x + fill, y + barHeight, 0xFFB83227);

                    String text = String.format("%.1f / %.1f", hp, maxHp);
                    graphics.drawCenteredString(mc.font, text, screenWidth / 2, y - 10, 0xF5EBD6);
                });
    }
}
