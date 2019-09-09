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

PRINT N'sync new columns';

IF COL_LENGTH(N'DeXipher2.dbo.calibration', N'detail') IS NULL 
BEGIN
    ALTER TABLE DeXipher2.dbo.calibration
    ADD detail text;
END

IF COL_LENGTH(N'DeXipher2.dbo.raw_assay', N'expired_day') IS NULL 
BEGIN
    ALTER TABLE DeXipher2.dbo.raw_assay
    ADD expired_day int;
END

ALTER TABLE DeXipher2.dbo.kit_enc
ALTER COLUMN lot_id_v2 TEXT;