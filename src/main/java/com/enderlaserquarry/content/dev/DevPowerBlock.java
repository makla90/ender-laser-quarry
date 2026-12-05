package com.enderlaserquarry.content.dev;

import com.enderlaserquarry.content.TooltipBlockItem;
import com.enderlaserquarry.content.Tooltips;
import com.enderlaserquarry.content.Transfers;
import com.enderlaserquarry.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Creative-only endless power for testing (Ender IO 9 has no creative power block yet): pushes into every neighbour each tick.
 */
public class DevPowerBlock extends Block implements EntityBlock, TooltipBlockItem.HasTooltip {
    public static final int PUSH_PER_TICK = 10_000_000;

    public DevPowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide() || blockEntityType != ModBlockEntities.DEV_POWER.get() ? null : (l, pos, s, be) -> push(l, pos);
    }

    private static void push(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(side), side.getOpposite());
            if (target != null) {
                Transfers.insert(target, PUSH_PER_TICK, false);
            }
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Tooltips.line("dev_power"));
    }

    public static class Entity extends BlockEntity {
        public Entity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.DEV_POWER.get(), pos, state);
        }
    }
}
