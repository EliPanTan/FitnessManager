@echo off
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven не е инсталиран. Инсталирайте Maven и Java JDK 17 или по-нова версия.
  pause
  exit /b 1
)
call mvn clean package
if errorlevel 1 (
  echo Компилацията е неуспешна.
  pause
  exit /b 1
)
java -jar target\fitness-manager-1.0.0.jar
pause
