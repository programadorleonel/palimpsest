package com.palimpsest.quest;

import com.palimpsest.data.ModAttachments;
import com.palimpsest.data.PalimpsestQuestData;
import com.palimpsest.item.ExpansionWeapons;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.QuestSyncPayload;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Supplier;

/**
 * 14-Mission Varied Multi-Floor Boss & Exploration Campaign for PALIMPSEST!
 * Every Boss/Sector mission points directly to its exact Sector Boss Arena at its true vertical floor
 * (upper floors +192m..+832m AND lower floors -192m..-960m) — NEVER stuck on Spawn!
 */
public final class PalimpsestQuests {

    public record QuestDef(
            int id,
            String code,
            String title,
            String objective,
            String loreHint,
            PalimpsestNoise.SectorType sector,
            int targetY,
            boolean isSpawnStarter,
            Supplier<? extends Item> rewardItem,
            int rewardCount,
            int rewardXp
    ) {}

    public static final QuestDef[] ALL = {
            new QuestDef(0, "M-01", "SAIR DA ZONA SEGURA",
                    "Saia da Cúpula Holográfica do Spawn (>24m) ou abra uma Caixa de Suprimentos para iniciar a caçada.",
                    "A cúpula holográfica protege a origem, mas os Chefes aguardam nos andares superiores e inferiores.",
                    PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL, 64, true,
                    ModItems.STRUCTURAL_SCRAP, 8, 80),
            new QuestDef(1, "M-02", "EXPURGO BRUTALISTA — ARCONTE / EXARCA",
                    "Vá até a Arena Brutalista (Y=+64m) e derrote o Arconte da Rede ou Exarca Salvaguarda no Altar.",
                    "Mire no núcleo torácico aberto do Exarca para causar 2.5x de dano crítico!",
                    PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL, 64, false,
                    ModItems.GRAPPLING_HOOK, 1, 300),
            new QuestDef(2, "M-03", "ANDAR SUPERIOR (+320m) — MNEMOSYNE",
                    "Suba ao Setor Clássico (Y=+320m) e derrote MNEMOSYNE ou O Lictor no Altar de Mármore.",
                    "Use o Cinto Gravitacional ou o Translocalizador para alcançar o andar elevado +320m.",
                    PalimpsestNoise.SectorType.CLASSICAL_RUINS, 320, false,
                    ModItems.QUANTUM_CORE, 2, 400),
            new QuestDef(3, "M-04", "ANDAR INFERIOR (-192m) — MÁQUINA-MÃE",
                    "Desça ao Setor Gótico Vitoriano (Y=-192m) e desligue A Máquina-Mãe ou O Inspetor no Altar.",
                    "Caldeiras e engrenagens de latão se estendem pelas camadas inferiores da Megaestrutura.",
                    PalimpsestNoise.SectorType.GOTHIC_VICTORIAN, -192, false,
                    ModItems.EXOSUIT_CHESTPLATE, 1, 400),
            new QuestDef(4, "M-05", "PROFUNDEZAS (-448m) — LEVIATHAN",
                    "Desça ao Setor Aquático (Y=-448m) e derrote o Leviathan do Duto ou O Mergulhador na Arena.",
                    "Nos níveis hidráulicos profundos a pressão é extrema — use o Arpão Hidráulico.",
                    PalimpsestNoise.SectorType.AQUATIC_AQUEDUCTS, -448, false,
                    ModItems.AQUEDUCT_HARPOON, 1, 420),
            new QuestDef(5, "M-06", "POÇO ELEVADO (+576m) — O CONTRAPESO",
                    "Suba ao Setor Vertical (Y=+576m) e derrote O Contrapeso no Altar Central.",
                    "Os elevadores funcionais e tubos Zero-G conectam os andares suspensos acima das nuvens de aço.",
                    PalimpsestNoise.SectorType.VERTICAL_ELEVATORS, 576, false,
                    ModItems.EXOSUIT_BOOTS, 1, 450),
            new QuestDef(6, "M-07", "REDE HOLOGRÁFICA (+704m) — ILUSÃO",
                    "Alcance o Setor Holográfico (Y=+704m), evite pisos falsos e derrote o Guardião no Altar!",
                    "Cuidado onde pisa! Use o Scanner de Gene de Rede para revelar pisos holográficos falsos.",
                    PalimpsestNoise.SectorType.HOLOGRAPHIC_SECTOR, 704, false,
                    ExpansionWeapons.NET_GENE_SCANNER, 1, 480),
            new QuestDef(7, "M-08", "ZONA INFECTADA (-704m) — ANOMALIA",
                    "Desça ao Setor Infectado & Bugado (Y=-704m) e elimine o Chefe da Anomalia Corrompida!",
                    "Biomas inteiros se fundiram em código corrompido, carne de silício e falhas espaciais.",
                    PalimpsestNoise.SectorType.CORRUPTED_INFECTION, -704, false,
                    ExpansionWeapons.SILICON_DISINTEGRATOR, 1, 520),
            new QuestDef(8, "M-09", "TOHA HEAVY (+192m) — MEGADECK",
                    "Infiltre a Planície Megadeck (Y=+192m), recarregue na Fornalha Toha e vença o Chefe!",
                    "Descargas elétricas cruzam o horizonte entre pilares inclinados colossais.",
                    PalimpsestNoise.SectorType.MEGADECK_EXPANSE, 192, false,
                    ExpansionWeapons.TOHA_PLASMA_CANNON, 1, 460),
            new QuestDef(9, "M-10", "MONÓLITOS (+448m) — EXPANSÃO",
                    "Suba ao Campo de Monólitos (Y=+448m) e derrote o Guardião entre os cubos inclinados.",
                    "Construtores autônomos erguem blocos titânicos sem cessar há milênios.",
                    PalimpsestNoise.SectorType.MONOLITH_FIELD, 448, false,
                    ExpansionWeapons.GRAVITY_HAMMER, 1, 480),
            new QuestDef(10, "M-11", "TUBULAÇÕES (-320m) — ARTÉRIAS",
                    "Desça ao Emaranhado de Tubulações (Y=-320m) e derrote o Chefe nas passarelas suspensas.",
                    "Dutos sinuosos atravessam abismos inteiros ligados por escadas de gaiola.",
                    PalimpsestNoise.SectorType.CONDUIT_JUNGLE, -320, false,
                    ExpansionWeapons.ELECTRO_FISHER_SPEAR, 1, 480),
            new QuestDef(11, "M-12", "FENDA TECTÔNICA (-576m) — CÂNION",
                    "Desça à Fenda Rocha-Aço (Y=-576m) e purifique o Altar entre os desfiladeiros.",
                    "Torres metálicas esmagadas por falhas geológicas antigas.",
                    PalimpsestNoise.SectorType.TECTONIC_FISSURE, -576, false,
                    ExpansionWeapons.NETSPHERE_RAIL_LANCE, 1, 500),
            new QuestDef(12, "M-13", "ESCADAS PIRANESI (+832m) — CARTÓGRAFO",
                    "Suba ao topo do Setor Labiríntico (Y=+832m) e derrote O Cartógrafo Impossível!",
                    "No andar +832m a gravidade dobra ao redor das escadarias infinitas.",
                    PalimpsestNoise.SectorType.LABYRINTH_STAIRS, 832, false,
                    ExpansionWeapons.GRAV_SNIPER, 1, 650),
            new QuestDef(13, "M-14", "ABISMO PROFUNDO (-960m) — O PALIMPSEST",
                    "Desça ao Setor Abissal (Y=-960m), enfrente O PALIMPSEST e decida o destino da humanidade!",
                    "A verdade de 2089 repousa a quase um quilômetro abaixo do Spawn.",
                    PalimpsestNoise.SectorType.ABYSSAL_VOID, -960, false,
                    ModItems.GBE_MK2, 1, 1200)
    };

    private PalimpsestQuests() {}

    public static QuestDef byId(int id) {
        if (id < 0 || id >= ALL.length) return ALL[0];
        return ALL[id];
    }

    public static BlockPos resolveTargetPos(QuestDef q, int playerX, int playerZ) {
        if (q.isSpawnStarter()) {
            return new BlockPos(0, 65, -24); // North Holographic Gate exit pointing outward!
        }
        boolean skipOrigin = (q.sector() == PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL);
        BlockPos center = PalimpsestNoise.findNearestSectorCenter(q.sector(), playerX, playerZ, skipOrigin);
        return new BlockPos(center.getX(), q.targetY(), center.getZ());
    }

    public static void completeQuest(ServerPlayer player, int questId) {
        if (questId < 0 || questId >= ALL.length) return;
        PalimpsestQuestData cur = player.getData(ModAttachments.QUESTS);
        if (cur.isCompleted(questId)) return;

        QuestDef def = ALL[questId];
        PalimpsestQuestData updated = cur.withCompleted(questId, ALL.length);
        player.setData(ModAttachments.QUESTS, updated);

        ItemStack reward = new ItemStack(def.rewardItem().get(), def.rewardCount());
        if (!player.getInventory().add(reward)) {
            player.drop(reward, false);
        }
        player.giveExperiencePoints(def.rewardXp());

        ServerLevel sl = player.serverLevel();
        sl.playSound(null, player.blockPosition(), ModSounds.ENDING_CHIME.get(), SoundSource.PLAYERS, 1.0F, 1.25F);
        sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 28, 0.5, 0.7, 0.5, 0.06);

        QuestDef nextDef = byId(updated.activeQuestId());
        player.displayClientMessage(Component.literal("═══ [MISSÃO CONCLUÍDA: " + def.code() + " — " + def.title() + "] ═══")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        player.displayClientMessage(Component.literal("Recompensa: " + def.rewardCount() + "x " + reward.getHoverName().getString()
                + " + " + def.rewardXp() + " XP | Próximo alvo: " + nextDef.code() + " (" + nextDef.title() + " @ Y=" + nextDef.targetY() + "m)")
                .withStyle(ChatFormatting.AQUA), false);

        syncQuest(player);
    }

    public static void syncQuest(ServerPlayer player) {
        PalimpsestQuestData qd = player.getData(ModAttachments.QUESTS);
        int activeId = Math.max(0, Math.min(ALL.length - 1, qd.activeQuestId()));
        QuestDef active = byId(activeId);
        BlockPos target = resolveTargetPos(active, player.getBlockX(), player.getBlockZ());
        int visited = player.getData(ModAttachments.PROGRESS).visitedSectorsMask();
        PacketDistributor.sendToPlayer(player, new QuestSyncPayload(
                qd.completedMask(), activeId,
                target.getX(), target.getY(), target.getZ(),
                visited
        ));
    }
}
