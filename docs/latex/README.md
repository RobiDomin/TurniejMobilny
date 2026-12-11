# Kompilacja dokumentacji TurniejMobilny

Głównym źródłem jest main.tex. Podrozdział dowodów korzysta z defense-results.tex. Ilustracje interfejsu znajdują się w ../screenshots, a zrzuty prób w ../defense/screenshots. Przypisanie rzeczywistych zrzutów do scenariuszy jest w [protokole](../defense/PROTOKOL.md).

[Skompilowany dokument A4](main.pdf)

## Tectonic lub pdfLaTeX

Uruchom z katalogu głównego projektu:

    Set-Location docs/latex
    tectonic --untrusted main.tex

Tectonic sam wykonuje przebiegi potrzebne do ustalenia spisu treści. Pierwsze uruchomienie może pobrać pakiety do pamięci podręcznej Tectonic. Przy użyciu lokalnego MiKTeX lub TeX Live uruchom:

    Set-Location docs/latex
    pdflatex -interaction=nonstopmode -halt-on-error main.tex
    pdflatex -interaction=nonstopmode -halt-on-error main.tex

Sprawdź, czy kompilacja zakończyła się bez błędu i otwórz main.pdf. Źródło składa dokument na papierze A4 z obsługą języka polskiego.

## Overleaf

Zaimportuj zawartość pakietu dokumentacji z zachowaniem katalogów. Jako główny dokument wybierz docs/latex/main.tex. W Overleaf wybierz pdfLaTeX lub XeLaTeX. Lokalną kompilację zweryfikowano w Tectonic. Po uzupełnieniu faktycznego podziału pracy zespołu ponownie wygeneruj PDF.
