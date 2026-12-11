# AGENTS.md – Wytyczne dla agentów AI w projekcie TurniejMobilny

## 1. Cel i charakterystyka projektu
**TurniejMobilny** to natywna aplikacja Android napisana w języku **Kotlin**, oparta na **Android Views i XML** (bez Jetpack Compose), **Material Design 3**, **Room (SQLite)**, **MVVM + Repository** oraz **Coroutines / Flow / StateFlow**.
Aplikacja działa w **100% offline** (brak sieci, backendu, Firebase i logowania) i służy do organizacji amatorskiego turnieju piłkarskiego rozgrywanego systemem ligowym „każdy z każdym”.

Głównym i nadrzędnym źródłem wymagań jest plik [`REQUIREMENTS.md`](REQUIREMENTS.md). **Nie modyfikuj `REQUIREMENTS.md` bez wyraźnej zgody użytkownika.**

## 2. Konwencje językowe i nazewnicze
- **Interfejs użytkownika (XML, `strings.xml`, komunikaty błędów, dialogi, udostępnianie):** wyłącznie język polski.
- **Kod źródłowy (nazwy klas, metod, zmiennych, pakietów, tabel Room):** język angielski.
- **Dokumentacja projektu (`README.md`, `TASKS.md`, `DECISIONS.md`, `TEST_REPORT.md`, `docs/`):** język polski.

## 3. Architektura i podział pakietów (`com.example.turniejmobilny`)
- `data/local/` – encje Room, DAO, konwertery typów, `TournamentDatabase`.
- `data/preferences/` – ustawienia motywu (`ThemePreferences`, `ThemeMode`).
- `data/repository/` – interfejs `TournamentRepository` i implementacja `TournamentRepositoryImpl` z transakcjami Room.
- `data/demo/` – fabryka danych demonstracyjnych (`DemoDataFactory`).
- `domain/model/` – czyste modele domenowe (`Tournament`, `Team`, `Match`, `MatchWithTeams`, `StandingsRow`, `MatchStatus`, `MatchFilter`, `ValidationResult`, `OperationResult`).
- `domain/standings/` – algorytm obliczania tabeli ligowej (`StandingsCalculator`) bez zależności od Androida.
- `domain/validation/` – walidatory (`TournamentValidator`, `TeamValidator`, `MatchValidator`, `ScoreParser`).
- `backup/` – serializacja i walidacja kopii zapasowej JSON (`BackupModels`, `BackupJsonSerializer`, `BackupValidator`).
- `ui/` – `MainActivity`, `home/`, `teams/`, `schedule/`, `match/`, `standings/`, `settings/`.
- `util/` – formatowanie dat, formatowanie tekstu do Share, `ViewModelFactory`.

Zasady:
- Logika biznesowa (`domain/`, `backup/`) nie może zależeć od klas Android SDK (`Context`, `View`, `org.json` itp.), aby można ją było testować w zwykłych testach JVM (`testDebugUnitTest`).
- Tabela ligowa nie jest zapisywana w bazie — zawsze obliczana dynamicznie z rozegranych meczów.

## 4. Środowisko budowania i komendy Gradle (Windows)
Projekt używa AGP 9.x (wbudowany Kotlin — **nie dodawać** pluginu `org.jetbrains.kotlin.android`) oraz KSP2.
Domyślny daemon JVM powinien korzystać z lokalnego JDK 21 (skonfigurowanego w `gradle/gradle-daemon-jvm.properties`), bez ścieżek absolutnych w repozytorium.

Podstawowe polecenia:
- Budowanie APK debug: `.\gradlew.bat assembleDebug --console=plain`
- Testy jednostkowe JVM: `.\gradlew.bat testDebugUnitTest --console=plain`
- Analiza statyczna Lint: `.\gradlew.bat lintDebug --console=plain`
- Testy instrumentowane (przy uruchomionym emulatorze/urządzeniu): `.\gradlew.bat connectedDebugAndroidTest --console=plain`

## 5. Zasady bezpieczeństwa, jakości i Git
- Nie wprowadzaj atrap, pustych metod ani nie wyłączaj testów.
- Nie zapisuj w repozytorium lokalnych ścieżek dyskowych, haseł ani tokenów (`local.properties` pozostaje ignorowany).
- Twórz wyłącznie lokalne commity Git (nie wykonuj `git push` bez zgody użytkownika).
- Po zakończeniu etapu aktualizuj `TASKS.md`, a istotne decyzje architektoniczne zapisuj w `DECISIONS.md`.
