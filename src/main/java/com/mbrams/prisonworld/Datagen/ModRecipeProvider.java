package com.mbrams.prisonworld.Datagen;

import com.mbrams.prisonworld.Items.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    protected ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> provider) {
            super(packOutput, provider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
            return new ModRecipeProvider(provider, recipeOutput);
        }

        @Override
        public String getName() {
            return "My Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        shapeless(RecipeCategory.MISC, ModItems.THEYEYE.get(), 1)
                .requires(Items.NETHER_STAR)
                .requires(Items.ENDER_EYE)
                .unlockedBy("has_nether_star", has(Items.NETHER_STAR)).save(output);

        shapeless(RecipeCategory.MISC, ModItems.THEYHEART.get(), 1)
                .requires(ModItems.HEART)
                .requires(ModItems.ESSENCE)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_heart", has(ModItems.HEART)).save(output);

        shapeless(RecipeCategory.MISC, ModItems.HEART.get(), 1)
                .requires(Items.ROTTEN_FLESH)
                .requires(Items.SPIDER_EYE)
                .unlockedBy("has_flesh", has(Items.ROTTEN_FLESH)).save(output);

        shapeless(RecipeCategory.TOOLS, ModItems.THEYPISTOL.get(), 1)
                .requires(ModItems.THEYEYE)
                .requires(Items.ANCIENT_DEBRIS)
                .requires(Items.ANCIENT_DEBRIS)
                .requires(Items.ANCIENT_DEBRIS)
                .unlockedBy("has_eye", has(ModItems.THEYEYE)).save(output);

        shapeless(RecipeCategory.TRANSPORTATION, ModItems.STATION_BLOCK_ITEM.get(), 1)
                .requires(Items.ANCIENT_DEBRIS, 1)
                .requires(Items.IRON_INGOT)
                .requires(Items.IRON_INGOT)
                .requires(Items.IRON_INGOT)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_ancient_debris", has(Items.ANCIENT_DEBRIS)).save(output);

        shapeless(RecipeCategory.TOOLS, ModItems.ROCKET.get(), 1)
                .requires(Items.GUNPOWDER)
                .requires(Items.IRON_INGOT)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER)).save(output);

        shapeless(RecipeCategory.TOOLS, ModItems.BAZOOKA.get(), 1)
                .requires(ModItems.ESSENCE)
                .requires(Items.ANCIENT_DEBRIS)
                .requires(Items.IRON_BLOCK)
                .requires(Items.IRON_BLOCK)
                .unlockedBy("has_essence", has(ModItems.ESSENCE)).save(output);

        shapeless(RecipeCategory.TOOLS, ModItems.THEYGLASSES.get(), 1)
                .requires(ModItems.ESSENCE)
                .requires(Items.IRON_INGOT)
                .requires(ModItems.ESSENCE)
                .unlockedBy("has_essence", has(ModItems.ESSENCE)).save(output);
    }
}
