package com.palimpsest.quest;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.item.ExpansionWeapons;
import com.palimpsest.item.LoreArchiveItems;
import com.palimpsest.item.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * Shared Fabrication Catalog for the graphical SynthesizerScreen and server verification.
 * Category: 0 = Armas 3D, 1 = Exotraje & Ferramentas, 2 = Sobrevivência & Campanha.
 * v1.1.1: Supports Act-gated campaign blueprints (requiredAct = 1..5)!
 */
public final class SynthesizerCatalog {

    public record Blueprint(
            int index,
            int category,
            int requiredAct,
            String name,
            String subtitle,
            Supplier<? extends Item> output,
            int outCount,
            Supplier<? extends Item> ing1, int count1,
            Supplier<? extends Item> ing2, int count2
    ) {
        public ItemStack outputStack() { return new ItemStack(output.get(), outCount); }
    }

    public static final Blueprint[] ALL = {
            // Category 0: Armas 3D
            new Blueprint(0, 0, 1, "Gancho Gravitacional 3D", "Travessia de abismos até 54m",
                    ModItems.GRAPPLING_HOOK, 1, ModItems.BRASS_ALLOY, 3, ModItems.DATA_CONDUCTOR, 2),
            new Blueprint(1, 0, 1, "Rifle Eletromagnético 3D", "Arcos elétricos em cadeia + atordoamento",
                    ModItems.ELECTRO_RIFLE, 1, ModItems.STRUCTURAL_SCRAP, 4, ModItems.DATA_CONDUCTOR, 3),
            new Blueprint(2, 0, 1, "Cortador de Plasma 3D", "Arco térmico 120° + mineração rápida",
                    ModItems.PLASMA_CUTTER, 1, ModItems.STRUCTURAL_SCRAP, 4, ModItems.BRASS_ALLOY, 2),
            new Blueprint(3, 0, 1, "Bate-Estacas a Vapor 3D", "Pistão pneumático de impacto brutal",
                    ModItems.STEAM_PILEBUNKER, 1, ModItems.BRASS_ALLOY, 4, ModItems.STRUCTURAL_SCRAP, 3),
            new Blueprint(4, 0, 1, "Arpão Hidráulico 3D", "Perfura e puxa (dano massivo submerso)",
                    ModItems.AQUEDUCT_HARPOON, 1, ModItems.BRASS_ALLOY, 3, ModItems.DATA_CONDUCTOR, 2),
            new Blueprint(5, 0, 2, "Escudo Cinético de Fase 3D", "[ATO II] Barreira holográfica + Resistência IV",
                    ModItems.KINETIC_PHASE_SHIELD, 1, ModItems.DATA_CONDUCTOR, 3, ModItems.QUANTUM_CORE, 1),
            new Blueprint(6, 0, 3, "Desintegrador de Silício 3D", "[ATO III] Armas anti-Silício de alta energia",
                    ExpansionWeapons.SILICON_DISINTEGRATOR, 1, ModItems.DATA_CONDUCTOR, 4, ModItems.QUANTUM_CORE, 2),
            new Blueprint(7, 0, 4, "Canhão GBE Mk-II 3D", "[ATO IV] Escavação cilíndrica 256m núcleo duplo",
                    ModItems.GBE_MK2, 1, ModItems.QUANTUM_CORE, 2, ModItems.DATA_CONDUCTOR, 4),

            // Category 1: Exotraje & Ferramentas
            new Blueprint(8, 1, 1, "Broca Industrial de Plasma", "Pulso perfurador de túnel 3x3",
                    ModItems.PLASMA_DRILL, 1, ModItems.STRUCTURAL_SCRAP, 3, ModItems.DATA_CONDUCTOR, 1),
            new Blueprint(9, 1, 1, "Lanterna Tática Óptica", "Visão noturna de longo alcance + sinalizador",
                    ModItems.TACTICAL_FLASHLIGHT, 1, ModItems.STRUCTURAL_SCRAP, 2, ModItems.ENERGY_CELL, 1),
            new Blueprint(10, 1, 1, "Capacete Exotraje", "Respiração submersa + blindagem",
                    ModItems.EXOSUIT_HELMET, 1, ModItems.STRUCTURAL_SCRAP, 4, ModItems.BRASS_ALLOY, 2),
            new Blueprint(11, 1, 1, "Peitoral Exotraje", "Núcleo reforçado + redução de impacto",
                    ModItems.EXOSUIT_CHESTPLATE, 1, ModItems.STRUCTURAL_SCRAP, 6, ModItems.QUANTUM_CORE, 1),
            new Blueprint(12, 1, 1, "Perneiras & Botas Exotraje", "Velocidade + -75% dano de queda",
                    ModItems.EXOSUIT_BOOTS, 1, ModItems.STRUCTURAL_SCRAP, 4, ModItems.DATA_CONDUCTOR, 2),
            new Blueprint(13, 1, 2, "Scanner de Gene de Rede", "[ATO II] Revela pisos holográficos falsos e chefes",
                    ExpansionWeapons.NET_GENE_SCANNER, 1, ModItems.DATA_CONDUCTOR, 3, ModItems.ENERGY_CELL, 2),
            new Blueprint(14, 1, 3, "Implante Regenerativo Killy", "[ATO III] Anula golpes fatais e regenera",
                    ExpansionWeapons.KILLY_REGEN_IMPLANT, 1, ModItems.QUANTUM_CORE, 2, ModItems.MED_INJECTOR, 3),
            new Blueprint(15, 1, 5, "Selo do Gene Terminal", "[PORTADOR] Zera Alerta Salvaguarda e recarrega GBE",
                    LoreArchiveItems.NET_TERMINAL_GENE_SEAL, 1, ModItems.QUANTUM_CORE, 3, LoreArchiveItems.NET_TERMINAL_KEYCARD, 1),

            // Category 2: Sobrevivência & Campanha
            new Blueprint(16, 2, 1, "Códice da Netsphere", "Arquivo de Campanha (Atos I-IV) e Logs [L]",
                    LoreArchiveItems.NETSPHERE_CODEX_DEVICE, 1, ModItems.STRUCTURAL_SCRAP, 2, ModItems.DATA_CONDUCTOR, 1),
            new Blueprint(17, 2, 1, "Injetor Médico (x2)", "+10 HP instantâneo + Regeneração II",
                    ModItems.MED_INJECTOR, 2, ModItems.PURIFIED_ALGAE, 2, ModItems.STRUCTURAL_SCRAP, 1),
            new Blueprint(18, 2, 1, "Cantil Condensado", "Hidratação reutilizável + purga toxinas",
                    ModItems.CONDENSED_CANTEEN, 1, ModItems.STRUCTURAL_SCRAP, 3, ModItems.PURIFIED_ALGAE, 2),
            new Blueprint(19, 2, 1, "Porta Hidráulica (x2)", "Porta de contenção animada sincronizada",
                    () -> ModBlocks.BLAST_DOOR.get().asItem(), 2, ModItems.STRUCTURAL_SCRAP, 4, ModItems.BRASS_ALLOY, 2),
            new Blueprint(20, 2, 1, "Plataforma de Elevador (x4)", "Elevador funcional móvel entre andares",
                    () -> ModBlocks.ELEVATOR_PLATFORM.get().asItem(), 4, ModItems.STRUCTURAL_SCRAP, 4, ModItems.DATA_CONDUCTOR, 2),
            new Blueprint(21, 2, 2, "Fragmento de Assinatura", "[ATO II] Sonda sintética para o Altar Holográfico",
                    LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT, 1, ModItems.DATA_CONDUCTOR, 4, ModItems.ENERGY_CELL, 2),
            new Blueprint(22, 2, 3, "Fornalha Gravitacional Toha", "[ATO III] Recarrega armas 100% e repara trajes",
                    () -> com.palimpsest.block.ExpansionBlocks.TOHA_GRAVITY_FURNACE.get().asItem(), 1, ModItems.QUANTUM_CORE, 2, ModItems.BRASS_ALLOY, 6),
            new Blueprint(23, 0, 5, "Sniper Gravitacional BLAME!", "[PORTADOR] Super-rifle 3km + Mira 6x [ALT]",
                    ExpansionWeapons.GRAV_SNIPER, 1, ModItems.QUANTUM_CORE, 3, ModItems.DATA_CONDUCTOR, 6),
            new Blueprint(24, 2, 1, "Bancada de Fabricação 3×3", "Grade 3×3 industrial p/ forjar todas as 12 armaduras",
                    () -> ModBlocks.INDUSTRIAL_FABRICATOR.get().asItem(), 1, ModItems.STRUCTURAL_SCRAP, 4, ModItems.BRASS_ALLOY, 1),
            new Blueprint(25, 2, 1, "Localizador de Sinal", "Rastreia Prédios Raros, POIs, Enclaves, Bases e Arenas",
                    ModItems.SIGNAL_LOCATOR, 1, ModItems.DATA_CONDUCTOR, 2, ModItems.ENERGY_CELL, 1),
            new Blueprint(26, 2, 1, "Domo Seguro Portátil (Base)", "Cria Zona Segura demarcada em 3D (expansível até 28m)",
                    () -> ModBlocks.PORTABLE_SAFE_DOME.get().asItem(), 1, ModItems.QUANTUM_CORE, 2, ModItems.DATA_CONDUCTOR, 4),
            new Blueprint(27, 1, 1, "Britadeira Pneumática Mk-I", "Perfuração rápida 1×1 (ou 4× Sucata na Bancada 3×3!)",
                    ModItems.SCRAP_JACKHAMMER, 1, ModItems.STRUCTURAL_SCRAP, 4, ModItems.BRASS_ALLOY, 1),
            new Blueprint(28, 1, 2, "Perfuratriz de Plasma Mk-III", "[ATO II] Escavação 3×3 + pulso frontal de fratura",
                    ModItems.PLASMA_JACKHAMMER, 1, ModItems.DATA_CONDUCTOR, 4, ModItems.ENERGY_CELL, 2),
            new Blueprint(29, 1, 4, "Escavadora Gravitacional Mk-V", "[ATO IV] Escavação 5×5 + Imã + Bônus de Veios (+2)",
                    ModItems.GRAVITON_EXCAVATOR, 1, ModItems.QUANTUM_CORE, 3, ModItems.DATA_CONDUCTOR, 6),
            new Blueprint(30, 2, 2, "Translocalizador Setorial", "[ATO II/III] Essencial p/ Arenas e Domínio do Silício!",
                    ModItems.SECTOR_TRANSLOCATOR, 1, ModItems.QUANTUM_CORE, 2, ModItems.DATA_CONDUCTOR, 4),
            new Blueprint(31, 2, 1, "Mesa de Mapa Holográfico 3D", "Abre a projeção 3D de andares e suas Bases Seguras",
                    () -> ModBlocks.HOLO_MAP_TABLE.get().asItem(), 1, ModItems.DATA_CONDUCTOR, 3, ModItems.BRASS_ALLOY, 2),
            new Blueprint(32, 2, 3, "Câmara Quântica (54 Slots)", "[ATO III] Baú quântico 54 slots em 1 único bloco!",
                    () -> ModBlocks.QUANTUM_ARCHIVE_CHEST.get().asItem(), 1, ModItems.QUANTUM_CORE, 2, ModItems.DATA_CONDUCTOR, 4)
    };

    private SynthesizerCatalog() {}
}
