# Wyniki testów TurniejMobilny

Audyt 11 grudnia 2026 r. obejmuje punkt wyjścia w commicie 6be5f4a i poprawki z gałęzi audytowej. Aplikacja ma minSdk 26 oraz compileSdk i targetSdk 37. Dane testowe były przechowywane na odrębnych emulatorach i w wydzielonych bazach testowych.

## Wyniki automatyczne

| Sprawdzenie | Stan bazowy | Stan po poprawkach |
| --- | --- | --- |
| assembleDebug | Sukces, ponowne wykonanie zadań | Sukces, aktualny app-debug.apk |
| testDebugUnitTest | 26/26, 8 klas | 37/37, 10 klas, bez pominiętych |
| lintDebug | 0 błędów, 31 ostrzeżeń | 0 błędów, 36 ostrzeżeń |
| Instrumentacja Android API 30 | 4/4, oryginalny runner APK przez ADB | 12/12 przez connectedDebugAndroidTest |
| Instrumentacja Android API 37 | 4/4, oryginalny runner APK przez ADB | 12/12 przez connectedDebugAndroidTest |
| Android API 26 | Brak lokalnego obrazu lub urządzenia | Oczekuje na uruchomienie na minimalnym API |

Logi wykonania są w build/codex-audit. Wynik bazowy to baseline.log, z kopiami XML JVM i Lint w baseline/ oraz logami instrumentation-30.log i instrumentation-37.log. Wyniki końcowe to final-api30.log i final-api37.log. Raporty obu urządzeń zachowano w podkatalogach final-api30 i final-api37. Standardowe lokalizacje raportów Gradle zawierają ostatni przebieg.

| Raport | Ścieżka |
| --- | --- |
| Gradle JVM | app/build/reports/tests/testDebugUnitTest/index.html |
| Gradle Lint | app/build/reports/lint-results-debug.html |
| Gradle instrumentacja | app/build/reports/androidTests/connected/debug/index.html |
| XML instrumentacji | app/build/outputs/androidTest-results/connected/debug/ |
| APK debug | app/build/outputs/apk/debug/app-debug.apk |

Lint raportuje głównie dostępność nowszych zależności i niewykorzystywane zasoby. Liczba ostrzeżeń uwzględnia m.in. ciągi znaków, których użycie zastąpiono obsługą operacji w ViewModel.

## Ocena pokrycia

| Zestaw bazowy | Co sprawdzał | Granice i uzupełnienie audytu |
| --- | --- | --- |
| 5 przypadków StandingsCalculatorTest | Punktacja 3/1/0, korekta wyniku, komplet kryteriów sortowania, zaplanowane mecze i usunięcie drużyny | Bez wartości bliskich granicy Int. Dodano regresję przepełnienia zmieniającego kolejność i sumy. |
| 7 przypadków MatchValidatorTest | Samomecz, odwrócona para, kolizje boiska i drużyny, granica przedziału, status i zmiana długości | Dodano zależność między turniejem a drużyną, przepełnienie czasu, nakładanie przez północ, równe początki, puste boisko i pominięcie własnego meczu przy edycji. |
| 7 przypadków walidacji turnieju, drużyny i wyniku | Puste lub powtórzone nazwy, daty i zakres czasu, format bramek | Test strefy czasowej obejmuje lukę i podwójną godzinę. Testy Room obejmują równoczesne próby utworzenia nazwy i meczu, zmianę liczby meczów oraz próbę zapisania wyniku przy statusie zaplanowanym. |
| 5 przypadków BackupValidatorTest | Round-trip, zły JSON i brak pól, wersja, ujemny wynik, referencje, wynik w meczu zaplanowanym i powtórzona para | Dodano rygor składni, typy, null, brak miejsca w typie, status spoza słownika, duplikaty ID, konflikt, limit bajtów oraz niepoprawne UTF-8. |
| 2 przypadki DemoDataFactoryTest i ShareFormatterTest | Spójność demo i tekst udostępniania | Testy JVM sprawdzają treść i dane. Zachowanie selektora lub odbiornika systemowego sprawdza się na urządzeniu. |
| 3 przypadki Room | Kaskada, atomowy wynik i cofnięcie, konflikt po zmianie długości. Bazowy test importu odrzucał JSON przed rozpoczęciem zapisu, po czym importował poprawny dokument | Dodano test prawdziwego błędu podczas zapisu i rollback, mapowanie ID, operacje równoczesne, zmianę stron, usunięcie meczu i ponowne otwarcie bazy z pliku. |
| 1 przypadek Espresso | Załadowanie demo i otwarcie wszystkich zakładek | Test bazowy czyścił produkcyjny plik bazy. Runner audytu używa bazy w pamięci. Dodano test Wstecz, rekreację formularzy i anulowanie potwierdzenia podmiany po rekreacji. |

Nowe regresje uruchomiono przed zmianą domeny. Cztery nie przeszły na wersji bazowej, zgodnie z oczekiwaniem dla błędów arytmetyki, składni JSON i walidacji meczu. [Szczegóły w audycie](CODEX_AUDIT.md)

## Scenariusze urządzeniowe i materiały

Na API 30 sprawdzono zapis JSON przez SAF, anulowanie, rzeczywiste odtworzenie i odrzucenie uszkodzonego dokumentu z zachowaniem danych. Zapisano też podglądy tabeli i terminarza w systemowym oknie Share, odtworzono nazwę po force-stop i sprawdzono ciemny motyw po rekreacji. Scenariusz meczu potwierdził odrzucenie wyniku ujemnego, zachowanie szkicu po obrocie oraz zmianę lidera po korekcie wyniku i przywrócenie tabeli po cofnięciu statusu. W formularzach dodano i edytowano drużynę, odrzucono konflikt boiska i zapisano spotkanie po zmianie godziny. Kroki i statusy są w [scenariuszach testowych](docs/test-scenarios.md). Osiem [ilustracji bazowych](docs/screenshots/) pochodzi z wcześniejszej demonstracji na emulatorze API 37. W dokumentacji LaTeX podpisano je jako materiał z tej demonstracji.

## Uzupełnienie audytu uczelnianego · 11.12.2026

| Próba lub polecenie | Wynik | Surowy dowód |
| --- | --- | --- |
| Klon GitHub fa7856c, assembleDebug | Sukces. Klon bez local.properties, z lokalnym Android SDK i pobraną pamięcią zależności | build/uni/clean-clone.log |
| Projekt rozpakowany z końcowego pakietu B | assembleDebug i assembleDebugAndroidTest zakończone sukcesem bez local.properties | build/uni/project-zip-final.log |
| assembleDebug oraz testDebugUnitTest z rerun-tasks | APK zbudowany. 37/37 testów JVM | build/uni/gradle-recheck.log i app/build/reports/tests/testDebugUnitTest/index.html |
| lintDebug | 0 błędów, 36 ostrzeżeń | build/uni/gradle-verified.log i app/build/reports/lint-results-debug.html |
| Pierwszy nowy przebieg connectedDebugAndroidTest (API 30) | 11/12. Espresso czekało na fokus okna Activity przy potwierdzeniu po rekreacji | build/uni/espresso-before/ oraz build/uni/gradle-recheck.log |
| Po wskazaniu okna dialogowego przez isDialog() | 12/12 na API 30. Powtórzenie także 12/12 | build/uni/espresso-after/, build/uni/gradle-verified.log i build/uni/instrument-repeat.log |
| Demonstracja od zera | Wszystkie 8 obowiązkowych prób UI i 2 uzupełniające zaliczone. Wymaganie API nie dotyczy | [Kroki, wyniki i obrazy](docs/defense/PROTOKOL.md). Surowe logi w build/uni |
| API 26 | Oczekuje. W tym środowisku dostępne są obrazy 30 i 37 | Zakres ten wynika z deklarowanego minSdk zespołu |

Na emulatorze potwierdzono poprawioną etykietę „Godzina meczu”. Próby funkcjonalne wykonano na APK z fa7856c, a poprawka etykiety i selektora Espresso nie zmienia logiki aplikacji. Bieżące dowody API 30 uzupełniają wcześniejszy przebieg API 37 z pierwszej części raportu.
