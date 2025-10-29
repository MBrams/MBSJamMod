package com.mbrams.prisonworld.Datagen;

import com.mbrams.prisonworld.Items.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(@NotNull BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        itemModels.createFlatItemModel(ModItems.KNIFE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.createFlatItemModel(ModItems.LOREPAPER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.createFlatItemModel(ModItems.THEYEYE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.createFlatItemModel(ModItems.THEYHEART.get(), ModelTemplates.FLAT_ITEM);
        itemModels.createFlatItemModel(ModItems.HEART.get(), ModelTemplates.FLAT_ITEM);
        itemModels.createFlatItemModel(ModItems.ESSENCE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.createFlatItemModel(ModItems.ROCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.createFlatItemModel(ModItems.BAZOOKA.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.createFlatItemModel(ModItems.THEYPISTOL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.createFlatItemModel(ModItems.THEYGLASSES.get(), ModelTemplates.FLAT_ITEM);


        super.registerModels(blockModels, itemModels);
    }
}
