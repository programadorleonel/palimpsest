package com.palimpsest.item;

import com.mojang.serialization.Codec;
import com.palimpsest.PalimpsestMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, PalimpsestMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> GBE_POWER_LEVEL =
            DATA_COMPONENTS.registerComponentType("gbe_power_level", b ->
                    b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> GBE_ENERGY =
            DATA_COMPONENTS.registerComponentType("gbe_energy", b ->
                    b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TARGET_SECTOR =
            DATA_COMPONENTS.registerComponentType("target_sector", b ->
                    b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TARGET_FLOOR =
            DATA_COMPONENTS.registerComponentType("target_floor", b ->
                    b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> HARNESS_MODE =
            DATA_COMPONENTS.registerComponentType("harness_mode", b ->
                    b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModDataComponents() {}
}
