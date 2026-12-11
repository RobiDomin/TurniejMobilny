# CHANGELOG.md – Historia zmian

Wszystkie istotne zmiany w projekcie **TurniejMobilny** są dokumentowane w tym pliku zgodnie z konwencją [Keep a Changelog](https://keepachangelog.com/pl/1.0.0/).

## [Unreleased]

### Poprawiono

- Sumowanie bramek, bilansu i punktów, szerokość kolumn liczbowych i kontrast pozycji lidera w jasnej tabeli.
- Sprawdzanie czasu spotkania, przynależności drużyn, zmiany stron rozegranego meczu i danych przekazywanych do zapisu wyniku.
- Ścisłe odczytywanie kopii JSON do 16 MiB, zapis i odczyt SAF w tle oraz zachowanie istniejącego turnieju przy nieudanej podmianie.
- Przydzielanie lokalnych identyfikatorów po imporcie lub podmianie danych demo.
- Odtwarzanie formularzy i potwierdzeń, działanie Wstecz, obsługę klawiatury oraz dostęp do eksportu JSON z Tabeli.
- Izolację bazy w Espresso. Dodano regresje dla logiki, transakcji i odtwarzania ekranów.


## [1.0.0] – 2026-12-11

### Added
- Kompletna konfiguracja projektu Android (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`, AGP `9.5.3`, Room `2.7.2` + KSP `2.3.6`, Material Design 3, ViewBinding, Gson).
- Warstwa bazy danych Room (`TournamentEntity`, `TeamEntity`, `MatchEntity`, `TournamentDao`, `TeamDao`, `MatchDao`, `TournamentDatabase`) z kluczami obcymi `CASCADE`, indeksami i transakcyjnym repozytorium `TournamentRepositoryImpl`.
- Czysta warstwa domenowa: `StandingsCalculator` (punktacja W=3/R=1/P=0 i 5 kryteriów sortowania), `TournamentValidator`, `TeamValidator`, `MatchValidator` (kontrola samomeczów, par, konfliktów boiskowych i czasowych), `ScoreParser`.
- Serializacja i pełna walidacja kopii zapasowej JSON (`BackupModels`, `BackupJsonSerializer`, `BackupValidator`) oraz integracja ze Storage Access Framework.
- Fabryka danych demonstracyjnych `DemoDataFactory` („Puchar Miasta”, 4 drużyny, 6 meczów).
- Interfejs Material Design 3 w języku polskim z obsługą motywu jasnego, ciemnego i systemowego: `MainActivity`, `HomeFragment`, `TeamsFragment`, `ScheduleFragment`, `MatchFormDialogFragment`, `MatchDetailActivity`, `StandingsFragment`, `SettingsActivity`.
- Udostępnianie tabeli ligowej i terminarza przez systemowy `Intent.ACTION_SEND`.
- 26 testów jednostkowych JVM, 4 testy instrumentowane Room + Espresso na emulatorze Android 17 oraz pełna dokumentacja projektowa i źródła LaTeX w `docs/`.

### Fixed
- Rozwiązano obsługę zakotwiczenia `Snackbar` w `activity_main.xml` przez użycie `CoordinatorLayout` nad `BottomNavigationView`, aby komunikaty nie zasłaniały dolnej nawigacji.
- Zaktualizowano `espresso-core` do wersji `3.7.0` dla zgodności refleksji zdarzeń wejścia na Android 17 (API 37).
- Poprawiono symetrię RTL, usunięto nadmiarowy overdraw i prywatną ikonę powrotu w analizie statycznej Lint.
