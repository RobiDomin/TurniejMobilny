# Cykl życia Activity i Fragment oraz odporność na zmiany konfiguracji

## 1. Architektura ekranów i komponentów

Aplikacja **TurniejMobilny** wykorzystuje **3 aktywności (`Activity`)** oraz **4 główne fragmenty (`Fragment`)** plus **3 formularze `DialogFragment`**:

- **`MainActivity` (`AppCompatActivity`)**:
  - Zarządza paskiem narzędzi (`MaterialToolbar`) i dolną nawigacją (`BottomNavigationView`).
  - Przełącza fragmenty (`HomeFragment`, `TeamsFragment`, `ScheduleFragment`, `StandingsFragment`) w `FragmentContainerView` za pomocą `FragmentTransaction.replace(...)` z zachowaniem tagu zakładki (`tab_<id>`).
  - Przechowuje aktualnie wybraną zakładkę `selectedTabId` w `onSaveInstanceState(outState)` oraz odtwarza ją w `onCreate(savedInstanceState)` po obrocie urządzenia. Wstecz z innej zakładki przywraca Start.
- **`MatchDetailActivity` (`AppCompatActivity`)**:
  - Uruchamiana jawnym `Intent` z parametrem `EXTRA_MATCH_ID`.
  - Wykorzystuje `MatchDetailViewModel` z `SavedStateHandle` (tworzonym przez `AppViewModelFactory.withSavedState`), dzięki czemu robocze zmiany użytkownika (`draftStatus`, `draftHomeScore`, `draftAwayScore`) nie przepadają przy obrocie ekranu ani przy odtworzeniu procesu przez system.
- **`SettingsActivity` (`AppCompatActivity`)**:
  - Uruchamiana jawnym `Intent` z paska `MainActivity`, skrótu na Start lub eksportu z Tabeli.
  - Obsługuje konfigurację turnieju, wybór motywu (`AppCompatDelegate.setDefaultNightMode`) oraz systemowe kontrakty SAF (`ActivityResultContracts.CreateDocument`, `ActivityResultContracts.OpenDocument`), które bezpiecznie przeżywają rekreację aktywności w trakcie otwarcia systemowego okna plików.
  - Odtwarza pola ustawień, a oczekującą decyzję o podmianie zachowuje w ViewModel podczas rekreacji.
- **TournamentFormDialogFragment i TeamFormDialogFragment** korzystają z odtwarzania widoków dialogu przez FragmentManager.
- **`MatchFormDialogFragment` (`DialogFragment`)**:
  - Zarządzany przez `FragmentManager` (przeżywa obrót ekranu automatycznie).
  - Zapisuje wybrane `homeTeamId`, `awayTeamId`, `selectedDate`, `selectedHour`, `selectedMinute` w `onSaveInstanceState`.

---

## 2. Bezpieczna obserwacja danych (`Flow` / `StateFlow`)

Wszystkie główne ekrany zbierają strumienie `StateFlow` i `SharedFlow` z `ViewModel` wewnątrz bloku:

```kotlin
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch { viewModel.uiState.collect { ... } }
        launch { viewModel.events.collect { ... } }
    }
}
```

Dzięki temu:
- W `Fragment` stosowany jest `viewLifecycleOwner` (a nie `this`), co zapobiega wyciekom widoku i podwójnym subskrypcjom po przejściu przez stos wstecz.
- Zbieranie danych wstrzymuje się automatycznie w `onStop()` i wznawia w `onStart()`.
- Fragmenty przechowujące binding jako pole zwalniają tę referencję w `onDestroyView()`.

---

## 3. Wycieki pamięci i paski systemowe (`WindowInsets`)

Wszystkie aktywności (`MainActivity`, `MatchDetailActivity`, `SettingsActivity`) konfigurują `ViewCompat.setOnApplyWindowInsetsListener` dla `WindowInsetsCompat.Type.systemBars()`, ustawiając obszary paska statusu i nawigacji. Szczegóły meczu oraz Ustawienia uwzględniają także dolny inset klawiatury. W `AndroidManifest.xml` aktywności mają ustawione `android:windowSoftInputMode="adjustResize"`. Zakres testów opisuje [raport](../TEST_REPORT.md).
