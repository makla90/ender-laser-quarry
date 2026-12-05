package com.enderlaserquarry.compat.jade;

import com.enderio.enderio.foundation.state.MachineState;
import com.enderio.enderio.foundation.state.MachineStateType;
import com.enderlaserquarry.content.controller.QuarryControllerBlockEntity;
import com.enderlaserquarry.content.dish.SatelliteDishBlockEntity;
import com.enderlaserquarry.content.launchpad.FlightPhase;
import com.enderlaserquarry.content.launchpad.LaunchPadBlockEntity;
import com.enderlaserquarry.content.MultiblockFrames;
import com.enderlaserquarry.content.obelisk.CrystalObeliskBlockEntity;
import com.enderlaserquarry.content.port.PortedMultiblock;
import com.enderlaserquarry.content.port.StructurePortBlockEntity;
import com.enderlaserquarry.content.radar.GroundRadarBlockEntity;
import com.enderlaserquarry.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * The lines Jade shows for our blocks, built on the server. No Jade classes in here.
 */
public final class JadeLines {
    private static final String KEY = "jade.ender_laser_quarry.";

    private JadeLines() {
    }

    public static List<Component> of(BlockEntity be) {
        List<Component> lines = new ArrayList<>();
        if (be instanceof QuarryControllerBlockEntity controller) {
            controller(controller, lines);
        } else if (be instanceof CrystalObeliskBlockEntity obelisk) {
            obelisk(obelisk, lines);
        } else if (be instanceof SatelliteDishBlockEntity dish) {
            dish(dish, lines);
        } else if (be instanceof LaunchPadBlockEntity pad) {
            pad(pad, lines);
        } else if (be instanceof GroundRadarBlockEntity radar) {
            radar(radar, lines);
        } else if (be instanceof StructurePortBlockEntity port) {
            port(port, lines);
        }
        return lines;
    }

    private static void controller(QuarryControllerBlockEntity controller, List<Component> lines) {
        MachineState problem = worst(controller.getMachineStates());
        if (problem != null) {
            lines.add(problem.component().copy().withStyle(ChatFormatting.RED));
        }

        if (controller.isVoidMode()) {
            int queued = controller.getAsteroidQueue().size();
            if (controller.isRunning() && queued > 0) {
                lines.add(Component.translatable(KEY + "asteroids_mining", queued, number(controller.getBlocksMined())).withStyle(ChatFormatting.GREEN));
            } else {
                lines.add(Component.translatable(KEY + "asteroids_queued", queued).withStyle(ChatFormatting.GRAY));
            }
        } else {
            List<ChunkPos> queue = controller.getTargetChunks();
            ChunkPos target = controller.getTargetChunk();
            if (queue.isEmpty()) {
                lines.add(Component.translatable("gui.ender_laser_quarry.controller.pick_chunk").withStyle(ChatFormatting.GRAY));
            } else if (target == null) {
                lines.add(Component.translatable("gui.ender_laser_quarry.status.finished").withStyle(ChatFormatting.GRAY));
            } else if (controller.isRunning()) {
                int y = controller.getCursorY();
                lines.add((y == Integer.MAX_VALUE
                    ? Component.translatable("gui.ender_laser_quarry.controller.locking_on", target.x(), target.z())
                    : Component.translatable(controller.isBuildingWall() ? "gui.ender_laser_quarry.controller.walling"
                        : "gui.ender_laser_quarry.controller.mining", target.x(), target.z(), y, number(controller.getBlocksMined())))
                    .withStyle(problem == null ? ChatFormatting.GREEN : ChatFormatting.GRAY));
                int shown = Math.min(controller.getChunkIndex() + 1, queue.size());
                int speed = controller.getObelisk() != null ? controller.getObelisk().getBlocksPerTick() : 0;
                lines.add(Component.translatable("gui.ender_laser_quarry.controller.queue_line", shown, queue.size(), speed)
                    .withStyle(ChatFormatting.AQUA));
            } else {
                lines.add(Component.translatable("gui.ender_laser_quarry.controller.selected", queue.size(), number(controller.getBlocksMined()))
                    .withStyle(ChatFormatting.GRAY));
            }
        }

        CrystalObeliskBlockEntity obelisk = controller.getObelisk();
        if (obelisk != null) {
            crystal(obelisk, lines);
        }
    }

    private static void obelisk(CrystalObeliskBlockEntity obelisk, List<Component> lines) {
        MachineState problem = obelisk.getProblem();
        if (problem != null) {
            lines.add(problem.component().copy().withStyle(ChatFormatting.RED));
        } else if (obelisk.isBeaming()) {
            lines.add(Component.translatable(KEY + "beaming").withStyle(ChatFormatting.GREEN));
        }
        if (obelisk.isFormed()) {
            lines.add(Component.translatable(KEY + "dishes", obelisk.getPoweredDishes().size(), obelisk.getDishes().size(),
                obelisk.getMaxDishes()).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable(KEY + "speed", obelisk.getBlocksPerTick()).withStyle(ChatFormatting.AQUA));
        }
        crystal(obelisk, lines);
    }

    private static void crystal(CrystalObeliskBlockEntity obelisk, List<Component> lines) {
        if (!obelisk.hasCrystal()) {
            lines.add(Component.translatable(KEY + "no_crystal").withStyle(ChatFormatting.GRAY));
            return;
        }
        ItemStack crystal = obelisk.getCrystal();
        if (crystal.isDamageableItem()) {
            int left = (int) (100L * (crystal.getMaxDamage() - crystal.getDamageValue()) / Math.max(1, crystal.getMaxDamage()));
            ChatFormatting colour = obelisk.isCrystalBroken() ? ChatFormatting.RED : obelisk.isCrystalWorn() ? ChatFormatting.GOLD : ChatFormatting.GRAY;
            lines.add(Component.translatable(KEY + "crystal", crystal.getHoverName(), left).withStyle(colour));
        } else {
            lines.add(Component.translatable(KEY + "crystal_plain", crystal.getHoverName()).withStyle(ChatFormatting.GRAY));
        }
    }

    private static void dish(SatelliteDishBlockEntity dish, List<Component> lines) {
        MachineState problem = dish.getDishProblem();
        if (problem == null) {
            problem = worst(dish.getMachineStates());
        }
        if (problem != null) {
            lines.add(problem.component().copy().withStyle(ChatFormatting.RED));
        } else if (dish.isBeaming()) {
            lines.add(Component.translatable(KEY + "dish_beaming").withStyle(ChatFormatting.GREEN));
        } else if (dish.isPowered()) {
            lines.add(Component.translatable(KEY + "dish_powered").withStyle(ChatFormatting.GREEN));
        } else {
            lines.add(Component.translatable(KEY + "dish_unpowered").withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable(KEY + "speed", dish.getBlocksPerTick()).withStyle(ChatFormatting.AQUA));
        stored(dish.getPortEnergyStorage(), lines);
        lines.add(Component.translatable(KEY + "dish_usage", number(dish.getUsage())).withStyle(ChatFormatting.GRAY));
        if (dish.getObelisk() == null) {
            lines.add(Component.translatable(KEY + "dish_unlinked").withStyle(ChatFormatting.GRAY));
        }
    }

    private static void pad(LaunchPadBlockEntity pad, List<Component> lines) {
        MachineState problem = worst(pad.getMachineStates());
        if (problem != null) {
            lines.add(problem.component().copy().withStyle(ChatFormatting.RED));
        }
        if (pad.isFlying() || pad.getPhase() != FlightPhase.IDLE) {
            lines.add(Component.translatable("gui.ender_laser_quarry.launch_pad.in_flight").withStyle(ChatFormatting.GOLD));
        } else if (pad.isRelocating()) {
            lines.add(Component.translatable("gui.ender_laser_quarry.status.satellite_moving").withStyle(ChatFormatting.GOLD));
        }
        if (pad.hasSatelliteInOrbit()) {
            ItemStack satellite = pad.isVoidSatelliteUp() ? new ItemStack(ModItems.VOID_SATELLITE.get())
                : new ItemStack(ModItems.satellite(pad.getSatelliteTier()).get());
            lines.add(Component.translatable(KEY + "in_orbit", satellite.getHoverName()).withStyle(ChatFormatting.GREEN));
            if (!pad.isVoidSatelliteUp() && !pad.isScanComplete()) {
                lines.add(Component.translatable("gui.ender_laser_quarry.launch_pad.scan", pad.getScannedChunks(), pad.getScanTotal())
                    .withStyle(ChatFormatting.AQUA));
            }
        } else if (!pad.isFlying()) {
            lines.add(Component.translatable("gui.ender_laser_quarry.status.no_satellite").withStyle(ChatFormatting.GRAY));
        }
        lines.add(Component.translatable(KEY + "fuel", number(pad.getFuel())).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(KEY + "energy", pad.getEnergyPercent()).withStyle(ChatFormatting.GRAY));
    }

    private static void radar(GroundRadarBlockEntity radar, List<Component> lines) {
        if (radar.getStation() == null) {
            lines.add(Component.translatable("gui.ender_laser_quarry.status.no_launch_pad").withStyle(ChatFormatting.RED));
        } else if (!radar.isPowered()) {
            lines.add(Component.translatable("gui.ender_laser_quarry.status.radar_no_power").withStyle(ChatFormatting.RED));
        } else if (radar.isSpaceScanning()) {
            lines.add(Component.translatable(KEY + "radar_space").withStyle(ChatFormatting.GREEN));
        } else if (radar.isScanning()) {
            lines.add(Component.translatable(KEY + "radar_ground").withStyle(ChatFormatting.GREEN));
        } else {
            lines.add(Component.translatable(KEY + "radar_idle").withStyle(ChatFormatting.GRAY));
        }
    }

    private static void port(StructurePortBlockEntity port, List<Component> lines) {
        BlockEntity core = port.getLevel() == null ? null : MultiblockFrames.findCore(port.getLevel(), port.getBlockPos());
        if (core == null) {
            lines.add(Component.translatable(KEY + "port_alone").withStyle(ChatFormatting.RED));
            return;
        }
        MutableComponent name = core.getBlockState().getBlock().getName();
        boolean formed = core instanceof SatelliteDishBlockEntity dish ? dish.isFormed()
            : core instanceof LaunchPadBlockEntity pad ? pad.isFormed()
            : core instanceof CrystalObeliskBlockEntity obelisk && obelisk.isFormed();
        lines.add(Component.translatable(formed ? KEY + "port_of" : KEY + "port_of_unformed", name)
            .withStyle(formed ? ChatFormatting.GRAY : ChatFormatting.GOLD));
        // Jade's own energy bar says FE, so the client provider swaps it for this line
        if (core instanceof PortedMultiblock ported) {
            stored(ported.getPortEnergyStorage(), lines);
        }
    }

    private static void stored(@Nullable EnergyHandler energy, List<Component> lines) {
        if (energy != null && energy.getCapacityAsLong() > 0) {
            lines.add(Component.translatable(KEY + "stored", number(energy.getAmountAsLong()), number(energy.getCapacityAsLong()))
                .withStyle(ChatFormatting.GRAY));
        }
    }

    // the state the activity widget would show first, null when nothing is wrong
    private static MachineState worst(Collection<MachineState> states) {
        MachineState worst = null;
        for (MachineState state : states) {
            if (state.type() == MachineStateType.ACTIVE || state.type() == MachineStateType.IDLE) {
                continue;
            }
            if (worst == null || state.type().getPriority() > worst.type().getPriority()) {
                worst = state;
            }
        }
        return worst;
    }

    private static String number(long n) {
        return String.format(Locale.ROOT, "%,d", n);
    }
}
