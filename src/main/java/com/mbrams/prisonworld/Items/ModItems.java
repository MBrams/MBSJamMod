package com.mbrams.prisonworld.Items;

import com.mbrams.prisonworld.Blocks.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.mbrams.prisonworld.PrisonWorld.MODID;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Knife> KNIFE = ITEMS.registerItem("knife",
            Knife::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<LorePaper> LOREPAPER = ITEMS.registerItem("lorepaper",
            LorePaper::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<TheyEye> THEYEYE = ITEMS.registerItem("theyeye",
            TheyEye::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<TheyHeart> THEYHEART = ITEMS.registerItem("theyheart",
            TheyHeart::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> HEART = ITEMS.registerItem("heart",
            Item::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> ESSENCE = ITEMS.registerItem("essence",
            Essence::new, new Item.Properties());
    public static final DeferredItem<Item> THEYPISTOL = ITEMS.registerItem("theypistol",
            TheyPistol::new, new Item.Properties());
    public static final DeferredItem<Item> BAZOOKA = ITEMS.registerItem("bazooka",
            Bazooka::new, new Item.Properties().durability(256).stacksTo(1));
    public static final DeferredItem<Item> ROCKET = ITEMS.registerItem("rocket",
            Item::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> THEYGLASSES = ITEMS.registerItem("they_glasses",
            TheyGlasses::new, new Item.Properties().stacksTo(1));


    public static final DeferredItem<BlockItem> STATION_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.STATION_BLOCK.getDelegate());

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BARRIER_TAB = CREATIVE_MODE_TABS.register("barrier_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.barrier"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> THEYEYE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(KNIFE.get());
                output.accept(LOREPAPER.get());
                output.accept(THEYEYE.get());
                output.accept(THEYHEART.get());
                output.accept(HEART.get());
                output.accept(ESSENCE.get());
                output.accept(THEYPISTOL.get());
                output.accept(BAZOOKA.get());
                output.accept(ROCKET.get());
                output.accept(THEYGLASSES.get());

                output.accept(ModItems.STATION_BLOCK_ITEM.get());
            }).build());
}