<img src="src/main/resources/assets/chatfilter/icon.png" width="128">

# Filtr czatu (Fabric, Minecraft 1.21.11)

Zbiera wiadomości z czatu zawierające wybrane słowa.

- **K**: otwiera okno z historią
- **Wyczyść**: usuwa historię z okna i plik `logs/chatfilter.log`
- Kliknięcie wiadomości zapisuje nick; lista jest pod przyciskiem **Zapisani gracze**
- Słowa kluczowe: przycisk **Słowa filtra** w oknie pod K

## Budowanie
`./gradlew build` (Java 25). Plik .jar pojawi się w `build/libs/`.
Na GitHubie budowanie uruchamia się samo (zakładka Actions).

## Instalacja
Wymaga Fabric Loader i Fabric API. Skopiuj .jar do folderu `mods`.
