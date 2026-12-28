# Arquitetura do Projeto — Extreme Angling

Este documento descreve a organização atual do projeto **Extreme Angling** com base na estrutura observada no repositório.

## Configuração e Build
- **Build System:** Gradle (`build.gradle.kts`, `settings.gradle.kts`)
- **Plugin Hytale:** `dev.scaffoldit` (`0.2.+`), patchline `pre-release`, versão `latest`
- **Manifest:**
  - `Group`: `Hyn4`
  - `Name`: `Extreme Angling`
  - `Main`: `org.example.ExtremeAngling`

## Estrutura de Pacotes (`src/main/java/org/example/`)

| Pacote | Papel observado | Exemplos de classes existentes |
| --- | --- | --- |
| `org.example` | Ponto de entrada do mod | `ExtremeAngling.java` |
| `commands` | Comandos do mod | `DisplayFishPoolCommand`, `RpgCommand`, `RPGSpawnCommand`, `RPGStatCommand`, `RPGXpCommand` |
| `components` | Componentes de entidades/estado (ECS) | `BobberPhysicsComponent`, `FishComponent`, `FishermanComponent`, `PlayerRPGComponent` |
| `events` | Definições de eventos do mod | `CameraControllerEvent`, `CatchFishEvent`, `GiveXPEvent`, `LevelUpEvent`, `RemoveXPEvent`, `StartFishingEvent`, `StartMinigameEvent`, `StopFishingEvent` |
| `handlers` | Tratadores de eventos | `CameraControllerHandler`, `CatchFishHandler`, `GiveXPHandler`, `LevelUpHandler`, `RemoveXPHandler`, `StartFishingHandler`, `StartMinigameHandler`, `StopFishingHandler` |
| `interactions` | Interações customizadas | `MyCustomInteraction`, `StartReelingToggleInteraction`, `StopReelingToggleInteraction` |
| `level` | Progressão e tabela de XP | `XPTable` |
| `Pages` | Páginas de UI | `FishingPage` |
| `systems` | Sistemas ECS / de atualização | `BobberPhysicsSystem`, `FishingSystem`, `PlayerJoinSystem`, `XPGainSystem` |
| `ui` | Interfaces/HUDs | `FishingUI` |
| `utils` | Utilitários e modelos auxiliares | `CameraState`, `EnvironmentParser`, `FishingContext`, `FishType`, `ZoneInfo` |

## Recursos (`src/main/resources/`)
- `manifest.json`
- `Common/` — Animações (`.blockyanim`), ícones, modelos (`.blockymodel`), texturas, sons (`.ogg`) e HUDs (`.ui`).
- `Server/` — Definições JSON de eventos de áudio, itens, animações, modelos e sistemas/spawners de partículas.

> **Nota:** Detalhes internos de cada classe devem ser consultados diretamente nos arquivos-fonte antes de qualquer alteração ou explicação.
