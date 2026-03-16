package com.stalcraft.bot.models;

public enum Rarity {
    COMMON("Обычный", 0xFFFFFF, 0),
    UNCOMMON("Необычный", 0x00FF00, 1),
    RARE("Редкий", 0x0000FF, 2),
    EPIC("Эпический", 0xFF69B4, 3),
    LEGENDARY("Легендарный", 0xFF0000, 4),
    EXOTIC("Особый", 0xFFFF00, 5);
    
    public final String name_ru;
    public final int hexColor;
    public final int priority;
    
    Rarity(String name_ru, int hexColor, int priority) {
        this.name_ru = name_ru;
        this.hexColor = hexColor;
        this.priority = priority;
    }
}