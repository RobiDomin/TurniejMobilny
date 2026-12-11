# **Założenia projektowe**

**Projekt aplikacji mobilnej TurniejMobilny** – Systemy urządzeń mobilnych, WSB Merito Chorzów

## **1\. Charakterystyka projektu**

Przedmiotem projektu jest zaprojektowanie, wykonanie, przetestowanie i udokumentowanie natywnej aplikacji mobilnej na system Android o nazwie TurniejMobilny. Aplikacja będzie służyła do organizacji oraz obsługi amatorskiego turnieju piłkarskiego rozgrywanego systemem ligowym, w którym każda drużyna rozgrywa mecz z każdą pozostałą drużyną.

Aplikacja umożliwia tworzenie i edycję turnieju, dodawanie drużyn, zarządzanie terminarzem oraz wprowadzanie wyników spotkań. Dane turniejowe – informacje o turnieju, zaplanowane mecze, wyniki oraz aktualna tabela – będą dostępne do przeglądania.

Projekt stanowi samodzielną implementację inspirowaną funkcjonalnością systemów do zarządzania turniejami sportowymi, takich jak Tournify. Nie zakłada kopiowania istniejącego interfejsu ani wykorzystywania nieudokumentowanych usług zewnętrznych.

## **2\. Cel projektu**

Głównym celem projektu jest stworzenie prostej, funkcjonalnej i intuicyjnej aplikacji mobilnej, która usprawni organizację lokalnych turniejów piłkarskich oraz ułatwi dostęp do najważniejszych informacji dotyczących rozgrywek.

Cele szczegółowe:

•         umożliwienie tworzenia i edycji turnieju piłkarskiego;  
•         umożliwienie dodawania i edytowania drużyn;  
•         uporządkowanie terminarza spotkań;  
•         umożliwienie wprowadzania i aktualizowania wyników meczów;  
•         automatyczne obliczanie punktacji i pozycji drużyn w tabeli;  
•         zapewnienie łatwego dostępu do informacji o turnieju;  
•         trwałe przechowywanie danych w lokalnej bazie danych urządzenia;  
•         zapewnienie poprawnego działania aplikacji w przypadku błędnych danych wejściowych i zmian konfiguracji urządzenia.

## **3\. Skład zespołu projektowego i podział obowiązków**

**Skład zespołu:** Dominik Faulhaber, Marek Jóskowiak, Mateusz Baran

Podział obowiązków będzie obejmował analizę wymagań, projektowanie interfejsu, implementację logiki aplikacji i bazy danych, testowanie, integrację poszczególnych elementów oraz przygotowanie dokumentacji.

## **4\. Grupa docelowa i użytkownicy**

Aplikacja jest skierowana do dwóch grup odbiorców:

**Organizator turnieju** – osoba, która:

•         tworzy i edytuje turniej;  
•         dodaje i edytuje drużyny;  
•         zarządzanie terminarzem spotkań;  
•         wprowadza i aktualizuje wyniki.

**Uczestnik turnieju** – osoba, która:

•         przegląda informacje o turnieju i listę drużyn;  
•         sprawdza terminarz i wyniki rozegranych meczów;  
•         przegląda aktualną tabelę ligową.

W wersji podstawowej wszystkie funkcje są dostępne w jednej aplikacji, bez logowania, rejestracji i rozdzielania uprawnień. Obie grupy korzystają z tych samych ekranów. Rozdzielenie ról (tryb organizatora i tryb widza) oraz system kont stanowią planowane rozszerzenie projektu (sekcja 13).

## **5\. Zakres funkcjonalny aplikacji**

Podstawowa wersja aplikacji obsługuje jeden turniej piłkarski rozgrywany systemem ligowym, co pozwala skoncentrować się na poprawnej realizacji głównych funkcjonalności.

### **5.1. Zarządzanie turniejem**

•         tworzenie turnieju;  
•         edytowanie danych turnieju (nazwa, dyscyplina, data);  
•         wyświetlanie informacji o turnieju.

### **5.2. Zarządzanie drużynami**

•         dodawanie drużyn do turnieju;  
•         edytowanie nazw drużyn;  
•         wyświetlanie listy drużyn;  
•         walidacja nazw i identyfikatorów drużyn (nazwa niepusta, unikalna w obrębie turnieju, identyfikator nadawany automatycznie);  
•         zapobieganie dodawaniu drużyn o niepoprawnych lub powtarzających się danych;  
•         usuwanie drużyn – szczegółowa reguła (co dzieje się z meczami usuwanej drużyny) zostanie ustalona podczas implementacji; wstępnie usunięcie będzie możliwe tylko dla drużyny, która nie występuje w żadnym meczu.

• 	usuwanie drużyny biorącej udział w meczach odbywa się po potwierdzeniu przez użytkownika w oknie dialogowym i powoduje jednoczesne usunięcie jej spotkań oraz przeliczenie tabeli. 

Do zademonstrowania działania aplikacji turniej będzie zawierał co najmniej cztery drużyny. Jest to wymóg demonstracji, a nie ograniczenie aplikacji: aplikacja nie blokuje turnieju z inną liczbą drużyn.

### **5.3. Zarządzanie terminarzem**

•         dodawanie meczów do terminarza;  
•         wybór dwóch różnych drużyn tego samego turnieju (mecz z tą samą drużyną po obu stronach jest odrzucany z komunikatem błędu);  
•         określanie daty i godziny spotkania;  
•         określanie boiska lub miejsca rozegrania meczu;  
•         określenie statusu spotkania (zaplanowany, rozegrany);  
•         wyświetlanie terminarza w kolejności chronologicznej;  
•         wyświetlanie meczów wybranej drużyny;  
•         kontrola oczywistych konfliktów terminów: dwa mecze nie mogą odbywać się na    tym samym boisku w tym samym terminie (dokładna definicja konfliktu, np. z uwzględnieniem czasu trwania meczu, zostanie ustalona podczas implementacji);  
•         możliwość edycji danych spotkania.

• 	konflikt terminów na jednym boisku występuje, gdy mecze nakładają się na siebie w domyślnym oknie 60 minut (czas trwania meczu można zmienić w ustawieniach turnieju);

• 	ta sama drużyna nie może rozgrywać dwóch spotkań o tej samej porze, nawet na różnych boiskach;

• 	filtrowanie listy meczów według statusu (wszystkie, zaplanowane, rozegrane).

Demonstracyjny terminarz będzie zawierał co najmniej sześć spotkań. Mecze są dodawane ręcznie. Automatyczne generowanie terminarza jest traktowane jako rozszerzenie projektu.

### **5.4. Zarządzanie wynikami**

•         wprowadzanie wyników zakończonych spotkań;  
•         edytowanie wcześniej wprowadzonych wyników;  
•         walidacja danych wejściowych;  
•         odrzucanie wyników zawierających wartości ujemne;  
•         odrzucanie zapisu wyniku dla meczu, w którym ta sama drużyna występuje po obu stronach;  
•         rozróżnianie meczów rozegranych i nie rozegranych;  
•         brak możliwości zapisania wyniku dla meczu nie rozegranego;  
•         aktualizacja tabeli ligowej po każdej zmianie wyniku.

Wyniki są zapisywane jako nieujemne liczby całkowite. W przypadku meczu nie rozegranego pola wyniku nie są uzupełniane.

### **5.5. Tabela ligowa**

Aplikacja automatycznie generuje tabelę klasyfikacyjną na podstawie rozegranych spotkań. Tabela zawiera:

•         pozycję drużyny;  
•         nazwę drużyny;  
•         liczbę rozegranych meczów;  
•         liczbę zwycięstw, remisów i porażek;  
•         liczbę zdobytych i straconych bramek;  
•         bilans bramkowy;  
•         liczbę zdobytych punktów.

Tabela jest aktualizowana po wprowadzeniu nowego wyniku lub poprawieniu wcześniej zapisanego wyniku.

### **5.6. Szczegóły meczu**

Widok szczegółów meczu prezentuje:

•         nazwy obu drużyn;  
•         datę i godzinę spotkania;  
•         boisko lub miejsce rozegrania meczu;  
•         aktualny wynik;  
•         status spotkania;  
•         możliwość edycji danych meczu i wyniku.

### **5.7. Dodatkowe funkcje** 

* udostępnianie aktualnej tabeli ligowej i terminarza w formie tekstowej przez systemowe okno udostępniania Androida;  
* zapis i odczyt kopii zapasowej danych turnieju do pliku JSON w pamięci urządzenia;  
* możliwość wczytania przykładowego zestawu danych (4 drużyny i 6 meczów) w celu szybkiego przetestowania aplikacji.

**5.8 Główne przypadki użycia i nawigacja między ekranami** 

* **UC-1:** konfiguracja turnieju i drużyn – Organizator tworzy turniej (nazwa, dyscyplina, data), a następnie dodaje co najmniej cztery unikalne drużyny.  
* **UC-2:** planowanie terminarza spotkań – Organizator dodaje mecze, wybierając dwie różne drużyny, termin oraz boisko; aplikacja blokuje zapis w przypadku konfliktu czasowego lub boiskowego.  
* **UC-3:** wprowadzenie i korekta wyniku meczu – Organizator otwiera szczegóły spotkania, oznacza je jako rozegrane i wpisuje nieujemne liczby bramek; aplikacja zapisuje wynik i automatycznie przelicza tabelę.  
* **UC-4:** przeglądnie tabeli i filtrowanie terminarza – Użytkownik sprawdza aktualną klasyfikację w tabeli ligowej oraz filtruje listę meczów według statusu (wszystkie, zaplanowane, rozegrane) lub wybranej drużyny.  
* **UC-5:** udostępnienie wyników i kopia zapasowa – Użytkownik udostępnia aktualną tabelę i terminarz w formie tekstowej przez systemowe okno udostępniania Androida (Intent) lub eksportuje dane turnieju do pliku JSON.

**Przepływ między ekranami:**

Ekran główny (podsumowanie turnieju i nawigacja dolna) umożliwia przejście do trzech głównych widoków: Drużyny (lista, dodawanie, edycja i usuwanie drużyn), Terminarz (lista chronologiczna z filtrami \\rightarrow formularz dodawania/edycji meczu \\rightarrow ekran Szczegóły meczu z formularzem wyniku) oraz Tabela ligowa (klasyfikacja z opcją udostępnienia i eksportu).

## **6\. Zasady rozgrywania turnieju i punktacji**

Formatem rozgrywek jest system ligowy każdy z każdym: każda drużyna rozgrywa jedno spotkanie z każdą inną drużyną. Dla czterech drużyn liczba spotkań w jednej rundzie wynosi sześć.

Przyjęty system punktacji:

•         zwycięstwo – 3 punkty;  
•         remis – 1 punkt dla każdej drużyny;  
•         porażka – 0 punktów.

Kolejność drużyn w tabeli ustalana jest na podstawie następujących kryteriów:

1\.       liczba zdobytych punktów – malejąco;  
2\.       bilans bramkowy – malejąco;  
3\.       liczba zdobytych bramek – malejąco;  
4\.       nazwa drużyny – alfabetycznie;  
5\.       identyfikator drużyny – rosnąco jako kryterium ostateczne.

Zastosowanie dodatkowych kryteriów zapewnia deterministyczną kolejność drużyn również w przypadku identycznych wyników sportowych. Mecze, które nie zostały rozegrane, nie są uwzględniane w obliczeniach tabeli.

## **7\. Wymagania niefunkcjonalne**

•         **Użyteczność:** interfejs jest prosty, czytelny i intuicyjny, dostosowany do ekranów telefonów.  
•         **Wydajność:** podstawowe operacje są wykonywane sprawnie.  
•         **Niezawodność:** aplikacja prawidłowo obsługuje błędne dane wejściowe i nie dopuszcza do zapisania niepoprawnych wyników.  
•         **Trwałość danych:** informacje zapisane w bazie są dostępne po zamknięciu i ponownym uruchomieniu aplikacji.  
•         **Odporność na zmiany konfiguracji:** aplikacja zachowuje istotny stan interfejsu (np. wybrany mecz) po obróceniu urządzenia; mechanizm (np. ViewModel lub onSaveInstanceState) zostanie wybrany podczas implementacji.  
•         **Obsługa błędów:** użytkownik otrzymuje czytelne komunikaty w przypadku niepoprawnych danych lub nieudanych operacji oraz informację o pustych listach.  
•         **Dostępność:** aplikacja działa na urządzeniach z wybraną minimalną wersją systemu Android (zostanie wskazana w dokumentacji).

•         **Wersja systemu:** aplikacja wymaga systemu Android w wersji co najmniej 8.0 (API 26).   
•         **Wygląd interfejsu:** aplikacja obsługuje tryb jasny oraz tryb ciemny. 

## **8\. Wykorzystywane technologie i narzędzia**

•         **Android Studio** – środowisko programistyczne;  
•         **Kotlin** – podstawowy język programowania;  
•         **Android SDK** – zestaw narzędzi do tworzenia aplikacji;  
•         **Android Views i XML** – budowa interfejsu użytkownika;  
•         **Activity i Fragment** – organizacja ekranów aplikacji;  
•         **Intent** – nawigacja i przekazywanie danych między ekranami;  
•         **Room** – lokalne przechowywanie danych w bazie SQLite;  
•         **Git** – kontrola wersji;  
•         **Android Emulator** – testowanie na urządzeniu wirtualnym.

•         **ViewModel oraz korutyny Kotlina** – zarządzanie stanem ekranu i asynchroniczna obsługa bazy danych w tle;   
•         **Material Design 3** – spójne komponenty interfejsu użytkownika. 

## **9\. Projekt danych i struktura bazy (wersja wstępna)**

Dane aplikacji są przechowywane lokalnie z wykorzystaniem biblioteki Room. Logika dostępu do danych jest oddzielona od logiki interfejsu użytkownika. Poniższy opis jest wstępny; diagram encji i ostateczny schemat zostaną przygotowane podczas implementacji bazy danych.

Podstawowe encje:

**Tournament:** identyfikator, nazwa, dyscyplina sportowa, data.

**Team:** identyfikator, identyfikator turnieju, nazwa drużyny.

**Match:** identyfikator, identyfikator turnieju, identyfikatory obu drużyn, data i godzina, miejsce rozegrania, wynik pierwszej i drugiej drużyny (opcjonalny), status spotkania.

Referencje do drużyn w meczu wskazują drużyny należące do tego samego turnieju. Wynik jest zapisywany wyłącznie dla spotkań oznaczonych jako rozegrane. Tabela ligowa nie jest przechowywana jako niezależny zestaw danych – jest obliczana na podstawie wyników rozegranych spotkań.

Wybór lokalnej bazy danych Room (SQLite) zamiast własnego backendu sieciowego wynika ze specyfiki amatorskich turniejów rozgrywanych na lokalnych boiskach, często bez stabilnego dostępu do Internetu. Rozwiązanie offline-first eliminuje konieczność utrzymywania serwera, zapewnia natychmiastowe działanie interfejsu, weryfikację zapytań SQL na etapie kompilacji oraz automatyczne odświeżanie widoków po każdej zmianie wyniku.

## **10\. Architektura i sposób realizacji projektu**

Aplikacja jest realizowana w natywnym środowisku Android i podzielona na warstwę interfejsu użytkownika, logikę aplikacji oraz warstwę dostępu do danych. Logika obliczania tabeli i walidacji danych jest oddzielona od ekranów, co ułatwia testowanie i dalszą rozbudowę.

Planowane etapy realizacji:

1\.       Analiza wymagań i przygotowanie przypadków użycia.  
2\.       Utworzenie projektu w Android Studio i konfiguracja środowiska.  
3\.       Projekt ekranów i nawigacji.  
4\.       Implementacja modelu danych i lokalnej bazy Room.  
5\.       Implementacja zarządzania turniejem i drużynami.  
6\.       Implementacja terminarza i szczegółów meczów.  
7\.       Implementacja wprowadzania i edycji wyników.  
8\.       Implementacja algorytmu tabeli ligowej.  
9\.       Testowanie logiki, walidacji i działania aplikacji.  
10\.   Przygotowanie demonstracji oraz dokumentacji końcowej.

## **11\. Testowanie aplikacji**

Aplikacja zostanie przetestowana na emulatorze Android lub urządzeniu fizycznym. Testy ręczne obejmą:

1\.       utworzenie turnieju, dodanie co najmniej czterech drużyn i wprowadzenie terminarza sześciu meczów;  
2\.       próbę zapisania meczu z tą samą drużyną po obu stronach oraz wyniku ujemnego (oba przypadki muszą zostać odrzucone);  
3\.       wprowadzenie wyniku i sprawdzenie aktualizacji tabeli, a następnie poprawę wyniku i sprawdzenie ponownego przeliczenia;  
4\.       sprawdzenie remisu oraz kolejności drużyn przy identycznej liczbie punktów;  
5\.       sprawdzenie trwałości danych po zamknięciu i ponownym uruchomieniu aplikacji;  
6\.       sprawdzenie zachowania stanu po obróceniu urządzenia;  
7\.       sprawdzenie komunikatów błędów i pustych list;  
8\.       obsługę braku sieci i niepoprawnej odpowiedzi API – nie dotyczy, ponieważ aplikacja działa wyłącznie offline i nie korzysta z sieci.

Zostaną przygotowane co najmniej dwa automatyczne testy logiki tabeli ligowej: obliczenie wyniku meczu (wygrana i remis) oraz poprawa wcześniej wprowadzonego wyniku. Rezultaty testów ręcznych zostaną przedstawione w protokole testowym wraz ze zrzutami ekranu.

## **12\. Ograniczenia projektu**

Podstawowa wersja aplikacji ma ograniczony zakres funkcjonalny, dostosowany do możliwości realizacji w ramach zajęć laboratoryjnych:

•         aplikacja jest przeznaczona na system Android;  
•         obsługiwany jest jeden turniej;  
•         dane są przechowywane lokalnie, aplikacja działa offline i nie korzysta z sieci ani własnego API;  
•         brak synchronizacji danych między urządzeniami;  
•         brak rejestracji, logowania i rozdzielenia uprawnień;  
•         podstawowym formatem rozgrywek jest liga każdy z każdym;  
•         terminarz jest wprowadzany ręcznie;  
•         aplikacja obsługuje własne dane turniejowe, bez integracji z zewnętrznymi serwisami sportowymi.

## **13\. Możliwości dalszego rozwoju**

•         tryb organizatora i tryb widza z rozdzieleniem uprawnień;  
•         obsługa wielu turniejów;  
•         automatyczne generowanie terminarza każdy z każdym;  
•         turnieje pucharowe i inne formaty rozgrywek;  
•         rejestracja i logowanie użytkowników;  
•         synchronizacja danych z serwerem i publiczny widok wyników;  
•         powiadomienia o nadchodzących meczach i zmianach terminów;  
•         składy drużyn i statystyki zawodników.

## **14\. Porównanie z inspiracją (Tournify)**

Tournify jest wykorzystywany wyłącznie jako inspiracja funkcjonalna. Poniżej zestawiono wycinek funkcji realizowany w projekcie.

| Funkcja | Tournify (opis na stronie serwisu) | TurniejMobilny |
| :---- | :---- | :---- |
| Tworzenie turnieju i drużyn | tak | tak – jeden turniej, ręczne dodawanie drużyn |
| Format ligowy i tabela | tak | tak – każdy z każdym, tabela wyliczana automatycznie |
| Terminarz i boiska | tak, z automatycznym generowaniem | tak – wprowadzany ręcznie, z kontrolą konfliktów na boisku |
| Wprowadzanie wyników | tak | tak – z walidacją i przeliczaniem tabeli |
| Faza pucharowa | tak | nie – rozszerzenie |
| Role organizator/widz, publiczny widok | tak | nie – rozszerzenie |
| Powiadomienia, rejestracja drużyn, sędziowie | tak | nie – rozszerzenie |

## **15\. Rezultat końcowy projektu**

Rezultatem projektu będzie działająca natywna aplikacja na system Android, umożliwiająca organizację i obsługę piłkarskiego turnieju ligowego: utworzenie turnieju, dodanie drużyn, wprowadzenie terminarza, zarządzanie wynikami oraz automatyczne generowanie tabeli.

Aplikacja zostanie przetestowana na przykładowych danych obejmujących co najmniej cztery drużyny i sześć meczów, w tym spotkanie zakończone remisem i spotkanie nierozegrane.

Dokumentacja końcowa będzie zawierała opis wymagań, model danych, architekturę, opis nawigacji i cyklu życia, algorytm tabeli, instrukcję budowania, wyniki testów, ograniczenia, źródła oraz zrzuty ekranu. Do oddania zostaną przygotowane także: repozytorium z plikiem README.md, źródła dokumentacji w LaTeX, skompilowany PDF i materiał do demonstracji.

## **16\. Źródła**

•         Tournify – inspiracja funkcjonalna: https\://tournifyapp.com  
•         Android Developers – cykl życia Activity: https\://developer.android.com/guide/components/activities/activity-lifecycle  
•         Android Developers – Room: https\://developer.android.com/training/data-storage/room  
•         Android Developers – testowanie aplikacji: https\://developer.android.com/training/testing

