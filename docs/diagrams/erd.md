# Diagram encji (ERD) – Baza danych Room (SQLite)

Baza danych `turniej_mobilny.db` (wersja `1`, eksport schematu w `app/schemas/.../1.json`) składa się z trzech powiązanych tabel. Tabela ligowa **nie** jest utrwalana w bazie – obliczana jest dynamicznie z tabeli `matches`.

```mermaid
erDiagram
    TOURNAMENTS {
        INTEGER id PK
        TEXT name
        TEXT discipline
        TEXT dateIso
        INTEGER matchDurationMinutes
    }

    TEAMS {
        INTEGER id PK
        INTEGER tournamentId FK
        TEXT name
        TEXT normalizedName
    }

    MATCHES {
        INTEGER id PK
        INTEGER tournamentId FK
        INTEGER homeTeamId FK
        INTEGER awayTeamId FK
        INTEGER startTimeEpochMillis
        TEXT pitch
        TEXT status
        INTEGER homeScore
        INTEGER awayScore
    }

    TOURNAMENTS ||--o{ TEAMS : "has (CASCADE)"
    TOURNAMENTS ||--o{ MATCHES : "contains (CASCADE)"
    TEAMS ||--o{ MATCHES : "homeTeam (CASCADE)"
    TEAMS ||--o{ MATCHES : "awayTeam (CASCADE)"
```

## Indeksy i więzy integralności

1. **`tournaments`**
   - Klucz główny: `id` (`AUTOINCREMENT`).
2. **`teams`**
   - Klucz główny: `id` (`AUTOINCREMENT`).
   - Klucz obcy: `tournamentId -> tournaments(id)` (`ON DELETE CASCADE`).
   - Indeks: `index_teams_tournamentId`.
   - Unikalny indeks złożony: `index_teams_tournamentId_normalizedName` na `(tournamentId, normalizedName)` – gwarantuje unikalność nazw drużyn bez rozróżniania wielkości liter również na poziomie SQLite.
3. **`matches`**
   - Klucz główny: `id` (`AUTOINCREMENT`).
   - Klucze obce:
     - `tournamentId -> tournaments(id)` (`ON DELETE CASCADE`),
     - `homeTeamId -> teams(id)` (`ON DELETE CASCADE`),
     - `awayTeamId -> teams(id)` (`ON DELETE CASCADE`).
   - Indeksy: `tournamentId`, `homeTeamId`, `awayTeamId`, `startTimeEpochMillis` (przyspiesza chronologiczne sortowanie terminarza).
4. **Konwerter typów (`Converters`):**
   - `MatchStatus` (`SCHEDULED` / `PLAYED`) mapowany na `TEXT`.

Pola wyniku są opcjonalne. Repozytorium zapisuje obie bramki wyłącznie przy statusie PLAYED. Zgodność turnieju obu drużyn i unikalność nieuporządkowanych par sprawdza repozytorium w transakcji.
