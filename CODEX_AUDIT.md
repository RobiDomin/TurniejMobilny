# Niezależny audyt techniczny TurniejMobilny

## 1. Stan przed audytem

Audyt rozpoczęto 11 grudnia 2026 r. na czystym drzewie Git `main` przy commicie `6be5f4a`. Gałąź lokalna `codex/audyt-techniczny` zabezpiecza punkt wyjścia. Specyfikacją jest [REQUIREMENTS.md](REQUIREMENTS.md). Projekt zawierał kompletny kod aplikacji, schemat Room v1, pięć diagramów, źródło LaTeX i osiem ilustracji z wcześniejszej demonstracji. W repozytorium bazowym nie było skompilowanego PDF ani osobnego materiału demonstracyjnego poza danymi demo, zrzutami i instrukcją.

## 2. Macierz zgodności

Status „zgodne” oznacza potwierdzenie na podstawie kodu lub wskazanego testu. Macierz rozróżnia przypadki wykonane na urządzeniu od ścieżek zbadanych statycznie. Wyniki konkretnych przebiegów podano w sekcjach 6 i 7. Ścieżki Kotlin w tabeli są względne wobec `app/src/main/java/com/example/turniejmobilny`.

| Zakres REQUIREMENTS.md | Status po poprawkach | Implementacja | Testy i dowody | Niezgodność bazowa, poprawka lub krok do zamknięcia |
| --- | --- | --- | --- | --- |
| §1–2, §4, §12 · Android, jeden turniej ligowy, wspólne ekrany, ręczne planowanie, praca offline | Zgodne | `ui/MainActivity.kt`, `data/repository/TournamentRepositoryImpl.kt`, manifest | JVM, Room i nawigacja Espresso. Kontrola manifestu | Auto Backup wcześniej obejmował dane aplikacji. Wyłączono zapis automatyczny i wykluczono bazę oraz preferencje z reguł transferu. |
| §3 · Zespół i obowiązki | Dokumentacja | `README.md`, `docs/latex/main.tex` | Porównanie ze specyfikacją | Weryfikacja rzeczywistego podziału obowiązków należy do zespołu. |
| §5.1 · Utworzenie, edycja i wyświetlanie danych turnieju | Zgodne | `ui/home/TournamentFormDialogFragment.kt`, `ui/settings/SettingsActivity.kt`, `domain/validation/TournamentValidator.kt` | `TournamentValidatorTest`, `MainActivityUiTest` | Formularz tworzenia i pola ustawień traciły stan przy rekreacji. Dodano dialog zarządzany przez FragmentManager i odtworzenie edycji ustawień. |
| §5.2 · Lista i CRUD drużyn, pusta i powtórzona nazwa, ID | Zgodne | `ui/teams/`, `domain/validation/TeamValidator.kt`, `data/local/entity/TeamEntity.kt` | `TeamValidatorTest`, `TournamentDatabaseTest`, `MainActivityUiTest` | Stan edycji używa teraz dialogu w FragmentManager. Indeks utrzymuje unikalność znormalizowanej nazwy. |
| §5.2 · Potwierdzenie usunięcia drużyny, kaskada i przeliczenie | Zgodne | `TeamsFragment`, `TeamsViewModel`, `TournamentRepositoryImpl.deleteTeam`, `MatchEntity` | `cascadeDeleteTeamRemovesItsMatchesAndRecalculatesStandings`, `serializesConcurrentTeamAndMatchChecks` | Zapis porównuje aktualną liczbę usuwanych meczów z liczbą pokazaną w potwierdzeniu. |
| §5.3, §6 · Dodanie i edycja meczu, inne drużyny z tego samego turnieju, jedna para | Zgodne | `ui/schedule/MatchFormDialogFragment.kt`, `domain/validation/MatchValidator.kt`, repozytorium | `MatchValidatorTest`, `TournamentDatabaseTest` | Walidator sprawdza teraz przynależność rzeczywistą także w mieszanej liście. Edycja wyklucza edytowany mecz z kontroli konfliktów. |
| §5.3 · Termin, boisko, długość, konflikt na boisku lub drużyny | Zgodne | `MatchValidator`, `util/DateTimeFormatterUtil.kt`, `SettingsActivity` | `MatchValidatorTest`, `DateTimeFormatterUtilTest`, `TournamentDatabaseTest` | Odrzucenie przepełnionego końca i nieistniejącej godziny przy zmianie czasu. Sprawdzono północ, równe początki, granicę przedziału, spacje w nazwie i rewalidację po zmianie długości. |
| §5.3, §5.8 · Chronologia, filtry drużyny i statusu | Zgodne w kodzie | `data/local/dao/MatchDao.kt`, `ui/schedule/ScheduleViewModel.kt`, `ScheduleFragment` | Test nawigacji kontroluje obecność terminarza. Sortowanie SQL po czasie i ID, oba filtry w kodzie | Pełne kombinacje filtrów pozostają w scenariuszu ręcznym. |
| §5.4 · Wynik i korekta, atomowość, cofnięcie, odrzucanie niepoprawnych wartości | Zgodne | `ui/match/`, `ScoreParser`, `MatchValidator`, `MatchDao.updateMatchResult` | `ScoreParserTest`, `StandingsCalculatorTest`, `TournamentDatabaseTest` | Repozytorium odrzuca wynik podany z `SCHEDULED` zamiast go ignorować. Zmiana stron rozegranego meczu wymaga wcześniejszego cofnięcia statusu. |
| §5.5, §6 · Statystyki i pięć poziomów sortowania, wyniki 3/1/0, zespoły bez gier | Zgodne | `domain/standings/StandingsCalculator.kt`, `StandingsRow`, `StandingsFragment` | `StandingsCalculatorTest`, `DemoDataFactoryTest`, test kaskady i usunięcia meczu | Bilans, bramki i punkty akumulowane w `Long`. Komórki liczbowe rozszerzają się dla dużych wartości. |
| §5.6 · Szczegóły, status, boisko, termin i wynik | Zgodne w kodzie | `ui/match/MatchDetailActivity.kt`, `MatchDetailViewModel`, `MatchFormDialogFragment` | Warstwa danych w testach instrumentowanych. Scenariusz szczegółów i obrotu pozostaje w protokole | Rekreacja wyboru daty i czasu podłącza ponownie obsługę przycisku zatwierdzenia. |
| §5.7–5.8 · Udostępnianie tabeli i terminarza | Zgodne w kodzie | `ShareFormatter`, `schedule/`, `standings/`, `settings/` | `ShareFormatterTest` sprawdza treść | Potwierdzono podglądy tabeli i terminarza w systemowym Share na API 30. Odbiornik zewnętrzny pozostaje oczekujący. |
| §5.7–5.8 · Eksport, import i bezpieczeństwo danych po błędzie | Zgodne w kodzie, test transakcji | `SettingsActivity`, `SettingsViewModel`, `BackupFile`, `BackupJsonSerializer`, `BackupValidator`, repozytorium | JVM konfrontuje dane uszkodzone i graniczne. Room testuje import, zachowanie danych po błędzie zapisu i nowe lokalne ID | Ścisłe parsowanie, kontrola limitu 16 MiB w bajtach, UTF-8 i zapis poza UI. Na API 30 potwierdzono wybór, anulowanie, przywrócenie i odrzucenie błędnego pliku. |
| §5.7, §15 · Demo 4 drużyny, 6 spotkań, remis i zaplanowane | Zgodne | `data/demo/DemoDataFactory.kt`, `HomeViewModel`, `SettingsViewModel` | `DemoDataFactoryTest`, `MainActivityUiTest`, `TournamentDatabaseTest` | Ekran Start tworzy demo tylko przy braku turnieju. Zastąpienie z Ustawień wymaga potwierdzenia. |
| §5.8 · Nawigacja, główne widoki i eksport z Tabeli | Zgodne w kodzie | `MainActivity`, `StandingsFragment`, `SettingsActivity` | Przejścia po zakładkach i Wstecz w Espresso | Dodano przycisk eksportu, który bezpośrednio uruchamia systemowy selektor zapisu tego samego JSON co Ustawienia. |
| §7 · Użyteczność, dostępność, skala tekstu, klawiatura i obsługa błędów | Częściowe pokrycie | Layouty Views/XML, zasoby Material 3, `StandingsAdapter`, formularze | Lint, testy widoczności i stanu. Brak pełnego protokołu czytnika ekranu i pomiaru kontrastu | Poszerzono komórki tabeli, poprawiono kontrast lidera i uwzględniono IME w szczegółach i ustawieniach. Pozostaje test TalkBack, skali i orientacji na urządzeniu. |
| §7 · Trwałość, zmiany konfiguracji i motyw | Zgodne w kodzie, częściowe pokrycie urządzeniowe | Room v1, `ThemePreferences`, `MainActivity`, `MatchDetailViewModel`, dialogi | Test ponownego otwarcia bazy i odtworzenia formularzy | Zmianę motywu oraz ubicie procesu aplikacji rozliczono osobno od testu zamknięcia bazy. |
| §7–8 · API 26, Android SDK, Room, Kotlin, Views/XML, Material 3, ViewModel i korutyny | Zgodne w konfiguracji | `app/build.gradle.kts`, `libs.versions.toml`, manifest, GIT i wrapper | Kompilacja, Lint, emulator API 30. API 26 wymaga własnego obrazu lub telefonu | Sprawdzono lokalny JDK daemona 21 i JNI/SDK w kompilacji. Brak uruchomienia na minimalnym API. |
| §9–10 · Schemat lokalny, spójność referencji, warstwy i obliczana tabela | Zgodne w obsługiwanych wejściach | `TournamentDatabase`, encje, DAO, repozytorium i walidatory | KSP, schema v1, testy równoległości, usuwania, ponownego otwarcia i cofnięcia transakcji | Klucze obce SQLite gwarantują istnienie powiązań i kaskady. Przynależność do turnieju i para są kontrolowane w transakcji repozytorium. |
| §11 · Testy automatyczne i protokół demonstracyjny | Częściowe | `app/src/test`, `app/src/androidTest`, `TEST_REPORT.md`, `docs/test-scenarios.md` | Testy algorytmu przekraczają wymagane minimum, oryginalne zrzuty znajdują się w repozytorium | Ręczny pełny cykl i niepokryte systemowe okna według protokołu na końcu. |
| §13–14 · Rozszerzenia i inspiracja | Poza zakresem wersji | `REQUIREMENTS.md`, `docs/diagrams/use-case.md` | Porównanie zakresów dokumentacji | Funkcje przyszłe pozostają opisane jako rozszerzenia. Tournify jest źródłem inspiracji funkcjonalnej. |
| §15–16 · Materiały akademickie i źródła | Źródła, diagramy i PDF są dostępne | `docs/latex/main.tex`, `docs/diagrams/`, `README.md`, `docs/screenshots/` | Zgodność treści z kodem, sekcja 12 | Wynik kompilacji PDF i zakończenie demonstracji rozlicza sekcja 15. |

## 3. Potwierdzone problemy i klasyfikacja

| Priorytet | Objaw i odtworzenie | Miejsce i przyczyna | Wpływ | Poprawka oraz dowód |
| --- | --- | --- | --- | --- |
| P0 | Zestaw Espresso na urządzeniu z uprzednio zapisanym turniejem | Bazowy `MainActivityUiTest.clearDatabase` wywoływał `clearAllTables` na głównej bazie | Usunięcie turnieju z urządzenia testowego | `AuditTestRunner` podstawia bazę Room w pamięci, a test czyści tylko tę bazę. Bazowe testy uruchomiono w osobnym AVD. |
| P1 | Dwie wygrane drużyny z wynikiem `Int.MAX_VALUE` przy drużynie z taką samą liczbą punktów | `StandingsCalculator`, `StandingsRow`. Przepełnienie bramek i bilansu | Fałszywy bilans i pozycja | Akumulacja i porównania w `Long`. Test graniczny odtwarza błąd na kodzie bazowym. |
| P1 | Termin na końcu zakresu `Long`; drużyna z obcego turnieju w liście walidacji | `MatchValidator.validateMatch` sprawdzał dodatniość czasu i samą obecność ID | Przepełniony koniec spotkania omijał konflikty, a walidator domeny akceptował obcą referencję | Kontrola zakresu sumy i przynależności. Dwa testy regresji nie przeszły bazowo. |
| P1 | Przestawienie stron po zapisaniu wyniku, np. 3:1. Przekazanie wyniku przy `SCHEDULED` do repozytorium | `TournamentRepositoryImpl.updateMatchMetadata` przepisywał bramki do nowych stron. `updateMatchResult` zerował argumenty przed walidacją | Punkty przypisane innej drużynie albo przyjęcie nieprawidłowego wywołania | Wcześniejsze cofnięcie wyniku przy zmianie stron i ścisła walidacja przekazanego statusu. Test `rejectsReassigningPlayedScoreAndRejectsScoresOnScheduledMatch`. |
| P1 | Stary identyfikator po imporcie lub ponownym demo; kopia z dużym ID źródłowym | `TournamentRepositoryImpl.importBackup/loadDemoData` wstawiał identyfikatory źródłowe w kolumny `AUTOINCREMENT` | Otwarte szczegóły mogły odnosić się do nowego spotkania. Wartość graniczna mogła wyczerpać licznik zapisu | Przydzielanie nowych lokalnych ID, mapowanie relacji i kolejności źródłowej w transakcji. Test importu i ponownego zapisu. |
| P1 | Komentarz w prawidłowej poza tym kopii, duże wejście lub powolny dostawca dokumentów | `JsonParser.parseString` czytał składnię łagodnie, `SettingsActivity` czytała bez limitu na wątku UI, a walidacja pełnej listy była kwadratowa | Przyjęcie błędnej składni, możliwość zamrożenia i znacznego zużycia pamięci | Rygorystyczny Gson, IO w ViewModel, limit 16 MiB, kontrola UTF-8, liniowa walidacja nazw i sortowanie terminarza przed pojedynczym przejściem. Test komentarza nie przeszedł bazowo. |
| P1 | Gotowe dane istnieją, lecz widok Ustawień jeszcze ich nie odczytał; szybkie ponowienie demo z ekranu Start | Wcześniej decyzję o nadpisaniu podejmowano na podstawie `uiState` lub braku widocznego turnieju | Podmiana danych bez świadomego potwierdzenia | Ustawienia zawsze potwierdzają podmianę, a Start sprawdza rzeczywistą bazę wewnątrz transakcji. Testy `keepsSettingsDraftAndOverwriteConfirmationAfterRecreation` i `remapsImportedIdsAndNeverReusesOldMatchIdWhenReplacingTournament`. |
| P1 | System tworzy Auto Backup zgodnie ze swoimi ustawieniami | Manifest dopuszczał Auto Backup, reguły z szablonu nie wykluczały plików | Dane mogły podlegać automatycznej kopii systemowej wbrew opisanemu lokalnemu modelowi | `allowBackup=false` i wykluczenia bazy oraz preferencji. Sprawdzenie scalonego manifestu i reguł. |
| P2 | Skonfigurowano nieistniejącą godzinę lokalną przejścia na czas letni | `DateTimeFormatterUtil` automatycznie przesuwał godzinę | Zapis meczu z inną godziną niż wybrana | Komunikat dla luki, pierwsze wystąpienie godziny przy jesiennej zmianie oraz zachowanie oryginalnego znacznika przy niezmienionym terminie. Test w `Europe/Warsaw`. |
| P2 | Rekreacja formularza turnieju, drużyny, edycji ustawień lub potwierdzenia importu/demo | Dialogi były powiązane ze starą aktywnością, stan Ustawień wypełniał pola ponownie | Utrata danych roboczych lub prośby o potwierdzenie | `DialogFragment` i odtwarzanie stanu formularzy, potwierdzenie w `StateFlow` ViewModel. Dwa scenariusze Espresso. |
| P2 | Podczas potwierdzenia usunięcia zmienia się liczba meczów drużyny | Pytanie o liczbę i kasowanie dzieliły dwie operacje | Kasowanie dotyczyło innego zestawu niż przedstawiona liczba | Porównanie liczby w transakcji kasowania. Test równoczesnych zmian. |
| P2 | Bardzo duże wyniki w wąskich kolumnach. Wstecz w Tabeli opuszczało główną aktywność | Stałe szerokości w XML. Brak obsługi Wstecz dla zakładek | Odcięte cyfry i przerwanie nawigacji | Szerokość komórek na podstawie treści i zgodny nagłówek. Wstecz wraca do Startu, co sprawdza Espresso. |
| P2 | Użytkownik szuka opcji eksportu opisanej w §5.8 w widoku Tabela | Bazowy ekran oferował tylko udostępnianie tekstowe, a eksport JSON był dostępny przez Ustawienia | Dodatkowe przejście przez Ustawienia i niezgodność z przepływem | Dodano eksport JSON z Tabeli przy użyciu tego samego kontraktu SAF. |
| P2 | Słabo widoczny numer pozycji lidera w jasnej tabeli | Zasób leader_gold miał kontrast 2,21:1 na leader_card_bg | Numer pozycji był trudny do odczytania | Zmieniono odcień na 5,60:1, a test zasobów sprawdza próg 4,5:1 dla obu motywów. [Kryterium kontrastu](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) |
| P3 | Lint bazowo raportuje niewykorzystywane zasoby, propozycje aktualizacji, odmianę liczebników i składanie napisów | Zasoby interfejsu oraz katalog zależności | Niewielki dług utrzymaniowy | Uporządkowano martwe metody DAO i repozytorium po ujednoliceniu podmiany turnieju. Ostrzeżenia dotyczące aktualizacji nie uzasadniają masowej zmiany zależności. |

## 4. Wykonane poprawki

Zastąpienie turnieju importem lub danymi demonstracyjnymi usuwa poprzedni turniej i odtwarza dane w jednej transakcji. Room generuje lokalne klucze, a repozytorium tłumaczy referencje z dokumentu. Test z błędem wymuszonym przez wyzwalacz SQLite odróżnia rzeczywisty rollback po rozpoczęciu zapisu od samego odrzucenia przed transakcją. Błędy zapisu SQLite zwracają polski komunikat. Pomocnicza walidacja i kalkulator pozostają niezależne od Android SDK.

Poprawiono arytmetykę tabeli, wydajność walidacji pełnego terminarza, obsługę plików i rekreację formularzy. Testy interfejsu używają pamięciowej bazy, a test trwałości otwiera ponownie odrębny plik. Projekt nadal korzysta z Room v1 i JSON v1.

## 5. Zmienione pliki

### Aplikacja i konfiguracja

- [app/build.gradle.kts](app/build.gradle.kts)
- [app/src/main/AndroidManifest.xml](app/src/main/AndroidManifest.xml)
- [app/src/main/java/com/example/turniejmobilny/AppContainer.kt](app/src/main/java/com/example/turniejmobilny/AppContainer.kt)
- [app/src/main/java/com/example/turniejmobilny/TurniejMobilnyApp.kt](app/src/main/java/com/example/turniejmobilny/TurniejMobilnyApp.kt)
- [app/src/main/java/com/example/turniejmobilny/backup/BackupFile.kt](app/src/main/java/com/example/turniejmobilny/backup/BackupFile.kt)
- [app/src/main/java/com/example/turniejmobilny/backup/BackupJsonSerializer.kt](app/src/main/java/com/example/turniejmobilny/backup/BackupJsonSerializer.kt)
- [app/src/main/java/com/example/turniejmobilny/backup/BackupValidator.kt](app/src/main/java/com/example/turniejmobilny/backup/BackupValidator.kt)
- [app/src/main/java/com/example/turniejmobilny/data/local/dao/MatchDao.kt](app/src/main/java/com/example/turniejmobilny/data/local/dao/MatchDao.kt)
- [app/src/main/java/com/example/turniejmobilny/data/local/dao/TeamDao.kt](app/src/main/java/com/example/turniejmobilny/data/local/dao/TeamDao.kt)
- [app/src/main/java/com/example/turniejmobilny/data/repository/TournamentRepository.kt](app/src/main/java/com/example/turniejmobilny/data/repository/TournamentRepository.kt)
- [app/src/main/java/com/example/turniejmobilny/data/repository/TournamentRepositoryImpl.kt](app/src/main/java/com/example/turniejmobilny/data/repository/TournamentRepositoryImpl.kt)
- [app/src/main/java/com/example/turniejmobilny/domain/model/StandingsRow.kt](app/src/main/java/com/example/turniejmobilny/domain/model/StandingsRow.kt)
- [app/src/main/java/com/example/turniejmobilny/domain/standings/StandingsCalculator.kt](app/src/main/java/com/example/turniejmobilny/domain/standings/StandingsCalculator.kt)
- [app/src/main/java/com/example/turniejmobilny/domain/validation/MatchValidator.kt](app/src/main/java/com/example/turniejmobilny/domain/validation/MatchValidator.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/MainActivity.kt](app/src/main/java/com/example/turniejmobilny/ui/MainActivity.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/home/HomeFragment.kt](app/src/main/java/com/example/turniejmobilny/ui/home/HomeFragment.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/home/HomeViewModel.kt](app/src/main/java/com/example/turniejmobilny/ui/home/HomeViewModel.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/home/TournamentFormDialogFragment.kt](app/src/main/java/com/example/turniejmobilny/ui/home/TournamentFormDialogFragment.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/match/MatchDetailActivity.kt](app/src/main/java/com/example/turniejmobilny/ui/match/MatchDetailActivity.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/schedule/MatchFormDialogFragment.kt](app/src/main/java/com/example/turniejmobilny/ui/schedule/MatchFormDialogFragment.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/schedule/ScheduleFragment.kt](app/src/main/java/com/example/turniejmobilny/ui/schedule/ScheduleFragment.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/settings/SettingsActivity.kt](app/src/main/java/com/example/turniejmobilny/ui/settings/SettingsActivity.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/settings/SettingsViewModel.kt](app/src/main/java/com/example/turniejmobilny/ui/settings/SettingsViewModel.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/standings/StandingsAdapter.kt](app/src/main/java/com/example/turniejmobilny/ui/standings/StandingsAdapter.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/standings/StandingsFragment.kt](app/src/main/java/com/example/turniejmobilny/ui/standings/StandingsFragment.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/teams/TeamFormDialogFragment.kt](app/src/main/java/com/example/turniejmobilny/ui/teams/TeamFormDialogFragment.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/teams/TeamsFragment.kt](app/src/main/java/com/example/turniejmobilny/ui/teams/TeamsFragment.kt)
- [app/src/main/java/com/example/turniejmobilny/ui/teams/TeamsViewModel.kt](app/src/main/java/com/example/turniejmobilny/ui/teams/TeamsViewModel.kt)
- [app/src/main/java/com/example/turniejmobilny/util/DateTimeFormatterUtil.kt](app/src/main/java/com/example/turniejmobilny/util/DateTimeFormatterUtil.kt)
- [app/src/main/res/layout/fragment_standings.xml](app/src/main/res/layout/fragment_standings.xml)
- [app/src/main/res/layout/item_standings_row.xml](app/src/main/res/layout/item_standings_row.xml)
- [app/src/main/res/values/colors.xml](app/src/main/res/values/colors.xml)
- [app/src/main/res/values/strings.xml](app/src/main/res/values/strings.xml)
- [app/src/main/res/xml/backup_rules.xml](app/src/main/res/xml/backup_rules.xml)
- [app/src/main/res/xml/data_extraction_rules.xml](app/src/main/res/xml/data_extraction_rules.xml)

### Testy

- [app/src/androidTest/java/com/example/turniejmobilny/AuditTestRunner.kt](app/src/androidTest/java/com/example/turniejmobilny/AuditTestRunner.kt)
- [app/src/androidTest/java/com/example/turniejmobilny/MainActivityUiTest.kt](app/src/androidTest/java/com/example/turniejmobilny/MainActivityUiTest.kt)
- [app/src/androidTest/java/com/example/turniejmobilny/TournamentDatabaseTest.kt](app/src/androidTest/java/com/example/turniejmobilny/TournamentDatabaseTest.kt)
- [app/src/test/java/com/example/turniejmobilny/backup/BackupFileTest.kt](app/src/test/java/com/example/turniejmobilny/backup/BackupFileTest.kt)
- [app/src/test/java/com/example/turniejmobilny/backup/BackupValidatorTest.kt](app/src/test/java/com/example/turniejmobilny/backup/BackupValidatorTest.kt)
- [app/src/test/java/com/example/turniejmobilny/data/demo/DemoDataFactoryTest.kt](app/src/test/java/com/example/turniejmobilny/data/demo/DemoDataFactoryTest.kt)
- [app/src/test/java/com/example/turniejmobilny/domain/standings/StandingsCalculatorTest.kt](app/src/test/java/com/example/turniejmobilny/domain/standings/StandingsCalculatorTest.kt)
- [app/src/test/java/com/example/turniejmobilny/domain/validation/MatchValidatorTest.kt](app/src/test/java/com/example/turniejmobilny/domain/validation/MatchValidatorTest.kt)
- [app/src/test/java/com/example/turniejmobilny/domain/validation/ScoreParserTest.kt](app/src/test/java/com/example/turniejmobilny/domain/validation/ScoreParserTest.kt)
- [app/src/test/java/com/example/turniejmobilny/util/DateTimeFormatterUtilTest.kt](app/src/test/java/com/example/turniejmobilny/util/DateTimeFormatterUtilTest.kt)

### Dokumentacja i PDF

- [ARCHITECTURE.md](ARCHITECTURE.md)
- [CHANGELOG.md](CHANGELOG.md)
- [CODEX_AUDIT.md](CODEX_AUDIT.md)
- [DECISIONS.md](DECISIONS.md)
- [README.md](README.md)
- [TASKS.md](TASKS.md)
- [TEST_REPORT.md](TEST_REPORT.md)
- [docs/android-lifecycle.md](docs/android-lifecycle.md)
- [docs/build-and-run.md](docs/build-and-run.md)
- [docs/diagrams/architecture.md](docs/diagrams/architecture.md)
- [docs/diagrams/class-diagram.md](docs/diagrams/class-diagram.md)
- [docs/diagrams/erd.md](docs/diagrams/erd.md)
- [docs/diagrams/navigation.md](docs/diagrams/navigation.md)
- [docs/latex/README.md](docs/latex/README.md)
- [docs/latex/main.pdf](docs/latex/main.pdf)
- [docs/latex/main.tex](docs/latex/main.tex)
- [docs/standings-algorithm.md](docs/standings-algorithm.md)
- [docs/test-scenarios.md](docs/test-scenarios.md)
- [docs/user-guide.md](docs/user-guide.md)

## 6. Wyniki przed poprawkami

| Sprawdzenie | Wynik niezależny |
| --- | --- |
| `assembleDebug` | Sukces po wymuszeniu ponownego wykonania zadań. APK bazowy zapisano w `build/codex-audit/baseline/app-debug.apk`. |
| `testDebugUnitTest` | 26/26, osiem klas, zero pominiętych. Kopia XML w `build/codex-audit/baseline/jvm/`. |
| `lintDebug` | 0 błędów, 31 ostrzeżeń. Kopia HTML/TXT/XML/SARIF w `build/codex-audit/baseline/`. |
| Instrumentacja oryginalnych APK | Po 4/4 na czystych emulatorach API 30 i 37. APK testowy z `assembleDebugAndroidTest`, wykonanie przez `adb shell am instrument -w -r` z oryginalnym runnerem. Logi `build/codex-audit/baseline/instrumentation-30.log` i `build/codex-audit/baseline/instrumentation-37.log`. |
| Nowe regresje na kodzie bazowym | 33 wykonane, 4 błędy: tabela, JSON ze składnią łagodną, wyjście końca meczu poza zakres czasu i drużyna z innego turnieju. Log `build/codex-audit/regression-before.log`, XML w `build/codex-audit/regression-before/`. |

Podstawowy log kompilacji to `build/codex-audit/baseline.log`. `environment.log` dokumentuje Gradle 9.6.0 i wersję JVM uruchamiającą wrapper (24) oraz wymaganie JDK 21 dla daemona. Oba wyniki instrumentacji potwierdzają cztery istniejące przypadki. Użyto własnych emulatorów audytowych.

## 7. Wyniki końcowe

| Polecenie | Wynik | Raport |
| --- | --- | --- |
| assembleDebug | Sukces | build/codex-audit/final-api37.log |
| testDebugUnitTest | 37/37, 10 klas, bez pominiętych | app/build/reports/tests/testDebugUnitTest/index.html |
| lintDebug | 0 błędów, 36 ostrzeżeń | app/build/reports/lint-results-debug.html |
| connectedDebugAndroidTest, API 30 | 12/12 | build/codex-audit/final-api30.log oraz kopia XML w build/codex-audit/final-api30/ |
| connectedDebugAndroidTest, API 37 | 12/12 | build/codex-audit/final-api37.log oraz build/codex-audit/final-api37/html/index.html |

APK: app/build/outputs/apk/debug/app-debug.apk. SHA-256: 540F6625ABAE14FA70E42A2BB191BD1B8CA6F232CA8194289DF7EBC1B74FF36C.

Na API 30 wykonano eksport z Tabeli, anulowanie importu, poprawny import i odrzucenie uszkodzonego pliku. Zapisano podgląd tekstu w systemowym Share, odtworzono nazwę po force-stop i przełączono motyw. W szczegółach spotkania odrzucono wynik ujemny, odtworzono szkic po obrocie i po korekcie wyniku potwierdzono zmianę lidera tabeli. Cofnięcie wyniku po potwierdzeniu przywróciło poprzedniego lidera. Dodano i edytowano drużynę, odrzucono konflikt boiska o 10:00 i zapisano spotkanie po zmianie na 13:00. Dowody są w build/codex-audit/manual-export.log, manual-import-verified.log, manual-share.log i manual-persistence-theme.log, manual-score.log, manual-revert-share.log, manual-teams-schedule.log i manual-new-match.log. Pełny zakres rozlicza [protokół](docs/test-scenarios.md). APK i testy uruchomiono bez zmiany deklarowanych wersji zależności. Błędy dziennika cache Gradle w próbach pośrednich nie wystąpiły w wynikach końcowych zadań.

## 8. Ocena architektury

MVVM i Repository działają w normalnych wejściach aplikacji. Room udostępnia strumienie, ViewModel modeluje stan przez `StateFlow`, a cykl życia widoku steruje kolekcją przez `repeatOnLifecycle`. `SavedStateHandle` przechowuje robocze pola wyniku i filtry. Domena pozostaje dostępna w testach JVM. Naprawiono formularze trzymane przez zwykły dialog, a dłuższe obliczanie tabeli przeniesiono poza główny dispatcher. Kilka niezależnych strumieni nadal może chwilowo reprezentować różne odczyty po jednej transakcji. Zdarzenia jednorazowe wysłane podczas braku aktywnego kolektora mogą zniknąć, choć potwierdzenie podmiany zapisano jako stan.

Zależności skompilowano w zadeklarowanych wersjach. KSP generuje Room na AGP 9.5.3 z wbudowanym Kotlinem. Katalog deklaruje też biblioteki pomocnicze testów korutyn, Room i arch-core, które nie dodają pokrycia przez samą obecność. Aktualizacja zależności wymaga własnego uzasadnienia i testu dla konkretnego problemu.

## 9. Ocena integralności danych

Trzy tabele mają klucze główne automatyczne, indeksy na kolumnach referencji i wyszukiwania oraz kaskady w kluczach obcych. SQLite wymusza znormalizowaną unikalność nazw, a repozytorium dodatkowo waliduje wszystkie biznesowe reguły w tej samej transakcji co modyfikacja. Pojedynczy SQL zapisuje status i obie bramki. `CASCADE` usuwa spotkania przy kasowaniu drużyny. Dynamiczna tabela nie wymaga migracji przy zmianie typu agregatów. Room zachowuje wersję 1 z eksportowanym schematem. Brak drugiej wersji schematu i brak fallbacku destrukcyjnego. Przyszła zmiana wymaga jawnej migracji i testu na danych v1.

## 10. Ocena algorytmu tabeli

Zliczanie meczów, W/R/P, bramek i punktów zweryfikowano dla obu stron, remisów, korekty wyniku, usuwania i drużyn bez rozegranych spotkań. Wyłącznie poprawne rozegrane mecze trafiają do agregacji. Kolejność to punkty, bilans i bramki zdobyte malejąco, następnie nazwa według polskiego `Collator` i ID rosnąco. Po zmianie sumy ekstremalne mieszczą się w `Long`, a pojedynczy wynik nadal mieści się w `Int`. Czas kalkulatora wynosi O(M + T log T), a pamięć dodatkowa O(T).

## 11. Ocena bezpieczeństwa

Dostęp do plików odbywa się przez przyznany przez system URI, z kontrolą wielkości i kodowania. Import nie zmienia bazy przed walidacją i potwierdzeniem. Transakcja zachowuje dane przy błędzie zapisu. Uprawnienie INTERNET oraz szerokie uprawnienia pamięci nie są deklarowane. Jedyna jawnie eksportowana aktywność aplikacji to ekran uruchamiany przez launcher. Scalony manifest zawiera też techniczny chroniony uprawnieniem DUMP odbiornik AndroidX ProfileInstaller. Przeszukano nazwy plików w historii i treść śledzonych plików pod kątem typowych wzorców kluczy, bez trafień. Kopie systemowe bazy i preferencji są wyłączone w konfiguracji. Plik, który użytkownik sam umieści u dostawcy chmurowego SAF lub wyśle przez Share, podlega zasadom wybranej aplikacji. [Reguły Android Auto Backup](https://developer.android.com/identity/data/autobackup)

## 12. Ocena dokumentacji

Przeczytano dokumenty główne, instrukcje, opis cyklu życia i algorytmu, scenariusze, pięć diagramów oraz LaTeX. ERD pozostaje zgodny z wyeksportowanym schematem. Diagram klas wymagał typu `Long` dla agregatów i pokazania dwóch osobnych ról drużyny w meczu. Diagramy nawigacji i warstw uwzględniają dialogi oraz eksport JSON z Tabeli i Ustawień. Zrzuty z repozytorium pochodzą z wcześniejszej demonstracji. Tectonic skompilował [siedmiostronicowy PDF A4](docs/latex/main.pdf). Wyrenderowano i obejrzano wszystkie strony. Log latex-fonts.log ma ostrzeżenie o luźnym wierszu w akapicie technicznym, bez obciętych wierszy i brakujących znaków. Początkowa kompilacja nie powiodła się z powodu zasobów cache. Ponowienie w wydzielonej pamięci podręcznej pozwoliło zbudować dokument bez instalacji globalnej.

## 13. Pozostałe ryzyka

- API 26, TalkBack, skrajna skala czcionki, pełna demonstracja od zera oraz udostępnianie do aplikacji odbiorczej pozostają do sprawdzenia zgodnie z protokołem.
- Bazy utworzone przed audytem z ręcznie zaimportowanym skrajnym ID, które już wyczerpało sekwencję SQLite, wymagają przeniesienia danych kopią JSON do świeżej bazy. Aktualny import nie ustawia sekwencji identyfikatorami pliku.
- Kontrole jednej pary i przynależności do turnieju chronią ścieżki repozytorium. Kod przyszłych nowych zapisów powinien używać repozytorium zamiast bezpośrednich wywołań DAO.
- Eksport to zapis do systemowego dostawcy dokumentów. W razie błędu dostawca może pozostawić niekompletny plik docelowy, a lokalna baza pozostaje dostępna. Limit kopii wynosi 16 MiB. Duże zestawy oraz limit rozmiaru systemowego Intent warto sprawdzić w odrębnym pomiarze.

## 14. Zalecenia dla Antigravity i dalsze kroki

Dokończyć protokół demonstracji na API 26, test odbiorcy Share oraz kontrolę dostępności. Przy pierwszej zmianie schematu dodać test migracji z kopii istniejącej bazy v1. Jeśli powstanie kolejna ścieżka zapisu poza repozytorium, wprowadzić więzy par i przynależności na poziomie bazy wraz z migracją danych. W przyszłości można oprzeć widoki wymagające spójnej migawki na jednym transakcyjnym odczycie zamiast łączenia niezależnych emisji Room.

## 15. Gotowość do oddania

APK debug, dokumentacja PDF i zestaw danych demonstracyjnych są gotowe do prezentacji. Pełna gotowość do oddania według REQUIREMENTS.md wymaga domknięcia protokołu ręcznego i uzupełnienia go dowodami dla pozostałych scenariuszy. W pierwszej kolejności należy zademonstrować ręczne utworzenie turnieju z czterema drużynami i sześcioma meczami oraz sprawdzić minimalną wersję Androida na dostępnym urządzeniu.

## 16. Uzupełnienie uczelniane

Późniejszy [audyt zgodności z dokumentami prowadzącego](UNIVERSITY_COMPLIANCE.md) uzupełnia ocenę gotowości z sekcji 15. Zbadano obie oficjalne instrukcje. Na czystym emulatorze API 30 wykonano scenariusze obrony z ręcznym wpisaniem czterech drużyn i sześciu meczów. Wyniki i zrzuty przypisane do konkretnych prób są w [protokole](docs/defense/PROTOKOL.md). Osobno skompilowano czysty klon GitHuba i projekt rozpakowany z paczki B. Skrócono etykietę godziny, złożono uzupełniony PDF i przygotowano dwa pakiety. Autorzy uzupełniają podział prac. Próba API 26 i pełna dostępność pozostają otwarte. Bieżące polecenia i statusy opisuje [raport testów](TEST_REPORT.md).
