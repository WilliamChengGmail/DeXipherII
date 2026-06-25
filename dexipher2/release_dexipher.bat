@ECHO OFF
SET PATH="C:\Program Files (x86)\Inno Setup 7";"C:\Program Files (x86)\Inno Setup 6";"C:\Program Files (x86)\Inno Setup 5";%PATH%

SET RELEASE_DIR=..\..\dexipher2_release
SET CLIENT_DIR=..\dexipher2
SET SERVER_DIR=..\dexipher-server

ECHO **** BUILD PROJECTS ****
cd %CLIENT_DIR%
call buildAll.bat
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd %SERVER_DIR%
call buildAll.bat
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)


ECHO **** COPY_CLIENT_FILES ****
xcopy /Y %CLIENT_DIR%\target\camera %RELEASE_DIR%\client\camera /e
xcopy /Y %CLIENT_DIR%\target\libs %RELEASE_DIR%\client\libs /e
xcopy /Y %CLIENT_DIR%\target\locale %RELEASE_DIR%\client\locale /e
copy  /Y %CLIENT_DIR%\target\dexipher2.jar %RELEASE_DIR%\client
copy  /Y %CLIENT_DIR%\target\run.bat %RELEASE_DIR%\client
copy  /Y %CLIENT_DIR%\target\runConsole.bat %RELEASE_DIR%\client
copy  /Y %CLIENT_DIR%\target\splash.jpg %RELEASE_DIR%\client
copy  /Y %CLIENT_DIR%\release-notes.txt %RELEASE_DIR%\client


ECHO  **** COPY_SERVER_FILES ****
copy /Y %SERVER_DIR%\target\dexipher-server-*.war /B %RELEASE_DIR%\server\dexipher-server.war
copy /Y %SERVER_DIR%\buildScript\db_create.sql %RELEASE_DIR%\server_preinstall\sql
copy /Y %SERVER_DIR%\buildScript\db_data.sql %RELEASE_DIR%\server_preinstall\sql
copy /Y %SERVER_DIR%\buildScript\db_install.sql %RELEASE_DIR%\server_preinstall\sql
copy /Y %SERVER_DIR%\release-notes.txt %RELEASE_DIR%\server_data

ECHO **** COPY_BUILD_FILES ****
copy  /Y %CLIENT_DIR%\install_package\*.iss %RELEASE_DIR%\install_package\install_script

ECHO  **** BUILD SCRIPTS ****
cd %RELEASE_DIR%\install_package\install_script
iscc  pms1_server_installer.iss
iscc  pms1_client_installer.iss

