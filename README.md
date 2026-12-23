<img src="src/main/resources/assets/chatfilter/icon.png" width="128">

# Chat filter 5.5.0v

Mod kliencki (Fabric) dla Minecraft **1.21.11**. Zbiera ważne wiadomości z czatu i pomaga je moderować.

## Instalacja
1. Zainstaluj **Fabric Loader** i **Fabric API** dla 1.21.11.
2. Pobierz `.jar` z zakładki **Releases**.
3. Wrzuć go do folderu `mods` i usuń starszą wersję.
4. W grze naciśnij **K** (klawisz można zmienić w sterowaniu).

## Okno filtra

### Zakładki
| Zakładka | Co pokazuje |
|---|---|
| **Czat** | wiadomości ze słowami z filtra, linkami i blokowanymi stronami |
| **HelpOp** | zgłoszenia helpop, z licznikiem niezałatwionych |
| **KONSOLA** | wiadomości konsoli i komunikaty o karach |
| **SPRAWDZANIE** | wiadomości serwera z nagłówkiem `SPRAWDZANIE »` |

### Przy wiadomości
- **[+]** dodaje gracza do zapisanych i kopiuje nick do schowka
- **[x]** usuwa wiadomość z okna
- **[\/]** otwiera pasek kary
- **[✔]** w HelpOp oznacza zgłoszenie jako załatwione
- **kliknięcie w treść** pokazuje kontekst (linie przed i po), **Kopiuj** i **Kopiuj dowód**

Jest też wyszukiwarka po nicku i treści, licznik wykroczeń oraz zmiana języka: PL, EN, DE, FR, ES, IT.

## Kary
- Przełącznik **/mute** i **/ban**
- **Mute:** wartość, jednostka (`m`, `h`, `d`), powód i cichy `-h`
- **Ban:** 1, 3, 7, 14, 21, 30, 90 lub **PERM**, jednostka i powód
- Podgląd całej komendy i potwierdzenie przed wysłaniem

Komendy działają tylko, jeśli masz na serwerze odpowiednie uprawnienia.

## Przyciski na dole okna
- **Zapisani gracze:** mute, ban, notatki (**N**), usuwanie
- **Słowa filtra:** kategorie WULG, REKLAMA, INNE, DOZWOLONE; wykrywa też `s k l e p`, `skl3p`, `skleeep`
- **Historia kar:** usuwanie wpisów (**[x]**) i eksport do pliku
- **Ustawienia**
- **Wyczyść:** czyści okno i log moda

## Ustawienia
| Opcja | Działanie | Domyślnie |
|---|---|---|
| Dźwięk | dźwięk i powiadomienie o wiadomości | WŁ |
| Łapanie linków | linki i adresy IP jako REKLAMA | WYŁ |
| Ukryj zakupy | pomija ogłoszenia o zakupach | WYŁ |
| Wiadomości prywatne | czy filtr czyta prywatne | WYŁ |
| Filtr prywatnych | WYŁ pokazuje wszystkie prywatne (gdy są czytane) | WŁ |
| Powody mutów | skróty, pełne zdania i czasy | |
| Powody bana | skróty i pełne zdania | |
| Komendy | własne komendy mute i ban, np. `/tempmute` | `/mute`, `/ban` |
| Blokowane strony | np. `youtube.com`; opcja **Ukrywaj z czatu** | WYŁ |

W komendach można używać `{nick}`, `{czas}`, `{jednostka}` i `{powod}`.

## Pliki
| Miejsce | Zawartość |
|---|---|
| `config/chatfilter-*.txt` | ustawienia, słowa, gracze, notatki, historia kar |
| `logs/chatfilter.log` | zebrane wiadomości |
| `chatfilter-export/` | wyeksportowana historia kar |

## Budowanie
`./gradlew build` (Java 25). Plik pojawi się w `build/libs/`. Na GitHubie budowanie i publikacja w Releases uruchamiają się po każdym commicie.
