package com.stalcraft.bot;

import com.stalcraft.bot.collector.PriceCollector;
import com.stalcraft.bot.auction.AuctionMonitor;
import com.stalcraft.bot.config.BotConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StalCraftBot {
    private static final Logger logger = LoggerFactory.getLogger(StalCraftBot.class);
    
    public static void main(String[] args) {
        try {
            logger.info("╔════════════════════════════════════╗");
            logger.info("║  StalCraft Auction Bot v1.0.0      ║");
            logger.info("║  Разработчик: JackieAG            ║");
            logger.info("╚════════════════════════════════════╝");
            
            BotConfig config = new BotConfig();
            config.load();
            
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
                printUsage();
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
        return "monitoring";  // По умолчанию
    }
    
    private static void printUsage() {
        System.out.println("\n📖 Использование:");
        System.out.println("  java -cp target/BotSK.jar com.stalcraft.bot.StalCraftBot --mode=collector");
        System.out.println("  java -cp target/BotSK.jar com.stalcraft.bot.StalCraftBot --mode=monitoring\n");
    }
}