@echo off
setlocal EnableDelayedExpansion

set "PROJECT_DIR=%~dp0"

set "CLASSPATH=%PROJECT_DIR%main\java"

for %%f in ("%PROJECT_DIR%libs\*.jar") do (
    set "CLASSPATH=!CLASSPATH!;%%f"
)

echo %CLASSPATH%
pause