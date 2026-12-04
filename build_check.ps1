Set-Location G:\VantaSpace-Reimpl
$out = & .\gradlew.bat :lib:compileDebugJavaSources 2>&1
$out | Out-File -Encoding utf8 G:\VantaSpace-Reimpl\build_errors.txt
$out | Select-Object -Last 200
