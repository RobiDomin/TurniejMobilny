# Diagram architektury aplikacji

```mermaid
flowchart TB
    subgraph UI["Warstwa prezentacji (Views, XML, ViewBinding)"]
        Act["MainActivity / MatchDetailActivity / SettingsActivity"]
        Frag["HomeFragment / TeamsFragment / ScheduleFragment / StandingsFragment / dialogi formularzy"]
    end

    subgraph VM["Warstwa ViewModel (StateFlow / SharedFlow / SavedStateHandle)"]
        VMs["HomeVM / TeamsVM / ScheduleVM / MatchDetailVM / StandingsVM / SettingsVM"]
    end

    subgraph Domain["Warstwa logiki biznesowej (Czysty Kotlin, bez Android SDK)"]
        Calc["StandingsCalculator"]
        Val["TournamentValidator / TeamValidator / MatchValidator / ScoreParser"]
        Bkp["BackupFile / BackupJsonSerializer / BackupValidator"]
    end

    subgraph Data["Warstwa danych"]
        Repo["TournamentRepositoryImpl (Transakcje Room)"]
        DB["TournamentDatabase (Room SQLite)"]
        Prefs["ThemePreferences (SharedPreferences)"]
        Demo["DemoDataFactory"]
    end

    Act --> Frag
    Frag --> VMs
    Act --> VMs
    VMs --> Interface["TournamentRepository"]
    Repo -->|implementuje| Interface
    VMs --> Prefs
    Repo --> DB
    Repo --> Calc
    Repo --> Val
    Repo --> Bkp
    Repo --> Demo
```
