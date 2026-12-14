package com.example;

public final class EspConfig {
    private EspConfig() {}

    public static volatile boolean enabled = false;

    public static final int[] RANGES = {64, 128, 256, 500, 1000};
    public static int rangeIndex = 4;

    public static final float[] OPACITIES = {0.20f, 0.35f, 0.50f, 0.70f};
    public static int opacityIndex = 1;

    public static final String[] COLOR_NAMES = {
            "Красный", "Оранжевый", "Жёлтый", "Зелёный",
            "Бирюзовый", "Синий", "Фиолетовый", "Розовый", "Белый"
    };
    public static final float[][] COLORS = {
            {1.0f, 0.2f, 0.2f}, {1.0f, 0.6f, 0.1f}, {1.0f, 0.95f, 0.2f},
            {0.2f, 0.9f, 0.3f}, {0.1f, 0.9f, 0.9f}, {0.2f, 0.4f, 1.0f},
            {0.7f, 0.2f, 1.0f}, {1.0f, 0.4f, 0.8f}, {1.0f, 1.0f, 1.0f}
    };

    // Индексы цветов: сундук, ловушка, эндер-сундук, шалкер, бочка
    public static final String[] TYPE_NAMES = {"Сундук", "Сундук-ловушка", "Эндер-сундук", "Шалкер", "Бочка"};
    public static final int[] typeColor = {1, 0, 4, 6, 2};
    public static final boolean[] typeEnabled = {true, true, true, true, true};
}
