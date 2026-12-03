package com.palimpsest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * v1.3.0 Unified BlockEntity for all 5 PALIMPSEST Tiered Tech Storage Chests (18 to 54 slots).
 * Supports Hoppers, Redstone Comparators, Anvil Custom Names, and full NBT persistence!
 */
public class PalimpsestStorageBlockEntity extends RandomizableContainerBlockEntity {

    private final PalimpsestStorageBlock.StorageTier tier;
    private NonNullList<ItemStack> items;

    public PalimpsestStorageBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PALIMPSEST_STORAGE.get(), pos, state);
        this.tier = (state.getBlock() instanceof PalimpsestStorageBlock sb)
                ? sb.getTier()
                : PalimpsestStorageBlock.StorageTier.BRASS_LOCKBOX;
        this.items = NonNullList.withSize(this.tier.size, ItemStack.EMPTY);
    }

    @Override
    public int getContainerSize() {
        return tier.size;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.literal(tier.defaultTitle);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new ChestMenu(tier.menuType(), containerId, playerInventory, this, tier.rows);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, this.items, registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, this.items, registries);
        }
    }
}
