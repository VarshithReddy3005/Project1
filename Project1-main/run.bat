@echo off
cd /d "%~dp0"
if not exist "out\com\ecommerce\ui\LoginFrame.class" (
    echo Compiling NEXUS LUXE...
    powershell -NoProfile -Command "New-Item -ItemType Directory -Force -Path 'out' | Out-Null; Copy-Item -Path 'src\main\resources\*' -Destination 'out' -Recurse -Force; $files = Get-ChildItem -Path 'src\main\java' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }; javac -encoding UTF-8 -cp 'out;lib\*' -d 'out' $files"
)
java -cp "out;lib\*" com.ecommerce.ui.LoginFrame
