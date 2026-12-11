# Przewodnik obrony TurniejMobilny

## Przygotowanie

1. Na czystym emulatorze lub telefonie zainstaluj APK debug. Możesz użyć pliku z pakietu B albo [wersji testowej z GitHuba](https://github.com/RobiDomin/TurniejMobilny/releases/tag/v1.0.0-test.1).
2. Przygotuj pustą instalację lub użyj osobnego urządzenia demonstracyjnego. Aplikacja działa bez sieci.
3. Otwórz [protokół testów](docs/defense/PROTOKOL.md), [PDF](docs/latex/main.pdf) i [diagram nawigacji](docs/diagrams/navigation.md). W protokole znajdziesz spodziewane wyniki i kadry odpowiadające scenariuszom.
4. Ustal faktyczny podział pracy zespołu i wpisz go w źródło LaTeX. Każdy autor powinien umieć wyjaśnić własny wkład i jedną ścieżkę od widoku do bazy.

## Kolejność pokazu

1. **Start i puste listy, OB-09.** Utwórz „Ligę Obrony”, ustaw piłkę nożną i datę demonstracji. Przed dodaniem drużyn pokaż pustą listę. Parametry można zmienić w Ustawieniach.
2. **Turniej od zera, OB-01.** Ręcznie utwórz cztery drużyny i sześć spotkań z poniższego planu. W każdym wpisie wybierz tę samą datę i Boisko A.
3. **Walidacja i filtry, OB-02 i OB-10.** Spróbuj utworzyć Alfa–Alfa i zduplikować nazwę Alfa. Po zapisaniu pierwszego meczu sprawdź kolizję na tym samym boisku o 10:00. Pokaż filtr Charlie. Powinien pozostawić mecze o 11:00, 13:00 i 15:00.
4. **Wynik i obrót, OB-03, OB-04 i OB-08.** Otwórz Alfa–Bravo. Ustaw „Rozegrany”. Wprowadź −1:1 i spróbuj zapisać. Zastąp −1 wartością 2, zmień orientację przed zapisem i sprawdź pola. Zapisz 2:1, potem pokaż tabelę z Alfą i 3 punktami.
5. **Korekta i remis, OB-05 i OB-06.** Popraw Alfa–Bravo na 0:1. Pokaż Bravo jako lidera. Zapisz Alfa–Charlie 1:1. Charlie i Alfa mają po jednym punkcie, a Charlie jest wyżej dzięki bilansowi 0 przy −1 Alfy.
6. **Trwałość, OB-07.** Wymuś zatrzymanie aplikacji w systemie lub użyj polecenia poniżej. Uruchom ją ponownie. Zweryfikuj nazwę turnieju, cztery drużyny, sześć spotkań, dwa wyniki i lidera.
7. Opcjonalnie pokaż eksport JSON lub podgląd udostępniania, jeśli został czas po obowiązkowym zakresie. Wbudowane demo ułatwia przygotowanie zapasowego materiału, a etap ręcznego planowania wykonuje się na czystej instalacji.

| Godzina | Gospodarz | Gość | Wynik do pokazania |
| --- | --- | --- | --- |
| 10:00 | Alfa | Bravo | najpierw 2:1, potem 0:1 |
| 11:00 | Alfa | Charlie | 1:1 |
| 12:00 | Alfa | Delta | zaplanowany |
| 13:00 | Bravo | Charlie | zaplanowany |
| 14:00 | Bravo | Delta | zaplanowany |
| 15:00 | Charlie | Delta | zaplanowany |

Przykład zamknięcia procesu przy podłączonym urządzeniu testowym:

~~~powershell
adb shell am force-stop com.example.turniejmobilny
~~~

## Zagadnienia do omówienia

- **Nawigacja i stan.** MainActivity hostuje cztery fragmenty. Start i Terminarz przekazują ID meczu w jawnym Intent. Szczegóły wiążą ID z ViewModel. Mecz można pobrać ponownie z Room, a niezapisany szkic przechowuje SavedStateHandle.
- **Cykl życia.** Obrót niszczy i odtwarza widok. Flow jest zbierany przy stanie STARTED, we fragmentach z cyklem życia widoku. Binding widoku jest zwalniany w onDestroyView.
- **Trwałość i walidacja.** Tabele Tournament, Team i Match mają klucze główne i obce. Repozytorium sprawdza duplikaty, relacje i kolizje w transakcjach. Status i bramki zapisuje pojedyncza operacja SQL. Room wybrano dla lokalnej trwałości, weryfikacji zapytań i obserwowalnych danych.
- **Tabela i konflikty.** Do statystyk trafiają poprawne rozegrane mecze. Punkty to 3/1/0. Przy remisie kolejność wyznaczają bilans, zdobyte bramki, nazwa i ID. Czas meczu tworzy przedział półotwarty, więc 10:00–11:00 oraz początek o 11:00 są zgodne.
- **Jakość i ograniczenia.** Testy JVM sprawdzają logikę wyniku i korektę. Espresso i Room weryfikują zachowanie Androida, a protokół pokazuje rzeczywiste kroki. Aplikacja używa danych lokalnych i nie ma API do demonstracji. Deklarowane minimum to API 26, a zakres uruchomień opisuje raport.
