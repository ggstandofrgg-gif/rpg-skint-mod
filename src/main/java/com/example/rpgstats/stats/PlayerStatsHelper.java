package com.example.rpgstats.stats;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class PlayerStatsHelper {
    private static final UUID HEALTH_MOD_UUID = UUID.fromString("7d5b4a70-3b5c-4c36-9f6b-111111111111");

    public static double getVitality(CompoundTag data) {
        return data.contains("vitality") ? data.getDouble("vitality") : 10.0;
    }

    public static void applyHealthAttribute(Player player, double vitality) {
        var attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;

        attr.removeModifier(HEALTH_MOD_UUID);
        double targetMaxHealth = 20.0 + (vitality - 10.0) * 20.0;
        double delta = targetMaxHealth - attr.getBaseValue();

        attr.addPermanentModifier(new AttributeModifier(
                HEALTH_MOD_UUID,
                "rpg_vitality_health",
                delta,
                AttributeModifier.Operation.ADDITION
        ));

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }
}
