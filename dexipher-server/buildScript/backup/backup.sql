Declare @DBName varchar(MAX)
Declare @FileName Varchar(MAX)
Declare @Folder Varchar(MAX)
Declare @DateTimes Varchar(20)
 
--要備份的資料庫名稱
SET @DBName='DeXipher2'
 
--儲存備份檔的路徑
SET @Folder='D:'
 
--定義備份檔名稱，後面我加上年月日yyyymmdd
SET @DateTimes = Convert(varchar(20), GETDATE(), 112)
SET @FileName=@Folder + @DBName + '_' + @DateTimes + '.bak'
 
--執行備份
BackUp Database @DBName To Disk=@FileName