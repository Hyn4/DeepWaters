# Decisões de Arquitetura e Design (ADRs)

Este arquivo registra as decisões de arquitetura e design tomadas durante o desenvolvimento do **Extreme Angling**.

## Formato para Novas Decisões

```markdown
## [ADR-XXXX] Título curto da decisão
- **Data:** YYYY-MM-DD
- **Status:** Proposta | Aceita | Substituída
- **Contexto:** Qual problema ou necessidade motivou a decisão.
- **Decisão:** O que foi decidido fazer e como se encaixa na arquitetura do mod.
- **Classes / Arquivos afetados:** Lista de arquivos ou pacotes relacionados.
- **Consequências:** Impactos positivos, trade-offs ou restrições decorrentes.
```

---

## Registro de Decisões

## [ADR-0001] Identidade do Mod: Combate em Cabo de Guerra e Leitura Sensorial
- **Data:** 2026-12-16
- **Status:** Aceita
- **Contexto:** O mod foi iniciado de forma improvisada e precisava de um foco claro para evitar crescer para direções conflitantes (colecionismo ou pesca casual).
- **Decisão:** O mod terá foco central na mecânica de minigame como uma batalha real (cabo de guerra) contra o peixe, dando vantagem a reflexos rápidos e leitura de padrões de movimento e dicas sensoriais antes da captura. Fica explicitamente fora do escopo ser um mod de coleção, pesca *"cozy"* ou mega RPG.
- **Classes / Arquivos afetados:** `.agents/one-page-design.md`, sistema de pesca (`FishingSystem`, `FishComponent`, `FishingUI`, áudio/partículas/câmera).
- **Consequências:** Toda nova feature deve ser avaliada pelo impacto direto na tensão, leitura sensorial e profundidade do minigame.

## [ADR-0002] Progressão por Zonas do Hytale (Estilo River Monsters)
- **Data:** 2026-12-16
- **Status:** Aceita
- **Contexto:** Sem foco em completar coleção de peixes, o jogador precisa de um objetivo claro e motivação contínua para pescar.
- **Decisão:** A progressão seguirá as zonas do Hytale rumo ao Peixe Boss de cada zona: peixes normais terão utilidade prática (comidas/buffs e/ou crafting de melhorias para vara, anzol, linha e boia) e uma chance aleatória de conter garrafinhas com pedaços de mapa; ao completar o mapa em uma mesa customizada, o jogador encontra um prefab de arena (lago/rio) onde poderá enfrentar o Boss usando uma isca específica, obtendo recompensas que impulsionam tanto a pesca quanto a progressão no Hytale.
- **Classes / Arquivos afetados:** `FishingContext`, `ZoneInfo`, `FishType` (a evoluir para suportar progressão por zona, drops/garrafinhas, equipamentos e bosses).
- **Consequências:** Cria um loop de curto, médio e longo prazo sem depender de colecionismo. Detalhes como a descoberta da isca do Boss e a receita exata dos upgrades permanecem em aberto para definição posterior.

## [ADR-0003] Desativação do Sistema de RPG / XP
- **Data:** 2026-12-16
- **Status:** Aceita (executada em 2026-12-19)
- **Contexto:** O sistema de XP, níveis e stats (`PlayerRPGComponent`, `XPTable`, eventos de XP) foi criado no início do projeto para aprendizado de ECS, mas não se encaixa no escopo definido (ADR-0001) nem no anti-escopo contra mega RPG.
- **Decisão:** Desativar/remover a progressão por XP/nível e atributos de RPG, concentrando a progressão do jogador em equipamento (vara, anzol, linha, boia), conhecimento dos padrões dos peixes e preparação de iscas.
- **Classes / Arquivos afetados:** `PlayerRPGComponent`, `XPTable`, `XPGainSystem`, `GiveXPEvent`/`GiveXPHandler`, `RemoveXPEvent`/`RemoveXPHandler`, `LevelUpEvent`/`LevelUpHandler`, `RPGXpCommand`, `RPGStatCommand`, `CatchFishHandler` (que hoje dispara `GiveXPEvent`).
- **Consequências:** Será necessário verificar o que dentro de `PlayerRPGComponent` pertence na verdade ao estado de pesca (ex.: `bobberId`, `fishBiting`) para manter/mover para `FishermanComponent` antes de remover a parte de RPG.

## [ADR-0004] Peixes Especiais em Instâncias de Mundos (Portais e Goblin Breach)
- **Data:** 2026-12-16
- **Status:** Aceita
- **Contexto:** O Hytale possui instâncias de mundos acessíveis por cristais/portais e a *Goblin Breach*, que muitas vezes acabam não sendo exploradas durante a campanha principal.
- **Decisão:** Incluir peixes especiais com recompensas exclusivas nessas instâncias de mundos (portais e *Goblin Breach*) para incentivar a exploração desses conteúdos e criar uma quebra de ritmo na progressão linear por zonas.
- **Classes / Arquivos afetados:** `.agents/one-page-design.md`, `FishingContext`, `ZoneInfo`, `EnvironmentParser`, `FishType`.
- **Consequências:** A detecção de contexto/pool de peixes precisará diferenciar não apenas zonas do mundo principal, mas também instâncias/mundos de portais e *Goblin Breach*.

## [ADR-0005] Distância de Arremesso como Guia de Dificuldade e Progressão
- **Data:** 2026-12-18
- **Status:** Aceita
- **Contexto:** Como a condição de vitória do minigame é trazer o peixe para perto do jogador, a distância entre o jogador e a boia já influencia diretamente a duração e dificuldade da luta. Além disso, o jogador precisa de agência para escolher o nível de desafio sem depender apenas de RNG ou atributos de RPG.
- **Decisão:** Utilizar a distância do arremesso da boia (controlada pelo preenchimento da barra de carga do arremesso via `ChargingInteraction` e medida a partir da posição salva do jogador ao iniciar a pesca, com movimento restrito durante a pesca) para determinar a faixa de peixes disponíveis: perto do jogador aparecem peixes menores e mais fáceis; mais longe podem aparecer peixes maiores e mais difíceis. A progressão será limitada fisicamente pelo comprimento máximo da linha no carretel e pela distância máxima de arremesso da vara.
- **Classes / Arquivos afetados:** `one-page-design.md`, interações de arremesso (`ChargingInteraction` / `StartFishingHandler`), `FishingContext`, `FishType`, `FishingSystem`, equipamentos de vara e linha.
- **Consequências:** Dá controle direto de risco/recompensa ao jogador no momento do arremesso e conecta naturalmente upgrades de vara (alcance) e linha (comprimento/margem de luta) à progressão de dificuldade.

## [ADR-0006] Curva de Dificuldade em Ritmo (Compasso e Padrões)
- **Data:** 2026-12-18
- **Status:** Aceita
- **Contexto:** O minigame base atual estava frenético demais (trocas de comportamento sem aviso e variação brusca de tensão), dificultando o aprendizado inicial. Além disso, escalar a dificuldade apenas aumentando atributos brutos não acompanha bem o aumento de margem de erro trazido por equipamentos melhores.
- **Decisão:** Estruturar o duelo de pesca com sensação próxima a um **jogo de ritmo**, baseado no compasso **Aviso (Telegraph) → Ação (Defesa/Controle) → Respiro (Janela de Recolhimento)**. A dificuldade escalará em tempo de aviso, ritmo e complexidade de padrões comportamentais (e não apenas em números):
  - **Início (peixes iniciais / arremessos curtos):** ritmo mais cadenciado, variação de tensão mais suave e peixes focados em uma mecânica por vez para introduzir o sistema com margem de aprendizado.
  - **Meio e Late Game / Bosses:** avisos mais curtos, combinação de comportamentos e padrões únicos reconhecíveis antes da captura.
  - **Equipamento vs. Habilidade:** upgrades de vara, linha, anzol e boia ampliam limites físicos e margem de erro, enquanto dominar o ritmo e os padrões continua sendo o fator decisivo.
- **Classes / Arquivos afetados:** `FishingSystem`, `FishComponent`, `FishType`, `FishingUI`, `backlog.md`.
- **Consequências:** Exige telegrafia audiovisual clara antes de trocas de comportamento, feedback visual distinto para cada estado do peixe (`PULLING` vs. `THRASHING` vs. cansado) e suavização na resposta do ponteiro de tensão.

## [ADR-0007] Detalhamento de Design: Pool de Peixes Guiada pela Distância de Arremesso
- **Data:** 2026-12-23
- **Status:** Aceita
- **Contexto:** A ADR-0005 estabeleceu que a distância do arremesso guia a dificuldade e a escolha de risco/recompensa do jogador. É necessário definir as regras concretas de como o arremesso controla essa distância e como ela filtra a pool de peixes.
- **Decisão:**
  1. **Controle de Distância por Carga (`ChargingInteraction`):** O jogador controla a força do arremesso pelo tempo que segura o botão secundário (barra de progresso nativa do `Charging`). O JSON de cada vara define os degraus de carga (`Next`) e a potência de lançamento associada, de modo que varas melhores alcançam distâncias maiores de forma natural.
  2. **Medição da Distância:** A distância considerada para a pool é a distância horizontal (`distanceXZ`) entre o jogador (com movimento restrito durante a pesca) e a boia na água.
  3. **Faixas de Distância por Espécie (`minDistance` / `maxDistance`):** Cada `FishType` define uma faixa de distância onde pode aparecer:
     - **Curta distância:** peixes menores/iniciais, luta mais curta e foco em aprendizado (pouca folga de linha consumida).
     - **Média distância:** peixes intermediários com padrões mistos.
     - **Longa distância:** peixes grandes/difíceis e raros, exigindo vara com maior alcance e linha mais longa no carretel.
  4. **Fallback Seguro:** Caso nenhum peixe da zona/horário/profundidade atenda à distância exata, a pool mantém fallback (ex.: `MINNOW`) para nunca impedir a fisgada.
- **Classes / Arquivos afetados:** `vara_de_pesca.json` (e futuras varas), `MyCustomInteraction`, `BobberPhysicsSystem`, `StartMinigameHandler`, `FishingContext`, `FishType`, `FishingSystem`, `backlog.md`.
- **Consequências:** Conecta diretamente o ato físico do arremesso à seleção da pool, permite criar novas varas apenas via JSON configurando os degraus de `Charging` e prepara o terreno para o filtro opcional de distância em `/fish pool [distancia]`.

## [ADR-0008] Customização de Vara: Upgrades na Mesa (Metadata) + Slot de Isca na Vara
- **Data:** 2026-12-23
- **Status:** Aceita
- **Contexto:** O mod prevê progressão de equipamento por vara, linha, anzol, boia e iscas específicas (incluindo iscas de Boss), sem criar centenas de variações estáticas de JSON de itens nem depender de atributos de RPG.
- **Decisão:** Adotar um modelo híbrido por instância de `ItemStack`:
  1. **Modificadores estruturais (linha, anzol, boia e melhorias da vara):** aplicados **apenas na mesa customizada** e armazenados na metadata da instância da vara (`ItemStack.withMetadata` / `getFromMetadataOrDefault` via `BuilderCodec`).
  2. **Isca (Bait):** equipada diretamente em um **slot real na própria vara** via `ItemStackItemContainer` (filtrado para itens de isca), permitindo trocar e consumir iscas em campo (como a isca específica do Boss na arena).
  3. **Tooltip dinâmico por instância:** atualizar `ItemDisplayMetadata` (`ItemDisplayMetadata.KEYED_CODEC`) na vara para exibir no cliente os modificadores instalados e a isca equipada.
- **Classes / Arquivos afetados:** `ItemStack`, `ItemStackItemContainer`, `ItemDisplayMetadata` (APIs do Hytale verificadas no `Server-0.9.0-pre.1.1-sources.jar`), mesa customizada (a criar), `MyCustomInteraction`, `FishingSystem`, `StartMinigameHandler`.
- **Consequências:** Dá papel claro e permanente à mesa customizada (upgrades estruturais + montagem de mapa do Boss) enquanto mantém agilidade em campo para trocar/consumir iscas direto na vara.
