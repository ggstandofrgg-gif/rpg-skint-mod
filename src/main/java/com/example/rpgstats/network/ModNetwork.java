package com.example.rpgstats.network;

import com.example.rpgstats.RpgStatsMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(RpgStatsMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int id = 0;

    public static void register() {
        CHANNEL.messageBuilder(PurgeBannerPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PurgeBannerPacket::encode)
                .decoder(PurgeBannerPacket::decode)
                .consumerMainThread(PurgeBannerPacket::handle)
                .add();

        CHANNEL.messageBuilder(OpenSkintMenuPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenSkintMenuPacket::encode)
                .decoder(OpenSkintMenuPacket::decode)
                .consumerMainThread(OpenSkintMenuPacket::handle)
                .add();

        CHANNEL.messageBuilder(TeleportToSkintPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TeleportToSkintPacket::encode)
                .decoder(TeleportToSkintPacket::decode)
                .consumerMainThread(TeleportToSkintPacket::handle)
                .add();
    }
}
