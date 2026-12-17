package com.example.mordor;

import com.example.mordor.worldgen.MordorRegion;
import com.example.mordor.worldgen.MordorSurfaceRules;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;

@Mod(MordorMod.MOD_ID)
public class MordorMod {
    public static final String MOD_ID = "mordor";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MordorMod(IEventBus modEventBus) {
        LOGGER.info("Initializing {} mod for NeoForge 1.21.1", MOD_ID);
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Regions.register(new MordorRegion(
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "overworld_region"),
                    6
            ));
            SurfaceRuleManager.addSurfaceRules(
                    SurfaceRuleManager.RuleCategory.OVERWORLD,
                    MOD_ID,
                    MordorSurfaceRules.makeRules()
            );
        });
    }
}
