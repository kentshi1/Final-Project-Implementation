@echo off
setlocal
cd /d "%~dp0"

if exist build\customlang rmdir /s /q build\customlang
if exist build\runner rmdir /s /q build\runner
mkdir build\customlang
mkdir build\runner

javac -source 17 -target 17 -encoding UTF-8 -cp Mars.jar -d build\customlang mars\mips\instructions\customlangs\UndertaleAssembly.java
if errorlevel 1 exit /b 1
jar cf mars\mips\instructions\customlangs\UndertaleAssembly.jar -C build\customlang .
if errorlevel 1 exit /b 1

javac -source 17 -target 17 -encoding UTF-8 -cp Mars.jar -d build\runner UndertaleRun.java
if errorlevel 1 exit /b 1
echo Built UndertaleAssembly.jar and UndertaleRun.class.
endlocal
