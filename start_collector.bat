@echo off
chcp 65001 > nul
echo 🎮 Запуск режима сборки цен...
java -cp target\BotSK-1.0.0.jar com.stalcraft.bot.StalCraftBot --mode=collector
pause