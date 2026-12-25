package com.example.rpgstats.network;

import com.example.rpgstats.RpgStatsMod;
import com.example.rpgstats.skint.SkintEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class TeleportToSkintPacket {
    private final boolean dreamDimension;
    private final String dimensionId;
    private final int x;
    private final int y;
    private final int z;

    private TeleportToSkintPacket(boolean dreamDimension, String dimensionId, int x, int y, int z) {
        this.dreamDimension = dreamDimension;
        this.dimensionId = dimensionId;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static TeleportToSkintPacket toSkint(SkintEntry entry) {
        return new TeleportToSkintPacket(false, entry.dimensionId(), entry.x(), entry.y(), entry.z());
    }

    public static TeleportToSkintPacket toDreamDimension() {
        return new TeleportToSkintPacket(true, RpgStatsMod.MOD_ID + ":dream_dimension", 0, 80, 0);
    }

    public static void encode(TeleportToSkintPacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.dreamDimension);
        buf.writeUtf(msg.dimensionId);
        buf.writeInt(msg.x);
        buf.writeInt(msg.y);
        buf.writeInt(msg.z);
    }

    public static TeleportToSkintPacket decode(FriendlyByteBuf buf) {
        return new TeleportToSkintPacket(
                buf.readBoolean(),
                buf.readUtf(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt()
        );
    }

    public static void handle(TeleportToSkintPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            ResourceKey<Level> targetKey = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(msg.dimensionId));
            ServerLevel targetLevel = player.server.getLevel(targetKey);
            if (targetLevel == null) return;

            player.teleportTo(targetLevel, msg.x + 0.5, msg.y + 1.1, msg.z + 0.5, player.getYRot(), player.getXRot());
        });
        ctx.get().setPacketHandled(true);
    }
}
