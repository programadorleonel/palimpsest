package com.palimpsest.item;

import com.palimpsest.block.ModBlocks;
import com.palimpsest.network.BeamVisualPayload;
import com.palimpsest.network.DebrisBurstPayload;
import com.palimpsest.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * BLAME! Manga Iconic Super-Weapon: GRAVITATIONAL SNIPER RIFLE (Rifle Sniper Gravitacional).
 *  - Fires across MULTIPLE KILOMETERS (1,024m / 2,048m / 3,072m) with catastrophic piercing gravitational force!
 *  - 6x Tactical Sniper Zoom when aiming ([V] key or Sneaking) + Cybernetic Rangefinder HUD!
 *  - Press [LEFT ALT] to switch modes:
 *      1: PRECISÃO 1KM (1,024m, 340 dmg, narrow molten bore)
 *      2: PERFURAÇÃO 2KM (2,048m, 520 dmg, pierces walls & bosses)
 *      3: ANIQUILAÇÃO 3KM (3,072m, 880 dmg, colossal 3.2m gravitational tunnel!)
 */
public class GravSniperItem extends PalimpsestGeoWeaponItem {

    public static final String[] MODE_NAMES = {
            "PRECISÃO 1 KM (1.024m)",
            "PERFURAÇÃO ORBITAL 2 KM (2.048m)",
            "ANIQUILAÇÃO GRAVITACIONAL 3 KM (3.072m)"
    };

    public GravSniperItem(Properties properties) {
        super("grav_sniper", properties);
    }

    public static int getMode(ItemStack stack) {
        return Mth.clamp(stack.getOrDefault(ModDataComponents.GBE_POWER_LEVEL.get(), 1), 1, 3);
    }

    public static void cycleMode(ServerPlayer player, ItemStack stack) {
        setModeDirect(player, stack, (getMode(stack) % 3) + 1);
    }

    public static void setModeDirect(ServerPlayer player, ItemStack stack, int mode) {
        int clamped = Mth.clamp(mode, 1, 3);
        stack.set(ModDataComponents.GBE_POWER_LEVEL.get(), clamped);
        if (stack.getItem() instanceof GravSniperItem gs) {
            gs.triggerModeSwitchAnim(player.serverLevel(), player, stack);
        }
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.9F, 0.9F + clamped * 0.25F);
        player.displayClientMessage(Component.literal("[SNIPER GRAVITACIONAL] Modo " + clamped + "/3: " + MODE_NAMES[clamped - 1])
                .withStyle(clamped == 3 ? ChatFormatting.DARK_RED : ChatFormatting.GOLD, ChatFormatting.BOLD), true);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide && level.getGameTime() % 18 == 0) {
            int e = GravitationalBeamEmitterItem.getEnergy(stack);
            if (e < GravitationalBeamEmitterItem.MAX_ENERGY) {
                GravitationalBeamEmitterItem.setEnergy(stack, Math.min(GravitationalBeamEmitterItem.MAX_ENERGY, e + 4));
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int mode = getMode(stack);
        int cost = mode == 1 ? 15 : (mode == 2 ? 32 : 55);

        if (!player.getAbilities().instabuild && GravitationalBeamEmitterItem.getEnergy(stack) < cost) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("[SNIPER GRAVITACIONAL] Energia insuficiente ("
                        + GravitationalBeamEmitterItem.getEnergy(stack) + "/" + cost + "%).").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel sl) {
            if (!player.getAbilities().instabuild) {
                GravitationalBeamEmitterItem.setEnergy(stack, GravitationalBeamEmitterItem.getEnergy(stack) - cost);
            }
            triggerFireAnim(sl, player, stack);
            fireMultiKilometerSniperBeam(sl, player, mode);
            sl.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.GBE_COOLDOWN_VENT.get(), SoundSource.PLAYERS, 0.95F, 0.88F);
            player.getCooldowns().addCooldown(this, 16 + mode * 14);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void fireMultiKilometerSniperBeam(ServerLevel level, LivingEntity shooter, int mode) {
        if (shooter instanceof ServerPlayer sp) {
            com.palimpsest.narrative.SafeguardAlertDirector.addAlert(sp, 8 + mode * 4, "Disparo Sniper Gravitacional");
            com.palimpsest.event.PalimpsestDynamicLights.triggerMuzzleFlash(sp, 12);
        }
        Vec3 start = shooter.getEyePosition().add(shooter.getLookAngle().scale(1.0));
        Vec3 dir = shooter.getLookAngle().normalize();

        double maxRange = mode == 1 ? 1024.0 : (mode == 2 ? 2048.0 : 3072.0);
        double boreR = mode == 1 ? 0.95 : (mode == 2 ? 1.85 : 3.20);
        float damage = mode == 1 ? 340.0F : (mode == 2 ? 540.0F : 920.0F);
        double recoil = 1.15 + mode * 0.85;

        shooter.setDeltaMovement(shooter.getDeltaMovement().add(dir.scale(-recoil).add(0, 0.25 + mode * 0.1, 0)));
        shooter.hurtMarked = true;
        shooter.fallDistance = 0.0F;

        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                ModSounds.GBE_FIRE.get(), SoundSource.PLAYERS, 3.5F, 0.62F - mode * 0.06F);

        int intR = Mth.ceil(boreR + 0.6);
        double boreR2 = boreR * boreR;
        double rimR2 = (boreR + 0.65) * (boreR + 0.65);

        BlockState airState = Blocks.AIR.defaultBlockState();
        BlockState moltenState = ModBlocks.MOLTEN_SLAG_EDGE.get().defaultBlockState();

        Set<Integer> hitIds = new HashSet<>();
        int[] debrisCoords = new int[40 * 3];
        int[] debrisStates = new int[40];
        int debrisCount = 0;
        int carved = 0;

        Vec3 end = start.add(dir.scale(maxRange));
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        int entitiesEliminated = 0;

        double step = 1.4;
        for (double dist = 1.6; dist <= maxRange; dist += step) {
            Vec3 p = start.add(dir.scale(dist));
            int cx0 = Mth.floor(p.x), cy0 = Mth.floor(p.y), cz0 = Mth.floor(p.z);
            if (cy0 < level.getMinBuildHeight() + 2 || cy0 > level.getMaxBuildHeight() - 2) {
                end = p;
                break;
            }

            // Carve through ALL loaded chunks along the multi-kilometer path (passes cleanly through unloaded far space to extend beam visually!)
            LevelChunk centerChunk = level.getChunkSource().getChunkNow(cx0 >> 4, cz0 >> 4);
            if (centerChunk != null) {
                for (int dx = -intR; dx <= intR; dx++) {
                    for (int dy = -intR; dy <= intR; dy++) {
                        for (int dz = -intR; dz <= intR; dz++) {
                            double d2 = dx * dx + dy * dy + dz * dz;
                            if (d2 > rimR2) continue;
                            int bx = cx0 + dx, by = cy0 + dy, bz = cz0 + dz;
                            if (by <= level.getMinBuildHeight() || by >= level.getMaxBuildHeight()) continue;

                            LevelChunk ch = ((bx >> 4) == (cx0 >> 4) && (bz >> 4) == (cz0 >> 4))
                                    ? centerChunk : level.getChunkSource().getChunkNow(bx >> 4, bz >> 4);
                            if (ch == null) continue;
                            int sIdx = ch.getSectionIndex(by);
                            if (sIdx < 0 || sIdx >= ch.getSectionsCount()) continue;
                            LevelChunkSection sec = ch.getSection(sIdx);
                            if (sec.hasOnlyAir()) continue;

                            BlockState ts = sec.getBlockState(bx & 15, by & 15, bz & 15);
                            if (ts.isAir() || ts.is(Blocks.BEDROCK)) continue;
                            if (ts.is(ModBlocks.MEGASTRUCTURE_BLOCK.get()) && mode < 3) continue;

                            if (d2 <= boreR2) {
                                sec.setBlockState(bx & 15, by & 15, bz & 15, airState, false);
                                ch.setUnsaved(true);
                                mpos.set(bx, by, bz);
                                level.getChunkSource().blockChanged(mpos);
                                if (debrisCount < 40 && (carved++ % 7) == 0) {
                                    debrisCoords[debrisCount * 3] = bx;
                                    debrisCoords[debrisCount * 3 + 1] = by;
                                    debrisCoords[debrisCount * 3 + 2] = bz;
                                    debrisStates[debrisCount] = Block.getId(ts);
                                    debrisCount++;
                                }
                            } else if (((bx + by + bz) & 3) == 0 && !ts.is(ModBlocks.MOLTEN_SLAG_EDGE.get())) {
                                sec.setBlockState(bx & 15, by & 15, bz & 15, moltenState, false);
                                ch.setUnsaved(true);
                                mpos.set(bx, by, bz);
                                level.getChunkSource().blockChanged(mpos);
                            }
                        }
                    }
                }

                AABB box = new AABB(p, p).inflate(boreR + 1.4);
                for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, box)) {
                    if (victim == shooter || !hitIds.add(victim.getId())) continue;
                    victim.hurt(level.damageSources().indirectMagic(shooter, shooter), damage);
                    victim.setDeltaMovement(victim.getDeltaMovement().add(dir.scale(2.8 + mode * 0.7)));
                    victim.hurtMarked = true;
                    entitiesEliminated++;
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, victim.getX(), victim.getY() + 1.0, victim.getZ(), 1, 0, 0, 0, 0);
                }
            }
        }

        if (debrisCount > 0) {
            int[] tc = new int[debrisCount * 3];
            int[] ts = new int[debrisCount];
            System.arraycopy(debrisCoords, 0, tc, 0, debrisCount * 3);
            System.arraycopy(debrisStates, 0, ts, 0, debrisCount);
            DebrisBurstPayload debris = new DebrisBurstPayload(tc, ts, start.x, start.y, start.z, 1.4F + mode * 0.35F);
            for (ServerPlayer sp : level.players()) {
                if (sp.distanceToSqr(start) < 420.0 * 420.0) PacketDistributor.sendToPlayer(sp, debris);
            }
        }

        // Send long-range volumetric beam visual (clamped visual stretch up to 1,500m for dramatic skyline!)
        Vec3 visEnd = start.add(dir.scale(Math.min(maxRange, 1500.0)));
        BeamVisualPayload beam = new BeamVisualPayload(start.x, start.y, start.z, visEnd.x, visEnd.y, visEnd.z, Math.min(4, mode + 1), 0);
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(start) < 900.0 * 900.0) PacketDistributor.sendToPlayer(sp, beam);
        }

        if (shooter instanceof ServerPlayer sp && entitiesEliminated > 0) {
            sp.displayClientMessage(Component.literal("[SNIPER GRAVITACIONAL] " + entitiesEliminated + " alvo(s) pulverizado(s) ao longo de "
                    + (int) maxRange + "m!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(GravitationalBeamEmitterItem.getEnergy(stack) * 13.0F / GravitationalBeamEmitterItem.MAX_ENERGY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return getMode(stack) == 3 ? 0xFF1A3A : 0x5CE6FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        int m = getMode(stack);
        tip.add(Component.literal("SUPER-ARMA BLAME! // Sniper Gravitacional Multi-Quilômetro").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        tip.add(Component.literal("Modo Atual: " + MODE_NAMES[m - 1] + " | Energia: " + GravitationalBeamEmitterItem.getEnergy(stack) + "%").withStyle(ChatFormatting.AQUA));
        tip.add(Component.literal("Tecla [V] ou Agachar: Mira Telescópica 6x | Tecla [ALT]: Alternar Alcance (1km / 2km / 3km)").withStyle(ChatFormatting.GRAY));
    }
}
