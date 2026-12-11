# Scenariusze testowe TurniejMobilny

## Testy automatyczne

Wyniki 37 testów JVM i 12 testów Androida na każdym z emulatorów API 30 i 37 opisuje [raport](../TEST_REPORT.md). Kody UC-1–UC-5 odpowiadają [wymaganiom](../REQUIREMENTS.md).

## Protokół urządzeniowy

Wymagane próby uczelniane od OB-01 do OB-10, w tym ręczne wprowadzenie sześciu meczów, są opisane osobno w [protokole obrony](defense/PROTOKOL.md) wraz ze zrzutami przypisanymi do wyników.

Testy audytu używają wyłącznie danych demonstracyjnych lub osobnej bazy testowej. Do pokazania projektu użyj czystej instalacji na urządzeniu demonstracyjnym albo wyeksportuj kopię danych używanych na bieżąco.

| ID i obszar | Kroki | Kryterium zaliczenia | Status audytu |
| --- | --- | --- | --- |
| MT-01 · Kopia JSON i SAF | W Tabeli wybierz „Eksportuj dane do JSON” i zapisz dokument. Zmień nazwę turnieju. Otwórz kopię, anuluj, a następnie ponów wybór i potwierdź. Wskaż też plik z uszkodzonym JSON. | Kopia zawiera komplet drużyn i meczów. Anulowanie zachowuje zmianę, poprawny import przywraca dane, a wadliwy wyświetla błąd bez utraty turnieju. | Zaliczono na API 30. Wyeksportowano poprawną kopię z Tabeli, anulowano pierwszą podmianę, przywrócono turniej i zweryfikowano odrzucenie uszkodzonej kopii. |
| MT-02 · Android Share | Udostępnij tabelę, potem terminarz. Obejrzyj podgląd tekstu i zamknij okno. | Systemowy selektor otrzymuje odpowiedni polski tekst z nazwą i danymi turnieju. | Na API 30 potwierdzono selektor oraz podglądy tabeli i terminarza. Oba formaty sprawdzono w JVM. Odbiornik zewnętrzny pozostaje oczekujący. |
| MT-03 · Szczegóły, stan i wynik | Otwórz zaplanowany mecz. Przełącz na „Rozegrany”, wprowadź ujemny wynik i zapisz. Wpisz 2:1, obróć ekran i zapisz. Popraw na 1:2. Sprawdź tabelę, po czym cofnij status z potwierdzeniem. | Błędne pole ma komunikat, robocze dane zachowują się po obrocie. Wynik i tabela odświeżają się po obu zapisach. Po cofnięciu wynik znika. | Na API 30 odrzucono wynik ujemny, zachowano szkic po obrocie, zapisano 2:1, poprawiono na 1:2 i sprawdzono zmianę lidera. Cofnięto wynik po potwierdzeniu i sprawdzono powrót poprzedniego lidera. Atomowość dodatkowo sprawdzono w Room. |
| MT-04 · Trwałość i motyw | Zapisz zmianę turnieju, wymuś zamknięcie procesu i uruchom aplikację. Zmień motyw i sprawdź zachowanie po rekreacji. | Zapisane dane i ustawienie motywu są dostępne po ponownym otwarciu widoku. | Na API 30 odtworzono nazwę po force-stop i ciemny motyw po rekreacji. Room zweryfikował ponowny odczyt 4 drużyn, 6 spotkań i tabeli po zamknięciu pliku. |
| MT-05 · Pełny turniej od zera | Utwórz turniej, dodaj cztery unikalne drużyny, edytuj jedną i ręcznie zaplanuj sześć meczów. Sprawdź duplikaty, samomecz, kolizje, filtry drużyny i statusu oraz kaskadowe usunięcie. | Widoczne jest sześć różnych par. Konflikty pokazują komunikaty, a po skasowaniu drużyny tabela i terminarz się aktualizują. | Na API 30 dodano i edytowano drużynę, odrzucono konflikt boiska o 10:00 i zapisano mecz po zmianie godziny na 13:00. Testy automatyczne obejmują tworzenie turnieju, demo i kaskadę. Niezależna demonstracja od zera jest udokumentowana jako OB-01 w protokole obrony. |
| MT-06 · API 26 i dostępność | Zainstaluj APK na Androidzie 8.0. Sprawdź mały ekran, skrajny rozmiar czcionki, orientację poziomą, klawiaturę, TalkBack i tryby jasny oraz ciemny. | Treść i przyciski pozostają dostępne. Liczby w tabeli mieszczą się w kolumnach i można przewijać do kolejnych statystyk. | API 26 oraz pełna weryfikacja dostępności oczekują na urządzenie. Testy automatyczne przeszły na API 30 i 37. |

Zrzuty z poprzedniej demonstracji są w katalogu [screenshots](screenshots/). Bieżące artefakty emulatorów i logi weryfikacyjne są w build/codex-audit.
