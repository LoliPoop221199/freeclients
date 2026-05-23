@echo off
set "PROJECT_DIR=C:\Users\Acer\Downloads\AutoToolClient-main (2)\AutoToolClient-main"

mkdir "%PROJECT_DIR%\out" 2>nul

echo Compiling Java sources...
javac -encoding UTF-8 -g -source 1.8 -target 1.8 -cp "%PROJECT_DIR%\libs\*" -d "%PROJECT_DIR%\out" -sourcepath "%PROJECT_DIR%\main\java" "%PROJECT_DIR%\main\java\Start.java"

echo Running AutoTool Client...
java -Xmx2G -Djava.library.path="%PROJECT_DIR%\nat\natives" -cp "%PROJECT_DIR%\out;%PROJECT_DIR%\libs\*" Start
pause