package com.example.rpgstats.skint;

import net.minecraft.network.FriendlyByteBuf;

public record SkintEntry(String dimensionId, int x, int y, int z, String region, String pointName) {
    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(dimensionId);
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        buf.writeUtf(region);
        buf.writeUtf(pointName);
    }

    public static SkintEntry read(FriendlyByteBuf buf) {
        return new SkintEntry(
                buf.readUtf(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt(),
                buf.readUtf(),
                buf.readUtf()
        );
    }
}
