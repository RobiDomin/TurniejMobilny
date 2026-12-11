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
- [ ] Modele domenowe w `domain/model/`
- [ ] Encje Room (`TournamentEntity`, `TeamEntity`, `MatchEntity`), konwertery i indeksy/klucze obce
- [ ] DAO (`TournamentDao`, `TeamDao`, `MatchDao`) z reaktywnym `Flow`
- [ ] `TournamentDatabase` z eksportem schematu i bez destrukcyjnej migracji
- [ ] `ThemePreferences`, `TournamentRepository`, `TournamentRepositoryImpl`, `AppContainer` i `TurniejMobilnyApp`

### ETAP 4 – Implementacja logiki biznesowej i testów jednostkowych
- [ ] `StandingsCalculator` (W=3, R=1, P=0, 5 kryteriów sortowania, pomijanie nierozegranych)
- [ ] Walidatory (`TournamentValidator`, `TeamValidator`, `MatchValidator`, `ScoreParser`)
- [ ] Kopia zapasowa JSON (`BackupModels`, `BackupJsonSerializer`, `BackupValidator`)
- [ ] Zestaw demonstracyjny (`DemoDataFactory` – Puchar Miasta, 4 drużyny, 6 meczów)
- [ ] Narzędzia pomocnicze (`DateTimeFormatterUtil`, `ShareFormatter`, `ViewModelFactory`)
- [ ] Testy jednostkowe JUnit i uruchomienie `testDebugUnitTest`

### ETAP 5 – Implementacja ekranów głównych i nawigacji
- [ ] Paleta kolorów (ciemna zieleń, grafit, jasne akcenty zieleni) w `values/` i `values-night/`
- [ ] Motyw Material Design 3 (`Theme.Material3.DayNight.NoActionBar`), style kart i ikony wektorowe
- [ ] Komplet zasobów `strings.xml` w języku polskim
- [ ] `MainActivity`, menu dolnej nawigacji (Start, Drużyny, Terminarz, Tabela) i obsługa `WindowInsets`

### ETAP 6 – Zarządzanie turniejem, ekran główny i drużyny
- [ ] `HomeFragment` + `HomeViewModel` (stan pusty, statystyki, postęp, najbliższy mecz, skrócona tabela)
- [ ] `TeamsFragment` + `TeamsViewModel` + `TeamAdapter` (dodawanie, edycja, walidacja, kaskadowe usuwanie z potwierdzeniem)
- [ ] `SettingsActivity` + `SettingsViewModel` (edycja turnieju, czas trwania meczu z rewalidacją terminarza, wybór motywu)

### ETAP 7 – Terminarz, konflikty i szczegóły meczów
- [ ] `ScheduleFragment` + `ScheduleViewModel` + `MatchAdapter` (lista chronologiczna, filtry statusu i drużyny)
- [ ] `MatchFormDialogFragment` (wybór drużyn, date/time picker, boisko, kontrola konfliktów i par)
- [ ] `MatchDetailActivity` + `MatchDetailViewModel` (podgląd, edycja danych, atomowy zapis wyniku, potwierdzenie przy zmianie na zaplanowany, zachowanie stanu po obrocie)

### ETAP 8 – Wyniki i tabela ligowa
- [ ] `StandingsFragment` + `StandingsViewModel` + `StandingsAdapter`
- [ ] Wyróżnienie lidera i punktów, pełne 10 kolumn, przewijanie poziome na wąskich ekranach, legenda

### ETAP 9 – Kopie zapasowe, udostępnianie i dane demonstracyjne
- [ ] Eksport i import JSON przez systemowy Storage Access Framework (`CreateDocument` / `OpenDocument`)
- [ ] Walidacja kopii przed nadpisaniem i dialog potwierdzenia
- [ ] Udostępnianie tabeli ligowej i terminarza przez `Intent.ACTION_SEND`
- [ ] Ładowanie danych demonstracyjnych z potwierdzeniem nadpisania

### ETAP 10 – Dopracowanie interfejsu, jasny i ciemny motyw, Lint
- [ ] Weryfikacja kontrastu, dostępności (`contentDescription`), przewijania w poziomie i orientacji poziomej
- [ ] Czyszczenie zbędnych zasobów szablonowych
- [ ] Uruchomienie `lintDebug` i usunięcie błędów/ostrzeżeń

### ETAP 11 – Testy integracyjne, emulator i raport testów
- [ ] Testy integracyjne Room (`TournamentDatabaseTest`) oraz UI Espresso (`MainActivityUiTest`)
- [ ] Uruchomienie `assembleDebug`, `testDebugUnitTest`, `lintDebug`
- [ ] Uruchomienie na emulatorze `Medium_Phone_API_37.0`, `connectedDebugAndroidTest`, weryfikacja funkcjonalna i zrzuty ekranu
- [ ] Sporządzenie `TEST_REPORT.md` z rzeczywistymi wynikami

### ETAP 12 – Dokumentacja końcowa i przygotowanie APK
- [ ] `README.md`, `ARCHITECTURE.md`, aktualizacja `DECISIONS.md` i `CHANGELOG.md`
- [ ] Komplet dokumentów i diagramów w `docs/` (UML, klasy, ERD, architektura, nawigacja, algorytm, cykl życia, instrukcje, scenariusze)
- [ ] Kompletna dokumentacja LaTeX w `docs/latex/main.tex` + instrukcja kompilacji
- [ ] Końcowa weryfikacja APK debug i czystości repozytorium Git
