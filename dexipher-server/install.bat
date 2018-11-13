@echo off
set TomcatX86Path="C:\Program Files (x86)\Apache Software Foundation\Tomcat 9.0\webapps"
set TomcatPath="C:\Program Files\Apache Software Foundation\Tomcat 9.0\webapps"
set WarFile=dexipher-server.war

if exist %TomcatX86Path% (copy .\target\dexipher-server*.war /B %TomcatX86Path%\%WarFile%)

if exist %TomcatPath% (copy .\target\dexipher-server*.war /B %TomcatPath%\%WarFile%)