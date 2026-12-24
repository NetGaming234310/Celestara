package com.celestara.deadworld;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class PlanetBlocks {
    public static final Block CELESTARA_STONE = registerBlock("celestara_stone",
            new Block(AbstractBlock.Settings.copy(Blocks.TUFF).strength(2.4f, 6.0f)));
    public static final Block CELESTARA_DUST = registerBlock("celestara_dust",
            new Block(AbstractBlock.Settings.copy(Blocks.GRAVEL).strength(0.6f, 1.2f)));
    public static final Block FRACTURED_CELESTARA_STONE = registerBlock("fractured_celestara_stone",
            new Block(AbstractBlock.Settings.copy(Blocks.DEEPSLATE).strength(3.2f, 8.0f)));

    private PlanetBlocks() {}
    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of("celestara", name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }
    public static void register() {}
}
