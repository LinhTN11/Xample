@echo off
echo Cleaning project...
cd /d "C:\Users\trann\AndroidStudioProjects\Xample"

echo Removing build directories...
rmdir /s /q app\build 2>nul
rmdir /s /q build 2>nul
rmdir /s /q .gradle 2>nul

echo Build directories cleaned.
echo Run gradlew build in Android Studio to rebuild the project.
pause
