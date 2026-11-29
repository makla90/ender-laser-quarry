package com.enderlaserquarry.content.asteroid;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * A rare snack from cherry biome asteroids. Makes you float for a bit.
 */
public class SpaceCherryItem extends Item {
    public static final FoodProperties FOOD = new FoodProperties.Builder().nutrition(8).saturationModifier(1.6f)
        .effect(() -> new MobEffectInstance(MobEffects.LEVITATION, 200, 0), 1.0f)
        .build();

    public SpaceCherryItem(Properties properties) {
        super(properties);
    }

    public static Properties properties() {
        return new Properties().food(FOOD).rarity(Rarity.UNCOMMON);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ender_laser_quarry.space_cherry").withStyle(ChatFormatting.GRAY));
    }
}
