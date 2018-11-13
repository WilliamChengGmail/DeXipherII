/* create database */
Create database DeXipher2
COLLATE Chinese_Taiwan_Stroke_CI_AS
GO
USE DeXipher2
GO
/* create login */
CREATE LOGIN DeXipher2 WITH PASSWORD=N'DeXipher2', DEFAULT_DATABASE = DeXipher2, CHECK_POLICY = OFF
GO
ALTER LOGIN DeXipher2 ENABLE
GO