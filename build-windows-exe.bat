@echo off
setlocal
cd /d "%~dp0"

where mvn >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven tidak ditemukan di PATH.
    echo Install Maven, lalu jalankan ulang script ini.
    exit /b 1
)

where jpackage >nul 2>&1
if errorlevel 1 (
    echo ERROR: jpackage tidak ditemukan di PATH.
    echo Script ini membutuhkan JDK 25 atau lebih baru, bukan hanya JRE.
    exit /b 1
)

for /f "tokens=1" %%V in ('jpackage --version') do set JPACKAGE_VERSION=%%V
for /f "tokens=1 delims=." %%V in ("%JPACKAGE_VERSION%") do set JDK_MAJOR=%%V
if not defined JDK_MAJOR set JDK_MAJOR=0
if %JDK_MAJOR% LSS 25 (
    echo ERROR: JDK 25 atau lebih baru diperlukan. Versi jpackage: %JPACKAGE_VERSION%
    exit /b 1
)

echo Building application and copying runtime dependencies...
mvn -B -DskipTests clean package org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/app-input/lib
if errorlevel 1 (
    echo ERROR: Build Maven gagal.
    exit /b 1
)

copy /Y "target\SIMKlinikGigi-1.0-SNAPSHOT.jar" "target\app-input\SIMKlinikGigi-1.0-SNAPSHOT.jar" >nul
if errorlevel 1 (
    echo ERROR: JAR hasil build tidak ditemukan.
    exit /b 1
)

if not exist "dist\installer" mkdir "dist\installer"

echo Creating Windows EXE installer...
jpackage --verbose --type exe --name "Praktek drg. Ardiles Marpaung" --app-version 1.0 --vendor "Praktek drg. Ardiles Marpaung" --input "target\app-input" --main-jar "SIMKlinikGigi-1.0-SNAPSHOT.jar" --main-class com.klinikgigi.Main --dest "dist\installer" --java-options "--add-opens=java.base/java.lang=ALL-UNNAMED" --java-options "--add-opens=java.base/java.util=ALL-UNNAMED" --win-menu --win-shortcut --win-dir-chooser
if errorlevel 1 (
    echo ERROR: jpackage gagal membuat installer. Pastikan WiX Toolset tersedia di PATH.
    exit /b 1
)

set "EXE_PATH="
for /f "delims=" %%F in ('dir /b /s "dist\installer\*.exe" 2^>nul') do if not defined EXE_PATH set "EXE_PATH=%%F"
if not defined EXE_PATH (
    echo ERROR: jpackage selesai tetapi file EXE tidak ditemukan di dist\installer.
    dir /s /b "dist\installer"
    exit /b 1
)

copy /Y "%EXE_PATH%" "Praktek-drg-Ardiles-Marpaung-Windows.exe" >nul
if errorlevel 1 (
    echo ERROR: Gagal menyalin installer ke folder utama proyek.
    exit /b 1
)

echo.
echo SUCCESS: Installer dibuat di %EXE_PATH%
echo Aplikasi memerlukan MySQL/XAMPP aktif dan database db_klinik_gigi sudah diimport.
exit /b 0
