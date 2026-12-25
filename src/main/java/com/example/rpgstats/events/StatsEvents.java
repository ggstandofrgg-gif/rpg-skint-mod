package com.example.rpgstats.events;

import com.example.rpgstats.stats.PlayerStatsHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class StatsEvents {
    private static final String TAG_KEY = "RpgStats";

    private static CompoundTag getOrCreateStats(Player player) {
        CompoundTag persistent = player.getPersistentData()
                .getCompound(Player.PERSISTED_NBT_TAG);
        if (!persistent.contains(TAG_KEY)) {
            CompoundTag stats = new CompoundTag();
            stats.putDouble("vitality", 10.0);
            persistent.put(TAG_KEY, stats);
            player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persistent);
        }
        return persistent.getCompound(TAG_KEY);
    }

    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        CompoundTag stats = getOrCreateStats(player);
        PlayerStatsHelper.applyHealthAttribute(player, PlayerStatsHelper.getVitality(stats));
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldStats = event.getOriginal().getPersistentData()
                .getCompound(Player.PERSISTED_NBT_TAG).getCompound(TAG_KEY);
        CompoundTag newPersistent = event.getEntity().getPersistentData()
                .getCompound(Player.PERSISTED_NBT_TAG);
        newPersistent.put(TAG_KEY, oldStats.copy());
        event.getEntity().getPersistentData().put(Player.PERSISTED_NBT_TAG, newPersistent);

        PlayerStatsHelper.applyHealthAttribute(
                event.getEntity(),
                PlayerStatsHelper.getVitality(oldStats)
        );
    }
}
