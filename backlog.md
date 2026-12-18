# Backlog — Melhorias e Ajustes do Mod

Lista de tarefas menores e melhorias incrementais planejadas para o mod de pesca.

## Minigame — Ritmo, Clareza e Game Feel
- [ ] Criar **telegraph (aviso prévio)** antes de mudança de comportamento do peixe (efeito visual + sonoro diferentes).
- [ ] Sinalizar com mais clareza o comportamento atual do peixe:
  - [ ] Mudar o efeito de `PULLING` para *"jogar água pra trás"* (estilo motor, indicando o peixe nadando para longe).
  - [ ] Deixar o efeito de *splash* apenas para quando o peixe fizer `THRASHING`.
  - [ ] Avaliar efeito visual de *"stretch"* em `PULLING` (puxar visualmente a boia mais para longe do que ela realmente está para sinalizar força/distanciamento sem alterar necessariamente a distância real até o jogador).
- [ ] Ajustar a velocidade com que o ponteiro do molinete se move (ou aplicar *lerp*) para deixar a mudança de tensão menos brusca.
- [ ] Deixar o minigame base mais devagar para facilitar o aprendizado de novatos e abrir espaço para a curva de dificuldade no late game e chefões.
- [ ] Testar peixes iniciais com **uma mecânica só** cada para introduzir o jogador aos poucos ao sistema de pesca.

## Limpeza, Bugs e Refatoração (ADR-0003)
- [ ] Remover mensagens de debug do chat durante a pesca/minigame (`FishingContext`, peixe sorteado, `"angle: ..."` por tick, `"FISH!"` duplicado).
- [ ] Corrigir inconsistências técnicas encontradas:
  - [ ] Padronizar lista de `fluidId` de água entre `BobberPhysicsSystem` (`2, 7, 9, 12`) e `FishingSystem` (`2, 7, 8, 12`).
  - [ ] Corrigir indexação de `tier` (`1..3`) em `FishType.zoneXtier` para evitar erro em Tier 3.
  - [ ] Revisar trava de distância máxima `7` blocos no movimento do peixe vs. limite `15` blocos de linha no `FishingSystem`.
- [ ] Desativar/remover sistema de RPG/XP (`ADR-0003`): migrar estado de pesca de `PlayerRPGComponent` para `FishermanComponent` e remover `XPTable`, `XPGainSystem`, eventos/handlers e comandos de XP/stats.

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
