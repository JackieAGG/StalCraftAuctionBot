package com.stalcraft.bot;

import com.stalcraft.bot.collector.PriceCollector;
import com.stalcraft.bot.auction.AuctionMonitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StalCraftBot {
    private static final Logger logger = LoggerFactory.getLogger(StalCraftBot.class);
    
    public static void main(String[] args) {
        try {
            logger.info("╔═══════════════════════════════════  ╗");
            logger.info("║  StalCraft Auction Bot v1.0.0      ║");
            logger.info("║  Разработчик: JackieAG            ║");
            logger.info("╚════════════════════════════════════╝");
            
            String mode = getMode(args);
            logger.info("🚀 Режим работы: {}", mode);
            
            if ("collector".equalsIgnoreCase(mode)) {
                logger.info("📊 Запускаю режим СБОРА ЦЕН...");
                PriceCollector collector = new PriceCollector();
                collector.collectPrices();
            } else if ("monitoring".equalsIgnoreCase(mode)) {
                logger.info("🎯 Запускаю режим МОНИТОРИНГА...");
                AuctionMonitor monitor = new AuctionMonitor();
                monitor.startMonitoring();
            } else {
                logger.error("❌ Неизвестный режим: {}", mode);
            }
            
        } catch (Exception e) {
            logger.error("💥 Критическая ошибка!", e);
            System.exit(1);
        }
    }
    
    private static String getMode(String[] args) {
        for (String arg : args) {
            if (arg.startsWith("--mode=")) {
                return arg.substring(7);
            }
        }
        return "monitoring";
    }
}