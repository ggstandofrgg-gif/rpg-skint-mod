package com.example.rpgstats.skint;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GuideSkintBlockEntity extends BlockEntity {
    private String regionName = "Заброшенная долина";
    private String pointName = "Подземная церковь";
    private int purgeTicksRemaining = 0;

    public GuideSkintBlockEntity(BlockPos pos, BlockState state) {
        super(ModSkintRegistry.GUIDE_SKINT_BE.get(), pos, state);
    }

    public void startPurging(ServerPlayer player) {
        this.purgeTicksRemaining = 60;
        setChanged();
    }

    public String getRegionName() {
        return regionName;
    }

    public String getPointName() {
        return pointName;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GuideSkintBlockEntity be) {
        if (level.isClientSide) return;
        if (be.purgeTicksRemaining > 0 && level instanceof ServerLevel serverLevel) {
            be.purgeTicksRemaining--;
            double angle = (60 - be.purgeTicksRemaining) * 0.35;
            double px = pos.getX() + 0.5 + Math.cos(angle) * 0.9;
            double pz = pos.getZ() + 0.5 + Math.sin(angle) * 0.9;
            serverLevel.sendParticles(ParticleTypes.FIREWORK, px, pos.getY() + 0.6, pz, 2, 0.02, 0.08, 0.02, 0.01);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("regionName", regionName);
        tag.putString("pointName", pointName);
        tag.putInt("purgeTicksRemaining", purgeTicksRemaining);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("regionName")) regionName = tag.getString("regionName");
        if (tag.contains("pointName")) pointName = tag.getString("pointName");
        purgeTicksRemaining = tag.getInt("purgeTicksRemaining");
    }
}
