package com.palimpsest.entity;

import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * v1.1.0 Enclave Merchant NPC (Comerciante de Enclave)!
 * Inhabits every characterized Safe Zone Village alongside SectorSurvivorNpc & HologramAltarBlock.
 * Offers exclusive sector trades for 3D armor materials, exploration tools, EMPs, rations,
 * energy cells, and Lore Keycards via MerchantTradeScreen!
 */
public class SectorMerchantNpc extends AnomalyNpcEntities.BaseAnomalyNpc {

    public SectorMerchantNpc(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level, "the_architect");
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.45D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (com.palimpsest.worldgen.SafeZoneRegistry.isInsideAnySafeZone(this.level(), this.getX(), this.getY(), this.getZ())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide && FMLEnvironment.dist.isClient()) {
            PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(this.level(), this.blockPosition());
            com.palimpsest.client.ui.PalimpsestMenuKeys.openMerchantTradeClient(getMerchantTitle(sec), sec);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    public static String getMerchantTitle(PalimpsestNoise.SectorType sec) {
        return switch (sec) {
            case CLASSICAL_RUINS, IVORY_CITADEL -> "Mercador de Relíquias de Alabastro";
            case GOTHIC_VICTORIAN -> "Alquimista de Latão da Guilda";
            case CYBER_MEGACITY, HOLOGRAPHIC_SECTOR -> "Corretor Clandestino da Netsphere";
            case AQUATIC_AQUEDUCTS, CONDUIT_JUNGLE -> "Fornecedor dos Pescadores Elétricos";
            case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID -> "Contrabandista do Horizonte Negro";
            default -> "Comerciante de Suprimentos Toha";
        };
    }
}
