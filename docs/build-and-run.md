# Instrukcja budowania i uruchamiania aplikacji

## 1. Wymagania środowiskowe

- **System operacyjny:** Windows 10/11, macOS lub Linux
- **Android Studio:** wersja obsługująca Android Gradle Plugin `9.5.3` i Gradle `9.6.0`
- **JDK dla Gradle:** Java 21 (skonfigurowana przenośnie w `gradle/gradle-daemon-jvm.properties` jako `toolchainVersion=21`)
- **Android SDK:** platforma `android-37.0` (`compileSdk = 37`, `targetSdk = 37`, `minSdk = 26`)
- **Urządzenie lub emulator:** Android 8.0 (API 26) lub nowszy

---

## 2. Otwarcie i uruchomienie w Android Studio

1. Otwórz katalog główny projektu w Android Studio (`File -> Open`).
2. Skonfiguruj lokalizację Android SDK w Android Studio lub w zmiennej środowiskowej ANDROID_HOME. Android Studio może utworzyć lokalny plik local.properties. Po zainstalowaniu platformy android-37.0 i JDK 21 poczekaj na synchronizację Gradle.
3. Wybierz konfigurację uruchomieniową `app` oraz docelowe urządzenie fizyczne lub emulator (np. `Medium_Phone_API_37.0`).
4. Kliknij **Run** (`Shift+F10`).

---

## 3. Budowanie i testowanie z wiersza poleceń (Windows PowerShell)

Uruchom polecenia z katalogu głównego projektu.

- **Zbudowanie APK debug:**
  ```powershell
  .\gradlew.bat assembleDebug --console=plain
  ```
  Plik wynikowy powstaje w:
  `app\build\outputs\apk\debug\app-debug.apk`

- **Uruchomienie testów jednostkowych JVM (bez emulatora):**
  ```powershell
  .\gradlew.bat testDebugUnitTest --console=plain
  ```

- **Analiza statyczna Lint:**
  ```powershell
  .\gradlew.bat lintDebug --console=plain
  ```

- **Testy instrumentowane na podłączonym emulatorze / telefonie:**
  ```powershell
  .\gradlew.bat connectedDebugAndroidTest --console=plain
  ```

### Magazyn zaufanych certyfikatów Windows
Jeżeli podczas pierwszego pobierania zależności Gradle pojawi się błąd `PKIX path building failed` dla serwerów Maven/Google, przekaż parametr korzystający z systemowego magazynu certyfikatów Windows:
```powershell
.\gradlew.bat assembleDebug "-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT" --console=plain
```
Po pierwszym pobraniu artefaktów do lokalnej pamięci podręcznej Gradle kolejne kompilacje działają bez tego parametru oraz w trybie offline.
