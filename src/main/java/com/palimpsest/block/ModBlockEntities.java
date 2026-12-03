package com.palimpsest.block;

import com.palimpsest.PalimpsestMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PalimpsestMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HologramWallBlockEntity>> HOLOGRAM_WALL =
            BLOCK_ENTITIES.register("hologram_wall", () ->
                    BlockEntityType.Builder.of(HologramWallBlockEntity::new, ModBlocks.HOLOGRAM_WALL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoreProjectorBlockEntity>> LORE_PROJECTOR =
            BLOCK_ENTITIES.register("lore_projector", () ->
                    BlockEntityType.Builder.of(LoreProjectorBlockEntity::new, ModBlocks.LORE_PROJECTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnimatedPropBlockEntity>> ANIMATED_PROP =
            BLOCK_ENTITIES.register("animated_prop", () ->
                    BlockEntityType.Builder.of(
                            AnimatedPropBlockEntity::new,
                            ModBlocks.ROTATING_GEAR_PROP.get(),
                            ModBlocks.ROTATING_VALVE_PROP.get()
                    ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastDoorBlockEntity>> BLAST_DOOR =
            BLOCK_ENTITIES.register("blast_door", () ->
                    BlockEntityType.Builder.of(BlastDoorBlockEntity::new, ModBlocks.BLAST_DOOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HologramAltarBlockEntity>> HOLOGRAM_ALTAR =
            BLOCK_ENTITIES.register("hologram_altar", () ->
                    BlockEntityType.Builder.of(HologramAltarBlockEntity::new, Architectural3DBlocks.HOLOGRAM_SHRINE_ALTAR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PalimpsestStorageBlockEntity>> PALIMPSEST_STORAGE =
            BLOCK_ENTITIES.register("palimpsest_storage", () ->
                    BlockEntityType.Builder.of(
                            PalimpsestStorageBlockEntity::new,
                            ModBlocks.SCRAP_SUPPLY_CRATE.get(),
                            ModBlocks.BRASS_LOCKBOX.get(),
                            ModBlocks.STEEL_STORAGE_LOCKER.get(),
                            ModBlocks.TOHA_CARGO_VAULT.get(),
                            ModBlocks.QUANTUM_ARCHIVE_CHEST.get()
                    ).build(null));

    private ModBlockEntities() {}
}
