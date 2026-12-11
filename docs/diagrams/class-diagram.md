# Diagram klas

Poniższy diagram klas prezentuje główne komponenty domeny, warstwy danych, kopii zapasowych oraz prezentacji (MVVM).

```mermaid
classDiagram
    class Tournament {
        +Long id
        +String name
        +String discipline
        +String dateIso
        +Int matchDurationMinutes
    }

    class Team {
        +Long id
        +Long tournamentId
        +String name
    }

    class Match {
        +Long id
        +Long tournamentId
        +Long homeTeamId
        +Long awayTeamId
        +Long startTimeEpochMillis
        +String pitch
        +MatchStatus status
        +Int? homeScore
        +Int? awayScore
    }

    class StandingsRow {
        +Int position
        +Long teamId
        +String teamName
        +Int played
        +Int wins
        +Int draws
        +Int losses
        +Long goalsFor
        +Long goalsAgainst
        +Long goalDifference
        +Long points
    }

    class StandingsCalculator {
        +calculate(teams, matches) List~StandingsRow~
    }

    class MatchValidator {
        +validateMatch(candidate, teams, existingMatches, duration, excludeId) ValidationResult
        +validateResultValues(homeId, awayId, status, homeScore, awayScore) ValidationResult
        +validateEntireSchedule(teams, matches, duration) ValidationResult
    }

    class BackupValidator {
        +validate(backup) ValidationResult
    }

    class TournamentRepository {
        <<interface>>
        +observeTournament() Flow~Tournament?~
        +observeTeams() Flow~List~Team~~
        +observeMatchesWithTeams() Flow~List~MatchWithTeams~~
        +observeStandings() Flow~List~StandingsRow~~
        +addMatch(...) OperationResult~Match~
        +updateMatchResult(...) OperationResult~Unit~
        +exportBackupJson() OperationResult~String~
        +importBackup(backup) OperationResult~Unit~
    }

    class TournamentRepositoryImpl {
        -TournamentDatabase database
        -StandingsCalculator standingsCalculator
    }

    class MainActivity
    class SettingsActivity
    class ScheduleFragment
    class MatchDetailActivity
    class HomeViewModel
    class TeamsViewModel
    class ScheduleViewModel
    class MatchDetailViewModel
    class StandingsViewModel
    class SettingsViewModel

    Tournament "1" --> "*" Team : contains
    Tournament "1" --> "*" Match : schedules
    Team "1" -- "0..*" Match : gospodarz
    Team "1" -- "0..*" Match : gość
    TournamentRepository <|.. TournamentRepositoryImpl
    TournamentRepositoryImpl --> StandingsCalculator
    TournamentRepositoryImpl --> MatchValidator
    TournamentRepositoryImpl --> BackupValidator
    HomeViewModel --> TournamentRepository
    TeamsViewModel --> TournamentRepository
    ScheduleViewModel --> TournamentRepository
    MatchDetailViewModel --> TournamentRepository
    StandingsViewModel --> TournamentRepository
    SettingsViewModel --> TournamentRepository
    MainActivity --> SettingsActivity : Intent
    ScheduleFragment --> MatchDetailActivity : Intent
```
