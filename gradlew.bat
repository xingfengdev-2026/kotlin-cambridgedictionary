@ECHO OFF
SETLOCAL
SET "DIRNAME=%~dp0"
IF "%DIRNAME%"=="" SET "DIRNAME=."
SET "APP_BASE_NAME=%~n0"
SET "APP_HOME=%DIRNAME%"
FOR %%i IN ("%APP_HOME%") DO SET "APP_HOME=%%~fi"

SET DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

SET "CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar"

IF DEFINED JAVA_HOME (
    SET "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) ELSE (
    SET "JAVA_EXE=java.exe"
)

"%JAVA_EXE%" -version >NUL 2>&1
IF "%ERRORLEVEL%" == "0" GOTO execute

ECHO.
IF DEFINED JAVA_HOME (
    ECHO ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
) ELSE (
    ECHO ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
)
ECHO.
ECHO Please set the JAVA_HOME variable in your environment to match the
ECHO location of your Java installation.
GOTO fail

:execute
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
IF "%ERRORLEVEL%" == "0" GOTO end

:fail
EXIT /B 1

:end
ENDLOCAL
EXIT /B 0
