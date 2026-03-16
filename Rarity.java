package com.stalcraft.bot.models;

public enum Rarity {
    COMMON("Обычный", 0xFFFFFF, 0),           // Белый
    UNCOMMON("Необычный", 0x00FF00, 1),       // Зелёный
    RARE("Р��дкий", 0x0000FF, 2),              // Синий
    EPIC("Эпический", 0xFF69B4, 3),           // Розовый
    LEGENDARY("Легендарный", 0xFF0000, 4),    // Красный
    EXOTIC("Особый", 0xFFFF00, 5);            // Жёлтый
    
    public final String name_ru;
    public final int hexColor;
    public final int priority;
    
    Rarity(String name_ru, int hexColor, int priority) {
        this.name_ru = name_ru;
        this.hexColor = hexColor;
        this.priority = priority;
    }
    
    public static Rarity fromHexColor(int rgb) {
        // Упрощённое определение по цвету (с допусками)
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        
        // Жёлтый (FF, FF, 00)
        if (r > 200 && g > 200 && b < 50) return EXOTIC;
        // Красный (FF, 00, 00)
        if (r > 200 && g < 50 && b < 50) return LEGENDARY;
        // Розовый (FF, 69, B4)
        if (r > 200 && g > 50 && b > 100) return EPIC;
        // Синий (00, 00, FF)
        if (r < 50 && g < 50 && b > 200) return RARE;
        // Зелёный (00, FF, 00)
        if (r < 50 && g > 200 && b < 50) return UNCOMMON;
        // Белый
        return COMMON;
    }
}