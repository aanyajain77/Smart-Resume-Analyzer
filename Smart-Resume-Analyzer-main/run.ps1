Write-Host "===================================================" -ForegroundColor Cyan
Write-Host "    SmartHire: Resume Analyzer & Job Matcher" -ForegroundColor Green
Write-Host "         Programming in Java (25CSE0202)" -ForegroundColor Yellow
Write-Host "===================================================" -ForegroundColor Cyan

# 1. Check if Maven is available
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    Write-Host "[INFO] Running via Maven..." -ForegroundColor Yellow
    mvn clean compile exec:java
    exit $LASTEXITCODE
}

# 2. Check JDK executables
$javaCmd = "java"
$javacCmd = "javac"

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    $fallbackJdk = Get-ChildItem -Path "C:\Program Files\Java\jdk*" -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending | Select-Object -First 1
    if ($fallbackJdk) {
        $javaCmd = Join-Path $fallbackJdk.FullName "bin\java.exe"
        $javacCmd = Join-Path $fallbackJdk.FullName "bin\javac.exe"
    }
}

# 3. Compile sources
Write-Host "[INFO] Compiling SmartHire sources..." -ForegroundColor Yellow
New-Item -ItemType Directory -Force -Path "target\classes" | Out-Null
$files = (Get-ChildItem -Path src\main\java -Filter *.java -Recurse).FullName
& $javacCmd --release 17 -encoding UTF-8 -cp "lib/*" -d target/classes $files

if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Compilation failed." -ForegroundColor Red
    exit 1
}

Write-Host "[INFO] Compilation successful. Starting SmartHire GUI..." -ForegroundColor Green
& $javaCmd -cp "target/classes;lib/*" gui.SmartHireGuiMain @args
