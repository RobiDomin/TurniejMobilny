# Diagram nawigacji i przepływu ekranów

```mermaid
flowchart LR
    Main["MainActivity (Toolbar + BottomNavigationView)"]
    Home["HomeFragment (Start)"]
    Teams["TeamsFragment (Drużyny)"]
    Schedule["ScheduleFragment (Terminarz)"]
    Standings["StandingsFragment (Tabela)"]

    TournamentDlg["TournamentFormDialogFragment"]
    TeamDlg["TeamFormDialogFragment"]
    MatchDlg["MatchFormDialogFragment"]
    MatchDetail["MatchDetailActivity (Intent + EXTRA_MATCH_ID)"]
    Settings["SettingsActivity (Intent)"]
    Share["Systemowy Android Share (Intent.ACTION_SEND)"]
    SAF["Systemowy Storage Access Framework (JSON)"]

    Main --> Home
    Main --> Teams
    Main --> Schedule
    Main --> Standings
    Main -->|"Ikona Ustawienia"| Settings

    Home -->|"Utwórz turniej"| TournamentDlg
    Home -->|"Najbliższy mecz"| MatchDetail
    Home -->|"Pełna tabela"| Standings
    Home -->|"Skrót ustawień"| Settings

    Teams -->|"FAB / Edytuj"| TeamDlg
    Schedule -->|"FAB Dodaj mecz"| MatchDlg
    Schedule -->|"Kliknięcie meczu"| MatchDetail
    Schedule -->|"Udostępnij terminarz"| Share

    MatchDetail -->|"Edytuj dane spotkania"| MatchDlg
    Standings -->|"Udostępnij tabelę"| Share
    Standings -->|"Eksportuj dane do JSON"| Settings
    Standings -->|"Wstecz z zakładki"| Home

    Settings -->|"Eksport / Import JSON"| SAF
    Settings -->|"Udostępnij"| Share
```
