# Kompilacja dokumentacji LaTeX (`docs/latex/main.tex`)

Na maszynie deweloperskiej nie jest zainstalowany lokalny kompilator LaTeX (`pdflatex`, `xelatex`, `lualatex`, MiKTeX ani TeX Live), dlatego przygotowano kompletne źródło dokumentacji wraz ze ścieżkami względnymi do rzeczywistych zrzutów ekranu (`../screenshots/*.png`).

## Sposób 1: Overleaf (zalecany, bez instalacji lokalnej)
1. Spakuj katalog `docs/` (zawierający zarówno `docs/latex/main.tex`, jak i `docs/screenshots/*.png`) do archiwum ZIP.
2. Wgraj archiwum jako nowy projekt w serwisie [Overleaf](https://www.overleaf.com/).
3. W ustawieniach kompilatora ustaw `latex/main.tex` jako główny dokument (*Main document*) i uruchom kompilację (`pdfLaTeX`).

## Sposób 2: Lokalnie (MiKTeX / TeX Live)
Przejdź do katalogu `docs/latex` i uruchom dwukrotnie `pdflatex` (w celu wygenerowania spisu treści i odsyłaczy):

```powershell
cd G:\TurniejMobilny\docs\latex
pdflatex -interaction=nonstopmode main.tex
pdflatex -interaction=nonstopmode main.tex
```

Wynikowy dokument powstanie jako `docs/latex/main.pdf`.
