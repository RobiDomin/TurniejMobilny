# Kompilacja dokumentacji TurniejMobilny

Źródło to main.tex, ilustracje znajdują się w sąsiednim katalogu screenshots, a diagramy projektowe w katalogu diagrams. Zrzuty przedstawiają wcześniejszą demonstrację. Bieżący protokół testów znajduje się w [TEST_REPORT.md](../../TEST_REPORT.md).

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
