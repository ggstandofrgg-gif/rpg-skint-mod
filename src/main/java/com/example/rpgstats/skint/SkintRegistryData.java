package com.example.rpgstats.skint;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

public class SkintRegistryData extends SavedData {
    private static final String DATA_NAME = "rpgstats_skints";
    private final Map<String, SkintEntry> entries = new LinkedHashMap<>();

    public static SkintRegistryData get(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                SkintRegistryData::load,
                SkintRegistryData::new,
                DATA_NAME
        );
    }

    public static SkintRegistryData load(CompoundTag tag) {
        SkintRegistryData data = new SkintRegistryData();
        ListTag list = tag.getList("entries", Tag.TAG_COMPOUND);
        for (Tag t : list) {
            CompoundTag c = (CompoundTag) t;
            SkintEntry entry = new SkintEntry(
                    c.getString("dim"),
                    c.getInt("x"),
                    c.getInt("y"),
                    c.getInt("z"),
                    c.getString("region"),
                    c.getString("point")
            );
            data.entries.put(key(entry.dimensionId(), entry.x(), entry.y(), entry.z()), entry);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (SkintEntry entry : entries.values()) {
            CompoundTag c = new CompoundTag();
            c.putString("dim", entry.dimensionId());
            c.putInt("x", entry.x());
            c.putInt("y", entry.y());
            c.putInt("z", entry.z());
            c.putString("region", entry.region());
            c.putString("point", entry.pointName());
            list.add(c);
        }
        tag.put("entries", list);
        return tag;
    }

    private static String key(String dim, int x, int y, int z) {
        return dim + ":" + x + ":" + y + ":" + z;
    }

    public void register(String dimensionId, BlockPos pos, String region, String pointName) {
        SkintEntry entry = new SkintEntry(dimensionId, pos.getX(), pos.getY(), pos.getZ(), region, pointName);
        entries.put(key(dimensionId, pos.getX(), pos.getY(), pos.getZ()), entry);
        setDirty();
    }

    public List<SkintEntry> getAllEntries() {
        return new ArrayList<>(entries.values());
    }
}
