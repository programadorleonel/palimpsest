package com.palimpsest;

import com.mojang.logging.LogUtils;
import com.palimpsest.block.ModBlockEntities;
import com.palimpsest.block.ModBlocks;
import com.palimpsest.data.ModAttachments;
import com.palimpsest.entity.ModEntities;
import com.palimpsest.event.PalimpsestGameplayEvents;
import com.palimpsest.item.ModArmorMaterials;
import com.palimpsest.item.ModCreativeTabs;
import com.palimpsest.item.ModDataComponents;
import com.palimpsest.item.ModItems;
import com.palimpsest.network.ModNetwork;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.ModWorldGen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(PalimpsestMod.MOD_ID)
public class PalimpsestMod {

    public static final String MOD_ID = "palimpsest";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PalimpsestMod(IEventBus modEventBus, ModContainer modContainer) {
        // Trigger modular expansion & v1.1.0 registries (Architectural 3D blocks, Lore Items, Colossal Robots, Merchant NPC!)
        com.palimpsest.block.ExpansionBlocks.init();
        com.palimpsest.block.ExpansionFloraBlocks.init();
        com.palimpsest.block.Architectural3DBlocks.init();
        com.palimpsest.item.ExpansionWeapons.init();
        com.palimpsest.item.ExpansionArmorsAndTools.init();
        com.palimpsest.item.LoreArchiveItems.init();
        com.palimpsest.entity.ExpansionEntities.init();
        com.palimpsest.entity.ColossalRobotEntities.init();

        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        ModWorldGen.CHUNK_GENERATORS.register(modEventBus);
        ModWorldGen.BIOME_SOURCES.register(modEventBus);

        modEventBus.addListener(ModNetwork::register);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModEntities::registerSpawnPlacements);

        NeoForge.EVENT_BUS.register(PalimpsestGameplayEvents.class);

        LOGGER.info("PALIMPSEST initialized — Infinite Megastructure cosmological engine online.");
    }
}
