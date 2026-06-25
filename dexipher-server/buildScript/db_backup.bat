@echo off
SET DB_PASS=PlexBio
REM [WARNING] 建議將密碼抽離至環境變數，以提升安全性
sqlcmd -S localhost\DEXIPHER -U sa -P %DB_PASS% -Q "DECLARE @MyFileName varchar(1000) SELECT @MyFileName = (SELECT 'C:\\Users\\Public\\dexipher\\backup\\DB_BACKUP_' + convert(varchar(500),GetDate(),112) + '.bak') BACKUP DATABASE DeXipher2 TO DISK=@MyFileName WITH INIT, SKIP" 