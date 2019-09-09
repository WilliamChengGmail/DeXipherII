USE DeXipher2
GO
select id from raw_assay where assay_name = '$(P1)'
GO