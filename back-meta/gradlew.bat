@rem
@rem Metamorfosis Backend - Gradle Wrapper
@rem

@if "%DEBUG%"=="" @echo off
setlocal enabledelayedexpansion

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_HOME=%DIRNAME%

if "%JAVA_HOME%"=="" (
    if exist "C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot" (
        set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot
    ) else (
        echo ERROR: JAVA_HOME no esta definido.
        exit /b 1
    )
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: No se encuentra java.exe en %%JAVA_HOME%%\bin
    echo JAVA_HOME = %JAVA_HOME%
    exit /b 1
)

set PATH=%JAVA_HOME%\bin;%PATH%

set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar

"%JAVA_HOME%\bin\java.exe" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=gradlew" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*

endlocal
