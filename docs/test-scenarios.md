# Scenariusze testowe aplikacji TurniejMobilny

## 1. Testy automatyczne (zrealizowane i zaliczone)

Pełne wyniki uruchomień znajdują się w [`TEST_REPORT.md`](../TEST_REPORT.md).

### A. Testy jednostkowe JVM (`testDebugUnitTest` – 26/26 PASS)
- **ST-01 (`StandingsCalculatorTest`):** Punktacja za wygraną (3), remis (1) i porażkę (0).
- **ST-02 (`StandingsCalculatorTest`):** Korekta wyniku wcześniej zapisanego meczu i przeliczenie tabeli.
- **ST-03 (`StandingsCalculatorTest`):** Kolejność kryteriów sortowania przy remisach punktowych (`goalDifference`, `goalsFor`, nazwa alfabetycznie, `teamId`).
- **ST-04 (`StandingsCalculatorTest`):** Pomijanie spotkań o statusie `SCHEDULED` oraz aktualizacja po usunięciu drużyny.
- **MV-01..MV-07 (`MatchValidatorTest`):** Odrzucenie samomeczu, duplikatu pary w obu kolejnościach, kolizji na tym samym boisku, kolizji czasowej drużyny na różnych boiskach, akceptacja granicy `start2 == end1`, odrzucenie wyniku ujemnego i wyniku dla `SCHEDULED`, rewalidacja przy zmianie czasu trwania meczu.
- **TV-01..TV-05 (`TeamValidatorTest`, `TournamentValidatorTest`):** Walidacja nazw drużyn (pusta, duplikat case-insensitive, edycja własnej nazwy) i metadanych turnieju.
- **SP-01..SP-02 (`ScoreParserTest`):** Parsowanie liczb całkowitych nieujemnych oraz odrzucenie `-1`, pustego pola, ułamka i liter.
- **BK-01..BK-05 (`BackupValidatorTest`):** Round-trip JSON, uszkodzony JSON, błędna wersja schematu, ujemny wynik, błędny klucz obcy, wynik dla `SCHEDULED`, duplikat pary.
- **DM-01 / SF-01 (`DemoDataFactoryTest`, `ShareFormatterTest`):** Poprawność danych demonstracyjnych i formatowania tekstu Share.

### B. Testy instrumentowane na emulatorze Android 17 (`connectedDebugAndroidTest` – 4/4 PASS)
- **DB-01 (`TournamentDatabaseTest`):** Kaskadowe usuwanie drużyny z meczami i przeliczenie tabeli w Room.
- **DB-02 (`TournamentDatabaseTest`):** Atomowy zapis wyniku, odrzucenie wyniku ujemnego oraz cofnięcie do `SCHEDULED` z wyzerowaniem wyniku.
- **DB-03 (`TournamentDatabaseTest`):** Blokada zwiększenia czasu trwania meczu przy konflikcie terminarza, zachowanie danych po nieudanej walidacji JSON oraz round-trip importu.
- **UI-01 (`MainActivityUiTest`):** Wczytanie danych demonstracyjnych na ekranie Start i nawigacja po wszystkich 4 zakładkach (`Start`, `Drużyny`, `Terminarz`, `Tabela`).

---

## 2. Scenariusze testowe do końcowej weryfikacji ręcznej (oczekujące na akceptację użytkownika)

| ID | Scenariusz | Kroki testowe | Oczekiwany rezultat |
| :--- | :--- | :--- | :--- |
| **MT-01** | Eksport i import kopii zapasowej JSON (SAF) | W Ustawieniach kliknij „Eksportuj dane do JSON”, zapisz plik. Następnie zmodyfikuj lub usuń drużynę i użyj „Importuj kopię zapasową JSON”. Wskaż również celowo uszkodzony plik tekstowy. | Poprawny plik po potwierdzeniu odtwarza stan turnieju; uszkodzony plik wyświetla dialog błędu bez zmiany danych w bazie. |
| **MT-02** | Udostępnianie przez systemowy Share | Na ekranach Tabela i Terminarz kliknij ikonę/przycisk Udostępnij. | Otwiera się systemowe okno Android Share z sformatowanym tekstem polskim tabeli lub terminarza. |
| **MT-03** | Walidacja wyniku ujemnego, obrót i cofnięcie statusu | W Szczegółach meczu przełącz na „Rozegrany”, wpisz `-1` i zapisz; popraw na `2:1`, obróć urządzenie, następnie przełącz na „Zaplanowany” i zapisz. | `-1` jest odrzucane komunikatem błędu; stan pól przetrwa obrót; cofnięcie do „Zaplanowany” wymaga potwierdzenia i zeruje wynik w tabeli. |
| **MT-04** | Trwałość danych po ubiciu procesu | Po zmianie danych zamknij aplikację z listy ostatnich aplikacji i uruchom ponownie. | Wszystkie drużyny, mecze, wyniki i wybrany motyw są zachowane. |
