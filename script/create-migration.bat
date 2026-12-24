@echo off
setlocal EnableDelayedExpansion

if "%~1"=="" (
  echo Uso: %~nx0 ^<descricao-da-migration^> 1>&2
  echo Exemplo: %~nx0 create-table-xpto 1>&2
  exit /b 1
)

set "RAW_DESC=%*"
set "SLUG=!RAW_DESC: =_!"
set "SLUG=!SLUG:-=_!"

for /f "usebackq delims=" %%T in (`powershell -NoProfile -Command "Get-Date -Format yyyyMMddHHmmss"`) do set "TS=%%T"

set "SCRIPT_DIR=%~dp0"
for %%I in ("%SCRIPT_DIR%..") do set "PROJECT_ROOT=%%~fI"
set "MIGRATION_DIR=%PROJECT_ROOT%\src\main\resources\db\migration"

if not exist "%MIGRATION_DIR%" mkdir "%MIGRATION_DIR%"

set "FILENAME=V%TS%__%SLUG%.sql"
set "FILEPATH=%MIGRATION_DIR%\%FILENAME%"

if exist "%FILEPATH%" (
  echo Arquivo ja existe: %FILEPATH% 1>&2
  exit /b 1
)

(
  echo -- Migration: %FILENAME%
  echo -- Created at: %DATE% %TIME%
  echo.
) > "%FILEPATH%"

echo %FILEPATH%