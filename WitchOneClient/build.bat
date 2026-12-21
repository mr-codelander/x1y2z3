@echo off
where java >nul 2>nul || (echo Java 8 JDK is required.& exit /b 1)
where gradle >nul 2>nul || (echo Gradle 2.14.1 is required. Use GitHub Actions or install Gradle.& exit /b 1)
java -version
gradle --version
gradle --no-daemon clean build
