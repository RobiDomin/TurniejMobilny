# Instrukcja obsługi aplikacji TurniejMobilny

## 1. Pierwsze uruchomienie (Ekran Start)

Po pierwszym uruchomieniu aplikacja wyświetla ekran powitalny z dwoma opcjami:
- **Utwórz turniej** – otwiera formularz nowego turnieju (nazwa, dyscyplina sportowa, data w formacie `RRRR-MM-DD`, domyślny czas trwania meczu w minutach – domyślnie `60`).
- **Wczytaj dane demonstracyjne** – ładuje gotowy turniej „Puchar Miasta” z 4 drużynami (`FC Tychy`, `Silesia FC`, `Orły`, `United`) i 6 spotkaniami (zwycięstwa, remis oraz mecze nierozegrane).

Po utworzeniu turnieju ekran **Start** prezentuje kartę turnieju, liczbę drużyn, wszystkich spotkań i spotkań rozegranych, pasek postępu rozgrywek, kartę najbliższego zaplanowanego spotkania oraz skróconą czołówkę tabeli ligowej.

---

## 2. Zarządzanie drużynami (Zakładka „Drużyny”)

- **Dodawanie drużyny:** naciśnij przycisk **+ Dodaj drużynę**, wpisz unikalną nazwę i potwierdź. Puste oraz powtarzające się nazwy (bez względu na wielkość liter) są blokowane komunikatem błędu.
- **Edycja nazwy:** naciśnij ikonę ołówka na karcie wybranej drużyny.
- **Usuwanie drużyny:** naciśnij ikonę kosza. Jeśli drużyna ma zaplanowane lub rozegrane mecze, aplikacja wyświetli okno potwierdzenia z informacją o liczbie spotkań, które zostaną usunięte wraz z automatycznym przeliczeniem tabeli.

---

## 3. Planowanie terminarza (Zakładka „Terminarz”)

- **Dodawanie meczu:** naciśnij **+ Dodaj mecz**, wybierz dwie różne drużyny, datę, godzinę oraz boisko. Aplikacja automatycznie blokuje:
  - wybór tej samej drużyny po obu stronach,
  - powtórzenie pary drużyn (niezależnie od kolejności gospodarz/gość),
  - nakładające się czasowo spotkania na tym samym boisku,
  - udział jednej drużyny w dwóch meczach w tym samym przedziale czasowym (nawet na różnych boiskach).
  - Mecz rozpoczynający się dokładnie w chwili zakończenia poprzedniego (np. `10:00` i `11:00` przy czasie `60 min`) jest poprawny.
- **Filtrowanie i udostępnianie:** użyj filtrów statusu (`Wszystkie`, `Zaplanowane`, `Rozegrane`) oraz listy rozwijanej drużyny. Ikona udostępniania pozwala wysłać tekstowy terminarz przez systemowe menu Androida.

---

## 4. Szczegóły meczu i wprowadzanie wyników

Kliknięcie karty meczu (w **Terminarzu** lub na ekranie **Start**) otwiera ekran **Szczegóły meczu**:
- **Edytuj dane spotkania** – zmiana drużyn, terminu lub boiska z ponownym sprawdzeniem konfliktów. Aby zmienić strony rozegranego meczu, najpierw cofnij status do zaplanowanego.
- **Status i wynik spotkania:**
  - Dla statusu **Zaplanowany** pola bramek są zablokowane.
  - Przełącz na **Rozegrany**, wpisz nieujemne liczby całkowite bramek obu drużyn i naciśnij **Zapisz wynik i status**.
  - Cofnięcie rozegranego meczu do statusu **Zaplanowany** wymaga potwierdzenia w oknie dialogowym i usuwa zapisany wynik oraz przelicza tabelę.

---

## 5. Tabela ligowa (Zakładka „Tabela”)

Wyświetla kartę lidera (gdy rozegrano co najmniej jedno spotkanie) oraz pełną tabelę: `#`, `Drużyna`, `M`, `W`, `R`, `P`, `BZ`, `BS`, `+/-`, `Pkt`. Na wąskich ekranach tabelę można wygodnie przewijać poziomo. Przycisk **Udostępnij tabelę** wysyła aktualną klasyfikację w formie tekstowej. **Eksportuj dane do JSON** otwiera selektor pliku dla kopii całego turnieju.

---

## 6. Ustawienia, motyw i kopia zapasowa JSON (Ikona koła zębatego)

- **Dane turnieju:** edycja nazwy, dyscypliny, daty oraz domyślnego czasu trwania meczu (zmiana czasu trwania jest odrzucana, jeśli wywołałaby konflikty w istniejącym terminarzu).
- **Wygląd aplikacji:** wybór motywu **Systemowy**, **Jasny** lub **Ciemny**.
- **Eksport i import JSON:** zapis oraz wczytanie kopii zapasowej w UTF-8 o wielkości do 16 MiB przez systemowy selektor plików Androida. Przed nadpisaniem danych z importu lub danych demonstracyjnych aplikacja zawsze wyświetla okno potwierdzenia, a niepoprawny plik JSON jest odrzucany bez naruszania obecnych danych.
