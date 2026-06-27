@echo off
chcp 65001 >nul
setlocal
title Deepal - Kondicioner

set "URL=https://avcx.uz/phone-app"
set "DEVICE=HONORABR-N31"
set "A1=qIRxnyfddfGDYEVmJGAKo0GyOaz/gJrm5YhQUdxEUyvcfRSOHUZ0x2WCEy4WKeYCzkshs5+imv/WIDGbmgFb3Sph+WmTTvRMbGtBica80hgAq52dbx9xXQYQvKLiBJNJABJWliVbZBIFw8x2GnHbjDUzYsuZRWie5DXjrR58r9C98SfGzlrPybaB67I6dOE3fhvnQPJUubuluDiFvNbOjNYlVUEjv0P8mtqLkNm2XYDkNT4PIQDdPI7VteUm51/8Ha1OZj3X0jKAtSNwHj/G8airMkvG9o4EQjW9htBbT/puF/UP/4wyoOXM0hmUJdBhDt9hhMssplxiQHslWTCGBg=="
set "A2=QSGqxu+jM+C5aXnD9dZ6QdtzezlampI/P1YjGM69Gk5LxDAbyVrk3X3dc6KLyF1nc/puw8srZZkl5db+2ptDSB9FFVCqZcfHnKcjXSp02qXaWU/HZRa3Y+5jGiTlNftjzEN05Xyi6JJFpIYyU1uFeWcGWvZGDGtIDJDBHdUBoF7VcxJyEgWYl2yJBfOH65YrYkvhnqE41pEOKBAnirfluyJC0vm4nwwvOeQGQjtAXO7bMdJVYQpIXmxHUfj/5j2pWwXI5S6qBkdxi/+A+NLFnQoZud7PNMASAszcTyGF+kRb0Bn6jBU9UQE7Fuf4qi4rX1wf35ZjtoEXfGqJeAwlkA=="

:menu
cls
echo ============================================
echo            DEEPAL - KONDICIONER
echo ============================================
echo.
echo   [1] Vklyuchit  (A1)
echo   [2] Vyklyuchit (A2)
echo   [0] Vyhod
echo.
set /p "choice=Vybor: "

if "%choice%"=="1" set "CODE=%A1%" & set "NAME=Vklyuchaem" & goto send
if "%choice%"=="2" set "CODE=%A2%" & set "NAME=Vyklyuchaem" & goto send
if "%choice%"=="0" goto end
goto menu

:send
echo.
echo %NAME% kondicioner...
curl -s -X POST "%URL%" -H "Content-Type: application/json" -d "{\"device\":\"%DEVICE%\",\"code\":\"%CODE%\"}"
echo.
echo.
pause
goto menu

:end
endlocal
