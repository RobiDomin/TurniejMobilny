# Algorytm obliczania tabeli ligowej (`StandingsCalculator`)

Klasa `com.example.turniejmobilny.domain.standings.StandingsCalculator` realizuje deterministyczne wyznaczanie tabeli ligowej wyłącznie w pamięci, bez zapisywania tabeli jako niezależnej encji w bazie Room.

---

## 1. Dane wejściowe i filtrowanie

Wejście:
- `teams: List<Team>` – wszystkie drużyny aktywnego turnieju,
- `matches: List<Match>` – wszystkie mecze aktywnego turnieju.

Kroki przetwarzania:
1. Dla każdej drużyny z `teams` inicjalizowany jest obiekt statystyk z wartościami zerowymi (`played = 0`, `wins = 0`, `draws = 0`, `losses = 0`, `goalsFor = 0`, `goalsAgainst = 0`, `points = 0`). Dzięki temu nawet drużyna bez rozegranych spotkań jest widoczna w tabeli.
2. Z listy `matches` uwzględniane są **wyłącznie** spotkania spełniające wszystkie warunki:
   - `status == MatchStatus.PLAYED`,
   - `homeTeamId != awayTeamId`,
   - `homeScore != null && homeScore >= 0`,
   - `awayScore != null && awayScore >= 0`,
   - obie drużyny należą do mapy drużyn turnieju.
3. Mecze o statusie `MatchStatus.SCHEDULED` są całkowicie pomijane.

---

## 2. Punktacja i bilans bramkowy

Dla każdego zakwalifikowanego meczu:
- `goalsFor += własne bramki`, `goalsAgainst += bramki przeciwnika`, `played += 1`,
- **Zwycięstwo** (`homeScore > awayScore` lub `awayScore > homeScore`): zwycięzca `+3 pkt` (`wins += 1`), przegrany `+0 pkt` (`losses += 1`),
- **Remis** (`homeScore == awayScore`): obie drużyny `+1 pkt` (`draws += 1`),
- **Bilans bramkowy:** `goalDifference = goalsFor - goalsAgainst`. Bramki zdobyte, stracone, bilans i punkty mają typ Long. Pojedynczy wynik pozostaje nieujemną liczbą z zakresu Int.

---

## 3. Kryteria sortowania (deterministyczne)

Lista statystyk jest sortowana według 5 kolejnych kryteriów:
1. **`points` malejąco** – liczba zdobytych punktów,
2. **`goalDifference` malejąco** – bilans bramkowy,
3. **`goalsFor` malejąco** – liczba bramek zdobytych,
4. **`teamName` rosnąco** – alfabetycznie z użyciem polskiego `Collator` (`Locale.forLanguageTag("pl-PL")`, poziom `Collator.SECONDARY`, bez rozróżniania wielkości liter, z pełnym wsparciem polskich znaków diakrytycznych),
5. **`teamId` rosnąco** – ostateczne kryterium rozstrzygające gwarantujące jednoznaczną kolejność.

Po posortowaniu przypisywane są pozycje `position = 1..N`.

---

## 4. Złożoność obliczeniowa

- Inicjalizacja mapy drużyn i przejście po meczach: $\mathcal{O}(T + M)$, gdzie $T$ to liczba drużyn, a $M$ liczba meczów.
- Sortowanie listy drużyn: $\mathcal{O}(T \log T)$.
- Złożoność łączna: $\mathcal{O}(M + T \log T)$, pamięć pomocnicza $\mathcal{O}(T)$.

---

## 5. Przykład obliczeniowy (zestaw demonstracyjny „Puchar Miasta”)

Rozegrane mecze:
- `FC Tychy 2 : 1 Silesia FC` (`FC Tychy` +3 pkt, `Silesia FC` 0 pkt)
- `Orły 1 : 1 United` (obie drużyny +1 pkt)
- `FC Tychy 3 : 0 Orły` (`FC Tychy` +3 pkt)
- `Silesia FC 0 : 2 United` (`United` +3 pkt)

Mecze zaplanowane (pominięte w tabeli): `FC Tychy vs United`, `Silesia FC vs Orły`.

Wynikowa tabela:

| Poz | Drużyna | M | W | R | P | BZ | BS | +/- | Pkt |
| :-: | :--- | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: |
| 1 | **FC Tychy** | 2 | 2 | 0 | 0 | 5 | 1 | +4 | **6** |
| 2 | United | 2 | 1 | 1 | 0 | 3 | 1 | +2 | 4 |
| 3 | Orły | 2 | 0 | 1 | 1 | 1 | 4 | -3 | 1 |
| 4 | Silesia FC | 2 | 0 | 0 | 2 | 1 | 4 | -3 | 0 |
