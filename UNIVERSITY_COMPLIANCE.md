# Zgodność TurniejMobilny z wymaganiami uczelni

## Podstawa i hierarchia

Odczytano wszystkie strony obu dokumentów prowadzącego, po dwie strony w każdym pliku. Skróty użyte w macierzy:

- **P** — SUM_Projekt_Turniej_Overleaf.pdf, „Projekt końcowy”. Ustala zakres obowiązkowy, testy, zawartość oddania i punktację.
- **W** — SUM_Wprowadzenie_Overleaf (1).pdf, „Wprowadzenie do projektu aplikacji turniejowej”. Zawiera zalecane narzędzia, ćwiczenie startowe i zadania przygotowawcze.
- **Z** — [REQUIREMENTS.md](REQUIREMENTS.md). Zawiera dodatkowe uzgodnienia zespołu. Cytowane sekcje używają numerów z tego pliku Markdown.

W interpretacji minimum przyjęto P jako dokument końcowy. Przykład listy wielu turniejów z W §4 dotyczy ćwiczenia. W produkcie obowiązuje jeden turniej zgodnie z P §1.1 i Z §5. Liczby cztery i sześć są progami demonstracji, bez limitowania aplikacji do jednego rozmiaru. Room jest rekomendowaną opcją w W i przykładem w P, ale w tym projekcie stanowi przyjęty wymóg zespołu. Zakres związany z siecią jest warunkowy. Odrębny test jednokrotnego wyboru pojawia się w P §7 bez punktów w tabeli. Sposób uwzględnienia go ogłasza prowadzący.

Statusy odnoszą się do aktualnego projektu i opierają się na kodzie, Gradle oraz próbach interfejsu. Technikę wykonania opisuje [protokół](docs/defense/PROTOKOL.md). Nazwy klas odpowiadają pakietowi com.example.turniejmobilny.

## 1. Funkcje podstawowe i walidacja

| Źródło i klasyfikacja | Wymaganie | Status | Implementacja i dowód | Brak lub poprawka |
| --- | --- | --- | --- | --- |
| P s. 1, zadanie i §1.1. W s. 1, cel. Z §1–2, §5.1, §12 | Własna aplikacja Android. Utwórz, edytuj i wyświetl jeden turniej z nazwą, dyscypliną i datą | Spełnione | TournamentFormDialogFragment, SettingsActivity, HomeFragment, TournamentValidator i transakcje create/update w TournamentRepositoryImpl. TournamentValidatorTest, MainActivityUiTest, OB-01, poprzedni test zmiany nazwy | — |
| P s. 1 §1.1, §4.1. W s. 2 §6.4. Z §5.2 | Dodaj co najmniej cztery drużyny. Sprawdź nazwy i identyfikatory | Spełnione | TeamsFragment, TeamFormDialogFragment, TeamValidator, TeamEntity z automatycznym ID i unikalnym indeksem, BackupValidator. TeamValidatorTest, Room i OB-01/10 | Próg dotyczy demonstracji |
| Z §5.2 | Lista, edycja i usuwanie z potwierdzeniem oraz kaskadą spotkań | Spełnione | TeamsFragment, TeamFormDialogFragment, TournamentRepositoryImpl, tabele Room z CASCADE. Room weryfikuje usunięcie, zmianę liczby meczów i tabelę. Edycja odtworzona w poprzednim audycie | — |
| P s. 1 §1.2 i §4.1. Z §5.3, §6 | Ręczne wprowadzenie sześciu meczów. Dwie różne drużyny z turnieju, termin, boisko i status | Spełnione | MatchFormDialogFragment, MatchValidator, MatchDao, TournamentRepositoryImpl. Walidator sprawdza pary, przynależność i pola. OB-01/02 | — |
| P s. 1 §1.2. Z §5.3 | Chronologiczna lista i filtr drużyny. Wersja zespołu obejmuje również filtr statusu | Spełnione | MatchDao sortuje po czasie i ID. ScheduleViewModel zawęża drużynę i status. OB-01/10, MainActivityUiTest | — |
| P s. 1 §1.2. Z §5.3 | Konflikt na jednym boisku. Dodatkowo konflikt drużyny i regulowana długość meczu | Spełnione | MatchValidator, updateTournament, MatchFormDialogFragment. MatchValidatorTest i TournamentDatabaseTest, OB-10 | — |
| P s. 1 §1.3, §2, §4.2–3. Z §5.4 | Zapis i korekta wyniku, brak wyniku dla zaplanowanego, odrzucenie ujemnego i samomeczu | Spełnione | MatchDetailActivity, MatchDetailViewModel, ScoreParser, MatchValidator, updateMatchResult (status i wynik w jednym UPDATE). ScoreParserTest, testy Room i OB-02–05 | — |
| P s. 1 §1.4 i §4.3–4. W s. 2 §6.2. Z §5.5–6 | Tabela aktualizowana po zmianie, rozegrane mecze, punkty, gole, bilans i stała kolejność remisów | Spełnione | StandingsCalculator oblicza 3/1/0 oraz W/R/P. Sortuje wg punktów, bilansu, goli zdobytych, polskiej kolejności nazw i ID. StandingsCalculatorTest, OB-04–06 | — |
| P s. 1 §1.5. W s. 2 §4.4. Z §5.6, §7 | Minimum cztery ekrany, czytelność, obsługa błędów i pustej listy | Spełnione | Start, Terminarz, MatchDetailActivity, Tabela, dodatkowo Drużyny i Ustawienia. OB-02/03/09; kontrast lidera testowany na obu motywach | Skrócono ucinaną etykietę godziny w formularzu. Pełna próba TalkBack i skrajnej skali czcionki pozostaje otwarta |
| Z §5.7–5.8 | Share, kopia JSON, demo 4/6, jeden remis i spotkanie zaplanowane | Spełnione | ShareFormatter, SAF w SettingsActivity i BackupValidator, DemoDataFactory. DemoDataFactoryTest, BackupValidatorTest, wcześniejsze testy selektora i importu w TEST_REPORT.md | Opcje istnieją. Demonstracja uczelniana używa danych wprowadzonych przez formularze |
| P s. 1 §3. W s. 1 §1, s. 2 §5. Z §13 | Generator, faza pucharowa, role, rejestracja, sędziowie, sieć, publiczne wyniki | Nie dotyczy | Opcjonalne rozszerzenia opisano w Z i dokumentacji | Zachowano ustalony zakres |

## 2. Architektura, trwałość i uruchomienie

| Źródło i klasyfikacja | Wymaganie | Status | Implementacja i dowód | Brak lub poprawka |
| --- | --- | --- | --- | --- |
| P s. 1 §1.6 i §4.5. W s. 1 §2. Z §7, §9 | Zachowanie danych po zamknięciu i wznowieniu, lokalna demonstracja | Spełnione | TournamentDatabase i DAO Room, test zamknięcia bazy w pliku oraz OB-07 | Test na emulatorze API 30 |
| P s. 1 §2. W s. 1–2 §3. Z §8–10 | Natywny Android oraz rozdzielenie obliczeń i dostępu do danych od ekranów | Spełnione | domain/standings i domain/validation działają w JVM. data/local i data/repository obsługują Room i transakcje. ui używa ViewModel i obserwacji danych | — |
| P s. 1 §2. W s. 1 §1–3 i s. 2 §4. Z §8, §10 | Kotlin, XML/Views, Activity, Fragment, Intent i zasoby. Technologie zalecane w P, przyjęte w Z | Spełnione | app/build.gradle.kts, AndroidManifest.xml, res/layout i res/values, MainActivity i widoki. Start i Terminarz wysyłają EXTRA_MATCH_ID w jawnym Intent | — |
| P s. 1 §2 (model przykładowy). W s. 2 §3. Z §9 | Model Tournament–Team–Match, przynależność, wynik opcjonalny, tabela liczona | Spełnione | encje data/local/entity, schemat Room v1, diagram ERD, MatchValidator i StandingsCalculator. Room i testy domenowe | — |
| P s. 2 §4.6. W s. 1–2 §3–4. Z §7 | Stan widoku przy obrocie lub rekreacji, w tym wybrany mecz | Spełnione | MainActivity zapisuje zakładkę, ScheduleViewModel stan filtrów, MatchDetailViewModel szkic w SavedStateHandle. Formularze DialogFragment. MainActivityUiTest i OB-08 | — |
| P s. 1 §2; s. 2 §4.7 i §6. W s. 1 §1 i s. 2 §5, §6.3. Z §12 | Deklaracja offline, obsługa błędów API warunkowo. Bez integracji Tournify | Spełnione | Scalony manifest bez INTERNET, Room i SAF, brak klienta sieciowego i adresów API w kodzie aplikacji. Protokół OB-NET | Kopia JSON jest lokalnym formatem eksportu. Kryterium warunkowe API rozliczono niżej |
| W s. 1 §2, punkt kontrolny. Z §10, §15 | Zbuduj z czystego klonu, z README i przenośną konfiguracją | Spełnione | Gradle Wrapper, toolchain 21, instrukcja, oddzielny klon i log w TEST_REPORT.md | Próba z lokalnym SDK i już pobranymi zależnościami. Dodatkowo rozpakowano i zbudowano pakiet B niezależnie od klonu |
| W s. 1 §2, ćwiczenie. W s. 2 §4.1 | Pierwszy projekt Empty Views Activity i trzy ekrany prototypu, w tym lista turniejów | Nie dotyczy jako kryterium produktu | Produkt używa Startu jednego turnieju i wymaganych ekranów. Klon, kompilacja i uruchomienie zweryfikowane osobno | Lista wielu turniejów to wariant ćwiczeniowy |
| Z §7–8 | minSdk 26 oraz motyw jasny i ciemny | Częściowo spełnione | Gradle deklaruje API 26, themes i ThemePreferences obsługują oba motywy. Testy API 30/37 i Lint | Brak lokalnego obrazu lub telefonu z API 26 |
| P s. 2 §5 | Harmonogram laboratoryjny 15 godzin | Nie dotyczy oceny produktu | Plan pracy na zajęciach | Zachować własne ustalenia zespołu |

## 3. Testy i demonstracja

| Źródło | Wymaganie | Status | Test i dowód | Brak lub poprawka |
| --- | --- | --- | --- | --- |
| P s. 1 §4.1. Z §11, §15 | Turniej, 4 drużyny, 6 spotkań wprowadzonych w UI | Spełnione | OB-01 | Patrz protokół i kadry z kolejnych pozycji terminarza |
| P s. 1 §4.2. Z §11 | Samomecz i ujemna bramka odrzucone | Spełnione | OB-02, OB-03. MatchValidatorTest, ScoreParserTest, Room | — |
| P s. 1 §4.3. Z §11 | Zapis i poprawa z przeliczeniem | Spełnione | OB-04, OB-05; testy wyliczeń JVM | — |
| P s. 1 §4.4. Z §11 | Remis i rozstrzygnięcie punktów | Spełnione | OB-06; test sortowania JVM dla dalszych kryteriów | — |
| P s. 1 §4.5. P s. 2 §4.6. Z §11 | Ponowne uruchomienie i obrót | Spełnione | OB-07 i OB-08, test Room i Espresso | — |
| P s. 2 §4.7. Z §11 | Brak sieci i błędna odpowiedź API | Nie dotyczy | Brak połączeń API w kodzie i brak uprawnienia INTERNET | — |
| P s. 2 §4 po liście. Z §11 | Dwa testy automatyczne logiki tabeli | Spełnione | StandingsCalculatorTest: calculates points for win draw and loss correctly oraz recalculates standings after updating previous match score | Pozostałe testy obejmują sortowanie i granice |
| P s. 2 §4 po liście i §6. W s. 2 §4.4. Z §11, §15 | Protokół z wynikami i rzeczywistymi zrzutami | Spełnione | docs/defense/PROTOKOL.md i obrazy per ID | Zrzuty ilustracyjne z wcześniejszego audytu mają oddzielne oznaczenie |

## 4. Dokumentacja i oddanie

| Źródło i klasyfikacja | Wymaganie | Status | Lokalizacja i dowód | Brak lub poprawka |
| --- | --- | --- | --- | --- |
| P s. 2 §6. Z §2–4 | Cel, grupa odbiorców, skład i rzeczywisty wkład | Częściowo spełnione | README, LaTeX i Z. Opisano organizatora i uczestnika korzystających z tych samych ekranów | Autorzy wpisują rzeczywisty podział obowiązków. Brak danych do przypisania konkretnych prac |
| P s. 1 zadanie, s. 2 §6. W s. 2 §5. Z §14 | Porównanie z inspiracją Tournify | Spełnione | Tabela porównawcza w LaTeX, Z §14 i bieżąca strona producenta | Uzupełniono opis o różnicę w planowaniu i publikacji |
| P s. 2 §6. W s. 2 §6.1. Z §5.8 | Wymagania, pięć przypadków użycia, przejścia ekranów | Spełnione | Z, LaTeX i docs/diagrams/use-case.md oraz navigation.md | Główny PDF zawiera pięć przypadków i schemat przejść |
| P s. 2 §6. Z §15 | Makiety lub zrzuty, model danych i architektura | Spełnione | main.pdf, docs/screenshots, docs/diagrams/erd.md, architecture.md, class-diagram.md, schemat Room | Dwa zbiory zrzutów mają osobne przeznaczenie |
| P s. 2 §6. W s. 1–2 §3–4 i s. 2 §6.3. Z §9–10 | Cykl życia Activity/Fragment, nawigacja, identyfikator meczu, utrwalanie i wybór Room | Spełnione | main.tex i docs/android-lifecycle.md. Intent i stan zweryfikowane w kodzie | Dopisano uzasadnienie i ścieżkę od ID do obserwacji repozytorium i DAO |
| P s. 1 §1.4, s. 2 §6. W s. 2 §6.2. Z §6 | Algorytm tabeli i reguły remisów | Spełnione | main.pdf i docs/standings-algorithm.md, zgodne z StandingsCalculator | — |
| P s. 2 §6, §8. W s. 1 §1–2, s. 2 §6.5. Z §15–16 | Instrukcje, testy, wyniki, ograniczenia i źródła | Spełnione | README, build-and-run.md, TEST_REPORT.md, PROTOKOL.md i main.pdf. Linki do producenta i Android Developers sprawdzono 11.12.2026 | Instrukcja obejmuje SDK, JDK i polecenia |
| P s. 2 §6. Z §15 | README, źródła LaTeX, skompilowany PDF i środki demonstracji | Spełnione | docs/latex/main.tex, main.pdf, DEFENSE_GUIDE.md, APK i wydzielone pakiety | Na uczelnianą platformę pliki przesyłają autorzy |
| P s. 2 §6. W s. 1 §2 | Bez sekretów i prywatnych danych uczestników | Spełnione w sprawdzonym zakresie | Weryfikacja archiwów z listy dozwolonych źródeł. Zrzuty używają fikcyjnych nazw drużyn. Wykluczono pliki IDE, local.properties, cache i pliki kluczy | Nie dołączono dokumentów prowadzącego do pakietów |

## 5. Szacunek oceny

| Kategoria z P s. 2 §7 | Maksimum | Szacunek | Podstawa odjęcia |
| --- | ---: | ---: | --- |
| Funkcje podstawowe i walidacja | 35 | 34 | Kluczowe funkcje sprawdzono od zera. Ocena użyteczności jest ograniczona do użytych ustawień emulatora. |
| Architektura Android, trwałość i nawigacja | 15 | 14 | Sprawdzono implementację, obrót, ponowne uruchomienie i czysty klon. Deklarowana minimalna wersja API 26 pozostaje bez uruchomienia. |
| Testy, jakość i demonstracja | 20 | 19 | Jest protokół z dowodami i ponowne testy automatyczne. Prezentację autorów oraz test na telefonie pozostawiono do wykonania. |
| Dokumentacja, wymagania, model, architektura, testy i źródła | 30 | 28 | Dokumentacja zawiera wymagane części, z wyjątkiem faktycznego podziału wykonanych prac. |
| **Razem** | **100** | **95** | **Szacunek audytowy, nie ocena prowadzącego.** |

Aplikacja spełnia sprawdzone wymagania funkcjonalne oraz scenariusze obrony. Przed przekazaniem finalnych materiałów zespół potwierdza podział prac i ponownie składa PDF. Rezerwy dotyczą także urządzenia z Androidem 8.0, pełnego testu dostępności i prezentacji na żywo.

## 6. Oddanie

Archiwa utworzono lokalnie w build/uni/oddanie jako A-Dokumentacja-TurniejMobilny.zip i B-Projekt-TurniejMobilny.zip. Po rozpakowaniu pakietu B zbudowano obie aplikacje APK, główną i testową. Ścieżkę SDK wskazano przez ANDROID_HOME. Pakiet dokumentacji zawiera 11-stronicowy PDF A4 i osobne pełnowymiarowe zrzuty przypisane do prób.

- **Pakiet A** dla pozycji „Prześlij dokumentację projektu”. PDF, przenośne źródła LaTeX ze wszystkimi użytymi grafikami, diagramy, zrzuty, protokół i przewodnik obrony.
- **Pakiet B** dla pozycji „Prześlij projekt”. Projekt Android Studio, Wrapper, kod i zasoby, oba typy testów, README i APK debug jako materiał demonstracyjny.
- Autorzy przed wysłaniem wpisują rzeczywisty podział pracy, ponownie składają PDF i potwierdzają jego spójność z paczką. Po uzyskaniu telefonu z API 26 uzupełniają próbę tej wersji. Przed obroną każdy przechodzi swój fragment demonstracji według [przewodnika](DEFENSE_GUIDE.md).
