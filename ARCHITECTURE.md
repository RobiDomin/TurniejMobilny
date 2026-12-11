# ARCHITECTURE.md – Architektura aplikacji TurniejMobilny

## 1. Założenia architektoniczne

Aplikacja **TurniejMobilny** została zaprojektowana zgodnie ze wzorcem **MVVM (Model–View–ViewModel) + Repository** w architekturze jednokierunkowego przepływu danych (UDF – *Unidirectional Data Flow*) oraz w podejściu **offline-first**.

Kluczowe zasady:
1. **Czysta warstwa domenowa i kopii zapasowej (`domain/`, `backup/`):** brak zależności od klas Android SDK (`Context`, `View`, `org.json`). Cała logika tabeli ligowej, walidacji i parsowania JSON może być testowana w szybkich testach JVM (`testDebugUnitTest`).
2. **Jedno źródło prawdy (Single Source of Truth):** wszystkie dane turniejowe są zapisywane w lokalnej bazie SQLite przez **Room** i obserwowane reaktywnie przez `Flow` / `StateFlow`.
3. **Brak przechowywanej tabeli ligowej w bazie:** tabela klasyfikacyjna jest obliczana dynamicznie na podstawie rozegranych spotkań przez `StandingsCalculator`, co eliminuje ryzyko niespójności po edycji lub usunięciu wyniku czy drużyny.
4. **Kontener zależności `AppContainer`:** lekka inicjalizacja zależności w klasie `TurniejMobilnyApp` (`Application`) bez zbędnego narzutu dużych frameworków DI.

---

## 2. Struktura pakietów (`com.example.turniejmobilny`)

| Pakiet | Rola i główne klasy |
| :--- | :--- |
| `domain/model` | Czyste modele domenowe: `Tournament`, `Team`, `Match`, `MatchWithTeams`, `StandingsRow`, `MatchStatus`, `MatchFilter`, `ValidationResult`, `OperationResult`. |
| `domain/standings` | `StandingsCalculator` – deterministyczny algorytm punktacji i 5-poziomowego sortowania tabeli ligowej. |
| `domain/validation` | `TournamentValidator`, `TeamValidator`, `MatchValidator`, `ScoreParser` – wszystkie reguły integralności turnieju i terminarza. |
| `backup` | `BackupModels`, `BackupFile`, `BackupJsonSerializer`, `BackupValidator` – serializacja Gson i ścisła walidacja struktury kopii zapasowej JSON. |
| `data/local` | Encje Room (`TournamentEntity`, `TeamEntity`, `MatchEntity`), konwertery (`Converters`), mappery (`EntityMappers`), DAO (`TournamentDao`, `TeamDao`, `MatchDao`) oraz `TournamentDatabase`. |
| `data/preferences` | `ThemeMode`, `ThemePreferences` – utrwalanie wyboru motywu (Systemowy/Jasny/Ciemny) w `SharedPreferences`. |
| `data/demo` | `DemoDataFactory` – generator spójnego zestawu demonstracyjnego „Puchar Miasta”. |
| `data/repository` | `TournamentRepository`, `TournamentRepositoryImpl` – operacje transakcyjne Room (`withTransaction`), łączenie strumieni `Flow` i koordynacja walidacji. |
| `ui/home` | `HomeFragment`, `HomeViewModel`, `TournamentFormDialogFragment` – ekran powitalny, podsumowanie turnieju, pasek postępu, najbliższy mecz, skrócona tabela. |
| `ui/teams` | `TeamsFragment`, `TeamsViewModel`, `TeamAdapter`, `TeamFormDialogFragment` – lista drużyn, dodawanie, edycja i kaskadowe usuwanie z potwierdzeniem. |
| `ui/schedule` | `ScheduleFragment`, `ScheduleViewModel`, `MatchAdapter`, `MatchFormDialogFragment` – chronologiczny terminarz, filtry i walidacja konfliktów. |
| `ui/match` | `MatchDetailActivity`, `MatchDetailViewModel` – szczegóły spotkania, atomowe wprowadzanie i cofanie wyników, `SavedStateHandle`. |
| `ui/standings` | `StandingsFragment`, `StandingsViewModel`, `StandingsAdapter` – karta lidera, 10-kolumnowa tabela ligowa, przewijanie poziome i udostępnianie. |
| `ui/settings` | `SettingsActivity`, `SettingsViewModel` – edycja turnieju i czasu trwania meczu, przełącznik motywu, eksport/import JSON (SAF), dane demo i udostępnianie. |
| `util` | `DateTimeFormatterUtil`, `ShareFormatter`, `AppViewModelFactory`. |

---

## 3. Przepływ danych i reaktywność

```text
SQLite (Room)
   │  Flow<Entity?> / Flow<List<Entity>>
   ▼
TournamentRepositoryImpl  ◄── Walidacja (domain/validation, backup)
   │  Flow<DomainModel> (combine + flatMapLatest + StandingsCalculator)
   ▼
ViewModel (StateFlow<UiState> + SharedFlow<Event>)
   │  repeatOnLifecycle(Lifecycle.State.STARTED)
   ▼
Activity / Fragment (ViewBinding + RecyclerView ListAdapter)
```

- Każda modyfikacja w bazie (`insert`, `update`, `delete`, `importBackup`, `loadDemoData`) wykonuje się w jawnej transakcji Room (`database.withTransaction`), a po zatwierdzeniu Room automatycznie emituje nowe migawki do aktywnych strumieni `Flow`.
- Dzięki temu zmiana wyniku w `MatchDetailActivity` lub usunięcie drużyny w `TeamsFragment` natychmiast aktualizuje statystyki na `HomeFragment`, listę spotkań w `ScheduleFragment` oraz pozycje w `StandingsFragment`.

---

## 4. Schemat i integralność bazy danych

Szczegółowy diagram ERD znajduje się w [`docs/diagrams/erd.md`](docs/diagrams/erd.md).

- **`tournaments`**: przechowuje aktywny turniej (`id`, `name`, `discipline`, `dateIso`, `matchDurationMinutes`).
- **`teams`**: powiązana kluczem obcym `tournamentId -> tournaments(id)` (`ON DELETE CASCADE`). Unikalny indeks złożony `(tournamentId, normalizedName)` zapobiega duplikatom nazw również na poziomie SQLite.
- **`matches`**: powiązana trzema kluczami obcymi (`tournamentId -> tournaments(id)`, `homeTeamId -> teams(id)`, `awayTeamId -> teams(id)`) z `ON DELETE CASCADE` oraz indeksami na `tournamentId`, `homeTeamId`, `awayTeamId` i `startTimeEpochMillis`.
- Eksport schematu Room jest włączony (`app/schemas/com.example.turniejmobilny.data.local.TournamentDatabase/1.json`), bez stosowania destrukcyjnych migracji.

Repozytorium sprawdza jednorundowe pary, drużyny tego samego turnieju i kolizje w transakcjach. Import oraz demo przydzielają lokalne identyfikatory i przepisują referencje z kopii bez zmiany formatu JSON v1. Storage Access Framework przekazuje dostęp do konkretnego URI. Odczyt i zapis odbywają się na dispatcherze IO, a parser sprawdza składnię JSON i limit 16 MiB w bajtach.
