package com.stalcraft.bot.auction;

import com.stalcraft.bot.data.PriceDatabase;
import com.stalcraft.bot.models.AuctionItem;
import com.stalcraft.bot.models.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class AuctionMonitor {
    private static final Logger logger = LoggerFactory.getLogger(AuctionMonitor.class);
    private PriceDatabase priceDb;
    private ScheduledExecutorService executor;
    
    public AuctionMonitor() {
        this.priceDb = new PriceDatabase();
        this.executor = Executors.newScheduledThreadPool(4);
    }
    
    public void startMonitoring() {
        logger.info("╔════════════════════════════════════╗");
        logger.info("║    РЕЖИМ МОНИТОРИНГА               ║");
        logger.info("╚═════��══════════════════════════════╝");
        
        logger.info("\n🎯 Инструкции:");
        logger.info("1. StalCraft должен быть открыт на окне аукциона");
        logger.info("2. Бот будет обновлять интерфейс каждые 3 секунды");
        logger.info("3. При нахождении выгодного предмета, бот сделает ставку");
        logger.info("4. Нажмите Ctrl+C для остановки\n");
        
        logger.info("⏳ Начало мониторинга через 3 секунды...");
        
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        executor.scheduleAtFixedRate(() -> {
            try {
                // Симуляция сканирования
                logger.info("🔄 Обновление интерфейса...");
                
                // Пример: ищем выгодный предмет
                AuctionItem item = new AuctionItem(
                    "Куриный бог",
                    Rarity.LEGENDARY,
                    5,
                    7500000,
                    8500000,
                    120000  // 2 минуты
                );
                
                double avgPrice = priceDb.getAveragePrice(item.getName(), item.getEnchantment());
                if (avgPrice > 0) {
                    double discountPercent = (double) item.getCurrentBidPrice() / avgPrice;
                    
                    logger.info("📊 {} | Ставка: {} | Средняя: {} | {}%",
                        item.getDisplayName(),
                        item.getCurrentBidPrice(),
                        (int) avgPrice,
                        (int) (discountPercent * 100)
                    );
                    
                    if (discountPercent < 0.70 && item.getTimeLeftMs() < 5 * 60 * 1000) {
                        logger.info("💰 ВЫГОДНЫЙ ПРЕДМЕТ! Готовлю ставку...");
                    }
                }
                
            } catch (Exception e) {
                logger.error("❌ Ошибка мониторинга", e);
            }
        }, 0, 3, TimeUnit.SECONDS);
        
        // Бесконечный цикл
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            logger.info("⛔ Мониторинг остановлен");
            executor.shutdown();
        }
    }
}