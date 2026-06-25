@ECHO OFF
cd %1
SET DB_PASS=PlexBio
REM [WARNING] 建議將密碼抽離至環境變數或安裝時動態輸入，勿明文儲存
sqlcmd -S localhost\dexipher -U sa -P %DB_PASS% -i %1/db_install.sql -v path="%1" -o %2
