package com.example.rpgstats.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

public class PurgeBannerOverlay {
    private static long showUntilMs = 0L;
    private static String bannerText = "ПУТЕВОДНЫЙ СКИНТ ОЧИЩЕН";

    public static void triggerBanner(String text, int durationMs) {
        bannerText = text;
        showUntilMs = System.currentTimeMillis() + durationMs;
    }

    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.TITLE_TEXT.id(), "skint_purge_banner",
                (gui, graphics, partialTick, screenWidth, screenHeight) -> {
                    long now = System.currentTimeMillis();
                    if (now > showUntilMs) return;

                    Minecraft mc = Minecraft.getInstance();
                    float remaining = (showUntilMs - now) / 1000.0f;
                    float alpha = Math.min(1.0f, remaining);
                    int a = Math.max(10, Math.min(255, (int) (alpha * 255)));

                    RenderSystem.enableBlend();
                    int y = screenHeight / 2 - 28;
                    graphics.fill(0, y - 6, screenWidth, y + 22, (Math.min(140, a / 2) << 24));

                    var pose = graphics.pose();
                    pose.pushPose();
                    pose.translate(screenWidth / 2.0f, y, 0);
                    pose.scale(1.65f, 1.65f, 1.0f);
                    graphics.drawCenteredString(mc.font, bannerText, 0, 0, (a << 24) | 0xF5DF9A);
                    pose.popPose();
                });
    }
}
