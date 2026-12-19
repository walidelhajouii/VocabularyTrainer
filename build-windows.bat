@echo off
rem ============================================================
rem  Builds VocabularyTrainer.exe (with its own Java inside).
rem  Double-click this file, or run:  build-windows.bat
rem  Result: dist\VocabularyTrainer\VocabularyTrainer.exe
rem          dist\VocabularyTrainer-windows.zip  (to share)
rem ============================================================
setlocal
cd /d "%~dp0"
echo.
echo   Building Vocabulary Trainer for Windows...
echo.

where java >nul 2>nul
if errorlevel 1 (
    echo   Java 21 is not installed. Install it with this command:
    echo.
    echo       winget install EclipseAdoptium.Temurin.21.JDK
    echo.
    echo   Then close this window, open a new one and try again.
    goto :fail
)

set "JPACKAGE=jpackage"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\jpackage.exe" set "JPACKAGE=%JAVA_HOME%\bin\jpackage.exe"

echo   [1/3] Compiling and testing (the first time downloads libraries, about 1-2 minutes)...
call mvnw.cmd -B -q clean package
if errorlevel 1 goto :fail

echo   [2/3] Packaging the app with its own Java...
if exist dist rmdir /s /q dist
"%JPACKAGE%" --type app-image --name VocabularyTrainer --app-version 1.0.0 ^
  --vendor "Vocabulary Trainer" --description "Learn vocabulary with flashcards" ^
  --input target\app --main-jar vocabulary-trainer.jar --main-class app.vocab.Launcher ^
  --icon packaging\icon.ico ^
  --add-modules java.base,java.desktop,java.logging,java.xml,jdk.unsupported ^
  --jlink-options "--strip-debug --no-header-files --no-man-pages --compress=zip-6" ^
  --java-options "-Dfile.encoding=UTF-8" ^
  --dest dist
if errorlevel 1 goto :fail

echo   [3/3] Making a zip to share...
powershell -NoProfile -Command "Compress-Archive -Path 'dist\VocabularyTrainer' -DestinationPath 'dist\VocabularyTrainer-windows.zip' -Force"
if errorlevel 1 goto :fail

echo.
echo   Done!
echo     App:  dist\VocabularyTrainer\VocabularyTrainer.exe
echo     Zip:  dist\VocabularyTrainer-windows.zip
echo.
if /i not "%~1"=="nopause" pause
exit /b 0

:fail
echo.
echo   The build stopped. See the messages above.
if /i not "%~1"=="nopause" pause
exit /b 1
