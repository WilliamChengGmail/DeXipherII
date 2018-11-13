@ECHO OFF
start /wait .\sqlserver\SETUP.exe /QS /HIDECONSOLE /IACCEPTSQLSERVERLICENSETERMS /ConfigurationFile=ConfigurationFile.ini
