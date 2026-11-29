package com.enderlaserquarry.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

import java.util.List;

/**
 * Server side: builds the status lines (JadeLines) and sends them along.
 */
public enum StatusDataProvider implements StreamServerDataProvider<BlockAccessor, List<Component>> {
    INSTANCE;

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Component>> CODEC =
        ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list());

    // after Jade's energy provider (1000): its FE bar data is dropped, our lines carry the energy in µI
    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        StreamServerDataProvider.super.appendServerData(data, accessor);
        data.remove("JadeEnergyStorage");
    }

    @Override
    public int getDefaultPriority() {
        return 5000;
    }

    @Override
    public List<Component> streamData(BlockAccessor accessor) {
        return JadeLines.of(accessor.getBlockEntity());
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, List<Component>> streamCodec() {
        return CODEC;
    }

    @Override
    public ResourceLocation getUid() {
        return StatusProvider.UID;
    }
}
