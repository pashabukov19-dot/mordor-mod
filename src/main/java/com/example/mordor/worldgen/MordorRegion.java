package com.example.mordor.worldgen;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

/**
 * Заготовка региона TerraBlender для биомов Мордора.
 * Параметры климата подобраны так, чтобы тяготеть к более спокойным/сухим зонам,
 * но сам профиль высот на AMPLIFIED дополнительно сгладим отдельным шагом.
 */
public class MordorRegion extends Region {
    public MordorRegion(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(
            Registry<Biome> registry,
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper
    ) {
        // Буферное редколесье вокруг чёрной пустыни
        this.addModifiedVanillaOverworldBiomes(mapper, builder -> {
            builder.replaceBiome(
                    net.minecraft.world.level.biome.Biomes.BADLANDS,
                    MordorBiomes.SCORCHED_WOODLANDS
            );
            builder.replaceBiome(
                    net.minecraft.world.level.biome.Biomes.DESERT,
                    MordorBiomes.BLACK_DESERT
            );
        });
    }
}
