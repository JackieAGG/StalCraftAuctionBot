package com.stalcraft.bot.data;

import com.stalcraft.bot.models.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class PriceDatabase {
    private static final Logger logger = LoggerFactory.getLogger(PriceDatabase.class);
    private static final String DB_PATH = "auction_prices.db";
    private Connection connection;
    
    public PriceDatabase() {
        initializeDatabase();
    }
    
    private void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
            
            String sql = """
                CREATE TABLE IF NOT EXISTS item_prices (
                    id INTEGER PRIMARY KEY,
                    item_name TEXT NOT NULL,
                    enchantment INTEGER DEFAULT 0,
                    rarity TEXT NOT NULL,
                    avg_buyout_price REAL NOT NULL,
                    min_buyout_price REAL,
                    max_buyout_price REAL,
                    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    sample_count INTEGER DEFAULT 0,
                    UNIQUE(item_name, enchantment)
                )
                """;
            connection.createStatement().execute(sql);
            logger.info("✅ База данных инициализирована: {}", DB_PATH);
        } catch (Exception e) {
            logger.error("❌ Ошибка инициализации БД", e);
        }
    }
    
    public double getAveragePrice(String itemName, int enchantment) {
        try {
            String sql = "SELECT avg_buyout_price FROM item_prices WHERE item_name = ? AND enchantment = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, itemName);
            ps.setInt(2, enchantment);
            ResultSet rs = ps.executeQuery();
            
            return rs.next() ? rs.getDouble("avg_buyout_price") : -1;
        } catch (Exception e) {
            logger.error("❌ Ошибка запроса цены", e);
            return -1;
        }
    }
    
    public void updatePrice(String itemName, int enchantment, long buyoutPrice, Rarity rarity) {
        try {
            String checkSql = "SELECT sample_count, avg_buyout_price FROM item_prices WHERE item_name = ? AND enchantment = ?";
            PreparedStatement checkPs = connection.prepareStatement(checkSql);
            checkPs.setString(1, itemName);
            checkPs.setInt(2, enchantment);
            ResultSet rs = checkPs.executeQuery();
            
            if (rs.next()) {
                int sampleCount = rs.getInt("sample_count");
                double oldAvg = rs.getDouble("avg_buyout_price");
                double newAvg = (oldAvg * sampleCount + buyoutPrice) / (sampleCount + 1);
                
                String updateSql = """
                    UPDATE item_prices SET
                        avg_buyout_price = ?,
                        sample_count = sample_count + 1,
                        last_updated = CURRENT_TIMESTAMP
                    WHERE item_name = ? AND enchantment = ?
                    """;
                PreparedStatement updatePs = connection.prepareStatement(updateSql);
                updatePs.setDouble(1, newAvg);
                updatePs.setString(2, itemName);
                updatePs.setInt(3, enchantment);
                updatePs.executeUpdate();
            } else {
                String insertSql = """
                    INSERT INTO item_prices (item_name, enchantment, rarity, avg_buyout_price, sample_count)
                    VALUES (?, ?, ?, ?, 1)
                    """;
                PreparedStatement insertPs = connection.prepareStatement(insertSql);
                insertPs.setString(1, itemName);
                insertPs.setInt(2, enchantment);
                insertPs.setString(3, rarity.name());
                insertPs.setLong(4, buyoutPrice);
                insertPs.executeUpdate();
            }
        } catch (Exception e) {
            logger.error("❌ Ошибка обновления цены", e);
        }
    }
    
    public void close() {
        try {
            if (connection != null) connection.close();
        } catch (SQLException e) {
            logger.error("Ошибка закрытия БД", e);
        }
    }
}