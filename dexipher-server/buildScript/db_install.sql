IF db_id('DeXipher2') is not null 
BEGIN
	PRINT N'dexipher2 db existed, ignore script.';
	SET NOEXEC ON
END

PRINT N'dexipher2 db not found, try to create it.';

:r $(path)\db_create.sql

IF db_id('DeXipher2') is null 
BEGIN
	PRINT N'failed to create dexipher2 db, ignore script.';
	SET NOEXEC ON
END

PRINT N'dexipher2 db create done, run data script.';

:r $(path)\db_data.sql

PRINT N'script finished.';

SET NOEXEC OFF; 

