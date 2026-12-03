@echo off
REM Builds CrowdFund.jar. Run this from the project folder:  build.bat

if exist out rmdir /s /q out
dir /s /b src\*.java > sources.txt
javac -cp "lib/*" -d out @sources.txt
jar cfm CrowdFund.jar manifest.mf -C out .
del sources.txt

echo Built CrowdFund.jar
echo Run it with:  java -jar CrowdFund.jar
