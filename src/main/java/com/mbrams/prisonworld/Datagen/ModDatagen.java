package com.mbrams.prisonworld.Datagen;

import com.mbrams.prisonworld.PrisonWorld;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = PrisonWorld.MODID)
public class ModDatagen {
    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        DataGenerator dataGenerator = event.getGenerator();
        PackOutput packOutput = dataGenerator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        dataGenerator.addProvider(true, new ModModelProvider(packOutput));
        dataGenerator.addProvider(true, new ModRecipeProvider.Runner(packOutput, (lookupProvider)));
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Server event) {
        DataGenerator dataGenerator = event.getGenerator();
        PackOutput packOutput = dataGenerator.getPackOutput();

        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        dataGenerator.addProvider(true, new ModModelProvider(packOutput));
        dataGenerator.addProvider(true, new ModRecipeProvider.Runner(packOutput, (lookupProvider)));
    }
}
