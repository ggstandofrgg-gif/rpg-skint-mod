package com.example.rpgstats;

import com.example.rpgstats.client.HealthHudOverlay;
import com.example.rpgstats.client.PurgeBannerOverlay;
import com.example.rpgstats.events.StatsEvents;
import com.example.rpgstats.network.ModNetwork;
import com.example.rpgstats.skint.ModSkintRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RpgStatsMod.MOD_ID)
public class RpgStatsMod {
    public static final String MOD_ID = "rpgstats";

    public RpgStatsMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModSkintRegistry.BLOCKS.register(modEventBus);
        ModSkintRegistry.ITEMS.register(modEventBus);
        ModSkintRegistry.BLOCK_ENTITIES.register(modEventBus);

        ModNetwork.register();

        modEventBus.addListener(HealthHudOverlay::registerOverlays);
        modEventBus.addListener(PurgeBannerOverlay::registerOverlays);
        MinecraftForge.EVENT_BUS.register(new StatsEvents());
    }
}
