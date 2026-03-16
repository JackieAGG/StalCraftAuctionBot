public class RarityConfig {
    public enum Rarity {
        COMMON("Обычный", "FFFFFF", 0),           // Белый
        UNCOMMON("Необычный", "00FF00", 1),       // Зелёный
        RARE("Редкий", "0000FF", 2),              // Синий
        EPIC("Эпический", "FF69B4", 3),           // Розовый
        LEGENDARY("Легендарный", "FF0000", 4),    // Красный
        EXOTIC("Особый", "FFFF00", 5);            // Жёлтый
        
        public final String ru;
        public final String hexColor;
        public final int priority;
        
        Rarity(String ru, String hexColor, int priority) {
            this.ru = ru;
            this.hexColor = hexColor;
            this.priority = priority;
        }
    }
    
    // Фильтры для бота
    private static final Set<Rarity> TRACKED_RARITIES = Set.of(
        Rarity.RARE,        // Синий
        Rarity.EPIC,        // Розовый
        Rarity.LEGENDARY,   // Красный
        Rarity.EXOTIC       // Жёлтый
        // Исключаем COMMON и UNCOMMON (белый и зелёный)
    );
}