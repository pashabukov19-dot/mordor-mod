package com.example.mordor.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

public final class MordorSurfaceRules {
    private MordorSurfaceRules() {
    }

    private static SurfaceRules.RuleSource blockState(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }

    public static SurfaceRules.RuleSource makeRules() {
        SurfaceRules.RuleSource blackConcretePowder = blockState(Blocks.BLACK_CONCRETE_POWDER);
        SurfaceRules.RuleSource blackstone = blockState(Blocks.BLACKSTONE);
        SurfaceRules.RuleSource coarseDirt = blockState(Blocks.COARSE_DIRT);
        SurfaceRules.RuleSource rootedDirt = blockState(Blocks.ROOTED_DIRT);
        SurfaceRules.RuleSource mud = blockState(Blocks.MUD);
        SurfaceRules.RuleSource deepslate = blockState(Blocks.DEEPSLATE);

        // Чёрная пустыня: на суше (не под водой) верхний слой пола — чёрный сухой бетон,
        // под ним — каменистая земля и чернит; под водой — чернит и грязь без сыпучего бетона.
        SurfaceRules.RuleSource blackDesertSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.waterBlockCheck(0, 0),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, blackstone),
                                mud
                        )
                ),
                SurfaceRules.ifTrue(
                        SurfaceRules.ON_FLOOR,
                        blackConcretePowder
                ),
                SurfaceRules.ifTrue(
                        SurfaceRules.UNDER_FLOOR,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(
                                        SurfaceRules.stoneDepthCheck(4, true, CaveSurface.FLOOR),
                                        coarseDirt
                                ),
                                blackstone
                        )
                )
        );

        // Буферное редколесье без терракоты
        SurfaceRules.RuleSource scorchedWoodlandsSurface = SurfaceRules.sequence(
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
                                        blackDesertSurface
                                ),
                                SurfaceRules.ifTrue(
                                        SurfaceRules.isBiome(MordorBiomes.SCORCHED_WOODLANDS),
                                        scorchedWoodlandsSurface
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
