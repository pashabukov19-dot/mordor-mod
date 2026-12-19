package com.example.mordor.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

public final class MordorSurfaceRules {
    private MordorSurfaceRules() {
    }

    private static SurfaceRules.RuleSource state(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }

    public static SurfaceRules.RuleSource makeRules() {
        SurfaceRules.RuleSource blackConcretePowder = state(Blocks.BLACK_CONCRETE_POWDER);
        SurfaceRules.RuleSource blackstone = state(Blocks.BLACKSTONE);
        SurfaceRules.RuleSource coarseDirt = state(Blocks.COARSE_DIRT);
        SurfaceRules.RuleSource rootedDirt = state(Blocks.ROOTED_DIRT);
        SurfaceRules.RuleSource mud = state(Blocks.MUD);
        SurfaceRules.RuleSource deepslate = state(Blocks.DEEPSLATE);

        // Вложенные условия вместо SurfaceRules.allOf(...)
        SurfaceRules.RuleSource dryBlackDesertFloor = SurfaceRules.ifTrue(
                SurfaceRules.ON_FLOOR,
                SurfaceRules.ifTrue(
                        SurfaceRules.not(SurfaceRules.waterBlockCheck(0, 0)),
                        SurfaceRules.ifTrue(
                                SurfaceRules.waterBlockCheck(1, 0),
                                SurfaceRules.ifTrue(
                                        SurfaceRules.stoneDepthCheck(0, false, 0, CaveSurface.FLOOR),
                                        blackConcretePowder
                                )
                        )
                )
        );

        SurfaceRules.RuleSource blackDesertRules = SurfaceRules.sequence(
                // 1. Строго сухая поверхность чёрной пустыни -> чёрный песок (бетонный порошок)
                dryBlackDesertFloor,
                // 2. Под водой / у кромки воды -> чернит на дне, грязь ниже
                SurfaceRules.ifTrue(
                        SurfaceRules.waterBlockCheck(0, 0),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, blackstone),
                                mud
                        )
                ),
                // 3. Подповерхностный слой на суше -> каменистая земля и чернит
                SurfaceRules.ifTrue(
                        SurfaceRules.UNDER_FLOOR,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(
                                        SurfaceRules.stoneDepthCheck(0, true, 4, CaveSurface.FLOOR),
                                        coarseDirt
                                ),
                                blackstone
                        )
                )
        );

        SurfaceRules.RuleSource scorchedWoodlandsRules = SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.ON_FLOOR,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(0, 0), mud),
                                rootedDirt
                        )
                ),
                SurfaceRules.ifTrue(
                        SurfaceRules.UNDER_FLOOR,
                        coarseDirt
                )
        );

        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.abovePreliminarySurface(),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(
                                        SurfaceRules.isBiome(MordorBiomes.BLACK_DESERT),
                                        blackDesertRules
                                ),
                                SurfaceRules.ifTrue(
                                        SurfaceRules.isBiome(MordorBiomes.SCORCHED_WOODLANDS),
                                        scorchedWoodlandsRules
                                )
                        )
                ),
                SurfaceRules.ifTrue(
                        SurfaceRules.verticalGradient(
                                "deepslate",
                                VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(8)
                        ),
                        deepslate
                )
        );
    }
}
