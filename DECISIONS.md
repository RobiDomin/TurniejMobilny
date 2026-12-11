# DECISIONS.md – Rejestr decyzji architektonicznych i projektowych

Poniższy dokument rejestruje istotne decyzje techniczne podjęte podczas realizacji projektu **TurniejMobilny**, w tym rozstrzygnięcia kwestii niejednoznacznych lub środowiskowych względem [`REQUIREMENTS.md`](REQUIREMENTS.md).

---

## D-01: Minimalna wersja systemu Android (`minSdk = 26`)
- **Kontekst:** Istniejący szkielet wygenerowany przez Android Studio zawierał `minSdk = 24`.
- **Decyzja:** Podniesiono `minSdk` do `26` (Android 8.0), zgodnie z wymaganiami niefunkcjonalnymi w sekcji 7 `REQUIREMENTS.md` oraz wytycznymi projektowymi.
- **Uzasadnienie:** Pozwala bezpośrednio używać `java.time` (`LocalDate`, `LocalDateTime`, `ZoneId`, `Instant`) bez dodatkowego desugaringu i spełnia formalne wymaganie API 26+.

## D-02: Toolchain JVM dla daemona Gradle (`toolchainVersion = 21`)
- **Kontekst:** Wygenerowany plik `gradle/gradle-daemon-jvm.properties` wskazywał `toolchainVersion=25` oraz adresy `api.foojay.io`, co powodowało błąd pobierania toolchaina (problem SSL po stronie sieciowej oraz brak `jar.exe` w lokalnym JBR 25 z IntelliJ). Na maszynie dostępne jest pełne JDK 21 (`jbr-21.0.11`) oraz JDK 24.
- **Decyzja:** Zmiana `gradle/gradle-daemon-jvm.properties` na `toolchainVersion=21` bez zapisywania ścieżek absolutnych w repozytorium.
- **Uzasadnienie:** Zapewnia powtarzalne, offline'owe uruchamianie Gradle z wiersza poleceń i Android Studio przy zachowaniu pełnej przenośności repozytorium.

## D-03: Wbudowany Kotlin w AGP 9.5.3 oraz KSP2
- **Kontekst:** Projekt bazuje na Android Gradle Plugin `9.5.3`, który posiada wbudowane wsparcie dla języka Kotlin.
- **Decyzja:** Zrezygnowano z dodawania przestarzałego w AGP 9 pluginu `org.jetbrains.kotlin.android`; do generowania kodu Room zastosowano `com.google.devtools.ksp` (KSP2).
- **Uzasadnienie:** Zgodność z AGP 9.5.3 i Gradle 9.6.0 oraz wyeliminowanie błędów konfliktujących pluginów Kotlina.

## D-04: Usuwanie drużyny uczestniczącej w meczach
- **Kontekst:** Sekcja 5.2 `REQUIREMENTS.md` zawierała dwie wzmianki o usuwaniu drużyny (wstępną o blokadzie i doprecyzowaną o usuwaniu po potwierdzeniu).
- **Decyzja:** Zgodnie z doprecyzowaniem wymagań usunięcie drużyny posiadającej powiązane mecze jest dozwolone po jawnym potwierdzeniu przez użytkownika w oknie dialogowym informującym o liczbie meczów, które zostaną usunięte. Klucze obce w Room (`onDelete = CASCADE`) wraz z transakcją zapewniają spójne usunięcie meczów i automatyczne przeliczenie tabeli.

## D-05: Definicja konfliktu czasowego i zmiana czasu trwania spotkania
- **Kontekst:** Domyślny czas trwania spotkania wynosi 60 minut i może być zmieniony w ustawieniach.
- **Decyzja:**
  - Przedział czasowy meczu modelowany jest jako przedział półotwarty `[start, start + durationMinutes)`.
  - Dwa mecze kolidują czasowo wtedy i tylko wtedy, gdy `start1 < end2 && start2 < end1` (mecz rozpoczynający się dokładnie w chwili zakończenia poprzedniego, `end1 == start2`, **nie** stanowi konfliktu).
  - Kontrola obejmuje kolizję na tym samym boisku (porównanie nazw po `trim()` i bez rozróżniania wielkości liter) oraz kolizję drużyny (ta sama drużyna nie może grać dwóch meczów jednocześnie nawet na różnych boiskach).
  - Zmiana `matchDurationMinutes` w ustawieniach jest walidowana przeciwko całemu aktualnemu terminarzowi w jednej transakcji — jeśli spowodowałaby nakładanie się istniejących spotkań, zmiana jest odrzucana z czytelnym komunikatem.

## D-06: Zakaz powtarzających się par drużyn i meczów z samym sobą
- **Decyzja:** System obsługuje rozgrywki ligowe „każdy z każdym” (jedna runda). Każda nieuporządkowana para `{teamA, teamB}` może wystąpić w terminarzu turnieju co najwyżej raz (niezależnie od kolejności gospodarz/gość). Mecz drużyny z samą sobą (`homeTeamId == awayTeamId`) jest blokowany zarówno w warstwie walidacji, jak i przy imporcie JSON.

## D-07: Atomowość statusu meczu i wprowadzania wyniku
- **Decyzja:**
  - Status `PLAYED` i nieujemne całkowite wyniki (`homeScore`, `awayScore`) są zapisywane atomowo w bazie Room.
  - Pola tekstowe bramek w `MatchDetailActivity` używają `inputType="numberSigned"` (zamiast samego `number`), aby użytkownik i tester ręczny mogli wpisać liczbę ujemną i zweryfikować jej odrzucenie przez walidację z komunikatem błędu, zgodnie ze scenariuszem testowym z sekcji 11 `REQUIREMENTS.md`.
  - Zmiana statusu z `PLAYED` na `SCHEDULED` wymaga potwierdzenia użytkownika w dialogu i atomowo zeruje zapisane bramki (`null`).

## D-08: Biblioteka Gson i ścisła walidacja kopii zapasowej JSON
- **Decyzja:** Do serializacji i deserializacji kopii zapasowej JSON wybrano `com.google.code.gson:gson` zamiast `org.json` z Android SDK.
- **Uzasadnienie:** `BackupJsonSerializer` oraz `BackupValidator` działają w czystej warstwie `backup/` bez zależności od frameworka Android, co umożliwia pełne testowanie parsowania i walidacji błędnych plików JSON w szybkich testach jednostkowych JVM (`testDebugUnitTest`). Import w bazie wykonuje pełną walidację przed otwarciem transakcji zastępującej dane, dzięki czemu nieudany import nigdy nie narusza istniejących danych.

## D-09: Ręczne wstrzykiwanie zależności (`AppContainer`) i Material Design 3
- **Decyzja:** Zamiast ciężkich frameworków DI (Hilt/Dagger) zastosowano lekki kontener zależności `AppContainer` w klasie `TurniejMobilnyApp` oraz `ViewModelFactory`. Interfejs oparto na `Theme.Material3.DayNight.NoActionBar` z własną paletą ciemnej zieleni i grafitu, pełną obsługą trybu jasnego i ciemnego oraz `Storage Access Framework` do plików JSON (bez zbędnych uprawnień do pamięci urządzenia).

## D-10: Sortowanie alfabetyczne drużyn w tabeli ligowej
- **Decyzja:** Czwartym kryterium rozstrzygania remisów w tabeli (po punktach, bilansie bramek i bramkach zdobytych) jest nazwa drużyny sortowana rosnąco z użyciem polskiego `Collator` (`Locale.forLanguageTag("pl-PL")`, poziom `Collator.SECONDARY` bez rozróżniania wielkości liter), a piątym `teamId` rosnąco.

## D-11 · Import transakcyjny z lokalnymi kluczami i ścisłym JSON

Import oraz demo używają kluczy generowanych przez Room. Kopia zachowuje wersję 1 i służy do odtworzenia powiązań, a jej klucze źródłowe nie ustawiają liczników lokalnej bazy. Ustawienia zawsze potwierdzają podmianę danych. Ekran Start może załadować demo przy pustej bazie. Odczyt i zapis SAF odbywa się w tle, a maksymalna wielkość dokumentu w UTF-8 wynosi 16 MiB. Systemowy Auto Backup jest wyłączony dla bazy i preferencji.

## D-12 · Agregaty tabeli i walidacja całego terminarza

Sumy bramek, punktów i bilans mają typ Long. Status oraz dwa wyniki nadal zapisuje pojedyncza operacja SQL, a pojedynczy wynik pozostaje w zakresie Int. Zmiana stron rozegranego meczu wymaga wcześniejszego cofnięcia do statusu zaplanowanego. Pełny terminarz jest sortowany chronologicznie, a następnie sprawdzany jednym przejściem z indeksami par i końców przedziałów dla drużyn i boisk.

## D-13 · Odtwarzanie formularzy i izolacja testów Androida

Formularze turnieju, drużyny i meczu są dialogami zarządzanymi przez FragmentManager. Potwierdzenie podmiany danych przechowuje się w ViewModel podczas rekreacji aktywności. Testowy runner wstrzykuje Room w pamięci. Integracyjny test trwałości używa odrębnego pliku o unikalnej nazwie.
