# TEST_REPORT.md – Raport z testów projektu TurniejMobilny

**Data wykonania testów:** 2026-12-11  
**Wersja aplikacji:** `1.0.0` (`versionCode = 1`, `minSdk = 26`, `targetSdk = 37`, `compileSdk = 37`)  
**Urządzenie testowe (emulator):** `Medium_Phone_API_37.0` (Android 17, API 37, `emulator-5554`)

---

## 1. Podsumowanie wyników automatycznych

| Kategoria | Polecenie Gradle | Zakres | Wynik | Liczba przypadków |
| :--- | :--- | :--- | :--- | :--- |
| Kompilacja APK Debug | `.\gradlew.bat assembleDebug --console=plain` | Cała aplikacja | **PASS** | — |
| Testy jednostkowe JVM | `.\gradlew.bat testDebugUnitTest --console=plain` | Logika tabeli, walidatory, JSON backup, dane demo, ShareFormatter | **PASS** | **26 / 26** |
| Testy instrumentowane Room + Espresso | `.\gradlew.bat connectedDebugAndroidTest --console=plain` | Baza Room in-memory (`TournamentDatabaseTest`) + UI nawigacji (`MainActivityUiTest`) | **PASS** | **4 / 4** |
| Analiza statyczna | `.\gradlew.bat lintDebug --console=plain` | Zasoby, układ, bezpieczeństwo, kompatybilność API | **PASS** (0 błędów) | — |

---

## 2. Szczegóły testów jednostkowych JVM (`testDebugUnitTest`)

Łącznie wykonano **26 testów jednostkowych** w **8 klasach testowych** (wszystkie zakończone powodzeniem, 0 pominiętych, 0 błędów):

1. `StandingsCalculatorTest` (5 testów):
   - Punktacja za zwycięstwo (3 pkt), remis (1 pkt) i porażkę (0 pkt).
   - Przeliczenie tabeli po korekcie wcześniej wprowadzonego wyniku.
   - Sortowanie przy równej liczbie punktów: bilans bramek -> bramki zdobyte -> nazwa alfabetycznie -> identyfikator drużyny.
   - Sortowanie alfabetyczne niezależnie od wielkości liter oraz deterministyczny tie-breaker `teamId`.
   - Pomijanie spotkań o statusie `SCHEDULED` oraz aktualizacja tabeli po usunięciu drużyny i jej spotkań.
2. `MatchValidatorTest` (7 testów):
   - Odrzucenie meczu drużyny z samą sobą.
   - Odrzucenie powtarzającej się pary drużyn niezależnie od kolejności gospodarz/gość.
   - Wykrycie nakładających się spotkań na tym samym boisku (bez rozróżniania wielkości liter nazwy boiska).
   - Wykrycie konfliktu czasowego tej samej drużyny nawet na różnych boiskach.
   - Dopuszczenie meczu rozpoczynającego się dokładnie w chwili zakończenia poprzedniego (`start2 == end1`).
   - Odrzucenie ujemnego wyniku oraz wyniku zapisanego przy statusie `SCHEDULED`.
   - Ponowna walidacja całego terminarza po zmianie czasu trwania spotkania w ustawieniach (zablokowanie przy powstawaniu kolizji).
3. `TeamValidatorTest` (3 testy):
   - Odrzucenie pustej lub złożonej z samych spacji nazwy drużyny.
   - Odrzucenie duplikatu nazwy z ignorowaniem wielkości liter i białych znaków.
   - Dopuszczenie zachowania własnej nazwy podczas edycji drużyny (`excludeTeamId`).
4. `TournamentValidatorTest` (2 testy):
   - Akceptacja poprawnych metadanych turnieju.
   - Odrzucenie pustej nazwy, błędnego formatu daty (`DD.MM.RRRR` / `2026-02-30`) oraz czasu trwania meczu poza zakresem `10..240` min.
5. `ScoreParserTest` (2 testy):
   - Parsowanie poprawnych nieujemnych liczb całkowitych (`0`, `5`).
   - Odrzucenie wartości ujemnych (`-1`), pustych, ułamkowych (`2.5`) i nienumerycznych (`abc`).
6. `BackupValidatorTest` (5 testów):
   - Pełny round-trip serializacji i deserializacji poprawnej kopii zapasowej JSON.
   - Odrzucenie uszkodzonego JSON i brakujących wymaganych pól.
   - Odrzucenie nieobsługiwanej wersji schematu (`schemaVersion = 99`).
   - Odrzucenie ujemnego wyniku oraz nieistniejącego klucza obcego drużyny.
   - Odrzucenie wyniku przypisanego do meczu `SCHEDULED` oraz duplikatu pary drużyn.
7. `DemoDataFactoryTest` (1 test):
   - Spójność zestawu demonstracyjnego „Puchar Miasta” (4 drużyny, 6 unikalnych meczów, brak konfliktów, wygrana, remis, mecze nierozegrane, poprawna tabela: `FC Tychy` 6 pkt, `United` 4 pkt).
8. `ShareFormatterTest` (1 test):
   - Poprawne formatowanie tekstu tabeli ligowej i terminarza w języku polskim do udostępniania przez `Intent.ACTION_SEND`.

---

## 3. Szczegóły testów instrumentowanych (`connectedDebugAndroidTest`)

Wykonano **4 testy** bezpośrednio na emulatorze `Medium_Phone_API_37.0 (AVD) - 17`:

| Klasa testowa | Przypadek testowy | Czas | Wynik |
| :--- | :--- | :--- | :--- |
| `TournamentDatabaseTest` | `cascadeDeleteTeamRemovesItsMatchesAndRecalculatesStandings` | 0.178 s | **PASS** |
| `TournamentDatabaseTest` | `durationIncreaseBlockedWhenScheduleWouldOverlapAndFailedImportPreservesData` | 0.126 s | **PASS** |
| `TournamentDatabaseTest` | `atomicResultUpdateRejectsNegativeScoreAndAllowsRevertToScheduled` | 0.050 s | **PASS** |
| `MainActivityUiTest` | `loadDemoDataAndNavigateAllBottomTabs` | 3.616 s | **PASS** |

*Uwaga wykryta podczas testów UI:* Pierwszy przebieg testu Espresso ujawnił dwa rzeczywiste problemy:
1. `espresso-core:3.6.1` nie było kompatybilne z API 37 (`NoSuchMethodException: InputManager.getInstance`) – zaktualizowano do `3.7.0`.
2. `Snackbar` w `HomeFragment` zakotwiczał się do głównego okna i tymczasowo zasłaniał `BottomNavigationView` – naprawiono w `activity_main.xml` przez umieszczenie `FragmentContainerView` w `CoordinatorLayout` nad dolną nawigacją.

---

## 4. Rzeczywiste zrzuty ekranu z emulatora (`docs/screenshots/`)

Zebrano rzeczywiste zrzuty ekranu działającej aplikacji na emulatorze `Medium_Phone_API_37.0` po wczytaniu danych demonstracyjnych „Puchar Miasta”:
- [`01_home_light.png`](docs/screenshots/01_home_light.png) – Ekran główny (Start) w trybie jasnym.
- [`02_teams_light.png`](docs/screenshots/02_teams_light.png) – Lista drużyn w trybie jasnym.
- [`03_schedule_light.png`](docs/screenshots/03_schedule_light.png) – Chronologiczny terminarz z filtrami w trybie jasnym.
- [`04_standings_light.png`](docs/screenshots/04_standings_light.png) – Tabela ligowa z kartą lidera i legendą w trybie jasnym.
- [`05_match_detail_light.png`](docs/screenshots/05_match_detail_light.png) – Szczegóły meczu i edycja wyniku.
- [`06_settings_light.png`](docs/screenshots/06_settings_light.png) – Ustawienia turnieju, wyglądu i kopii zapasowych.
- [`07_home_dark.png`](docs/screenshots/07_home_dark.png) – Ekran główny w trybie ciemnym.
- [`08_standings_dark.png`](docs/screenshots/08_standings_dark.png) – Tabela ligowa w trybie ciemnym.

*(Uwaga: Po wykonaniu zrzutów wprowadzono drobną poprawkę szerokości/paddingu tekstu w przyciskach wyboru motywu w `activity_settings.xml`, aby etykieta „Systemowy” nie była skracana do „Systemo...”).*

---

## 5. Lista testów ręcznych zalecanych do końcowej weryfikacji (status: oczekujące na akceptację użytkownika)

Poniższe scenariusze interakcji z systemowymi oknami Androida (SAF i Share Chooser) oraz pełnego cyklu ręcznego zostały przygotowane w [`docs/test-scenarios.md`](docs/test-scenarios.md) do weryfikacji manualnej przed oddaniem projektu:
- **MT-01:** Systemowe okno zapisu i odczytu pliku kopii zapasowej JSON (Storage Access Framework `CreateDocument` / `OpenDocument`) oraz celowe wskazanie uszkodzonego pliku JSON w pamięci urządzenia.
- **MT-02:** Systemowe okno udostępniania (`Intent.ACTION_SEND`) dla tabeli ligowej i terminarza w wybranej aplikacji zewnętrznej (np. Notatki / Wiadomości).
- **MT-03:** Ręczne wprowadzenie ujemnej liczby bramek w `MatchDetailActivity`, obrót ekranu w trakcie edycji oraz cofnięcie statusu rozegranego meczu do zaplanowanego z oknem potwierdzenia.
- **MT-04:** Trwałość danych po całkowitym zamknięciu procesu aplikacji („Swipe away”) i ponownym uruchomieniu.
