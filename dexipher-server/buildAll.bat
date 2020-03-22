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

cd dexipher-server
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)

