package com.palimpsest.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.palimpsest.item.ModItems;
import com.palimpsest.sound.ModSounds;
import com.palimpsest.worldgen.MegastructurePowerCycle;
import com.palimpsest.worldgen.SafeZoneRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * v1.3.0 Cyber-Brutalist Base Building, Territory Demarcation & Functional Interior Decor Blocks!
 * Covers: Safe Zone Pylon, Base Sleeping Pod, 3D Holo Map Table, Fluorescent Tube Lamp, Amber Beacon,
 * Reinforced Panoramic Glass, Steel Work Desk, Industrial Chair, Armor Display Rack, Weapon Wall Mount,
 * Hydroponic UV Planter (harvestable indoor algae/mushrooms!), Server Monitor Console, and Hazard Floor Tile.
 */
public class BaseDecorBlock extends HorizontalDirectionalBlock {

    private static final Map<BlockPos, Long> HYDROPONIC_COOLDOWN = new ConcurrentHashMap<>();

    public enum DecorKind {
        SAFE_ZONE_PYLON("safe_zone_pylon", Block.box(5, 0, 5, 11, 16, 11), Block.box(5, 0, 5, 11, 16, 11)),
        BASE_SLEEPING_POD("base_sleeping_pod", Block.box(1, 0, 1, 15, 12, 15), Block.box(1, 0, 1, 15, 12, 15)),
        HOLO_MAP_TABLE("holo_map_table", Block.box(1, 0, 1, 15, 14, 15), Block.box(1, 0, 1, 15, 14, 15)),
        FLUORESCENT_TUBE_LAMP("fluorescent_tube_lamp", Block.box(1, 11, 5, 15, 16, 11), Block.box(5, 11, 1, 11, 16, 15)),
        AMBER_BEACON_LAMP("amber_beacon_lamp", Block.box(3, 2, 3, 13, 14, 13), Block.box(3, 2, 3, 13, 14, 13)),
        REINFORCED_GLASS_PANE("reinforced_glass_pane", Shapes.block(), Shapes.block()),
        STEEL_WORK_DESK("steel_work_desk", Block.box(0, 0, 1, 16, 15, 15), Block.box(1, 0, 0, 15, 15, 16)),
        INDUSTRIAL_CHAIR("industrial_chair", Block.box(3, 0, 3, 13, 14, 13), Block.box(3, 0, 3, 13, 14, 13)),
        ARMOR_DISPLAY_RACK("armor_display_rack", Block.box(2, 0, 3, 14, 16, 13), Block.box(3, 0, 2, 13, 16, 14)),
        WEAPON_WALL_MOUNT("weapon_wall_mount", Block.box(1, 2, 10, 15, 14, 16), Block.box(0, 2, 1, 6, 14, 15)),
        HYDROPONIC_PLANTER("hydroponic_planter", Block.box(1, 0, 1, 15, 13, 15), Block.box(1, 0, 1, 15, 13, 15)),
        SERVER_MONITOR_CONSOLE("server_monitor_console", Block.box(1, 0, 2, 15, 16, 14), Block.box(2, 0, 1, 14, 16, 15)),
        HAZARD_FLOOR_TILE("hazard_floor_tile", Shapes.block(), Shapes.block());

        public final String key;
        public final VoxelShape shapeNS;
        public final VoxelShape shapeEW;

        DecorKind(String key, VoxelShape shapeNS, VoxelShape shapeEW) {
            this.key = key;
            this.shapeNS = shapeNS;
            this.shapeEW = shapeEW;
        }

        public static DecorKind byKey(String k) {
            for (DecorKind dk : values()) {
                if (dk.key.equals(k)) return dk;
            }
            return HAZARD_FLOOR_TILE;
        }
    }

    public static final MapCodec<BaseDecorBlock> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.STRING.fieldOf("kind").forGetter(b -> b.kind.key),
            propertiesCodec()
    ).apply(inst, (k, p) -> new BaseDecorBlock(DecorKind.byKey(k), p)));

    private final DecorKind kind;

    public BaseDecorBlock(DecorKind kind, Properties props) {
        super(props);
        this.kind = kind;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public DecorKind getKind() {
        return kind;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        Direction dir = state.getValue(FACING);
        if (kind == DecorKind.WEAPON_WALL_MOUNT) {
            return switch (dir) {
                case NORTH -> Block.box(1, 2, 10, 15, 14, 16);
                case SOUTH -> Block.box(1, 2, 0, 15, 14, 6);
                case EAST -> Block.box(0, 2, 1, 6, 14, 15);
                case WEST -> Block.box(10, 2, 1, 16, 14, 15);
                default -> kind.shapeNS;
            };
        }
        return (dir == Direction.EAST || dir == Direction.WEST) ? kind.shapeEW : kind.shapeNS;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacent, Direction side) {
        if (kind == DecorKind.REINFORCED_GLASS_PANE && adjacent.is(this)) {
            return true;
        }
        return super.skipRendering(state, adjacent, side);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        switch (kind) {
            case BASE_SLEEPING_POD -> {
                if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                    sp.setRespawnPosition(level.dimension(), pos.above(), sp.getYRot(), true, true);
                    sp.setHealth(sp.getMaxHealth());
                    sp.getFoodData().eat(10, 1.0F);
                    sp.removeEffect(MobEffects.DARKNESS);
                    sp.removeEffect(MobEffects.POISON);
                    sp.removeEffect(MobEffects.WITHER);
                    sl.playSound(null, pos, ModSounds.HEAL_INJECT.get(), SoundSource.BLOCKS, 0.85F, 1.05F);
                    sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 22, 0.5, 0.5, 0.5, 0.04);
                    sp.displayClientMessage(Component.literal("[CÁPSULA DE ESTASE] Ponto de renascimento salvo na sua Base e sinais vitais restaurados!")
                            .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            case HOLO_MAP_TABLE -> {
                if (level.isClientSide && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
                    com.palimpsest.client.ui.PalimpsestMenuKeys.open3DMapClient();
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            case HYDROPONIC_PLANTER -> {
                if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                    long now = sl.getGameTime();
                    long readyAt = HYDROPONIC_COOLDOWN.getOrDefault(pos.immutable(), 0L);
                    if (now < readyAt) {
                        long secs = Math.max(1, (readyAt - now) / 20);
                        sp.displayClientMessage(Component.literal("[CULTIVADOR HIDROPÔNICO] Cultivo bioluminescente maturando (" + secs + "s)...")
                                .withStyle(ChatFormatting.GRAY), true);
                    } else {
                        HYDROPONIC_COOLDOWN.put(pos.immutable(), now + 900L); // 45s growth cycle
                        ItemStack harvest = sl.random.nextBoolean()
                                ? new ItemStack(ModItems.PURIFIED_ALGAE.get(), 2)
                                : new ItemStack(ModItems.EDIBLE_BIOLUM_MUSHROOM.get(), 2);
                        if (!sp.getInventory().add(harvest)) sp.drop(harvest, false);
                        sl.playSound(null, pos, ModSounds.UI_TERMINAL_CLICK.get(), SoundSource.BLOCKS, 0.7F, 1.4F);
                        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 10, 0.3, 0.2, 0.3, 0.02);
                        sp.displayClientMessage(Component.literal("[CULTIVADOR HIDROPÔNICO] Colheu 2× " + harvest.getHoverName().getString() + "!")
                                .withStyle(ChatFormatting.GREEN), true);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            case SERVER_MONITOR_CONSOLE -> {
                if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                    String phase = MegastructurePowerCycle.phaseLabel(MegastructurePowerCycle.getCurrentPhase());
                    int secs = Math.max(0, MegastructurePowerCycle.getTicksRemaining() / 20);
                    int bases = SafeZoneRegistry.getPlayerSafeZoneEntries().size();
                    boolean safe = SafeZoneRegistry.isInsideAnySafeZone(sl, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    sl.playSound(null, pos, ModSounds.UI_TERMINAL_CLICK.get(), SoundSource.BLOCKS, 0.75F, 1.1F);
                    sp.displayClientMessage(Component.literal(
                            "[MONITOR DE BASE] Rede: " + phase + " (" + secs + "s) | Perímetro: "
                                    + (safe ? "SEGURO" : "EXPOSTO") + " | Bases Ativas: " + bases)
                            .withStyle(safe ? ChatFormatting.AQUA : ChatFormatting.GOLD), true);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            case SAFE_ZONE_PYLON -> {
                if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                    var info = SafeZoneRegistry.findContainingSafeZone(sl, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2);
                    sl.playSound(null, pos, ModSounds.HOLOGRAM_HUM.get(), SoundSource.BLOCKS, 0.65F, 1.3F);
                    sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 16, 0.15, 1.2, 0.15, 0.02);
                    if (info != null) {
                        sp.displayClientMessage(Component.literal(
                                "[POSTE DEMARCADOR] Perímetro sincronizado com Zona Segura (Raio " + info.radius() + "m).")
                                .withStyle(ChatFormatting.AQUA), true);
                    } else {
                        sp.displayClientMessage(Component.literal(
                                "[POSTE DEMARCADOR] Marco visual ativo! Coloque um Gerador de Domo Seguro Portátil próximo para proteger esta área.")
                                .withStyle(ChatFormatting.GOLD), true);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            default -> {
                return InteractionResult.PASS;
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (kind == DecorKind.SAFE_ZONE_PYLON) {
            // Crisp vertical cyan territory laser column!
            for (int i = 0; i < 2; i++) {
                level.addParticle(ParticleTypes.END_ROD,
                        pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.12,
                        pos.getY() + 1.05 + random.nextDouble() * 4.5,
                        pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.12,
                        0.0, 0.03, 0.0);
            }
        } else if (kind == DecorKind.HOLO_MAP_TABLE && random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.55,
                    pos.getY() + 1.05 + random.nextDouble() * 0.55,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.55,
                    0.0, 0.02, 0.0);
        } else if (kind == DecorKind.HYDROPONIC_PLANTER && random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.GLOW,
                    pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.45,
                    pos.getY() + 0.85,
                    pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.45,
                    0.0, 0.015, 0.0);
        }
    }
}
