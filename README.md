# Whispers of the Wildwood

Joc 2D top-down pixel art realizat in **Java 21+** cu **libGDX** si **Gradle**.

## Rulare in VS Code
1. Asigura-te ca ai extensia **Extension Pack for Java** instalata in VS Code.
2. Apasa **F5** (configuratia `Run Whispers of the Wildwood` din `.vscode/launch.json`) **sau** ruleaza din terminalul VS Code:
   ```powershell
   .\run.bat
   ```

## Controale
- `W A S D` / `Sageti`: Deplasare vrajitoare
- `E` / `Space`: Interactiune cu Regele Aldric / continuare dialog
- `1`, `2`, `3`: Alegere raspuns in dialog (actualizeaza indicatorii `Padure`, `Sat`, `Coroana`)

## Arhitectura proiectului (pe pachete)
```text
Proiect java/
|-- assets/
|   |-- data/                  # Date JSON (dialoguri, NPC-uri, retete)
|   |-- sprites/               # Sprite-uri PNG cu fundal transparent
|-- core/src/main/java/com/wildwood/
|   |-- WildwoodGame.java      # Punctul principal de intrare libGDX
|   |-- config/
|   |   |-- GameConfig.java    # Constante globale (viewport, tile, viteza)
|   |-- graphics/
|   |   |-- SpriteAnimator.java# Animatie procedurala (idle/mers) + suport sprite-sheet
|   |-- world/
|   |   |-- TileType.java      # Tipuri de tile-uri si proprietati de coliziune
|   |   |-- WorldMap.java      # Generare harta, randare si coliziuni AABB
|   |-- entities/
|   |   |-- Entity.java        # Clasa de baza pentru entitati din lume
|   |   |-- Player.java        # Protagonista (miscare, coliziuni, animatie)
|   |   |-- Npc.java           # NPC cu atitudine ascunsa si indicator interactiune
|   |-- narrative/
|   |   |-- StoryState.java    # Indicatorii povestii (Padure, Sat, Coroana)
|   |   |-- DialogueManager.java # Incarcare si navigare dialoguri din JSON
|   |-- ui/
|   |   |-- HudRenderer.java   # Interfata HUD si caseta de dialog
|   |-- screens/
|       |-- GameScreen.java    # Ecranul principal de joc (update, camera, render)
|-- lwjgl3/                    # Launcher desktop LWJGL3
```
