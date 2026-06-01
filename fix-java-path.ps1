# Run this ONCE in PowerShell if "java is not recognized"
# Copy-paste the entire block:

$env:Path = [System.Environment]::GetEnvironmentVariable("Path","Machine") + ";" + [System.Environment]::GetEnvironmentVariable("Path","User")
java -version

# If that works, go to project and run:
# cd C:\Users\SunilYelliboyina\Downloads\SUNIL\AI_1\alcohol-ecommerce
# .\run.bat

# PERMANENT FIX: Close Cursor/VS Code completely and reopen it.
# Or restart your computer so all apps get the updated PATH.
