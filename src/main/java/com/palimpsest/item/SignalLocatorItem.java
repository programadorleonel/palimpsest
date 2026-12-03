package com.palimpsest.item;

import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestChunkGenerator;
import com.palimpsest.worldgen.PalimpsestNoise;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * v1.2.0 Cyber-Brutalist "Eye of Ender" — Localizador de Sinal da Megaestrutura!
 * Scans deterministic worldgen coordinates and fires a glowing holographic pulse trail pointing
 * directly toward the nearest:
 *   Mode 0: Prédio Urbano Raro (Complexo Abandonado 1-em-16)
 *   Mode 1: Posto Avançado / Cofre Raro (POI 1-em-16)
 *   Mode 2: Zona Segura / Enclave mais próximo
 *   Mode 3: Arena de Chefe do Setor
 * Shift+Right-Click cycles target mode!
 */
public class SignalLocatorItem extends Item {

    private static final String[] MODE_LABELS = {
            "PRÉDIO URBANO RARO",
            "POSTO / COFRE RARO (POI)",
            "ZONA SEGURA / ENCLAVE",
            "ARENA DE CHEFE DO SETOR",
            "SUA BASE / ZONA SEGURA PESSOAL"
    };

    public SignalLocatorItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        Integer v = stack.get(ModDataComponents.GBE_POWER_LEVEL.get());
        return v == null ? 0 : Math.floorMod(v, MODE_LABELS.length);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);

        if (player.isShiftKeyDown()) {
            int next = (getMode(stack) + 1) % MODE_LABELS.length;
            stack.set(ModDataComponents.GBE_POWER_LEVEL.get(), next);
            level.playSound(null, player.blockPosition(), ModSounds.UI_TERMINAL_CLICK.get(), SoundSource.PLAYERS, 0.8F, 1.25F);
            player.displayClientMessage(Component.literal("[LOCALIZADOR DE SINAL] Modo: " + MODE_LABELS[next])
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
            return InteractionResultHolder.success(stack);
        }

        if (!(level instanceof ServerLevel sl) || !PalimpsestBiomes.isInPalimpsest(sl)) {
            player.displayClientMessage(Component.literal("[LOCALIZADOR] Sem sinal da Mega-Estrutura nesta dimensão.").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        int mode = getMode(stack);
        BlockPos origin = player.blockPosition();
        BlockPos target = locateNearestTarget(origin, mode);
        if (target == null) {
            player.displayClientMessage(Component.literal("[LOCALIZADOR] Nenhum sinal detectado no raio de 2.5km.").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.success(stack);
        }

        // Launch a visible holographic tracer arc gliding toward the detected structure!
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.8));
        Vec3 dir = Vec3.atCenterOf(target).subtract(start).normalize();
        for (int i = 1; i <= 22; i++) {
            double dist = i * 0.9;
            Vec3 pt = start.add(dir.scale(dist)).add(0, Math.sin(i * 0.14) * 0.45, 0);
            sl.sendParticles(i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK,
                    pt.x, pt.y, pt.z, 2, 0.06, 0.06, 0.06, 0.01);
        }

        int distBlocks = (int) Math.round(Math.hypot(target.getX() - origin.getX(), target.getZ() - origin.getZ()));
        int dy = target.getY() - origin.getY();
        String vert = Math.abs(dy) < 12 ? "Mesmo Andar" : (dy > 0 ? "▲ +" + dy + "m" : "▼ " + dy + "m");
        String compass = compassDirection(target.getX() - origin.getX(), target.getZ() - origin.getZ());

        sl.playSound(null, origin, ModSounds.COLOSSUS_SONAR_PING.get(), SoundSource.PLAYERS, 0.75F, 1.55F);
        player.getCooldowns().addCooldown(this, 30);
        player.displayClientMessage(Component.literal(
                "[SINAL: " + MODE_LABELS[mode] + "] " + compass + " • " + distBlocks + "m (" + vert + ") — X:"
                        + target.getX() + " Y:" + target.getY() + " Z:" + target.getZ())
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        return InteractionResultHolder.success(stack);
    }

    private static BlockPos locateNearestTarget(BlockPos origin, int mode) {
        if (mode == 4) {
            BlockPos bestBase = null;
            double bestD2 = Double.MAX_VALUE;
            for (SafeZoneRegistry.PlayerSafeZone z : SafeZoneRegistry.getPlayerSafeZoneEntries()) {
                double d2 = z.pos().distSqr(origin);
                if (d2 < bestD2) {
                    bestD2 = d2;
                    bestBase = z.pos();
                }
            }
            return bestBase;
        }
        if (mode == 2 || mode == 3) {
            PalimpsestNoise.SectorSample sample = PalimpsestNoise.sampleSector(origin.getX(), origin.getZ());
            if (mode == 2) {
                return SafeZoneRegistry.safeZoneCenterForHub(sample.centerX(), sample.centerZ(), sample.primary());
            } else {
                if (sample.centerX() == 0 && sample.centerZ() == 0) {
                    return PalimpsestNoise.findNearestSectorCenter(PalimpsestNoise.SectorType.BRUTALIST_INDUSTRIAL, origin.getX(), origin.getZ(), true);
                }
                return new BlockPos(sample.centerX(), sample.primary().defaultArrivalY, sample.centerZ());
            }
        }

        // Deterministic spiral search over 256x256 macro-cells (up to radius 10 cells = 2,560m!)
        int baseCx = Math.floorDiv(origin.getX(), PalimpsestChunkGenerator.MACRO_CELL);
        int baseCz = Math.floorDiv(origin.getZ(), PalimpsestChunkGenerator.MACRO_CELL);
        int stratumBaseY = Math.floorDiv(origin.getY(), PalimpsestChunkGenerator.STRATUM_HEIGHT) * PalimpsestChunkGenerator.STRATUM_HEIGHT;
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;

        for (int r = 0; r <= 10; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    int cx = baseCx + dx;
                    int cz = baseCz + dz;
                    if (cx == 0 && cz == 0) continue;

                    int urbanRoll = PalimpsestNoise.hashInt(cx, 53, cz, 0x50414C494DL + 7717L, 16);
                    boolean isUrban = (urbanRoll == 0);
                    int poiRoll = PalimpsestNoise.hashInt(cx, 97, cz, 0x50414C494DL + 9091L, 16);
                    boolean isPoi = (!isUrban && poiRoll == 0);

                    if ((mode == 0 && isUrban) || (mode == 1 && isPoi)) {
                        int tx = cx * PalimpsestChunkGenerator.MACRO_CELL + (mode == 0 ? 64 : 164);
                        int tz = cz * PalimpsestChunkGenerator.MACRO_CELL + (mode == 0 ? 64 : 96);
                        int ty = stratumBaseY + (mode == 0 ? 48 : 64);
                        double dSq = (double) (tx - origin.getX()) * (tx - origin.getX())
                                + (double) (tz - origin.getZ()) * (tz - origin.getZ());
                        if (dSq < bestDistSq) {
                            bestDistSq = dSq;
                            best = new BlockPos(tx, ty, tz);
                        }
                    }
                }
            }
            if (best != null) return best;
        }
        return null;
    }

    private static String compassDirection(int dx, int dz) {
        double ang = Math.toDegrees(Math.atan2(dz, dx)); // 0=East, 90=South, -90=North
        if (ang >= -22.5 && ang < 22.5) return "Leste (→)";
        if (ang >= 22.5 && ang < 67.5) return "Sudeste (↘)";
        if (ang >= 67.5 && ang < 112.5) return "Sul (↓)";
        if (ang >= 112.5 && ang < 157.5) return "Sudoeste (↙)";
        if (ang >= 157.5 || ang < -157.5) return "Oeste (←)";
        if (ang >= -157.5 && ang < -112.5) return "Noroeste (↖)";
        if (ang >= -112.5 && ang < -67.5) return "Norte (↑)";
        return "Nordeste (↗)";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Modo Atual: " + MODE_LABELS[getMode(stack)]).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Clique Direito: dispara pulso holográfico na direção do alvo.").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Shift + Clique Direito: alterna entre Prédios Raros, POIs, Enclaves e Arenas.").withStyle(ChatFormatting.GOLD));
    }
}
