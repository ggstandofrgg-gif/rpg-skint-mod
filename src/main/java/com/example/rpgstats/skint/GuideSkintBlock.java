package com.example.rpgstats.skint;

import com.example.rpgstats.network.ModNetwork;
import com.example.rpgstats.network.OpenSkintMenuPacket;
import com.example.rpgstats.network.PurgeBannerPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GuideSkintBlock extends BaseEntityBlock {
    public static final BooleanProperty CLEANED = BooleanProperty.create("cleaned");

    public GuideSkintBlock() {
        super(Properties.of()
                .strength(3.5f, 1200.0f)
                .lightLevel(state -> state.getValue(CLEANED) ? 14 : 6)
                .requiresCorrectToolForDrops());
        registerDefaultState(stateDefinition.any().setValue(CLEANED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CLEANED);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GuideSkintBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModSkintRegistry.GUIDE_SKINT_BE.get(), GuideSkintBlockEntity::tick);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            SkintRegistryData.get(serverLevel).register(
                    serverLevel.dimension().location().toString(),
                    pos,
                    "Заброшенная долина",
                    "Скинт " + pos.getX() + " " + pos.getZ()
            );
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.CONSUME;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof GuideSkintBlockEntity skintBE)) {
            return InteractionResult.PASS;
        }

        if (!state.getValue(CLEANED)) {
            skintBE.startPurging(serverPlayer);
            serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2f, 1.1f);
            serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 45, 0.6, 0.8, 0.6, 0.05);

            level.setBlock(pos, state.setValue(CLEANED, true), Block.UPDATE_ALL);
            SkintRegistryData.get(serverLevel).register(
                    serverLevel.dimension().location().toString(),
                    pos,
                    skintBE.getRegionName(),
                    skintBE.getPointName()
            );

            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                    new PurgeBannerPacket("ПУТЕВОДНЫЙ СКИНТ ОЧИЩЕН", 3500));
            serverPlayer.sendSystemMessage(Component.literal("[Skint]: Да у меня талант к очищению!"));
            return InteractionResult.CONSUME;
        }

        List<SkintEntry> entries = SkintRegistryData.get(serverLevel).getAllEntries();
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> serverPlayer),
                new OpenSkintMenuPacket(entries));
        return InteractionResult.CONSUME;
    }
}
