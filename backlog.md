# Backlog — Melhorias e Ajustes do Mod Extreme Angling

Lista de tarefas menores e melhorias incrementais planejadas para o mod de pesca.

## Pool de Peixes por Distância de Arremesso (ADR-0005 / ADR-0007)
- [ ] **Arremesso com força variável (`ChargingInteraction` + `MyCustomInteraction`):**
  - [ ] Adicionar propriedade configurável de potência/velocidade de lançamento (ex.: `LaunchPower`) no `BuilderCodec` de `MyCustomInteraction`.
  - [ ] Configurar múltiplos degraus de carga no `Next` do `Charging` em `vara_de_pesca.json` (ex.: arremesso curto, médio e longo) mapeados para potências diferentes.
  - [ ] Alinhar os limites máximos de distância entre `BobberPhysicsSystem` (hoje `20f`) e `FishingSystem` (`lineLength`) com o alcance da vara/linha.
- [ ] **Incluir distância no `FishingContext`:**
  - [ ] Adicionar `double castDistance` ao record `FishingContext` e ao `ToString()`.
  - [ ] Passar a distância horizontal (`distanceXZ`) calculada entre jogador e boia em `StartMinigameHandler` ao chamar `FishingContext.getContext(...)`.
  - [ ] Suportar consulta sem filtro de distância (ex.: valor sentinela `< 0`) para uso padrão do comando `/fish pool`.
- [ ] **Filtragem por distância em `FishType`:**
  - [ ] Adicionar campos `minDistance` e `maxDistance` em `FishType` e definir faixas iniciais para `MINNOW`, `BLUEGILL` e `SALMON` (para validar a curva de curto/médio/longo alcance).
  - [ ] Implementar `rightDistanceCheck(FishingContext)` e integrá-lo ao filtro de peixes elegíveis (`getAvailableFish` / `getRandomFish`), preservando o fallback seguro quando a pool ficar vazia.

## Customização de Vara, Upgrades na Mesa e Slot de Isca (ADR-0008)
- [ ] **Modelo de dados de modificadores na vara (`ItemStack` metadata):**
  - [ ] Criar classe/record de modificadores da vara (ex.: linha, anzol, boia e parâmetros derivados como alcance, comprimento da linha, tolerância à tensão e controle de fuga) com `BuilderCodec` e `KeyedCodec`.
  - [ ] Criar utilitário para ler/gravar esses modificadores na instância do `ItemStack` (`withMetadata` / `getFromMetadataOrDefault`) com valores padrão para varas recém-craftadas.
- [ ] **Tooltip dinâmico por instância (`ItemDisplayMetadata`):**
  - [ ] Atualizar `ItemDisplayMetadata` (`ItemDisplayMetadata.KEYED_CODEC`) sempre que a vara receber upgrade na mesa ou trocar de isca, exibindo os componentes equipados e status relevantes no cliente.
- [ ] **Slot de isca na própria vara (`ItemStackItemContainer`):**
  - [ ] Configurar `ItemStackContainerConfig` (capacidade `1`) no item da vara e aplicar filtro (`SlotFilter` / `TagFilter`) aceitando apenas itens de isca.
  - [ ] Integrar leitura e consumo de isca no fluxo de pesca (`StartMinigameHandler` / `CatchFishHandler`) e passar a isca ativa para o `FishingContext` (preparando suporte à isca específica de Boss).
- [ ] **Mesa customizada de upgrades:**
  - [ ] Criar o bloco/bancada customizada e sua UI/interação para aplicar upgrades estruturais (linha, anzol, boia) na vara (reutilizável futuramente para montagem do mapa do Boss).
- [ ] **Integração dos modificadores no minigame e arremesso:**
  - [ ] Ler os modificadores da vara equipada em `MyCustomInteraction` (potência/alcance de arremesso), `BobberPhysicsSystem` (limite de distância) e `FishingSystem` (`lineLength`, tolerância em tensão máxima, chance de fuga e atributos da boia/anzol).

## Comandos de Desenvolvimento, Debug e Criativo (`/fish`)
- [ ] **`/fish pool [distancia]`** — Evolução do `/rpg pool`: mostra o contexto e a pool considerando todas as distâncias por padrão; se uma distância for informada, filtra a pool por aquela distância.
- [ ] **`/fish force <fishType>`** — Se a boia já estiver na água, faz esse peixe fisgar imediatamente; caso contrário, define que o próximo peixe a fisgar será esse.
- [ ] **`/fish bite`** — Mesmo comportamento do `force`, mas sorteando um peixe aleatório válido da pool atual (fisga imediatamente se a boia estiver na água, ou garante na próxima fisgada).
- [ ] **`/fish debug [on|off]`** — Liga/desliga logs de telemetria no chat por jogador (substituindo os `sendMessage` de debug fixos no código).
- [ ] **`/fish behavior <estado>`** — Força o peixe atualmente fisgado a entrar imediatamente no comportamento especificado (para testar *telegraph*, partículas, som e tensão).
- [ ] **`/fish stop`** — Cancela/reseta imediatamente o estado de pesca do jogador (boia, HUD e movimentação).
- [ ] **Peixe Debug (`DEBUG_FISH`)** — Adicionar um peixe especial de debug na lista de peixes que:
  - tem o comportamento controlado apenas por comandos (não troca sozinho);
  - não pode escapar;
  - exibe os parâmetros de debug no chat automaticamente;
  - pode assumir os atributos/propriedades de qualquer outro peixe via comando, mantendo o comportamento de debug ativo.

### Comandos Futuros *(implementar após as respectivas features existirem)*
- [ ] **`/fish give ...`** — Atalho para obter combinações de vara, linha, anzol, boia, garrafinhas, mapas e iscas de Boss.
- [ ] **`/fish arena <zona>`** — Localizar/spawnar/teleportar para o prefab de arena do Boss da zona.

---

## Concluído

### Minigame — Ritmo, Clareza e Game Feel
- [x] Criar **telegraph (aviso prévio)** antes de mudança de comportamento do peixe (efeito visual + sonoro diferentes): janela de `0.9s` antes da troca em `FishingSystem` com redução temporária de força, movimento procedural da boia (`SET_BOBBER_POSITION`), partículas `Fishing_Telegraph_Pull`/`Thrash`/`Balanced` e sons `SFX_Telegraph_Pull`/`Thrash`/`Balanced`.
- [x] Mudar o efeito de `PULLING` para *"jogar água pra trás"* (estilo motor, indicando o peixe nadando para longe): criado `Fishing_Pull_Wake` (`Fishing_Pull_Jet`, `Fishing_Pull_Foam`, `Fishing_Pull_Spray`) orientado em direção ao jogador em `FishingSystem.SPAWN_PARTICLE`.
- [x] Deixar o efeito de *splash* apenas para quando o peixe fizer `THRASHING`: criado `Fishing_Water_Ripple` (`Water_Circle.png`, ~3x/s) para os demais estados, padronizado o `Y` dos efeitos da boia com `waterSurfaceParticleY = Math.round(baseBobberY) + 0.1` e mantido `Water_Sprint` exclusivo em `THRASH`.
- [x] Avaliar efeito visual de *"stretch"* em `PULLING`: separada a distância visual (`apparentDistance`) da distância real (`fishComponent.currentDistance`), com lerp de `+1.0` bloco em `PULLING` sem afetar `distanceXZ`/`distanceToPlayer` ou regras do minigame.
- [x] Sinalizar com mais clareza o comportamento atual do peixe (todos os subitens acima concluídos).
- [x] Ajustar a velocidade com que o ponteiro do molinete se move (ou aplicar *lerp*) para deixar a mudança de tensão menos brusca.
- [x] Deixar o minigame base mais devagar para facilitar o aprendizado de novatos e abrir espaço para a curva de dificuldade no late game e chefões.
- [x] Testar peixes iniciais com **uma mecânica só** cada para introduzir o jogador aos poucos ao sistema de pesca: extraído `FishBehavior` para `org.example.utils`, adicionado `behaviorWeights` por `FishType` com sorteio ponderado (`MINNOW`: `BALANCED`/`PULLING`, `BLUEGILL`: `BALANCED`/`THRASHING`, `SALMON`: todos ponderados) e integrado em `FishingSystem`.

### Limpeza, Bugs e Refatoração (ADR-0003)
- [x] Remover mensagens de debug do chat durante a pesca/minigame (`FishingContext`, peixe sorteado, `"angle: ..."` por tick, `"FISH!"` duplicado) — também removidos os feedbacks de texto (`"FISH!"`, `"FISH ESCAPED!"`, `"no fish =("` e `"Player sem UUID"`).
- [x] Padronizar lista de `fluidId` de água entre `BobberPhysicsSystem` (`2, 7, 9, 12`) e `FishingSystem` (`2, 7, 8, 12`).
- [x] Corrigir indexação de `tier` (`1..3`) em `FishType.zoneXtier` para evitar erro em Tier 3 (`zoneInfo.tier() - 1` em `FishType.rightLocationCheck`).
- [x] Revisar trava de distância máxima `7` blocos no movimento do peixe vs. limite `15` blocos de linha no `FishingSystem`.
- [x] Corrigir inconsistências técnicas encontradas (todos os subitens acima concluídos).
- [x] Desativar/remover sistema de RPG/XP (`ADR-0003`): estado de pesca migrado de `PlayerRPGComponent` para `AnglerComponent` (renomeado de `FishermanComponent`); removidos `PlayerRPGComponent`, `XPTable`, `XPGainSystem`, eventos/handlers de XP/LevelUp, `RPGXpCommand`, `RPGStatCommand`, `RpgCommand` e `RPGSpawnCommand` (e limpos registros/imports).
