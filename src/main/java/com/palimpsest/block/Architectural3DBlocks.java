package com.palimpsest.block;

import com.palimpsest.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * v1.1.0 3D Architectural & Vertical-Mobility Block Package (24 Blocks!):
 *  - 6 Walkable Stairs + 6 Slabs + 4 Walls (zero forced parkour across all Megastructure cities!)
 *  - 3 Framed 3D Industrial Windows (industrial, neon cyber-atrium, gothic leaded arch)
 *  - 3 Detailed 3D Architectural Props (brutalist grate panel, modular pipe elbow, ribbed bulkhead panel)
 *  - 2 Interactive Lore/Hologram Blocks (Lore Data Terminal & Hologram NPC Shrine Altar)
 * All custom shapes use simplified cached VoxelShapes for Sodium/Embeddium culling & zero physics lag!
 */
public final class Architectural3DBlocks {

    public static final Map<String, DeferredBlock<? extends Block>> ALL = new LinkedHashMap<>();

    // --- 6 WALKABLE ARCHITECTURAL STAIRS ---
    public static final DeferredBlock<StairBlock> BRUTALIST_CONCRETE_STAIRS = reg("brutalist_concrete_stairs",
            () -> new StairBlock(ModBlocks.INDUSTRIAL_CONCRETE.get().defaultBlockState(), concreteProps(0)));
    public static final DeferredBlock<StairBlock> DARK_STEEL_STAIRS = reg("dark_steel_stairs",
            () -> new StairBlock(ModBlocks.DARK_STRUCTURAL_STEEL.get().defaultBlockState(), metalProps(0)));
    public static final DeferredBlock<StairBlock> CLASSICAL_MARBLE_STAIRS = reg("classical_marble_stairs",
            () -> new StairBlock(ModBlocks.CLASSICAL_MARBLE.get().defaultBlockState(), marbleProps(0)));
    public static final DeferredBlock<StairBlock> VICTORIAN_BRICK_STAIRS = reg("victorian_brick_stairs",
            () -> new StairBlock(ExpansionBlocks.SOOT_BRICK.get().defaultBlockState(), concreteProps(0)));
    public static final DeferredBlock<StairBlock> HOLO_BRIDGE_STAIRS = reg("holo_bridge_stairs",
            () -> new StairBlock(ExpansionBlocks.HOLO_SOLID_BRIDGE.get().defaultBlockState(), holoProps(10)));
    public static final DeferredBlock<StairBlock> MONOLITH_SLATE_STAIRS = reg("monolith_slate_stairs",
            () -> new StairBlock(ExpansionBlocks.MONOLITH_CORE_STONE.get().defaultBlockState(), concreteProps(0)));

    // --- 6 ARCHITECTURAL SLABS (RAMPS & DECKING) ---
    public static final DeferredBlock<SlabBlock> BRUTALIST_CONCRETE_SLAB = reg("brutalist_concrete_slab", () -> new SlabBlock(concreteProps(0)));
    public static final DeferredBlock<SlabBlock> DARK_STEEL_SLAB = reg("dark_steel_slab", () -> new SlabBlock(metalProps(0)));
    public static final DeferredBlock<SlabBlock> CLASSICAL_MARBLE_SLAB = reg("classical_marble_slab", () -> new SlabBlock(marbleProps(0)));
    public static final DeferredBlock<SlabBlock> VICTORIAN_BRICK_SLAB = reg("victorian_brick_slab", () -> new SlabBlock(concreteProps(0)));
    public static final DeferredBlock<SlabBlock> HOLO_BRIDGE_SLAB = reg("holo_bridge_slab", () -> new SlabBlock(holoProps(10)));
    public static final DeferredBlock<SlabBlock> MONOLITH_SLATE_SLAB = reg("monolith_slate_slab", () -> new SlabBlock(concreteProps(0)));

    // --- 4 ARCHITECTURAL WALLS & PARAPETS ---
    public static final DeferredBlock<WallBlock> BRUTALIST_CONCRETE_WALL = reg("brutalist_concrete_wall", () -> new WallBlock(concreteProps(0)));
    public static final DeferredBlock<WallBlock> DARK_STEEL_WALL = reg("dark_steel_wall", () -> new WallBlock(metalProps(0)));
    public static final DeferredBlock<WallBlock> CLASSICAL_MARBLE_WALL = reg("classical_marble_wall", () -> new WallBlock(marbleProps(0)));
    public static final DeferredBlock<WallBlock> VICTORIAN_BRASS_WALL = reg("victorian_brass_wall", () -> new WallBlock(metalProps(0)));

    // --- 3 FRAMED 3D INDUSTRIAL WINDOWS (Simplified VoxelShape, Translucent Glass!) ---
    public static final DeferredBlock<FramedWindowBlock> INDUSTRIAL_WINDOW_FRAME = reg("industrial_window_frame",
            () -> new FramedWindowBlock(windowProps(2)));
    public static final DeferredBlock<FramedWindowBlock> NEON_ATRIUM_WINDOW = reg("neon_atrium_window",
            () -> new FramedWindowBlock(windowProps(11)));
    public static final DeferredBlock<FramedWindowBlock> GOTHIC_ARCHED_WINDOW = reg("gothic_arched_window",
            () -> new FramedWindowBlock(windowProps(4)));

    // --- 3 DETAILED 3D INDUSTRIAL PANELS / GRATES / PIPES ---
    public static final DeferredBlock<DirectionalPanelBlock> BRUTALIST_GRATE_PANEL = reg("brutalist_grate_panel",
            () -> new DirectionalPanelBlock(metalProps(0).noOcclusion(), false));
    public static final DeferredBlock<ModularPipeBlock> MODULAR_PIPE_ELBOW = reg("modular_pipe_elbow",
            () -> new ModularPipeBlock(metalProps(0).noOcclusion()));
    public static final DeferredBlock<DirectionalPanelBlock> RIBBED_BULKHEAD_PANEL = reg("ribbed_bulkhead_panel",
            () -> new DirectionalPanelBlock(concreteProps(2), true));

    // --- 2 INTERACTIVE LORE & HOLOGRAM NPC ALTAR BLOCKS ---
    public static final DeferredBlock<LoreDataTerminalBlock> LORE_DATA_TERMINAL = reg("lore_data_terminal",
            () -> new LoreDataTerminalBlock(metalProps(11).noOcclusion()));
    public static final DeferredBlock<HologramAltarBlock> HOLOGRAM_SHRINE_ALTAR = reg("hologram_shrine_altar",
            () -> new HologramAltarBlock(metalProps(13).noOcclusion().strength(8.0F, 1200.0F)));

    // --- 2 v1.1.1 ENVIRONMENTAL STORYTELLING MICRO-SCENE BLOCKS ---
    public static final DeferredBlock<EnvironmentalRelicBlock> FALLEN_TRAVELER_REMAINS = reg("fallen_traveler_remains",
            () -> new EnvironmentalRelicBlock(concreteProps(3).noOcclusion(), true));
    public static final DeferredBlock<EnvironmentalRelicBlock> DORMANT_BUILDER_CHASSIS = reg("dormant_builder_chassis",
            () -> new EnvironmentalRelicBlock(metalProps(4).noOcclusion(), false));

    private Architectural3DBlocks() {}

    public static void init() {}

    private static <T extends Block> DeferredBlock<T> reg(String id, Supplier<T> sup) {
        DeferredBlock<T> b = ModBlocks.BLOCKS.register(id, sup);
        ModItems.ITEMS.register(id, () -> new BlockItem(b.get(), new Item.Properties()));
        ALL.put(id, b);
        return b;
    }

    private static BlockBehaviour.Properties concreteProps(int light) {
        return BlockBehaviour.Properties.of().strength(4.0F, 14.0F)
                .sound(com.palimpsest.sound.PalimpsestSoundTypes.SOLID_CONCRETE).lightLevel(s -> light);
    }

    private static BlockBehaviour.Properties metalProps(int light) {
        return BlockBehaviour.Properties.of().strength(5.0F, 18.0F)
                .sound(com.palimpsest.sound.PalimpsestSoundTypes.HOLLOW_METAL).lightLevel(s -> light);
    }

    private static BlockBehaviour.Properties marbleProps(int light) {
        return BlockBehaviour.Properties.of().strength(3.5F, 10.0F)
                .sound(com.palimpsest.sound.PalimpsestSoundTypes.SOLID_CONCRETE).lightLevel(s -> light);
    }

    private static BlockBehaviour.Properties holoProps(int light) {
        return BlockBehaviour.Properties.of().strength(3.0F, 12.0F)
                .sound(com.palimpsest.sound.PalimpsestSoundTypes.ARMORED_GLASS).noOcclusion().lightLevel(s -> light);
    }

    private static BlockBehaviour.Properties windowProps(int light) {
        return BlockBehaviour.Properties.of().strength(3.5F, 12.0F)
                .sound(com.palimpsest.sound.PalimpsestSoundTypes.ARMORED_GLASS)
                .noOcclusion().isViewBlocking((s, g, p) -> false).lightLevel(s -> light);
    }

    /** Framed 3D Industrial / Cyber / Gothic Window with deduplicated SharedVoxelShapes! */
    public static class FramedWindowBlock extends Block {
        public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

        public FramedWindowBlock(Properties props) {
            super(props);
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            Direction f = state.getValue(FACING);
            return (f == Direction.EAST || f == Direction.WEST) ? SharedVoxelShapes.SLAB_6_EW : SharedVoxelShapes.SLAB_6_NS;
        }
    }

    /** Detailed 3D Directional Industrial Grate or Ribbed Brutalist Bulkhead Panel! */
    public static class DirectionalPanelBlock extends Block {
        public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
        private final boolean fullCube;

        public DirectionalPanelBlock(Properties props, boolean fullCube) {
            super(props);
            this.fullCube = fullCube;
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            if (fullCube) return SharedVoxelShapes.FULL_CUBE;
            return switch (state.getValue(FACING)) {
                case SOUTH -> SharedVoxelShapes.PANEL_THIN_S;
                case WEST -> SharedVoxelShapes.PANEL_THIN_W;
                case EAST -> SharedVoxelShapes.PANEL_THIN_E;
                default -> SharedVoxelShapes.PANEL_THIN_N;
            };
        }
    }

    /** Modular 3D Flanged Pipe Junction with deduplicated SharedVoxelShapes! */
    public static class ModularPipeBlock extends Block {
        public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

        public ModularPipeBlock(Properties props) {
            super(props);
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SharedVoxelShapes.CENTER_12;
        }
    }

    /**
     * v1.1.1 Environmental Storytelling Micro-Scene Block:
     *  - fallen_traveler_remains: Collapsed wanderer exosuit & skeleton leaning against corridor walls
     *    with a blinking audio recorder (yields Traveler Audio Log / Damaged Decoder & unlocks Codex!).
     *  - dormant_builder_chassis: Frozen Builder unit halted mid-construction (yields Builder Tape & Codex Log!).
     */
    public static class EnvironmentalRelicBlock extends Block {
        public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
        public static final net.minecraft.world.level.block.state.properties.BooleanProperty INSPECTED =
                net.minecraft.world.level.block.state.properties.BooleanProperty.create("inspected");
        private static final VoxelShape REMAINS_SHAPE = Block.box(2, 0, 2, 14, 13, 14);
        private static final VoxelShape BUILDER_SHAPE = Block.box(1, 0, 1, 15, 16, 15);
        private final boolean isTraveler;

        public EnvironmentalRelicBlock(Properties props, boolean isTraveler) {
            super(props);
            this.isTraveler = isTraveler;
            this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(INSPECTED, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, INSPECTED);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(INSPECTED, false);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return isTraveler ? REMAINS_SHAPE : BUILDER_SHAPE;
        }

        @Override
        protected net.minecraft.world.InteractionResult useWithoutItem(
                BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit
        ) {
            if (!level.isClientSide && level instanceof net.minecraft.server.level.ServerLevel sl
                    && player instanceof net.minecraft.server.level.ServerPlayer sp) {
                if (!state.getValue(INSPECTED)) {
                    sl.setBlock(pos, state.setValue(INSPECTED, true), Block.UPDATE_CLIENTS);
                    net.minecraft.world.item.ItemStack drop;
                    if (isTraveler) {
                        var nd = sp.getData(com.palimpsest.data.ModAttachments.NARRATIVE);
                        if (nd.currentAct() == 1 && !nd.hasStep(com.palimpsest.data.PalimpsestNarrativeData.STEP_FOUND_DECODER)) {
                            drop = new net.minecraft.world.item.ItemStack(com.palimpsest.item.LoreArchiveItems.DAMAGED_TERMINAL_DECODER.get());
                        } else {
                            drop = switch (sl.random.nextInt(3)) {
                                case 0 -> new net.minecraft.world.item.ItemStack(com.palimpsest.item.LoreArchiveItems.TRAVELER_AUDIO_LOG.get());
                                case 1 -> new net.minecraft.world.item.ItemStack(com.palimpsest.item.LoreArchiveItems.RESEARCHER_ID_TAG.get());
                                default -> new net.minecraft.world.item.ItemStack(com.palimpsest.item.LoreArchiveItems.NETSPHERE_SIGNATURE_FRAGMENT.get());
                            };
                        }
                        com.palimpsest.narrative.BlameCampaignEngine.unlockCodexLog(sp, 9, true);
                        sp.displayClientMessage(net.minecraft.network.chat.Component.literal(
                                "[VESTÍGIO DE VIAJANTE] \"...o silêncio acima destas vigas dura séculos. Deixo meus dados ao próximo errante.\" (+1 "
                                        + drop.getHoverName().getString() + ")")
                                .withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC), false);
                    } else {
                        drop = new net.minecraft.world.item.ItemStack(com.palimpsest.item.LoreArchiveItems.BUILDER_DIRECTIVE_TAPE.get());
                        com.palimpsest.narrative.BlameCampaignEngine.unlockCodexLog(sp, 10, true);
                        sp.displayClientMessage(net.minecraft.network.chat.Component.literal(
                                "[CONSTRUTOR CONGELADO] Diretiva travada no ciclo 88.401 — aguardando comando da Netsphere... (+1 "
                                        + drop.getHoverName().getString() + ")")
                                .withStyle(net.minecraft.ChatFormatting.GOLD), false);
                    }
                    var ie = new net.minecraft.world.entity.item.ItemEntity(sl, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, drop);
                    ie.setDefaultPickUpDelay();
                    sl.addFreshEntity(ie);
                    com.palimpsest.narrative.BlameCampaignEngine.onLoreItemActivated(sp, drop.getItem());
                    sl.playSound(null, pos, com.palimpsest.sound.ModSounds.ENDING_CHIME.get(), net.minecraft.sounds.SoundSource.BLOCKS, 0.75F, 0.95F);
                } else {
                    sp.displayClientMessage(net.minecraft.network.chat.Component.literal(
                            isTraveler ? "[VESTÍGIO] Apenas aço frio e ossos esquecidos."
                                    : "[CONSTRUTOR CONGELADO] Os servo-motores permanecem imóveis.")
                            .withStyle(net.minecraft.ChatFormatting.DARK_GRAY), true);
                }
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
}
