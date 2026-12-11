# Cykl życia Activity i Fragment oraz odporność na zmiany konfiguracji

## 1. Architektura ekranów i komponentów

Aplikacja **TurniejMobilny** wykorzystuje **3 aktywności (`Activity`)** oraz **4 główne fragmenty (`Fragment`)** plus **1 `DialogFragment`**:

- **`MainActivity` (`AppCompatActivity`)**:
  - Zarządza paskiem narzędzi (`MaterialToolbar`) i dolną nawigacją (`BottomNavigationView`).
  - Przełącza fragmenty (`HomeFragment`, `TeamsFragment`, `ScheduleFragment`, `StandingsFragment`) w `FragmentContainerView` za pomocą `FragmentTransaction.replace(...)` z zachowaniem tagu zakładki (`tab_<id>`).
  - Przechowuje aktualnie wybraną zakładkę `selectedTabId` w `onSaveInstanceState(outState)` oraz odtwarza ją w `onCreate(savedInstanceState)` po obrocie urządzenia.
- **`MatchDetailActivity` (`AppCompatActivity`)**:
  - Uruchamiana jawnym `Intent` z parametrem `EXTRA_MATCH_ID`.
  - Wykorzystuje `MatchDetailViewModel` z `SavedStateHandle` (tworzonym przez `AppViewModelFactory.withSavedState`), dzięki czemu robocze zmiany użytkownika (`draftStatus`, `draftHomeScore`, `draftAwayScore`) nie przepadają przy obrocie ekranu ani przy odtworzeniu procesu przez system.
- **`SettingsActivity` (`AppCompatActivity`)**:
  - Uruchamiana jawnym `Intent` z `MainActivity` lub `HomeFragment`.
  - Obsługuje konfigurację turnieju, wybór motywu (`AppCompatDelegate.setDefaultNightMode`) oraz systemowe kontrakty SAF (`ActivityResultContracts.CreateDocument`, `ActivityResultContracts.OpenDocument`), które bezpiecznie przeżywają rekreację aktywności w trakcie otwarcia systemowego okna plików.
- **`MatchFormDialogFragment` (`DialogFragment`)**:
  - Zarządzany przez `FragmentManager` (przeżywa obrót ekranu automatycznie).
  - Zapisuje wybrane `homeTeamId`, `awayTeamId`, `selectedDate`, `selectedHour`, `selectedMinute` w `onSaveInstanceState`.

---

## 2. Bezpieczna obserwacja danych (`Flow` / `StateFlow`)

Wszystkie ekrany zbierają strumienie `StateFlow` i `SharedFlow` z `ViewModel` wewnątrz bloku:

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
- Wszystkie `Fragment`-y zerują referencję `_binding = null` w `onDestroyView()`.

---

## 3. Wycieki pamięci i paski systemowe (`WindowInsets`)

Wszystkie aktywności (`MainActivity`, `MatchDetailActivity`, `SettingsActivity`) konfigurują `ViewCompat.setOnApplyWindowInsetsListener` dla `WindowInsetsCompat.Type.systemBars()`, zapewniając poprawne marginesy dla paska statusu i paska gestów/nawigacji systemu na Androidzie 8.0–17 (API 26–37), a w `AndroidManifest.xml` mają ustawione `android:windowSoftInputMode="adjustResize"`, aby klawiatura ekranowa nie zasłaniała pól formularzy.
