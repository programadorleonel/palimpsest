package com.palimpsest.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * v1.1.3 FerriteCore-Friendly Deduplicated Immutable VoxelShape Cache!
 * Eliminates redundant VoxelShape allocations across dozens of 3D architectural blocks,
 * doors, windows, terminals, altars, pipes, flora, and environmental storytelling relics.
 */
public final class SharedVoxelShapes {

    public static final VoxelShape FULL_CUBE = Shapes.block();
    public static final VoxelShape EMPTY = Shapes.empty();

    // Windows & Blast Doors (6px thick centered slabs)
    public static final VoxelShape SLAB_6_NS = Block.box(0, 0, 5, 16, 16, 11);
    public static final VoxelShape SLAB_6_EW = Block.box(5, 0, 0, 11, 16, 16);
    public static final VoxelShape DOOR_OPEN_FRAME_NS = Shapes.or(
            Block.box(0, 0, 5, 2, 16, 11),
            Block.box(14, 0, 5, 16, 16, 11),
            Block.box(0, 14, 5, 16, 16, 11)
    );
    public static final VoxelShape DOOR_OPEN_FRAME_EW = Shapes.or(
            Block.box(5, 0, 0, 11, 16, 2),
            Block.box(5, 0, 14, 11, 16, 16),
            Block.box(5, 14, 0, 11, 16, 16)
    );

    // Thin Wall-Mounted Panels (4px deep)
    public static final VoxelShape PANEL_THIN_N = Block.box(0, 0, 12, 16, 16, 16);
    public static final VoxelShape PANEL_THIN_S = Block.box(0, 0, 0, 16, 16, 4);
    public static final VoxelShape PANEL_THIN_W = Block.box(12, 0, 0, 16, 16, 16);
    public static final VoxelShape PANEL_THIN_E = Block.box(0, 0, 0, 4, 16, 16);

    // Pedestals, Altars, Terminals, Pipes, Relics & Flora
    public static final VoxelShape PEDESTAL_13 = Block.box(1, 0, 1, 15, 13, 15);
    public static final VoxelShape PEDESTAL_14 = Block.box(1, 0, 1, 15, 14, 15);
    public static final VoxelShape PEDESTAL_16 = Block.box(1, 0, 1, 15, 16, 15);
    public static final VoxelShape TERMINAL_15 = Block.box(2, 0, 2, 14, 15, 14);
    public static final VoxelShape COMPACT_13  = Block.box(2, 0, 2, 14, 13, 14);
    public static final VoxelShape CENTER_12   = Block.box(2, 2, 2, 14, 14, 14);

    private SharedVoxelShapes() {}
}
