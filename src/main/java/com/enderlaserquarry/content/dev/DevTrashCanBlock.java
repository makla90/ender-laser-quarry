package com.enderlaserquarry.content.dev;

import com.enderlaserquarry.content.TooltipBlockItem;
import com.enderlaserquarry.content.Tooltips;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.VoidingResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.function.Consumer;

/**
 * Creative-only void for testing (the /elq demo puts one at the quarry output): eats items and fluids, no block entity.
 */
public class DevTrashCanBlock extends Block implements TooltipBlockItem.HasTooltip {
    public static final ResourceHandler<ItemResource> ITEM_VOID = new VoidingResourceHandler<>(ItemResource.EMPTY);
    public static final ResourceHandler<FluidResource> FLUID_VOID = new VoidingResourceHandler<>(FluidResource.EMPTY);

    public DevTrashCanBlock(Properties properties) {
        super(properties);
    }

    // capabilities without a BE need invalidating by hand, neighbours cache them
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this)) {
            level.invalidateCapabilities(pos);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        level.invalidateCapabilities(pos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new HopperMenu(id, inventory, new VoidContainer()), getName()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendTooltip(ItemStack stack, Item.TooltipContext context, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Tooltips.line("dev_trash_can"));
    }

    private static class VoidContainer extends SimpleContainer {
        VoidContainer() {
            super(5);
        }

        @Override
        public void setItem(int index, ItemStack stack) {
        }
    }
}
