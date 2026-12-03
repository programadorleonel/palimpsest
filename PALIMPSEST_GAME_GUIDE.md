# PALIMPSEST — Sumário Oficial & Guia Completo do Jogo (v1.2.1)

> *"Sem humanos portadores do Gene Terminal de Rede, os Construtores jamais receberam ordem para parar. A Cidade cresceu por milênios — camadas sobre camadas, engolindo céus, eras e memórias."*

## Resumo do Projeto
**PALIMPSEST** é um mod de conversão total cyber-brutalista para **Minecraft 1.21.1 (NeoForge)** inspirado em ***BLAME!*** (Tsutomu Nihei). Ele substitui o mundo comum por uma Mega-Estrutura verticalmente infinita composta por **18 biomas arquitetônicos monumentais**, **campanha narrativa em 4 atos**, **31 armas 3D animadas**, **12 conjuntos de armaduras 3D**, **73 entidades**, **252 blocos em 64×64 HD LabPBR**, **ecossistema vivo com guerra de facções** e **ciclos dinâmicos de energia (Surto / Apagão)**.

## Atalhos & Menus
- **`[L]`** — Códice da Netsphere (Campanha Atos I–IV, 16 Logs permanentes e Alerta Salvaguarda)
- **`[J]`** — Terminal de Missões (14 Missões multi-andar com Waypoint 3D)
- **`[K]`** — Sintetizador Molecular + botão **`▦ GRADE 3×3`** (forja de armaduras e receitas)
- **`[M]`** — Radar Voronoi de 18 Biomas & Bestiário
- **`[Left Alt]`** — Roda Radial de Modos (GBE Níveis 1–4, Sniper 1km–3km, Cinto Gravitacional, Translocalizador)
- **`[V]`** — Mira Telescópica / ADS (Zoom 6×)

## Sobrevivência, Fabricação & Exploração
- **Bancada de Fabricação Industrial (3×3):** Craftável no inventário 2×2 com `4× Sucata Estrutural`, já presente no Spawn e em todas as Zonas Seguras, além de acessível via `Shift + Clique Direito` na Bancada Sintetizadora ou pelo botão `▦ GRADE 3×3` no menu `[K]`.
- **4 Veios Mineráveis 3D:** `salvage_alloy_vein` (Sucata), `energized_conduit_vein` (Condutores + Células), `pressurized_brass_vein` (Latão) e `quantum_crystal_vein` (Núcleos Quânticos + Memória) — com chance bônus de dropar o material de armadura do setor atual.
- **Gerador de Domo Seguro Portátil:** Cria sua própria Zona Segura persistente (raio 14m) em qualquer lugar, bloqueando hostis, dissipando o Alerta da Salvaguarda e protegendo durante Apagões.
- **Localizador de Sinal:** Rastreia com feixe holográfico o próximo Prédio Urbano Raro, POI/Cofre Raro, Enclave ou Arena de Chefe (`Shift + Clique Direito` troca o alvo).

## Mundo Vivo & Ciclos Dinâmicos
- **Ciclos da Rede Elétrica:** Operação Nominal → Surto de Alta Tensão (raios + recarga indutiva de armas) → Apagão de Setor (escuridão densa, relés piscando, lanternas e domos essenciais).
- **Guerra de Facções & Construtores Ativos:** Salvaguarda vs. Seres de Silício lutando ao vivo; Construtores e Drones soldando brechas em tempo real; sinalizadores de socorro de Enclaves; grades rachadas que colapsam sob seus pés e jatos de vapor pressurizado.

## Otimização AAA (v1.2.1)
- Cache lock-free O(1) de setores para chunk meshing no Sodium (`PalimpsestBlockColors`, névoa e HUD).
- Motor Noise 3D com lattice trilinear `4×16×4` + fast-path de 4 cantos uniformes no `PalimpsestChunkGenerator`.
- Streaming suave de faixas verticais (`DISPATCH=6`, `APPLY=4`, `UNLOAD=6`) + skip O(1) de BlockEntities via `maybeHas`.
- Luz dinâmica apenas para fontes ativas (Lanterna / GBE carregando / Selo) com histerese de 3m (zero stutter ao caminhar com Iris PBR).
- Culling de distância em entidades GeckoLib (`76m` mobs comuns / `160m` chefes e colossos) e densidade local equilibrada (`14` mobs ativos).
