@echo off
title Pet Server Backend
echo Starting Pet Server Backend...
echo.
echo Java: D:\.jdks\ms-17.0.18\bin\java.exe
echo JAR:  D:\bishe\pet-server\target\pet-server-1.0.0-SNAPSHOT.jar
echo Port: 8080
echo.
echo Press Ctrl+C to stop the server.
echo ========================================
"D:\.jdks\ms-17.0.18\bin\java.exe" -jar "D:\bishe\pet-server\target\pet-server-1.0.0-SNAPSHOT.jar"
pause
