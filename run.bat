@echo off
rem Compiles and starts the Linked List Visualizer (Windows). Needs JDK 17 or newer.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac --release 17 -d out -sourcepath src src\linkedlistviz\App.java
if errorlevel 1 goto failed
java -cp out linkedlistviz.App
goto :eof

:failed
echo.
echo Compilation failed. Check that JDK 17 or newer is installed and that "javac -version" works.
pause
