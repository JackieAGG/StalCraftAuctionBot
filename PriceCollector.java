package com.stalcraft.bot.collector;

import com.stalcraft.bot.data.PriceDatabase;
import com.stalcraft.bot.models.AuctionItem;
import com.stalcraft.bot.models.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PriceCollector {
    private static final Logger logger = LoggerFactory.getLogger(PriceCollector.class);
    private PriceDatabase database;
    
    public PriceCollector() {
        this.database = new PriceDatabase();
    }
    
    public void collectPrices() {
        logger.info("╔════════════════════════════════════╗");
        logger.info("║    РЕЖИМ СБОРА ЦЕН                ║");
        logger.info("╚════════════════════════════════════╝");
        
        logger.info("\n📋 Инструкции:");
        logger.info("1. Убедитесь, что StalCraft открыт и находится в окне аукциона");
        logger.info("2. НЕ трогайте мышь и клавиатуру во время работы");
        logger.info("3. Бот автоматически будет кликать на фильтры и переключать страницы");
        logger.info("4. Процесс займёт 10-15 минут\n");
        
        logger.info("⏳ Начало сбора через 5 секунд...");
        
        try {
            Thread.sleep(5000);
            
            // Здесь будет логика сбора цен
            logger.info("🔍 Начинаю сканирование...");
            
            // Пример: создаём тестовый предмет
            AuctionItem testItem = new AuctionItem(
                "Симистор",
                Rarity.UNCOMMON,
                0,
                1,
                25000,
                3600000
            );
            
            logger.info("✓ Найден предмет: {}", testItem);
            database.updatePrice(testItem.getName(), testItem.getEnchantment(), 
                                testItem.getBuyoutPrice(), testItem.getRarity());
            
            logger.info("\n✅ Сбор цен завершён!");
            logger.info("📊 Данные сохранены в базу: auction_prices.db");
            
        } catch (InterruptedException e) {
            logger.error("❌ Сбор прерван", e);
            Thread.currentThread().interrupt();
        } finally {
            database.close();
        }
    }
}