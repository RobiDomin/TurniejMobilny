# TASKS.md – Plan i postęp realizacji projektu TurniejMobilny

## Legenda statusów
- `[x]` Zakończone i zweryfikowane
- `[/]` W trakcie realizacji
- `[ ]` Oczekujące

---

## Etapy realizacji

### ETAP 1 – Analiza projektu, Git i dokumentacja bazowa
- [x] Przeczytanie `REQUIREMENTS.md` i analiza istniejącego szkieletu Android Studio
- [x] Weryfikacja wersji Gradle (9.6.0), AGP (9.5.3), SDK (API 37), dostępności JDK 21/24, `adb`, `emulator` i AVD `Medium_Phone_API_37.0`
- [x] Inicjalizacja lokalnego repozytorium Git (gałąź `main`)
- [x] Utworzenie `AGENTS.md`, `TASKS.md`, `DECISIONS.md`, `CHANGELOG.md`

### ETAP 2 – Konfiguracja środowiska, Gradle, zależności i struktury
- [x] Aktualizacja `gradle/gradle-daemon-jvm.properties` na `toolchainVersion=21` (rozwiązanie błędu pobierania JDK 25 z foojay)
- [x] Konfiguracja `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts` (`minSdk = 26`, `viewBinding = true`, KSP, Room, Lifecycle, Fragment/Activity KTX, RecyclerView, ConstraintLayout, Coroutines, Gson, biblioteki testowe)
- [x] Weryfikacja kompilacji bazowej `assembleDebug` i `testDebugUnitTest`

### ETAP 3 – Implementacja bazy danych Room oraz Repository
- [x] Modele domenowe w `domain/model/`
- [x] Encje Room (`TournamentEntity`, `TeamEntity`, `MatchEntity`), konwertery i indeksy/klucze obce
- [x] DAO (`TournamentDao`, `TeamDao`, `MatchDao`) z reaktywnym `Flow`
- [x] `TournamentDatabase` z eksportem schematu i bez destrukcyjnej migracji
- [x] `ThemePreferences`, `TournamentRepository`, `TournamentRepositoryImpl`, `AppContainer` i `TurniejMobilnyApp`

### ETAP 4 – Implementacja logiki biznesowej i testów jednostkowych
- [x] `StandingsCalculator` (W=3, R=1, P=0, 5 kryteriów sortowania, pomijanie nierozegranych)
- [x] Walidatory (`TournamentValidator`, `TeamValidator`, `MatchValidator`, `ScoreParser`)
- [x] Kopia zapasowa JSON (`BackupModels`, `BackupJsonSerializer`, `BackupValidator`)
- [x] Zestaw demonstracyjny (`DemoDataFactory` – Puchar Miasta, 4 drużyny, 6 meczów)
- [x] Narzędzia pomocnicze (`DateTimeFormatterUtil`, `ShareFormatter`, `ViewModelFactory`)
- [x] Testy jednostkowe JUnit i uruchomienie `testDebugUnitTest`

### ETAP 5 – Implementacja ekranów głównych i nawigacji
- [x] Paleta kolorów (ciemna zieleń, grafit, jasne akcenty zieleni) w `values/` i `values-night/`
- [x] Motyw Material Design 3 (`Theme.Material3.DayNight.NoActionBar`), style kart i ikony wektorowe
- [x] Komplet zasobów `strings.xml` w języku polskim
- [x] `MainActivity`, menu dolnej nawigacji (Start, Drużyny, Terminarz, Tabela) i obsługa `WindowInsets`

### ETAP 6 – Zarządzanie turniejem, ekran główny i drużyny
- [x] `HomeFragment` + `HomeViewModel` (stan pusty, statystyki, postęp, najbliższy mecz, skrócona tabela)
- [x] `TeamsFragment` + `TeamsViewModel` + `TeamAdapter` (dodawanie, edycja, walidacja, kaskadowe usuwanie z potwierdzeniem)
- [x] `SettingsActivity` + `SettingsViewModel` (edycja turnieju, czas trwania meczu z rewalidacją terminarza, wybór motywu)

### ETAP 7 – Terminarz, konflikty i szczegóły meczów
- [x] `ScheduleFragment` + `ScheduleViewModel` + `MatchAdapter` (lista chronologiczna, filtry statusu i drużyny)
- [x] `MatchFormDialogFragment` (wybór drużyn, date/time picker, boisko, kontrola konfliktów i par)
- [x] `MatchDetailActivity` + `MatchDetailViewModel` (podgląd, edycja danych, atomowy zapis wyniku, potwierdzenie przy zmianie na zaplanowany, zachowanie stanu po obrocie)

### ETAP 8 – Wyniki i tabela ligowa
- [x] `StandingsFragment` + `StandingsViewModel` + `StandingsAdapter`
- [x] Wyróżnienie lidera i punktów, pełne 10 kolumn, przewijanie poziome na wąskich ekranach, legenda

### ETAP 9 – Kopie zapasowe, udostępnianie i dane demonstracyjne
- [x] Eksport i import JSON przez systemowy Storage Access Framework (`CreateDocument` / `OpenDocument`)
- [x] Walidacja kopii przed nadpisaniem i dialog potwierdzenia
- [x] Udostępnianie tabeli ligowej i terminarza przez `Intent.ACTION_SEND`
- [x] Ładowanie danych demonstracyjnych z potwierdzeniem nadpisania

### ETAP 10 – Dopracowanie interfejsu, jasny i ciemny motyw, Lint
- [x] Weryfikacja kontrastu, dostępności (`contentDescription`), przewijania w poziomie i orientacji poziomej
- [x] Czyszczenie zbędnych zasobów szablonowych
- [x] Uruchomienie `lintDebug` i usunięcie błędów

### ETAP 11 – Testy integracyjne, emulator i raport testów
- [x] Testy integracyjne Room (`TournamentDatabaseTest`) oraz UI Espresso (`MainActivityUiTest`)
- [x] Uruchomienie `assembleDebug`, `testDebugUnitTest`, `lintDebug`
- [x] Uruchomienie na emulatorze `Medium_Phone_API_37.0`, `connectedDebugAndroidTest`, weryfikacja funkcjonalna i zrzuty ekranu
- [x] Sporządzenie `TEST_REPORT.md` z rzeczywistymi wynikami

### ETAP 12 – Dokumentacja końcowa i przygotowanie APK
- [x] `README.md`, `ARCHITECTURE.md`, aktualizacja `DECISIONS.md` i `CHANGELOG.md`
- [x] Komplet dokumentów i diagramów w `docs/` (UML, klasy, ERD, architektura, nawigacja, algorytm, cykl życia, instrukcje, scenariusze)
- [x] Kompletna dokumentacja LaTeX w `docs/latex/main.tex` + instrukcja kompilacji
- [x] Końcowa weryfikacja APK debug i czystości repozytorium Git

---

## Ograniczenia i elementy oczekujące
- **PDF:** audyt skompilował źródło LaTeX w Tectonic i sprawdził siedem stron A4. [Dokument](docs/latex/main.pdf)
- **Ręczne testy systemowych okien Androida (`MT-01`–`MT-04` w `docs/test-scenarios.md`):** eksport/import przez systemowy selektor SAF oraz okno Android Share mają status opisany w aktualnym protokole testów.

## Etap 13 · Niezależny audyt techniczny

- [x] Zabezpieczono bazowy commit lokalną gałęzią audytu, sprawdzono 26 testów JVM i po 4 instrumentowane na API 30 i 37 oraz zachowano raporty.
- [x] Naprawiono przepełnienie tabeli, przypadki graniczne terminarza, import JSON, potwierdzenia podmiany, zachowanie formularzy i izolację testowej bazy.
- [x] Dodano macierz zgodności i udokumentowano regresje. [Raport](CODEX_AUDIT.md)
- [x] Końcowa kompilacja APK, 37 testów JVM i po 12 instrumentowanych na API 30 i 37, Lint z 0 błędów.
- [ ] Próba na minimalnym API 26 oraz pełne sprawdzenie dostępności opisane w protokole. [Scenariusze](docs/test-scenarios.md)

## Etap 14 · Weryfikacja uczelniana

- [x] Odczyt obu dokumentów, macierz zgodności i szacunkowa punktacja. [Audyt](UNIVERSITY_COMPLIANCE.md)
- [x] Próby obrony od zera i dowody na emulatorze API 30. [Protokół](docs/defense/PROTOKOL.md)
- [x] Kompilacja czystego klonu, testy po poprawce i kompilacja projektu z rozpakowanej paczki.
- [x] Rozszerzenie LaTeX, kompilacja PDF, przewodnik obrony i dwa lokalne pakiety.
- [ ] Autorzy potwierdzają rzeczywisty wkład każdej osoby, odświeżają PDF i wysyłają oba pakiety we właściwych miejscach platformy uczelni.
