# TurniejMobilny

Natywna aplikacja mobilna na system Android (Kotlin, Android Views + XML, Material Design 3, Room, MVVM + Repository) do kompleksowej organizacji amatorskiego turnieju piłkarskiego rozgrywanego systemem ligowym „każdy z każdym” – działająca w **100% offline**.

Projekt realizowany w ramach przedmiotu **Systemy urządzeń mobilnych** na **WSB Merito w Chorzowie** (Dominik Faulhaber, Marek Jóskowiak, Mateusz Baran).

---

## Główne funkcjonalności

- **Zarządzanie turniejem:** utworzenie turnieju (nazwa, dyscyplina, data, domyślny czas trwania meczu 60 min) oraz edycja parametrów w ustawieniach z ponowną walidacją terminarza przy zmianie czasu trwania spotkania.
- **Zarządzanie drużynami:** dodawanie, edycja i usuwanie drużyn z walidacją pustych i zduplikowanych nazw (bez rozróżniania wielkości liter). Usunięcie drużyny posiadającej mecze wymaga potwierdzenia i kaskadowo usuwa powiązane spotkania oraz przelicza tabelę.
- **Terminarz i kontrola konfliktów:** ręczne planowanie meczów (wybór dwóch różnych drużyn, daty, godziny i boiska), wykrywanie kolizji boiskowych i czasowych drużyn, blokowanie powtarzających się par drużyn, chronologiczna lista oraz filtry statusu (`Wszystkie`, `Zaplanowane`, `Rozegrane`) i drużyny.
- **Szczegóły meczu i wyniki:** edycja metadanych meczu, wprowadzanie i korekta wyników (nieujemne liczby całkowite), atomowy zapis statusu `Rozegrany` z wynikiem oraz potwierdzenie przy cofaniu statusu do `Zaplanowany`.
- **Dynamiczna tabela ligowa:** obliczana na bieżąco z rozegranych spotkań (3 pkt za wygraną, 1 pkt za remis, 0 pkt za porażkę), sortowana według punktów, bilansu bramek, bramek zdobytych, nazwy alfabetycznie (polski `Collator`) i ID drużyny; obsługa wąskich ekranów przez przewijanie poziome.
- **Funkcje dodatkowe (offline-first):**
  - udostępnianie tabeli ligowej i terminarza w formie tekstowej (`Intent.ACTION_SEND`),
  - eksport i walidowany import kopii JSON do 16 MiB przez systemowy **Storage Access Framework**, bez uprawnień do całej pamięci,
  - opcjonalny zestaw danych demonstracyjnych **„Puchar Miasta”** (4 drużyny, 6 meczów),
  - tryb **jasny**, **ciemny** i **systemowy** oraz odporność na obrót ekranu.

---

## Zrzuty z wcześniejszej demonstracji (emulator Android 17 / API 37)

| Start (jasny) | Drużyny (jasny) | Terminarz (jasny) | Tabela (jasny) |
| :---: | :---: | :---: | :---: |
| ![Start](docs/screenshots/01_home_light.png) | ![Drużyny](docs/screenshots/02_teams_light.png) | ![Terminarz](docs/screenshots/03_schedule_light.png) | ![Tabela](docs/screenshots/04_standings_light.png) |

| Szczegóły meczu | Ustawienia | Start (ciemny) | Tabela (ciemny) |
| :---: | :---: | :---: | :---: |
| ![Szczegóły](docs/screenshots/05_match_detail_light.png) | ![Ustawienia](docs/screenshots/06_settings_light.png) | ![Start ciemny](docs/screenshots/07_home_dark.png) | ![Tabela ciemna](docs/screenshots/08_standings_dark.png) |

---

## Technologie

- **Język:** Kotlin (wbudowany w AGP `9.5.3`)
- **Interfejs:** Android Views i XML, ViewBinding, Material Design 3 (`1.12.0`), RecyclerView, ConstraintLayout
- **Architektura:** MVVM + Repository + ręczne DI (`AppContainer`), Kotlin Coroutines, `Flow` / `StateFlow`, `SavedStateHandle`
- **Baza danych:** Room `2.7.2` (SQLite) + KSP `2.3.6`
- **Serializacja JSON:** Gson `2.11.0`
- **Testy:** JUnit 4, Kotlinx Coroutines Test, AndroidX Room Testing, Espresso `3.7.0`
- **Wymagania systemowe:** Android 8.0+ (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`)

---

## Szybkie uruchomienie

Szczegółowa instrukcja znajduje się w [`docs/build-and-run.md`](docs/build-and-run.md).

### Wiersz poleceń (Windows)
```powershell
.\gradlew.bat assembleDebug --console=plain
.\gradlew.bat testDebugUnitTest --console=plain
.\gradlew.bat lintDebug --console=plain
```

Wygenerowany plik APK:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Dokumentacja projektu

- [Niezależny audyt techniczny](CODEX_AUDIT.md)
- [Skompilowana dokumentacja akademicka](docs/latex/main.pdf)

- [`REQUIREMENTS.md`](REQUIREMENTS.md) – specyfikacja wymagań projektowych
- [`ARCHITECTURE.md`](ARCHITECTURE.md) – opis architektury i przepływu danych
- [`DECISIONS.md`](DECISIONS.md) – uzasadnienie podjętych decyzji technicznych
- [`TASKS.md`](TASKS.md) – harmonogram i status etapów
- [`TEST_REPORT.md`](TEST_REPORT.md) – raport z testów automatycznych i zrzutów ekranu
- [`CHANGELOG.md`](CHANGELOG.md) – historia zmian
- [`docs/`](docs/) – diagramy UML/ERD/nawigacji, opis algorytmu, cyklu życia, instrukcja obsługi, scenariusze testowe oraz źródła dokumentacji w LaTeX (`docs/latex/main.tex`)

## Obrona i ograniczenia

- [Audyt zgodności z wymaganiami uczelni](UNIVERSITY_COMPLIANCE.md)
- [Przewodnik obrony](DEFENSE_GUIDE.md)
- [Protokół i zrzuty przypisane do scenariuszy](docs/defense/PROTOKOL.md)

Aplikacja obsługuje jeden turniej offline. Terminarz wprowadza się ręcznie, a aplikacja nie synchronizuje danych ani nie wymaga kont. Stan weryfikacji urządzeń od API 26 oraz pełnej dostępności zawiera raport zgodności.

## Źródła

- [Tournify, inspiracja funkcjonalna](https://tournifyapp.com/en)
- [Android Studio](https://developer.android.com/studio/install)
- [Cykl życia Activity](https://developer.android.com/guide/components/activities/activity-lifecycle), [Fragment](https://developer.android.com/guide/fragments)
- [Room](https://developer.android.com/training/data-storage/room), [Testowanie aplikacji Android](https://developer.android.com/training/testing)
