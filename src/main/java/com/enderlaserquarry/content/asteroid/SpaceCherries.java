package com.enderlaserquarry.content.asteroid;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

/**
 * The rare extra Space Cherry roll on asteroids from cherry biomes. Doesn't touch the measured rock.
 */
public final class SpaceCherries {
    public static final TagKey<Biome> BIOMES = TagKey.create(Registries.BIOME,
        ResourceLocation.fromNamespaceAndPath("ender_laser_quarry", "space_cherry_biomes"));

    private SpaceCherries() {
    }

    public static boolean grows(MinecraftServer server, ResourceLocation biome) {
        return server.registryAccess().registryOrThrow(Registries.BIOME).getHolder(ResourceKey.create(Registries.BIOME, biome))
            .map(holder -> holder.is(BIOMES)).orElse(false);
    }

    // blocks until the next cherry (geometric), so a tick costs one random call per cherry, not one per block
    public static long nextGap(RandomSource random, int oneIn) {
        if (oneIn <= 1) {
            return 1;
        }
        double u = 1.0 - random.nextDouble();
        return Math.max(1, (long) Math.ceil(Math.log(u) / Math.log1p(-1.0 / oneIn)));
    }
}
