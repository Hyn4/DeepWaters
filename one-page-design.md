# One-Page Design — Mod de Pesca (RPGmod)

## 1. Pitch
Um mod de pesca para Hytale focado em **combate tático em cabo de guerra** no estilo *River Monsters*: cada fisgada é uma batalha onde o peixe luta pela própria vida, exigindo reflexos rápidos e leitura de padrões de movimento e dicas sensoriais para sobreviver e progredir pelas zonas do Hytale até enfrentar o **Peixe Boss** de cada zona.

---

## 2. Pilares de Design
1. **Batalha, não passatempo:** A pesca é um cabo de guerra tenso e reativo; o peixe tem comportamento próprio e luta pela vida.
2. **Leitura antes da captura:** O jogador deve conseguir identificar o peixe (inclusive espécies inéditas) pelo padrão de movimento e dicas sensoriais **antes** de ele sair da água.
3. **Conhecimento e Equipamento acima de Stats:** A vantagem vem do reflexo, do aprendizado do comportamento dos peixes e de melhorias físicas (vara, anzol, linha, boia), não de uma árvore de RPG.
4. **Risco e Dificuldade na Distância do Arremesso:** A força do arremesso (barra de carga) define quão longe a boia cai — perto aparecem peixes menores e mais fáceis; longe aparecem peixes maiores e mais difíceis. A progressão é guiada pelo alcance da **vara** e pelo tamanho da **linha**.

---

## 3. Core Loop & Progressão (Estilo *River Monsters*)

```text
[Pescar na Zona]
   ├──► Batalha (Cabo de Guerra + Leitura Sensorial)
   ├──► Peixes normais ──► Utilidade prática (comidas/buffs e/ou craft de vara, anzol, linha, boia)
   └──► Chance aleatória: Peixe com garrafinha (pedaço de mapa da zona)
           │
           ▼
[Completar Mapa na Mesa Customizada]
           │
           ▼
[Localizar Arena do Boss (Prefab: lago/rio)]
           │
           ▼
[Preparar Isca Específica + Equipamento da Zona]
           │
           ▼
[Batalha contra o Peixe Boss da Zona]
           │
           ▼
[Recompensa para avançar na pesca e no Hytale ──► Próxima Zona]
```

**Desvios / Quebra de Ritmo:** Instâncias de mundos do Hytale (portais de cristais e *Goblin Breach*) também terão **peixes especiais com recompensas**, incentivando o jogador a visitar esses locais além das zonas principais.

---

## 4. Anti-Escopo (O que este mod NÃO é)
- **Não** é um mod de coleção/álbum de todos os peixes.
- **Não** é um mod *"cozy"* / relaxante de pesca.
- **Não** é um mega RPG de pesca com muitos atributos, níveis e skills.

---

## 5. Pontos em Aberto (Próximas Decisões)
- **Descoberta da isca do Boss:** Como o jogador descobre qual isca específica precisa para o Boss de cada zona.
- **Utilidade exata dos peixes normais:** Definir a divisão entre comidas/buffs e materiais de craft para upgrades de vara, anzol, linha e boia.
- **Desativação do sistema de RPG/XP:** Como limpar/migrar o que hoje usa `PlayerRPGComponent`, `GiveXPEvent`, `RemoveXPEvent`, `LevelUpEvent` e `XPTable` (ex.: separar estado de pesca de dados de RPG).
