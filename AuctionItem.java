package com.stalcraft.bot.models;

public class AuctionItem {
    private String name;
    private Rarity rarity;
    private int enchantment;
    private long currentBidPrice;
    private long buyoutPrice;
    private long timeLeftMs;
    
    public AuctionItem(String name, Rarity rarity, int enchantment,
                      long currentBidPrice, long buyoutPrice, long timeLeftMs) {
        this.name = name;
        this.rarity = rarity;
        this.enchantment = enchantment;
        this.currentBidPrice = currentBidPrice;
        this.buyoutPrice = buyoutPrice;
        this.timeLeftMs = timeLeftMs;
    }
    
    // Getters
    public String getName() { return name; }
    public Rarity getRarity() { return rarity; }
    public int getEnchantment() { return enchantment; }
    public long getCurrentBidPrice() { return currentBidPrice; }
    public long getBuyoutPrice() { return buyoutPrice; }
    public long getTimeLeftMs() { return timeLeftMs; }
    
    public String getDisplayName() {
        if (enchantment > 0) {
            return String.format("%s | +%d", name, enchantment);
        }
        return name;
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s | Ставка: %d | Выкуп: %d | Осталось: %ds",
            rarity.name_ru, getDisplayName(), currentBidPrice, buyoutPrice, timeLeftMs / 1000);
    }
}