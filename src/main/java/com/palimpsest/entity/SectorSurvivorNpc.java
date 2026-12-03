package com.palimpsest.entity;

import com.palimpsest.client.ui.NpcDialogueScreen;
import com.palimpsest.worldgen.PalimpsestBiomes;
import com.palimpsest.worldgen.PalimpsestNoise;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Safe-Zone & Shelter Survivor NPC (Habitante da Megaestrutura)!
 * Inhabits the Spawn Safe Zone, every Sector Safe Zone Outpost, and rare shelter POIs.
 * Right-clicking opens the interactive NpcDialogueScreen for Sector Lore & Repeatable Quests!
 */
public class SectorSurvivorNpc extends AnomalyNpcEntities.BaseAnomalyNpc {

    public SectorSurvivorNpc(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level, "the_architect");
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.55D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Protected inside Safe Zones so survivors never get killed by stray hazards!
        if (com.palimpsest.worldgen.SafeZoneRegistry.isInsideAnySafeZone(this.level(), this.getX(), this.getY(), this.getZ())) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide && FMLEnvironment.dist.isClient()) {
            PalimpsestNoise.SectorType sec = PalimpsestBiomes.getSectorAt(this.level(), this.blockPosition());
            String role = getRoleTitleForSector(sec);
            openClientDialogue(role, sec);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    public static String getRoleTitleForSector(PalimpsestNoise.SectorType sec) {
        return switch (sec) {
            case SERVICE_SHAFTS, CONDUIT_JUNGLE -> "Pescador Elétrico Sobrevivente";
            case MEGADECK_EXPANSE -> "Engenheira Toha Heavy";
            case IVORY_CITADEL, CLASSICAL_RUINS -> "Cronista de Alabastro";
            case CYBER_MEGACITY -> "Sucateiro da Metrópole";
            case HOLOGRAPHIC_SECTOR -> "Operadora da Rede Holográfica";
            case CORRUPTED_INFECTION -> "Vigia de Quarentena";
            case BLACK_HORIZON, OBSIDIAN_EXPANSE, ABYSSAL_VOID -> "Observador do Horizonte";
            default -> "Sobrevivente da Zona Segura";
        };
    }

    private static void openClientDialogue(String name, PalimpsestNoise.SectorType sec) {
        Minecraft.getInstance().setScreen(new NpcDialogueScreen(name, sec));
    }
}
