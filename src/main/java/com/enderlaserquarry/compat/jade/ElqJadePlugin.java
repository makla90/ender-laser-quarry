package com.enderlaserquarry.compat.jade;

import com.enderlaserquarry.content.controller.QuarryControllerBlock;
import com.enderlaserquarry.content.controller.QuarryControllerBlockEntity;
import com.enderlaserquarry.content.dish.SatelliteDishBlock;
import com.enderlaserquarry.content.dish.SatelliteDishBlockEntity;
import com.enderlaserquarry.content.launchpad.LaunchPadBlock;
import com.enderlaserquarry.content.launchpad.LaunchPadBlockEntity;
import com.enderlaserquarry.content.obelisk.CrystalObeliskBlock;
import com.enderlaserquarry.content.obelisk.CrystalObeliskBlockEntity;
import com.enderlaserquarry.content.port.StructurePortBlock;
import com.enderlaserquarry.content.port.StructurePortBlockEntity;
import com.enderlaserquarry.content.radar.GroundRadarBlock;
import com.enderlaserquarry.content.radar.GroundRadarBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade support, only loaded when Jade is installed.
 */
@WailaPlugin
public class ElqJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        for (Class<?> be : new Class<?>[] {QuarryControllerBlockEntity.class, CrystalObeliskBlockEntity.class, SatelliteDishBlockEntity.class,
            LaunchPadBlockEntity.class, GroundRadarBlockEntity.class, StructurePortBlockEntity.class}) {
            registration.registerBlockDataProvider(StatusDataProvider.INSTANCE, be);
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(StatusProvider.INSTANCE, QuarryControllerBlock.class);
        registration.registerBlockComponent(StatusProvider.INSTANCE, CrystalObeliskBlock.class);
        registration.registerBlockComponent(StatusProvider.INSTANCE, SatelliteDishBlock.class);
        registration.registerBlockComponent(StatusProvider.INSTANCE, LaunchPadBlock.class);
        registration.registerBlockComponent(StatusProvider.INSTANCE, GroundRadarBlock.class);
        registration.registerBlockComponent(StatusProvider.INSTANCE, StructurePortBlock.class);
    }
}
