package com.palimpsest.block;

import com.palimpsest.PalimpsestMod;
import com.palimpsest.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * v1.2.3 Industrial 3x3 Fabrication Workbench (Bancada de Fabricação Industrial)!
 * Opens a full native Minecraft 3x3 CraftingMenu with ALL 148 PALIMPSEST recipes silently unlocked
 * in the Vanilla Recipe Book + Recipe Book auto-opened for instant 1-click Auto-Fill into the 3x3 grid!
 * Supports all 12 3D armor sets, all 31 3D weapons, all Synthesizer items, blocks, stations & vanilla crafts!
 */
public class IndustrialFabricatorBlock extends Block {

    private static final Component TITLE = Component.literal("Bancada de Fabricação Industrial (3×3)");
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public IndustrialFabricatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /**
     * Unlocks every PALIMPSEST crafting recipe cleanly in the player's ServerRecipeBook (zero toast spam)
     * and syncs via sendInitialRecipeBook() so ALL 148 crafts appear immediately in BOTH Vanilla Crafting
     * Tables and Industrial Fabricators with native 1-click Auto-Fill into the 3x3 grid!
     */
    public static void unlockAllPalimpsestRecipes(ServerPlayer sp, boolean autoOpenCraftingBook) {
        if (sp == null || sp.server == null) return;
        ServerRecipeBook book = sp.getRecipeBook();
        boolean addedAny = false;
        for (RecipeHolder<?> holder : sp.server.getRecipeManager().getRecipes()) {
            if (PalimpsestMod.MOD_ID.equals(holder.id().getNamespace())
                    && !holder.value().isSpecial()
                    && !book.contains(holder.id())) {
                book.add(holder);
                addedAny = true;
            }
        }
        boolean changedSettings = false;
        if (autoOpenCraftingBook) {
            if (!book.isOpen(RecipeBookType.CRAFTING) || book.isFiltering(RecipeBookType.CRAFTING)) {
                book.setBookSetting(RecipeBookType.CRAFTING, true, false);
                changedSettings = true;
            }
        }
        if (addedAny || changedSettings) {
            book.sendInitialRecipeBook(sp);
        }
    }

    public static void openForPlayer(ServerPlayer sp, Level level, BlockPos pos, boolean portable) {
        unlockAllPalimpsestRecipes(sp, true);
        sp.openMenu(createMenuProvider(level, pos, portable));
    }

    public static MenuProvider createMenuProvider(Level level, BlockPos pos, boolean portable) {
        return new SimpleMenuProvider((containerId, inv, p) -> new CraftingMenu(containerId, inv, ContainerLevelAccess.create(level, pos)) {
            @Override
            public boolean stillValid(Player player) {
                if (portable) return true;
                return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
            }
        }, TITLE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer sp) {
            openForPlayer(sp, level, pos, false);
        } else {
            player.openMenu(createMenuProvider(level, pos, false));
        }
        level.playSound(null, pos, ModSounds.UI_TERMINAL_CLICK.get(), SoundSource.BLOCKS, 0.7F, 1.05F);
        return InteractionResult.CONSUME;
    }
}
