package com.example.rpgstats.skint;

import com.example.rpgstats.RpgStatsMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSkintRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, RpgStatsMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, RpgStatsMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, RpgStatsMod.MOD_ID);
    
    public static final RegistryObject<Block> GUIDE_SKINT = BLOCKS.register("guide_skint",
            GuideSkintBlock::new);

    public static final RegistryObject<Item> GUIDE_SKINT_ITEM = ITEMS.register("guide_skint",
            () -> new BlockItem(GUIDE_SKINT.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<GuideSkintBlockEntity>> GUIDE_SKINT_BE =
            BLOCK_ENTITIES.register("guide_skint",
                    () -> BlockEntityType.Builder.of(GuideSkintBlockEntity::new, GUIDE_SKINT.get()).build(null));
}
