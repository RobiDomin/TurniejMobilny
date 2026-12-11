# Diagram przypadków użycia UML

Poniższy diagram przedstawia główne przypadki użycia aplikacji **TurniejMobilny** w podziale na dwie role funkcjonalne opisane w [`REQUIREMENTS.md`](../../REQUIREMENTS.md) (w aplikacji offline obie role korzystają ze wspólnych ekranów bez systemu kont).

```mermaid
flowchart LR
    Org["Organizator turnieju"]
    Part["Uczestnik turnieju"]

    subgraph App["TurniejMobilny (Offline Android App)"]
        UC1["UC-1: Konfiguracja turnieju i drużyn"]
        UC2["UC-2: Planowanie terminarza z kontrolą konfliktów"]
        UC3["UC-3: Wprowadzanie i korekta wyników meczów"]
        UC4["UC-4: Przeglądanie tabeli ligowej i filtrowanie terminarza"]
        UC5["UC-5: Udostępnianie wyników i kopia zapasowa JSON"]
        UC6["Wczytanie danych demonstracyjnych (Puchar Miasta)"]
        UC7["Zmiana motywu aplikacji (Jasny / Ciemny / Systemowy)"]
    end

    Org --> UC1
    Org --> UC2
    Org --> UC3
    Org --> UC4
    Org --> UC5
    Org --> UC6
    Org --> UC7

    Part --> UC4
    Part --> UC5
    Part --> UC7
```

## Opis głównych przypadków użycia

| Kod | Nazwa | Aktorzy | Rezultat końcowy |
| :--- | :--- | :--- | :--- |
| **UC-1** | Konfiguracja turnieju i drużyn | Organizator | Utworzenie lub edycja turnieju oraz dodanie/edycja/usunięcie drużyn z walidacją unikalności. |
| **UC-2** | Planowanie terminarza | Organizator | Dodanie lub edycja spotkania z blokadą samomeczu, duplikatu par i nakładania terminów. |
| **UC-3** | Zarządzanie wynikami | Organizator | Atomowy zapis statusu `Rozegrany` i nieujemnych bramek oraz natychmiastowe przeliczenie tabeli. |
| **UC-4** | Przeglądanie tabeli i filtrów | Organizator, Uczestnik | Wgląd w aktualną klasyfikację (10 kolumn) oraz filtrowanie terminarza według statusu i drużyny. |
| **UC-5** | Udostępnianie i kopia JSON | Organizator, Uczestnik | Eksport tekstu przez `Intent.ACTION_SEND` oraz zapis/odczyt pliku JSON przez SAF. |
