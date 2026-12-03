# PALIMPSEST (v1.1.3) — Guia de Performance Extrema e Realismo AAA

Este guia apresenta o ecossistema recomendado de mods parceiros, shaders PBR e configurações ideais para jogar **PALIMPSEST** (NeoForge `1.21.1`) em **60+ FPS estáveis** com escala infinita de Mega-Estrutura (*BLAME!*), iluminação volumétrica, acústica reverberante e texturas conectadas 64×64 HD.

---

## 1. Dependência Obrigatória
| Mod | Versão Recomendada | Função |
| :--- | :--- | :--- |
| **NeoForge** | `21.1.148+` (Minecraft `1.21.1`) | Loader principal |
| **GeckoLib** | `4.7.6+` | Animações 3D de 31 armas, 12 conjuntos de armadura, 4 Robôs Colossais e todos os Chefes |

---

## 2. Ecossistema de Performance Extrema (60+ FPS Estáveis)
O núcleo do PALIMPSEST v1.1.3 foi arquitetado especificamente para trabalhar sem conflitos com este stack:

| Mod Parceiro | Papel no Ecossistema | Otimização Nativa no PALIMPSEST v1.1.3 |
| :--- | :--- | :--- |
| **Sodium** (`0.8.x`) *(ou Embeddium)* | Motor de renderização moderno | Modelos 3D otimizados, `cutout_mipped`/`translucent` limpos e View-Distance Culling (`64–80m`) em todos os BERs |
| **Iris** (`1.8.x`) *(ou Oculus)* | Pipeline de Shaders PBR | **584 mapas LabPBR 1.3** (`_n.png` + `_s.png`) em 64×64 HD com emissivos isolados |
| **Distant Horizons** (`3.3.x+`) | Escala infinita (LODs de 256–512 chunks) | Camadas macro em `Full Cubes`, `getBaseColumn` rápido e névoa atmosférica calibrada por setor |
| **C2ME** *(Concurrent Chunk Management Engine)* | Geração de chunks multi-thread | `PalimpsestChunkGenerator` 100% *thread-safe*, `Palette` singleton imutável e zero estado compartilhado mutável |
| **Lithium** | Otimização de física e IA do servidor | Combinado ao `EntityAiThrottler` por distância (`1 / 4 / 12 / 20` ticks) e flags `UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE` |
| **FerriteCore** | Redução agressiva de consumo de RAM | `SharedVoxelShapes` deduplicados e reutilização de `BlockPos.MutableBlockPos` |
| **Noisium** | Aceleração de geração de ruído/chunks | Compatível diretamente com `PalimpsestNoise` e seções de 4.064m |

---

## 3. Ecossistema de Realismo Sensorial e Atmosfera
| Mod Parceiro | Efeito Visual / Sonoro | Integração Nativa no PALIMPSEST v1.1.3 |
| :--- | :--- | :--- |
| **Continuity** *(via Sinytra Connector ou equivalente CTM)* | Texturas Conectadas (CTM) | **11 pacotes CTM nativos** em `assets/palimpsest/optifine/ctm/` (8 blocos com 47 tiles `method=ctm` + 3 megapainéis `2×2` `method=repeat`) |
| **Sound Physics Remastered** | Eco real em salões gigantescos e abafamento por concreto | **5 perfis acústicos (`PalimpsestSoundTypes`)**: `SOLID_CONCRETE`, `HOLLOW_METAL`, `ARMORED_GLASS`, `SILICON_BIOMECH` e `TENSIONED_CABLE` |
| **RyoamicLights / LambDynamicLights** *(opcional)* | Luz dinâmica extra em entidades/projéteis | PALIMPSEST já possui **Luz Dinâmica Nativa** (`PalimpsestDynamicLights`) para GBE, Sniper Gravitacional, Lâminas de Plasma, Lanterna Tática e Capacetes 3D |
| **Physics Mod** *(opcional)* | Física adicional de partículas e colapsos | Complementa o sistema nativo de ragdoll (`RagdollManager`) e estilhaços 3D de blocos (`DebrisParticleManager`) |
| **Better Third Person** / **Leawind's Third Person** | Câmera cinematográfica em 3ª pessoa | `WeaponCameraEvents` isola o roll/bob de primeira pessoa e preserva a mira/recuo suaves em 3ª pessoa |

---

## 4. Shaders Recomendados (LabPBR 1.3 + Distant Horizons)
1. **PALIMPSEST Brutalist Realism PBR v2.0 (Dedicado — Incluso no repositório em `shaderpacks/PALIMPSEST_Brutalist_PBR.zip`)**
   * Calibrado sob medida para os 18 setores do mod, suporte nativo a **Distant Horizons**, **LabPBR 1.3**, **FXAA 3.11**, SSAO bilateral sem serrilhado e zero distorção de textura.
2. **Photon Shaders** *(com LabPBR + Distant Horizons ativados)*
   * Excelente iluminação volumétrica fria e neblina atmosférica para abismos cyber-brutalistas.
3. **Bliss Shaders** *(branch DH + LabPBR)*
   * Perspectiva aérea cinematográfica em escalas de 256+ chunks.
4. **Complementary Reimagined / Unbound** *(Material Format: `LabPBR 1.3`)*
   * Alto contraste em emissivos (visores ciano, fendas de energia, hologramas) e reflexos metálicos nítidos.

---

## 5. Configurações Ideais Recomendadas (In-Game & JVM)
* **JVM Flags (6–8 GB RAM dedicados):**
  ```text
  -Xmx8G -Xms4G -XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=20 -XX:G1ReservePercent=20 -XX:MaxGCPauseMillis=50 -XX:G1HeapRegionSize=32M
  ```
* **Iris / Shader Settings:**
  * *Resource Pack PBR Format:* **`LabPBR 1.3`**
  * *Parallax Occlusion Mapping (POM):* Ativado (`Depth: 0.15–0.25`, `Samples: 16–32`)
  * *Integrated PBR / Emissive Intensity:* `1.2x – 1.4x` (destaca LEDs de servidores, terminais e visores sem clarear o concreto)
* **Distant Horizons:**
  * *LOD Render Distance:* `256` a `384` chunks
  * *CPU Load Preset:* `Balanced` ou `I Paid For The Whole CPU` (com C2ME ativo)
  * *Fog Draw Mode:* `Use Minecraft Fog` (permite que a névoa atmosférica dinâmica por setor do PALIMPSEST integre perfeitamente os LODs distantes!)
* **Sound Physics Remastered:**
  * *Reverb Attenuation:* `0.85` | *Max Ray Bounces:* `4` | *Reflectivity (Metal):* Alta (`1.2x`) — transforma cada corredor metálico e poço de elevador em um verdadeiro espaço acústico de *BLAME!*.
