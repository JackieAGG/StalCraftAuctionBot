public class BidStrategy {
    private PriceDatabase priceDb;
    private static final double DISCOUNT_THRESHOLD = 0.70;  // 70% от средней — выгодная цена
    
    public boolean shouldBid(AuctionItem item) {
        double avgPrice = priceDb.getAveragePrice(item.getName(), item.getEnchantment());
        
        if (avgPrice <= 0) return false;  // Нет данных о цене
        
        double discountPercent = (double) item.getCurrentBidPrice() / avgPrice;
        
        logger.info("📊 {} | Текущая ставка: {} | Средняя: {} | {}%",
            item.getName(),
            item.getCurrentBidPrice(),
            (int) avgPrice,
            (int) (discountPercent * 100)
        );
        
        // Ставим, если цена ниже 70% от средней И осталось < 5 минут
        return discountPercent < DISCOUNT_THRESHOLD && 
               item.getTimeLeftMs() < 5 * 60 * 1000;
    }
    
    public int calculateBidAmount(AuctionItem item) {
        // Простая стратегия: ставим ещё +10% от текущей
        return (int) (item.getCurrentBidPrice() * 1.10);
    }
}