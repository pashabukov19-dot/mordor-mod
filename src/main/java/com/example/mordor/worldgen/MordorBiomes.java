package com.example.mordor.worldgen;

import com.example.mordor.MordorMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

public final class MordorBiomes {
    public static final ResourceKey<Biome> BLACK_DESERT = key("black_desert");
    public static final ResourceKey<Biome> SCORCHED_WOODLANDS = key("scorched_woodlands");

    private MordorBiomes() {
    }

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(MordorMod.MOD_ID, name));
    }
}
