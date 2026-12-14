package com.example;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EspScreen extends Screen {
    private static final int W = 220;
    private static final int H = 20;
    private static final int GAP = 4;

    public EspScreen() {
        super(Component.literal("BlockESP"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - W / 2;
        int y = 20;

        // Заголовок (неактивная кнопка)
        Button title = Button.builder(Component.literal("§l BlockESP — настройки"), b -> {})
                .pos(x, y).size(W, H).build();
        title.active = false;
        this.addRenderableWidget(title);
        y += H + GAP * 2;

        // ВКЛ / ВЫКЛ
        this.addRenderableWidget(Button.builder(onOff(), b -> {
            EspConfig.enabled = !EspConfig.enabled;
            b.setMessage(onOff());
        }).pos(x, y).size(W, H).build());
        y += H + GAP;

        // Дальность
        this.addRenderableWidget(Button.builder(rangeText(), b -> {
            EspConfig.rangeIndex = (EspConfig.rangeIndex + 1) % EspConfig.RANGES.length;
            b.setMessage(rangeText());
        }).pos(x, y).size(W, H).build());
        y += H + GAP;

        // Прозрачность
        this.addRenderableWidget(Button.builder(opacityText(), b -> {
            EspConfig.opacityIndex = (EspConfig.opacityIndex + 1) % EspConfig.OPACITIES.length;
            b.setMessage(opacityText());
        }).pos(x, y).size(W, H).build());
        y += H + GAP * 2;

        // Для каждого типа: слева вкл/выкл, справа цвет
        for (int i = 0; i < EspConfig.TYPE_NAMES.length; i++) {
            final int type = i;
            int half = (W - GAP) / 2;

            this.addRenderableWidget(Button.builder(typeText(type), b -> {
                EspConfig.typeEnabled[type] = !EspConfig.typeEnabled[type];
                b.setMessage(typeText(type));
            }).pos(x, y).size(half, H).build());

            this.addRenderableWidget(Button.builder(colorText(type), b -> {
                EspConfig.typeColor[type] = (EspConfig.typeColor[type] + 1) % EspConfig.COLORS.length;
                b.setMessage(colorText(type));
            }).pos(x + half + GAP, y).size(half, H).build());

            y += H + GAP;
        }

        y += GAP;
        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> this.onClose())
                .pos(x, y).size(W, H).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        this.renderBackground(g, mouseX, mouseY, delta);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static Component onOff() {
        return Component.literal("BlockESP: " + (EspConfig.enabled ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private static Component rangeText() {
        return Component.literal("Дальность: " + EspConfig.RANGES[EspConfig.rangeIndex] + " бл.");
    }

    private static Component opacityText() {
        return Component.literal("Прозрачность: " + Math.round(EspConfig.OPACITIES[EspConfig.opacityIndex] * 100) + "%");
    }

    private static Component typeText(int t) {
        return Component.literal(EspConfig.TYPE_NAMES[t] + ": " + (EspConfig.typeEnabled[t] ? "§aда" : "§cнет"));
    }

    private static Component colorText(int t) {
        return Component.literal("Цвет: " + EspConfig.COLOR_NAMES[EspConfig.typeColor[t]]);
    }
}
