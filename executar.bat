@echo off
if not exist out mkdir out
javac -encoding UTF-8 -d out src\br\ufrn\imd\reuso\*.java
if errorlevel 1 exit /b 1
java -cp out br.ufrn.imd.reuso.Main %*
