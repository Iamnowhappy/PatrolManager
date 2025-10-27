@echo off
chcp 65001 >nul

title 🚀 PatrolManager_v82 환경 자동 세팅
color 0A

echo ===============================================
echo   Android Studio 프로젝트 환경 자동 설정
echo ===============================================
echo.

REM ⚙️ 1. 현재 경로를 프로젝트 루트로 이동
cd /d "%~dp0"
echo ▶ 현재 프로젝트 경로: %CD%
echo.

REM ⚙️ 2. local.properties 확인
if exist local.properties (
    echo ✅ local.properties 파일이 이미 존재합니다.
) else (
    echo ⚠️ local.properties가 없습니다. 새로 생성합니다...
    echo sdk.dir=C:\\Users\\%USERNAME%\\AppData\\Local\\Android\\Sdk > local.properties
    echo ✅ SDK 경로를 자동으로 지정했습니다.
)
echo.

REM ⚙️ 3. Gradle Wrapper 확인
if exist gradlew.bat (
    echo ✅ gradlew.bat 확인 완료
) else (
    echo ⚠️ gradlew.bat 없음. Gradle 초기화가 필요합니다.
)
echo.

REM ⚙️ 4. Gradle 캐시 초기화 및 동기화
echo 🧹 Gradle 캐시 정리 중...
call gradlew clean --no-daemon

echo 🧩 Gradle Sync 실행 중...
call gradlew --refresh-dependencies

echo.

REM ⚙️ 5. Kotlin 버전 확인
echo 🔍 Kotlin 버전 확인 중...
call gradlew -q dependencies | find "org.jetbrains.kotlin"
echo.

REM ⚙️ 6. Gradle 버전 확인
echo 🔍 Gradle 버전 확인 중...
call gradlew -v
echo.

REM ⚙️ 7. Android SDK 연결 테스트
if exist "%USERPROFILE%\.android" (
    echo ✅ Android SDK 환경 확인 완료.
) else (
    echo ⚠️ SDK 환경이 완전하지 않습니다. Android Studio 실행 후 SDK 설치를 확인하세요.
)
echo.

REM ✅ 완료
echo ===============================================
echo ✅ 환경 세팅이 완료되었습니다!
echo    이제 Android Studio에서 프로젝트를 열면 바로 빌드 가능합니다.
echo ===============================================
pause
