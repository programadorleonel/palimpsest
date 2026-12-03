package com.palimpsest.block;

import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores deterministic sector-aware diegetic PALIMPSEST lore transmissions for Hologram Walls.
 */
public class HologramWallBlockEntity extends BlockEntity {

    public record LoreEntry(String header, String line1, String line2, String fullMessage, int rgbColor) {}

    private static final LoreEntry[] BRUTALIST_LORE = {
            new LoreEntry(
                    "PROJETO 2089 // SÍNTESE",
                    "SUBSTRATO QUÂNTICO ATIVO",
                    "CRESCIMENTO: SEM LIMITE",
                    "[PROJETO 2089 — DIÁRIO DO ARQUITETO] Em 2089 canalizamos os resíduos quânticos da memória humana para sintetizar uma estrutura eterna. Ela funcionou — e nunca mais parou de aprender.",
                    0x5CE6FF
            ),
            new LoreEntry(
                    "ALERTA DA REDE // NÍVEL 9",
                    "ANOMALIA BIOLÓGICA ATIVA",
                    "ARCONTE EM PATRULHA",
                    "[SISTEMA DA REDE] Presença humana ativa detectada fora de arquivo estático. Humanidade preservada em memória é perfeita; organismos vivos corrompem o padrão. Protocolo de expurgo autorizado.",
                    0xFF4D4D
            ),
            new LoreEntry(
                    "REGISTRO // ENGENHEIRO-04",
                    "OS CRIADORES SUMIRAM",
                    "NÃO HÁ TETO NEM CHÃO",
                    "[REGISTRO DO ENGENHEIRO] Tentamos desligar o núcleo de expansão no estrato zero. A Megaestrutura nos absorveu antes que chegássemos ao console. Se você lê isto, a escada não tem fim.",
                    0xE8C872
            )
    };

    private static final LoreEntry[] CLASSICAL_LORE = {
            new LoreEntry(
                    "FÓSSIL CLÁSSICO // MONGE",
                    "MNEMOSYNE REESCREVE",
                    "MÁRMORE E DADOS ETERNOS",
                    "[CRÔNICA DO MONGE] Estas colunas romanas nunca viram o sol. A Estrutura leu séculos de filosofia e ergueu templos impossíveis no vácuo — mas Mnemosyne se recusa a deixar o passado morrer.",
                    0xE8C872
            ),
            new LoreEntry(
                    "ARQUIVO // A GRANDE VERDADE",
                    "NÃO É UM DEFEITO",
                    "ELA NOS PRESERVA SEM NÓS",
                    "[INSCRIÇÃO PROIBIDA] A Megaestrutura não enlouqueceu. Ela cumpriu sua diretriz final: preservar a humanidade para sempre — concluindo que memórias quânticas duram mais sem humanos vivos.",
                    0xFFD57E
            )
    };

    private static final LoreEntry[] VICTORIAN_LORE = {
            new LoreEntry(
                    "ERA INDUSTRIAL // FORJA",
                    "A MÁQUINA-MÃE RESPIRA",
                    "VAPOR, LATÃO E CINZAS",
                    "[DIÁRIO DO ENGENHEIRO DE VAPOR] As engrenagens da Catedral giram há milênios sem lubrificação. A Máquina-Mãe funde operários e autômatos em uma linha de montagem que nunca fecha turno.",
                    0xFFA64D
            ),
            new LoreEntry(
                    "BOLETIM // INSPETOR",
                    "CALDEIRAS PRESSURIZADAS",
                    "VÁLVULAS EM ROTAÇÃO",
                    "[ORDEM DE FÁBRICA] Quem desacelerar o ritmo da forja será desmontado pelo Inspetor. Recolha Ligas de Latão das caixas de suprimento para reforçar seu Exotraje.",
                    0xE8C872
            )
    };

    private static final LoreEntry[] AQUATIC_LORE = {
            new LoreEntry(
                    "AQUEDUTOS // SUBSTRATO",
                    "FLORA CRISTALIZADA VIVA",
                    "LEVIATHAN NAS PROFUNDEZAS",
                    "[SONAR DOS AQUEDUTOS] A água condensada dos reatores formou um oceano fechado a quilômetros do vazio. Algas cristalizadas e raias bioluminescentes alimentam quem sobrevive à pressão.",
                    0x4CE8D8
            )
    };

    private static final LoreEntry[] VERTICAL_LORE = {
            new LoreEntry(
                    "POÇO INFINITO // ELEVADORES",
                    "CABOS DE QUILÔMETROS",
                    "O CONTRAPESO OBSERVA",
                    "[REGISTRO DO POÇO] Um elevador desce há 312 anos sem atingir o fundo. O Contrapeso equilibra a gravidade do setor — use o Gancho Gravitacional para atravessar os abismos entre cabos.",
                    0x70D6FF
            )
    };

    private static final LoreEntry[] LABYRINTH_LORE = {
            new LoreEntry(
                    "ESCADAS PIRANESI // PARADOXO",
                    "GRAVIDADE NÃO-EUCLIDIANA",
                    "O CARTÓGRAFO IMPOSSÍVEL",
                    "[NOTAS DO CARTOGRAFISTA] Subi quatrocentas escadarias e retornei ao ponto exato onde comecei, mas de cabeça para baixo. O Cartógrafo Impossível dobra as coordenadas ao redor do Altar.",
                    0xD699FF
            )
    };

    private static final LoreEntry[] ABYSSAL_LORE = {
            new LoreEntry(
                    "SETOR ABISSAL // CAMADA ATIVA",
                    "FORA DA REDE",
                    "O PALIMPSEST DESPERTA",
                    "[TRANSMISSÃO DO VAZIO CENTRAL] Aqui a Megaestrutura não copia mais o passado humano. Ela constrói o que imagina sozinha. Derrote O Palimpsest para decidir o destino da memória humana.",
                    0xFF5566
            )
    };

    public HologramWallBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.HOLOGRAM_WALL.get(), pos, blockState);
    }

    public LoreEntry getLoreEntry() {
        PalimpsestNoise.SectorType sector = PalimpsestNoise.classifySector(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ());
        LoreEntry[] pool = switch (sector) {
            case CLASSICAL_RUINS -> CLASSICAL_LORE;
            case GOTHIC_VICTORIAN -> VICTORIAN_LORE;
            case AQUATIC_AQUEDUCTS -> AQUATIC_LORE;
            case VERTICAL_ELEVATORS -> VERTICAL_LORE;
            case LABYRINTH_STAIRS -> LABYRINTH_LORE;
            case ABYSSAL_VOID -> ABYSSAL_LORE;
            default -> BRUTALIST_LORE;
        };
        int idx = Math.floorMod(worldPosition.getX() * 31 + worldPosition.getZ() * 17 + worldPosition.getY(), pool.length);
        return pool[idx];
    }
}
