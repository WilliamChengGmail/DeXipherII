cd ..

cd test_tool
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd ooerror
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd jsonfileconfig
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd dexipher-crypto
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd dexipher-config
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd rdb_assistant
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd linker_logic
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd authority_logic
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd dexipher-model
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd dexipher-adapter
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd comm_codec
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd comm_datalink
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd module-repository
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd plexbio-p1000-bmb
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd plexbio-p1000-camera
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd reader-core
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd pre_license
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd dexipher-qrcode
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..

cd dexipher2

call buildLang.bat

call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)

xcopy camera target\camera\  /E /Y /S


