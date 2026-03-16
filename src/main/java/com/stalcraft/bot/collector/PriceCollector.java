package com.stalcraft.bot.collector;

import com.stalcraft.bot.data.PriceDatabase;
import com.stalcraft.bot.models.AuctionItem;
import com.stalcraft.bot.models.Rarity;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.List;

public class PriceCollector {
    private static final Logger logger = LoggerFactory.getLogger(PriceCollector.class);
    private PriceDatabase database;
    private Robot robot;
    private ITesseract tesseract;

    // Координаты скриншота аукциона
    private static final Rectangle AUCTION_RECT = new Rectangle(683, 370, 1875 - 683, 1090 - 370);

    // Кнопки и скролл
    private static final int SCROLL_X = 1492;
    private static final int SCROLL_Y = 733;
    private static final int NEXT_PAGE_X = 1731;
    private static final int NEXT_PAGE_Y = 1025;

    public PriceCollector() throws AWTException {
        this.database = new PriceDatabase();
        this.robot = new Robot();

        // Настройка Tesseract
        this.tesseract = new Tesseract();
        tesseract.setDatapath("D:/Tesseract/tessdata"); // путь к tessdata
        tesseract.setLanguage("rus");
        tesseract.setPageSegMode(11); // горизонтальные строки
        tesseract.setTessVariable("preserve_interword_spaces", "1");
    }

    public void collectPrices() {
        try {
            logger.info("╔════════════════════════════════════╗");
            logger.info("║    РЕЖИМ СБОРА ЦЕН                ║");
            logger.info("╚════════════════════════════════════╝");

            logger.info("📋 Инструкции:");
            logger.info("1. StalCraft должен быть открыт на вкладке аукциона");
            logger.info("2. НЕ трогайте мышь и клавиатуру во время работы");
            logger.info("3. Процесс займёт 10-15 минут");

            Thread.sleep(5000);

            int page = 1;
            boolean hasMore = true;

            while (hasMore) {
                logger.info("🔍 Сканирование страницы {}", page);

                // Делаем скриншот
                BufferedImage screenshot = robot.createScreenCapture(AUCTION_RECT);

                // Считываем текст через OCR
                String ocrResult;
                try {
                    ocrResult = tesseract.doOCR(screenshot);
                } catch (TesseractException e) {
                    logger.error("❌ Ошибка OCR", e);
                    break;
                }

                List<AuctionItem> items = parseAuctionText(ocrResult);

                if (items.isEmpty()) {
                    hasMore = false;
                    break;
                }

                for (AuctionItem item : items) {
                    try {
                        database.updatePrice(item.getName(), item.getEnchantment(), item.getBuyoutPrice(), item.getRarity());
                        logger.info("✓ Найден предмет: {}", item);
                    } catch (Exception e) {
                        logger.error("❌ Ошибка обновления цены для {}: {}", item.getName(), e.getMessage());
                    }
                }

                // Скроллим вниз
                robot.mouseMove(SCROLL_X, SCROLL_Y);
                robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
                robot.mouseMove(SCROLL_X, SCROLL_Y + 150);
                robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
                Thread.sleep(1000); // ждём обновления

                // Проверка: новая страница? (можно добавить условие по изменениям текста)
                page++;
                if (page > 10) hasMore = false; // защита от бесконечного цикла
            }

            logger.info("✅ Сбор цен завершён!");
            logger.info("📊 Данные сохранены в базу: auction_prices.db");

        } catch (InterruptedException e) {
            logger.error("❌ Сбор прерван", e);
            Thread.currentThread().interrupt();
        } finally {
            database.close();
        }
    }

    /**
     * Парсинг текста с аукциона в предметы
     */
    private List<AuctionItem> parseAuctionText(String text) {
        List<AuctionItem> items = new ArrayList<>();
        String[] lines = text.split("\\r?\\n");

        for (String line : lines) {
            try {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Простейший фильтр фиктивных строк
                if (line.contains("Цена выкупа") || line.contains("время")) continue;

                // Простейший парсинг: [Редкость] Название | Ставка: X | Выкуп: Y | Осталось: Z
                String rarityStr = "[Необычный]";
                String name = line.replace(rarityStr, "").split("\\|")[0].trim();
                int buyout = 0; // если не удалось распознать цену, ставим 0
                int remaining = 3600; // по умолчанию
                items.add(new AuctionItem(name, Rarity.UNCOMMON, 1, 1, buyout, remaining));

            } catch (Exception e) {
                logger.warn("Не удалось распарсить строку: {}", line);
            }
        }

        return items;
    }
}