package com.palimpsest.item;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PalimpsestMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PALIMPSEST_TAB = CREATIVE_MODE_TABS.register(
            "palimpsest_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.palimpsest.palimpsest_tab"))
                    .icon(() -> new ItemStack(ModItems.SECTOR_TRANSLOCATOR.get()))
                    .displayItems((params, out) -> {
                        // 11 Animated 3D Weapons, Traversal Harness & Gear
                        out.accept(ModItems.GRAV_HARNESS.get());
                        out.accept(ModItems.SECTOR_TRANSLOCATOR.get());
                        out.accept(ModItems.SIGNAL_LOCATOR.get());
                        out.accept(ModItems.GRAVITATIONAL_BEAM_EMITTER.get());
                        out.accept(ModItems.GBE_MK2.get());
                        out.accept(ModItems.ELECTRO_RIFLE.get());
                        out.accept(ModItems.PLASMA_CUTTER.get());
                        out.accept(ModItems.STEAM_PILEBUNKER.get());
                        out.accept(ModItems.RESONANCE_CANNON.get());
                        out.accept(ModItems.PHASE_BLADE.get());
                        out.accept(ModItems.AQUEDUCT_HARPOON.get());
                        out.accept(ModItems.KINETIC_PHASE_SHIELD.get());
                        out.accept(ModItems.GRAPPLING_HOOK.get());
                        out.accept(ModItems.SILICON_SHARD_RIFLE.get());

                        // 20 Brand-New 3D Expansion Weapons + 4 BLAME! Gadgets + 5 3D Exploration Tools
                        ExpansionWeapons.ALL_WEAPONS.values().forEach(w -> out.accept(w.get()));
                        ExpansionWeapons.ALL_GADGETS.values().forEach(g -> out.accept(g.get()));
                        ExpansionArmorsAndTools.ALL_TOOLS.values().forEach(t -> out.accept(t.get()));

                        // 12 Exclusive Sector Progression Materials + 12 3D Sculpted Armor Sets (48 Pieces!)
                        ExpansionArmorsAndTools.ALL_MATERIALS.values().forEach(m -> out.accept(m.get()));
                        ExpansionArmorsAndTools.ALL_ARMOR_PIECES.values().forEach(a -> out.accept(a.get()));

                        // Survival Tools, 5-Tier Evolutionary Jackhammers (v1.3.0) & Exosuit 4-Piece Armor
                        out.accept(ModItems.SCRAP_JACKHAMMER.get());
                        out.accept(ModItems.HYDRAULIC_JACKHAMMER.get());
                        out.accept(ModItems.PLASMA_JACKHAMMER.get());
                        out.accept(ModItems.SONIC_BREAKER_DRILL.get());
                        out.accept(ModItems.GRAVITON_EXCAVATOR.get());
                        out.accept(ModItems.PLASMA_DRILL.get());
                        out.accept(ModItems.TACTICAL_FLASHLIGHT.get());
                        out.accept(ModItems.EXOSUIT_HELMET.get());
                        out.accept(ModItems.EXOSUIT_CHESTPLATE.get());
                        out.accept(ModItems.EXOSUIT_LEGGINGS.get());
                        out.accept(ModItems.EXOSUIT_BOOTS.get());

                        // Survival Foods, Canteen, Medkit & Salvage Materials
                        out.accept(ModItems.RATION_BAR.get());
                        out.accept(ModItems.EDIBLE_BIOLUM_MUSHROOM.get());
                        out.accept(ModItems.PURIFIED_ALGAE.get());
                        out.accept(ModItems.RUIN_SPROUT_SALAD.get());
                        out.accept(ModItems.SYNTHETIC_STEW.get());
                        out.accept(ModItems.BIOSYNTH_MEAT.get());
                        out.accept(ModItems.CONDENSED_CANTEEN.get());
                        out.accept(ModItems.MED_INJECTOR.get());
                        out.accept(ModItems.STRUCTURAL_SCRAP.get());
                        out.accept(ModItems.BRASS_ALLOY.get());
                        out.accept(ModItems.DATA_CONDUCTOR.get());
                        out.accept(ModItems.QUANTUM_CORE.get());

                        // Energy, Deep BLAME! Lore Artifacts & Progression Relics
                        out.accept(ModItems.ENERGY_CELL.get());
                        out.accept(ModItems.MEMORY_SHARD.get());
                        LoreArchiveItems.ALL.values().forEach(l -> out.accept(l.get()));
                        out.accept(ModItems.GENE_INJECTOR.get());
                        out.accept(ModItems.CLASSICAL_SEAL.get());
                        out.accept(ModItems.VICTORIAN_CORE.get());
                        out.accept(ModItems.AQUATIC_PEARL.get());

                        // All Megastructure, Lighting, Flora, Hologram, Prop & Arena Blocks
                        ModBlocks.BLOCKS.getEntries().forEach(b -> out.accept(b.get()));

                        // All 29 Entities: Defenses, Living Fauna, Anomalies & Bosses
                        out.accept(ModItems.SAFEGUARD_SPAWN_EGG.get());
                        out.accept(ModItems.STONE_SENTINEL_SPAWN_EGG.get());
                        out.accept(ModItems.STEAM_AUTOMATON_SPAWN_EGG.get());
                        out.accept(ModItems.ENERGY_WRAITH_SPAWN_EGG.get());
                        out.accept(ModItems.AQUEDUCT_STALKER_SPAWN_EGG.get());
                        out.accept(ModItems.SILICON_LIFE_SPAWN_EGG.get());
                        out.accept(ModItems.BUILDER_SPAWN_EGG.get());
                        out.accept(ModItems.PATH_BUILDER_SPAWN_EGG.get());
                        out.accept(ModItems.GRAV_TURRET_SPAWN_EGG.get());
                        out.accept(ModItems.SILICON_HARVESTER_SPAWN_EGG.get());
                        out.accept(ModItems.ABYSSAL_MEDUSA_SPAWN_EGG.get());
                        out.accept(ModItems.PIPE_CRAWLER_SPAWN_EGG.get());
                        out.accept(ModItems.CHORUS_OBELISK_SPAWN_EGG.get());
                        out.accept(ModItems.MAINTENANCE_DRONE_SPAWN_EGG.get());
                        out.accept(ModItems.BIOLUM_RAY_SPAWN_EGG.get());
                        out.accept(ModItems.SILICON_BEETLE_SPAWN_EGG.get());
                        out.accept(ModItems.QUANTUM_MOTH_SPAWN_EGG.get());
                        out.accept(ModItems.WORKER_AUTOMATON_SPAWN_EGG.get());
                        out.accept(ModItems.CABLE_EEL_SPAWN_EGG.get());
                        out.accept(ModItems.ARCHITECT_SPAWN_EGG.get());
                        out.accept(ModItems.MONK_SPAWN_EGG.get());
                        out.accept(ModItems.CHILD_SPAWN_EGG.get());
                        out.accept(ModItems.ENGINEER_SPAWN_EGG.get());
                        out.accept(ModItems.SECTOR_SURVIVOR_SPAWN_EGG.get());
                        out.accept(ModItems.SECTOR_MERCHANT_SPAWN_EGG.get());
                        out.accept(ModItems.LICTOR_SPAWN_EGG.get());
                        out.accept(ModItems.MNEMOSYNE_SPAWN_EGG.get());
                        out.accept(ModItems.INSPECTOR_SPAWN_EGG.get());
                        out.accept(ModItems.MOTHER_MACHINE_SPAWN_EGG.get());
                        out.accept(ModItems.DIVER_SPAWN_EGG.get());
                        out.accept(ModItems.LEVIATHAN_SPAWN_EGG.get());
                        out.accept(ModItems.NETWORK_ARCHON_SPAWN_EGG.get());
                        out.accept(ModItems.SAFEGUARD_EXARCH_SPAWN_EGG.get());
                        out.accept(ModItems.COUNTERWEIGHT_SPAWN_EGG.get());
                        out.accept(ModItems.CARTOGRAPHER_SPAWN_EGG.get());
                        out.accept(ModItems.FIRST_ERROR_SPAWN_EGG.get());
                        out.accept(ModItems.PALIMPSEST_BOSS_SPAWN_EGG.get());

                        // 30 Expansion Mobs + 4 Varied Colossal Robots (v1.1.0)
                        com.palimpsest.entity.ExpansionEntities.ALL_EGGS.values().forEach(egg -> out.accept(egg.get()));
                        com.palimpsest.entity.ColossalRobotEntities.ALL_EGGS.values().forEach(egg -> out.accept(egg.get()));
                    })
                    .build()
    );

    private ModCreativeTabs() {}
}
