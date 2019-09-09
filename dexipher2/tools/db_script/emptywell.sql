USE DeXipher2
GO
DECLARE @AssayName varchar(200)
SET @AssayName = (SELECT ra.id
  FROM raw_assay as ra
  where ra.assay_name = '$(P1)')
GO
PRINT @AssayName
UPDATE assay SET status = '4' where raw_assay_id =  @AssayName
delete from bead where well_idx = '$(P2)' and raw_assay_id = @AssayName
GO