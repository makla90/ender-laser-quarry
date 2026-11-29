package com.enderlaserquarry.compat.jade;

import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;

/**
 * Client side: shows the lines StatusDataProvider sent.
 */
public enum StatusProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("ender_laser_quarry", "status");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        // Jade's energy bar says FE: our lines carry the energy in µI instead
        tooltip.remove(JadeIds.UNIVERSAL_ENERGY_STORAGE);
        StatusDataProvider.INSTANCE.decodeFromData(accessor).ifPresent(lines -> lines.forEach(tooltip::add));
    }

    // after Jade's own storage providers (energy is 1000), so its energy bar is there to remove
    @Override
    public int getDefaultPriority() {
        return 5000;
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
