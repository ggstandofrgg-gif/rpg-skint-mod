package com.example.rpgstats.network;

import com.example.rpgstats.client.SkintTeleportScreen;
import com.example.rpgstats.skint.SkintEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class OpenSkintMenuPacket {
    private final List<SkintEntry> entries;

    public OpenSkintMenuPacket(List<SkintEntry> entries) {
        this.entries = entries;
    }

    public static void encode(OpenSkintMenuPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entries.size());
        for (SkintEntry e : msg.entries) {
            e.write(buf);
        }
    }

    public static OpenSkintMenuPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<SkintEntry> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(SkintEntry.read(buf));
        }
        return new OpenSkintMenuPacket(list);
    }

    public static void handle(OpenSkintMenuPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        Minecraft.getInstance().setScreen(new SkintTeleportScreen(msg.entries)))
        );
        ctx.get().setPacketHandled(true);
    }
}
