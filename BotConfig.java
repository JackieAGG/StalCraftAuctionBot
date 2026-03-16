package com.stalcraft.bot.config;

import org.yaml.snakeyaml.Yaml;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.*;

public class BotConfig {
    private static final Logger logger = LoggerFactory.getLogger(BotConfig.class);
    private static BotConfig instance;
    private Map<String, Object> config;
    
    public static BotConfig getInstance() {
        if (instance == null) {
            instance = new BotConfig();
            instance.load();
        }
        return instance;
    }
    
    public void load() {
        try {
            InputStream input = getClass().getClassLoader().getResourceAsStream("config.yml");
            if (input == null) {
                logger.warn("��️ config.yml не найден, используются значения по умолчанию");
                config = getDefaultConfig();
                return;
            }
            
            Yaml yaml = new Yaml();
            config = yaml.load(input);
            logger.info("✅ Конфигурация загружена");
        } catch (Exception e) {
            logger.error("❌ Ошибка при загрузке конфигурации", e);
            config = getDefaultConfig();
        }
    }
    
    public String getString(String key, String defaultValue) {
        return config.getOrDefault(key, defaultValue).toString();
    }
    
    public int getInt(String key, int defaultValue) {
        Object val = config.get(key);
        return val != null ? Integer.parseInt(val.toString()) : defaultValue;
    }
    
    public double getDouble(String key, double defaultValue) {
        Object val = config.get(key);
        return val != null ? Double.parseDouble(val.toString()) : defaultValue;
    }
    
    public boolean getBoolean(String key, boolean defaultValue) {
        Object val = config.get(key);
        return val != null ? Boolean.parseBoolean(val.toString()) : defaultValue;
    }
    
    private Map<String, Object> getDefaultConfig() {
        Map<String, Object> defaults = new HashMap<>();
        defaults.put("mode", "monitoring");
        defaults.put("discount_threshold", 0.70);
        defaults.put("time_threshold_minutes", 5);
        defaults.put("refresh_interval_ms", 3000);
        defaults.put("database_path", "./auction_prices.db");
        return defaults;
    }
}