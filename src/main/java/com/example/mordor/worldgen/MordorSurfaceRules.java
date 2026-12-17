package com.example.mordor.worldgen;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

/**
 * Правила поверхности для биомов Мордора:
 * - mordor:black_desert: чёрный сухой бетон сверху, под ним прочная опора
 *   (каменистая земля, грязь и чернит под водой), чтобы бетон не осыпался в пустоту.
 * - mordor:scorched_woodlands: тёмная земля и редколесье без терракоты.
 */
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

        // Поверхность и подложка чёрной пустыни
        SurfaceRules.RuleSource blackDesertSurface = SurfaceRules.sequence(
                // Под водой или в сырых низинах — чернит и грязь
                SurfaceRules.ifTrue(
                        SurfaceRules.waterBlockCheck(-1, 0),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, blackstone),
                                mud
                        )
                ),
                // На суше: верхний слой — чёрный сухой бетон, под ним — каменистая земля/чернит
                SurfaceRules.ifTrue(
                        SurfaceRules.ON_FLOOR,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, 0, net.minecraft.world.level.levelgen.placement.CaveSurface.FLOOR), blackConcretePowder),
                                coarseDirt
                        )
                ),
                SurfaceRules.ifTrue(
                        SurfaceRules.UNDER_FLOOR,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, true, 4, net.minecraft.world.level.levelgen.placement.CaveSurface.FLOOR), coarseDirt),
                                blackstone
                        )
                )
        );

        // Буферное редколесье без терракоты
        SurfaceRules.RuleSource scorchedWoodlandsSurface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.ON_FLOOR,
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), mud),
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
                // Ниже уровня глубинного сланца — прочный фундамент без пустот
                SurfaceRules.ifTrue(
                        SurfaceRules.verticalGradient("deepslate", VerticalAnchor.absolute(0), VerticalAnchor.absolute(8)),
                        deepslate
                )
        );
    }
}
