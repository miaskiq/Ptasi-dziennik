# Ptasi Dziennik

Wersja 0.1.0 na etap 3 JPWP. Wybierz się do Parku Miejskiego i rozpoznaj ptaki po wyglądzie i miejscu obserwacji. Poprawne odpowiedzi trafiają do Dziennika Terenowego.

## Wymagania

- JDK 21. Projekt sprawdzono na JDK 21.0.10 z JavaFX 21.0.10.
- Przy pierwszym uruchomieniu potrzebny jest dostęp do Maven Central. Dołączony [Maven Wrapper](https://maven.apache.org/tools/wrapper/) pobiera Maven 3.9.12. Maven pobiera też biblioteki projektu.

## Uruchomienie w PowerShellu

Uruchom aplikację z katalogu zawierającego `pom.xml`.

```powershell
.\mvnw.cmd javafx:run
```

Jeśli Wrapper zgłosi problem ze znalezieniem JDK, ustaw `JAVA_HOME` na katalog swojej instalacji i ponów polecenie. Poniżej jest ścieżka użyta podczas weryfikacji.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.10'
.\mvnw.cmd javafx:run
```

Poniższe polecenie kompiluje i pakuje projekt.

```powershell
.\mvnw.cmd package
```

## Pierwsza wyprawa

Wybierz **Nowa wyprawa**, a następnie **Park Miejski** i **Rozpocznij wyprawę**. Poruszaj postacią za pomocą strzałek lub WASD. Od miejsca startu idź w lewo. Przy stawie krąg zmieni kolor na żółty. Wejdź w niego, aby otworzyć zadanie z dwiema fotografiami.

Wybierz zdjęcie pasujące do wskazówki. Po błędnej odpowiedzi możesz spróbować ponownie. **Wróć na mapę** przywraca pozycję postaci. Aby ponownie otworzyć obserwację, wyjdź z kręgu i wejdź do niego jeszcze raz. Przycisk **Aleja lipowa** otwiera drugie zadanie z odpowiedziami tekstowymi.

## Dziennik i kod

Przy uruchomieniu z katalogu projektu zapis trafia do `data/obserwacje.csv`. Gra tworzy plik przy pierwszej poprawnej identyfikacji i wczytuje go przy otwarciu Dziennika Terenowego. Daty mają format `RRRR-MM-DD`, separatorem jest przecinek, a kodowaniem UTF-8. Pierwszy wiersz zawiera nazwy kolumn.

```csv
data,miejsce,gatunek
2026-12-10,Park Miejski – Brzeg stawu,Krzyżówka
```

Gra zapisuje każdy ukończony punkt raz na wyprawę. Pozycja postaci i stan ukończenia punktów są przechowywane w pamięci do rozpoczęcia nowej wyprawy. Dotychczasowe wpisy pozostają w CSV.

Pakiet `ui` zawiera interfejs, `game` obsługuje ruch i rozpoznawanie, a `journal` odpowiada za odczyt i zapis. Docelową architekturę całej gry przedstawia [diagram klas](docs/diagram-klas.png) z [edytowalnym źródłem PlantUML](docs/diagram-klas.puml).

## Zasoby i licencje

Obie fotografie są dołączone do gry w katalogu `src/main/resources/images/`. Aplikacja wczytuje je lokalnie, także bez dostępu do internetu.

| Plik i gatunek | Autor i źródło | Licencja | Zmiany |
| --- | --- | --- | --- |
| `krzyzowka.jpg` — samiec krzyżówki (*Anas platyrhynchos*) | Alexis Lours, [Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Mallard_2025_11_15_02.jpg) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Wersja 1280 × 853 px z Commons. JavaFX skaluje cały kadr proporcjonalnie. |
| `lyska.jpg` — łyska (*Fulica atra*) | Alexis Lours, [Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Eurasian_Coot_2025_11_30_03.jpg) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) | Wersja 1280 × 853 px z Commons. JavaFX skaluje cały kadr proporcjonalnie. |

Źródła wskazówek terenowych — [krzyżówka, OTOP](https://otop.org.pl/wp-content/uploads/2023/01/Krzyzowka_-L.Wardecki_PTAKI_04_2020.pdf#page=1) i [bogatka, OTOP](https://otop.org.pl/zimowe-ptakoliczenie/najczesciej-obserwowane-gatunki/bogatka/).
