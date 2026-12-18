package com.fivefold.block;

import com.fivefold.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** A climbable rope segment (tagged minecraft:climbable). Breaking one segment removes the whole rope. */
public class RopeLadderBlock extends Block {
    public static final MapCodec<RopeLadderBlock> CODEC = createCodec(RopeLadderBlock::new);
    private static final VoxelShape SHAPE = VoxelShapes.cuboid(0.1875, 0.0, 0.1875, 0.8125, 1.0, 0.8125);

    public RopeLadderBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public BlockState onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player) {
        if (!world.isClient) {
            for (int dir : new int[] {1, -1}) {
                for (int i = 1; i < 512; i++) {
                    BlockPos p = pos.up(dir * i);
                    if (!world.getBlockState(p).isOf(this)) break;
                    world.removeBlock(p, false);
                }
            }
            if (!player.isCreative()) {
                Block.dropStack(world, pos, new ItemStack(ModItems.ROPE_LADDER));
            }
        }
        return super.onBreak(world, pos, state, player);
    }
}
