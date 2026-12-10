# Whispers of the Wildwood

Joc 2D top-down pixel art realizat in **Java** cu **libGDX** si **Gradle**.
Esti o vrajitoare care apara padurea Wildwood de Regele Aldric, cu ajutorul pisicii Luna.

## Rulare
- **VS Code**: apasa **F5** (configuratia `Run Whispers of the Wildwood`) sau ruleaza `.\run.bat`.
- Necesita JDK 21+ (testat cu Temurin 25).

## Controale
| Tasta | Actiune |
|---|---|
| `W A S D` / Sageti | Deplasare |
| `E` / `Space` | Interactiune (culege, vorbeste, cazan, doarme, Luna) |
| `1`-`9` | Selecteaza obiect din hotbar / alege raspuns in dialog (1-5) |
| `F` | Planteaza / Uda / Recolteaza / Bea potiunea selectata |
| `C` | Cazanul de potiuni |
| `T` | Vinde obiectul selectat (langa Negustorul Radu) |
| `G` | Mangaie pisica Luna (+energie) |
| `Q` | Lista misiunilor (principale + secundare) |
| `ESC` | Meniu pauza (salvare in 3 sloturi) |

## Caracteristici
- Lume **160x110** generata procedural pe baza unui **seed** (poiana, padure, sat, castel), cu aliniere pe grid.
- **Storyline pe 6 capitole**, 3 misiuni secundare, 7 NPC-uri, 3 finaluri.
- **Vreme dinamica** (zile ploioase in functie de seed; ploaia uda culturile) si ciclu **zi/noapte**.
- Farming in 4 stadii, alchimie (4 potiuni), economie (cumpara/vinde), marcaje `!` pentru misiuni.
- Animale care se plimba, garduri, apa animata, minimap, 3 sloturi de salvare.

## Arhitectura (pachete)
```text
core/src/main/java/com/wildwood/
|-- WildwoodGame.java        # Intrare libGDX
|-- config/GameConfig.java   # Constante globale
|-- screens/                 # MainMenuScreen, GameScreen
|-- world/                   # WorldMap (seed), FarmingSystem, WeatherSystem, DayNightSystem, WorldProp, Forageable
|-- entities/                # Entity, Player, Npc, Familiar, WildAnimal
|-- graphics/                # SpriteLibrary, SpriteAnimator, DirectionalSprite, ParticleSystem
|-- items/                   # ItemType, Inventory
|-- alchemy/                 # PotionSystem
|-- narrative/               # StoryState, QuestManager, DialogueManager, SaveManager
|-- ui/                      # HudRenderer, MinimapRenderer
assets/
|-- data/                    # dialogues.json, quests.json, recipes.json, npcs.json
|-- pack/                    # sprite-uri (personaje, plante, cladiri, potiuni, animale)
```
