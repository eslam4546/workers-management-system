@echo off
color 1f
title Oracle 10g XE Database Installer
cls
echo ======================================================
echo      Oracle Database 10g Express Auto-Installer
echo ======================================================
echo.
echo [!] Tanbih: 
echo Sayatimm insha2 user jadid 5as bel barnamij...
echo (We need to create the application user first)
echo.

:: --------------------------------------------------------
:: 1. سؤال العميل عن باسوورد الـ System الخاصة بجهازه
:: --------------------------------------------------------
:ASK_PASS
echo Min Fadlak, ad5il password el (SYSTEM) el 5asa be Oracle:
set /p SYS_PASS="Enter SYSTEM Password: "

if "%SYS_PASS%"=="" goto ASK_PASS

:: --------------------------------------------------------
:: 2. إعدادات المستخدم الجديد (الخاص ببرنامجك)
:: عدل هذه القيم بما يطابق كود الجافا عندك
:: --------------------------------------------------------
set NEW_USER=my_app_user
set NEW_PASS=12345

echo.
echo ======================================================
echo   1. Creating User [%NEW_USER%]...
echo ======================================================

:: إنشاء ملف مؤقت لعملية خلق المستخدم
echo CREATE USER %NEW_USER% IDENTIFIED BY %NEW_PASS%; > create_user_temp.sql
echo GRANT CONNECT, RESOURCE, DBA TO %NEW_USER%; >> create_user_temp.sql
echo EXIT; >> create_user_temp.sql

:: تنفيذ الأمر باستخدام الباسوورد التي أدخلها العميل
sqlplus system/%SYS_PASS%@XE @create_user_temp.sql

:: التحقق البسيط (إذا ظهر خطأ هنا سيعرفه العميل من الشاشة)
echo.
echo ======================================================
echo   2. Importing Tables and Data...
echo ======================================================

:: تنفيذ ملف الداتا بيز الأصلي
:: تأكد أن اسم ملفك هو database.sql أو غير الاسم هنا
sqlplus %NEW_USER%/%NEW_PASS%@XE @database.sql

echo.
echo ======================================================
echo   Process Finished.
echo ======================================================

:: تنظيف الملفات المؤقتة
del create_user_temp.sql

pause