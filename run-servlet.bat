@echo off
cd webcontent
java -cp ".;..\src;..\lib\servlet-api.jar" -Ddata.dir=../data src.RiskServlet
pause

