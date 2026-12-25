package com.example.rpgstats.network;

import com.example.rpgstats.client.PurgeBannerOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PurgeBannerPacket {
    private final String text;
    private final int durationMs;

    public PurgeBannerPacket(String text, int durationMs) {
        this.text = text;
        this.durationMs = durationMs;
    }

    public static void encode(PurgeBannerPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.text);
        buf.writeInt(msg.durationMs);
    }

    public static PurgeBannerPacket decode(FriendlyByteBuf buf) {
        return new PurgeBannerPacket(buf.readUtf(), buf.readInt());
    }

    public static void handle(PurgeBannerPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        PurgeBannerOverlay.triggerBanner(msg.text, msg.durationMs))
        );
        ctx.get().setPacketHandled(true);
    }
}
