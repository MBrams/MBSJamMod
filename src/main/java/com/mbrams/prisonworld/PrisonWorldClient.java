package com.mbrams.prisonworld;

import com.mbrams.prisonworld.Configs.GiveItemConfig;
import com.mbrams.prisonworld.Entities.ModEntities;
import com.mbrams.prisonworld.Renders.CylinderRenderer;
import com.mbrams.prisonworld.Renders.RocketRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = PrisonWorld.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = PrisonWorld.MODID, value = Dist.CLIENT)
public class PrisonWorldClient {
    public PrisonWorldClient(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, GiveItemConfig.CONFIG_SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    private static boolean shouldApplyGrayColor(BlockPos pos) {
        Level level = getAnyAvailableLevel();

        if (level == null || pos == null) {
            return false;
        }

        WorldBorder worldBorder = level.getWorldBorder();

        return !worldBorder.isWithinBounds(pos);
    }

    private static Level getAnyAvailableLevel() {
        if (Minecraft.getInstance().level != null) {
            return Minecraft.getInstance().level;
        }

        return null;
    }

    private static int getGrayColor(net.minecraft.world.level.BlockAndTintGetter blockTint, net.minecraft.core.BlockPos pos) {
        return 0x808080;
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        PrisonWorld.LOGGER.info("HELLO FROM CLIENT SETUP");
        PrisonWorld.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SubscribeEvent
    public static void onColorHandler(RegisterColorHandlersEvent.Block event) {

        event.register(
                (state, blockTint, pos, tintIndex)
                        -> shouldApplyGrayColor(pos) ? getGrayColor(blockTint, pos) : 0x00ac24,
                Blocks.OAK_LEAVES,
                Blocks.SPRUCE_LEAVES,
                Blocks.BIRCH_LEAVES,
                Blocks.JUNGLE_LEAVES,
                Blocks.ACACIA_LEAVES,
                Blocks.DARK_OAK_LEAVES,
                Blocks.MANGROVE_LEAVES,
                Blocks.AZALEA_LEAVES,
                Blocks.FLOWERING_AZALEA_LEAVES,
                Blocks.CHERRY_LEAVES
        );

        event.register(
                (state, blockTint, pos, tintIndex)
                        -> shouldApplyGrayColor(pos) ? getGrayColor(blockTint, pos) : 0x00ac24,
                Blocks.VINE,
                Blocks.SEAGRASS,
                Blocks.TALL_SEAGRASS,
                Blocks.FERN,
                Blocks.LARGE_FERN,
                Blocks.SUGAR_CANE,
                Blocks.BAMBOO,
                Blocks.CACTUS,
                Blocks.TALL_GRASS,
                Blocks.SHORT_GRASS,
                Blocks.GRASS_BLOCK
        );
    }

    @SubscribeEvent
    private static void onRenderLevel(RenderLevelStageEvent.AfterTripwireBlocks event) {
        Minecraft minecraft = Minecraft.getInstance();

        CylinderRenderer.renderAllCylinders(
                event.getPoseStack(),
                minecraft.renderBuffers().bufferSource(),
                event.getPartialTick().getGameTimeDeltaPartialTick(false)
        );
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ROCKET.get(), RocketRenderer::new);
    }
}
