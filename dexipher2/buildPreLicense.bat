cd ..


cd pre_license
call mvn -Dmaven.test.skip=true clean install
if errorlevel 1 (
   echo Failure Reason Given is %errorlevel%
   exit /b %errorlevel%
)
cd ..



