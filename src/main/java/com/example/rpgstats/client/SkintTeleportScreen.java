package com.example.rpgstats.client;

import com.example.rpgstats.network.ModNetwork;
import com.example.rpgstats.network.TeleportToSkintPacket;
import com.example.rpgstats.skint.SkintEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.*;

public class SkintTeleportScreen extends Screen {
    private final List<SkintEntry> allEntries;
    private final List<String> regions;
    private int selectedRegionIndex = 0;
    private SkintEntry selectedEntry = null;

    public SkintTeleportScreen(List<SkintEntry> entries) {
        super(Component.literal("Путеводный скинт"));
        this.allEntries = entries;

        LinkedHashSet<String> regionSet = new LinkedHashSet<>();
        for (SkintEntry e : entries) {
            regionSet.add(e.region());
        }
        if (regionSet.isEmpty()) {
            regionSet.add("Заброшенная долина");
        }
        this.regions = new ArrayList<>(regionSet);
        refreshSelection();
    }

    private void refreshSelection() {
        String currentRegion = regions.get(selectedRegionIndex);
        List<SkintEntry> inRegion = getEntriesForRegion(currentRegion);
        selectedEntry = inRegion.isEmpty() ? null : inRegion.get(0);
        rebuildWidgets();
    }

    private List<SkintEntry> getEntriesForRegion(String region) {
        List<SkintEntry> list = new ArrayList<>();
        for (SkintEntry e : allEntries) {
            if (e.region().equals(region)) {
                list.add(e);
            }
        }
        return list;
    }

    @Override
    protected void init() {
        int panelW = Math.min(420, this.width - 40);
        int panelH = Math.min(220, this.height - 60);
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2 + 10;

        // Вкладки регионов сверху
        int tabX = x + panelW / 2 - (regions.size() * 64) / 2;
        for (int i = 0; i < regions.size(); i++) {
            final int idx = i;
            addRenderableWidget(Button.builder(Component.literal(regions.get(i)), b -> {
                selectedRegionIndex = idx;
                refreshSelection();
            }).bounds(tabX + i * 124, y - 22, 120, 18).build());
        }

        // Список точек слева
        List<SkintEntry> inRegion = getEntriesForRegion(regions.get(selectedRegionIndex));
        int listY = y + 20;
        for (SkintEntry entry : inRegion) {
            addRenderableWidget(Button.builder(Component.literal(entry.pointName()), b -> {
                selectedEntry = entry;
            }).bounds(x + 18, listY, 175, 20).build());
            listY += 24;
        }

        // Кнопка «Измерение сновидений»
        addRenderableWidget(Button.builder(Component.translatable("gui.rpgstats.skint.dream_dimension"), b -> {
            ModNetwork.CHANNEL.sendToServer(TeleportToSkintPacket.toDreamDimension());
            this.onClose();
        }).bounds(x + 18, y + panelH - 56, 175, 20).build());

        // Кнопка «Переместиться»
        addRenderableWidget(Button.builder(Component.translatable("gui.rpgstats.skint.teleport"), b -> {
            if (selectedEntry != null) {
                ModNetwork.CHANNEL.sendToServer(TeleportToSkintPacket.toSkint(selectedEntry));
                this.onClose();
            }
        }).bounds(x + panelW / 2 - 80, y + panelH - 28, 160, 22).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int panelW = Math.min(420, this.width - 40);
        int panelH = Math.min(220, this.height - 60);
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2 + 10;

        // Тёмная рамка в стиле скриншота
        graphics.fill(x - 2, y - 2, x + panelW + 2, y + panelH + 2, 0xFFD4AF6A);
        graphics.fill(x, y, x + panelW, y + panelH, 0xEE181512);

        // Правый блок предпросмотра/координат
        int prevX = x + 208;
        int prevY = y + 20;
        int prevW = panelW - 226;
        int prevH = panelH - 86;
        graphics.fill(prevX - 1, prevY - 1, prevX + prevW + 1, prevY + prevH + 1, 0xFF7B6644);
        graphics.fill(prevX, prevY, prevX + prevW, prevY + prevH, 0xFF241F1B);

        if (selectedEntry != null) {
            graphics.drawCenteredString(this.font, selectedEntry.pointName(), prevX + prevW / 2, prevY + 18, 0xF5EBD6);
            graphics.drawCenteredString(this.font, selectedEntry.dimensionId(), prevX + prevW / 2, prevY + 42, 0xB8A98A);
            String coords = String.format("%d, %d, %d", selectedEntry.x(), selectedEntry.y(), selectedEntry.z());
            graphics.drawCenteredString(this.font, coords, prevX + prevW / 2, prevY + 62, 0xE6C77A);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
