@echo off
rem Compiles and runs the randomized correctness tests (Windows).
cd /d "%~dp0"
if exist out-test rmdir /s /q out-test
mkdir out-test
javac --release 17 -d out-test -sourcepath src;test test\linkedlistviz\model\ListTests.java
if errorlevel 1 goto failed
java -cp out-test linkedlistviz.model.ListTests %*
pause
goto :eof

:failed
echo Compilation failed. Check that JDK 17 or newer is installed.
pause
