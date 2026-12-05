@echo off

call mvn -q compile
if errorlevel 1 exit /b %errorlevel%

set /p DEPENDENCIES=<target\classpath.txt

java -cp "target\classes;%DEPENDENCIES%" aoc2026.Calendar %*
