package com.mbrams.prisonworld;

import com.mbrams.prisonworld.Blocks.ModBlocks;
import com.mbrams.prisonworld.Entities.ModEntities;
import com.mbrams.prisonworld.Handlers.CameraReverseHandler;
import com.mbrams.prisonworld.Handlers.CameraShakeHandler;
import com.mbrams.prisonworld.Items.ModItems;
import com.mbrams.prisonworld.Renders.CylinderRenderer;
import com.mbrams.prisonworld.Sounds.ModSounds;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import java.util.Objects;
import java.util.Random;

@Mod(PrisonWorld.MODID)
public class PrisonWorld {
    public static final String MODID = "prisonworld";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static Double currentBorder = 20d;

    public static final KeyMapping Z = new KeyMapping(
            "key.relocate.desc",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            "key.worldbarrier.category"
    );
    public static final KeyMapping X = new KeyMapping(
            "key.up.desc",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            "key.worldbarrier.category"
    );

    public PrisonWorld(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerKeyBindings);

        NeoForge.EVENT_BUS.register(this);

        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModItems.CREATIVE_MODE_TABS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    public static void reBoardWorldBoarder(MinecraftServer server) {
        for (Player player : Objects.requireNonNull(server).getPlayerList().getPlayers()) {
            ServerLevel level = server.getLevel(Level.OVERWORLD);

            currentBorder = Math.max(1, player.getHealth() * 2d);
            Objects.requireNonNull(server.getLevel(Level.OVERWORLD)).getWorldBorder().setSize(currentBorder);

            forceChunkColorUpdate(level, player.blockPosition(), 100);
        }
    }

    public static void forceChunkColorUpdate(ServerLevel level, BlockPos centerPos, int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                ChunkPos chunkPos = new ChunkPos(
                        SectionPos.blockToSectionCoord(centerPos.getX() + x),
                        SectionPos.blockToSectionCoord(centerPos.getZ() + z)
                );

                level.getChunkSource().updateChunkForced(chunkPos, true);

                LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
                for (ServerPlayer player : level.getPlayers(player ->
                        player.chunkPosition().equals(chunkPos))) {
                    player.connection.send(new ClientboundLevelChunkWithLightPacket(
                            chunk, level.getChunkSource().getLightEngine(), null, null
                    ));
                }
            }
        }
    }

    private void registerKeyBindings(RegisterKeyMappingsEvent event) {
        event.register(Z);
        event.register(X);
    }

    private static void createEllipseAroundPlayer(Player player) {
        Vec3 playerPos = player.position();
        Vec3 modifyPlayerPos = new Vec3(playerPos.x, 0, playerPos.z);

        float radius = 10f;
        float height = 600.0f;
        int color = 0x00DD00;

        CylinderRenderer.createCylinderForPlayer(
                player.getUUID(),
                modifyPlayerPos,
                radius,
                height,
                color
        );
    }

    private void spawnLaserBeam(ServerLevel level, Vec3 position) {
        Vec3 startPos = position.add(0, 100, 0);
        Vec3 endPos = position;

        createBeamParticles(level, startPos, endPos);

        level.playSound(null, position.x, position.y, position.z,
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 1.0F, 0.8F);
    }

    private void createBeamParticles(ServerLevel level, Vec3 start, Vec3 end) {
        int particleCount = 300;
        Vec3 direction = end.subtract(start).normalize();
        double distance = start.distanceTo(end);
        double step = distance / particleCount;

        for (int i = 0; i <= particleCount; i++) {
            Vec3 particlePos = start.add(direction.scale(step * i));

            level.sendParticles(ParticleTypes.END_ROD,
                    particlePos.x, particlePos.y, particlePos.z,
                    3, 0.1, 0.1, 0.1, 0.05);

            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    particlePos.x, particlePos.y, particlePos.z,
                    2, 0.2, 0.2, 0.2, 0.02);

            if (i % 5 == 0) {
                level.sendParticles(ParticleTypes.FLASH,
                        particlePos.x, particlePos.y, particlePos.z,
                        1, 0, 0, 0, 0);
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        Level level = server.getLevel(Level.OVERWORLD);

        for (Player player : server.getPlayerList().getPlayers()) {
            if (Objects.requireNonNull(Z).consumeClick()) {
                player.hurt(player.damageSources().generic(), 4f);

                server.getLevel(Level.OVERWORLD).getWorldBorder().setCenter(player.getX(), player.getZ());

                forceChunkColorUpdate((ServerLevel) level, player.blockPosition(), 100);
            }
            if (Objects.requireNonNull(X).consumeClick()) {
                player.hurt(player.damageSources().generic(), 6f);
                createEllipseAroundPlayer(player);
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 75, 0));
            }
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();

        Objects.requireNonNull(server.getLevel(Level.OVERWORLD)).getWorldBorder().setSize(currentBorder);
        Objects.requireNonNull(server.getLevel(Level.OVERWORLD)).getWorldBorder().setDamagePerBlock(0.01D);
        Objects.requireNonNull(server.getLevel(Level.OVERWORLD)).getWorldBorder().setDamageSafeZone(10D);
    }

    @SubscribeEvent
    public void onPlayerLogIn(PlayerEvent.PlayerLoggedInEvent event) {
        MinecraftServer server = event.getEntity().getServer();
        Player player = event.getEntity();

        ItemStack lorePaperStack = new ItemStack((Holder<Item>) ModItems.LOREPAPER);
        ItemStack knifeStack = new ItemStack((Holder<Item>) ModItems.KNIFE);

        knifeStack.enchant(server.registryAccess().getOrThrow(Enchantments.VANISHING_CURSE).getDelegate(), 1);
        lorePaperStack.enchant(server.registryAccess().getOrThrow(Enchantments.VANISHING_CURSE).getDelegate(), 1);

        if (!player.getInventory().contains(knifeStack)) {
            player.setItemInHand(player.getUsedItemHand(), lorePaperStack);
            player.setItemSlot(EquipmentSlot.OFFHAND, knifeStack);
        }

        reBoardWorldBoarder(server);

        Block downBlock = server.getLevel(Level.OVERWORLD)
                .getBlockState(BlockPos.containing(player.getX(), player.getY() - 1, player.getZ())).getBlock();
        if (downBlock != Blocks.CHEST && downBlock != Blocks.ENDER_CHEST && downBlock != Blocks.OBSIDIAN && downBlock != Blocks.BARREL
            && downBlock != Blocks.FURNACE && downBlock != Blocks.BLAST_FURNACE && downBlock != Blocks.DIAMOND_BLOCK
            && downBlock != Blocks.BEDROCK && downBlock != Blocks.NETHERITE_BLOCK  && downBlock != Blocks.IRON_BLOCK
            && downBlock != Blocks.GOLD_BLOCK  && downBlock != Blocks.ANCIENT_DEBRIS  && downBlock != Blocks.SPAWNER
            && downBlock != Blocks.TRIAL_SPAWNER) {

            server.getLevel(Level.OVERWORLD).setBlock(
                    BlockPos.containing(
                            player.getX(),
                            player.getY() - 1,
                            player.getZ()),
                    Blocks.DIRT.getStateDefinition().any(), 0);
            server.getLevel(Level.OVERWORLD).setBlock(
                    BlockPos.containing(
                            player.getX(),
                            player.getY(),
                            player.getZ()),
                    Blocks.OAK_SAPLING.getStateDefinition().any(), 0);
        }
    }

    @SubscribeEvent
    public void onPlayerDamage(LivingDamageEvent.Post event) {
        MinecraftServer server = event.getEntity().getServer();
        if (event.getEntity() instanceof Player player && player.getHealth() != 0) {
            reBoardWorldBoarder(server);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        MinecraftServer server = event.getEntity().getServer();
        Player player = event.getEntity();

        reBoardWorldBoarder(server);

        ItemStack lorePaperStack = new ItemStack((Holder<Item>) ModItems.LOREPAPER);
        ItemStack knifeStack = new ItemStack((Holder<Item>) ModItems.KNIFE);

        knifeStack.enchant(server.registryAccess().getOrThrow(Enchantments.VANISHING_CURSE).getDelegate(), 1);
        lorePaperStack.enchant(server.registryAccess().getOrThrow(Enchantments.VANISHING_CURSE).getDelegate(), 1);

        if (!player.getInventory().contains(knifeStack)) {
            player.setItemInHand(player.getUsedItemHand(), lorePaperStack);
            player.setItemSlot(EquipmentSlot.OFFHAND, knifeStack);
        }

        player.teleportTo(player.getX(), 400, player.getZ());
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 320, 120));
    }

    @SubscribeEvent
    public void onPlayerHeal(LivingHealEvent event) {
        MinecraftServer server = event.getEntity().getServer();
        reBoardWorldBoarder(server);
    }

    @SubscribeEvent
    public void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        // Cool Seed -5573399502891544794
        MinecraftServer server = event.getLevel().getServer();
        Level level = server.getLevel(Level.OVERWORLD);

        event.setCanceled(true);

        Random rnd = new Random();
        int RandomInt = rnd.nextInt(0,100);

        if (RandomInt <= 10) {
            Objects.requireNonNull(level)
                    .setBlock(event.getPos(), Blocks.NETHER_QUARTZ_ORE.getStateDefinition().any(), 0);
        }else if (RandomInt <= 40) {
            Objects.requireNonNull(level)
                    .setBlock(event.getPos(), Blocks.NETHERRACK.getStateDefinition().any(), 0);
        }else if (RandomInt <= 65) {
            Objects.requireNonNull(level)
                    .setBlock(event.getPos(), Blocks.BONE_BLOCK.getStateDefinition().any(), 0);
        }else if (RandomInt <= 80) {
            Objects.requireNonNull(level)
                    .setBlock(event.getPos(), Blocks.SOUL_SAND.getStateDefinition().any(), 0);
        }else if (RandomInt <= 95) {
            Objects.requireNonNull(level)
                    .setBlock(event.getPos(), Blocks.GLOWSTONE.getStateDefinition().any(), 0);
        }else if (RandomInt <= 100) {
            Objects.requireNonNull(level)
                    .setBlock(event.getPos(), Blocks.ANCIENT_DEBRIS.getStateDefinition().any(), 0);
        }

        Entity blaze = EntityType.BLAZE.create(level, EntitySpawnReason.SPAWNER);
        Entity wither_skeleton = EntityType.WITHER_SKELETON.create(level, EntitySpawnReason.SPAWNER);
        Entity wither = EntityType.WITHER.create(level, EntitySpawnReason.SPAWNER);

        blaze.setPos(event.getPos().getCenter());
        wither_skeleton.setPos(event.getPos().getCenter());
        wither.setPos(event.getPos().getCenter());

        if (RandomInt <= 15) {
            level.addFreshEntity(blaze);
        }else if (RandomInt <= 25) {
            level.addFreshEntity(wither_skeleton);
        }else if (RandomInt >= 99) {
            level.addFreshEntity(wither);
        }
    }

    @SubscribeEvent
    public void onRightClick(UseItemOnBlockEvent event) {
        Level level = event.getLevel();

        if (event.getPlayer() instanceof ServerPlayer player) {
            if (level.getBlockState(event.getPos()).getBlock() == ModBlocks.STATION_BLOCK.get()) {
                if (player.experienceLevel >= 30 ) {
                    player.setExperienceLevels(player.experienceLevel - 30);

                    ItemStack essence = new ItemStack(ModItems.ESSENCE.get());
                    ItemEntity essenceEntity = new ItemEntity(
                            level,
                            event.getPos().getX(), event.getPos().getY(), event.getPos().getZ(),
                            essence
                    );
                    essenceEntity.setDefaultPickUpDelay();

                    level.addFreshEntity(essenceEntity);
                }
            }
        }
    }

    @SubscribeEvent
    public void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        if (CameraShakeHandler.isShaking()) {
            float shakeOffset = CameraShakeHandler.getShakeOffset();

            event.setYaw(event.getYaw() + shakeOffset * 0.5f);
            event.setPitch(event.getPitch() + shakeOffset * 0.3f);
            event.setRoll(event.getRoll() + shakeOffset * 0.1f);
        }
        if (CameraReverseHandler.isCameraReverse()) {
            event.setYaw(event.getYaw() + 180.0F);
            event.setPitch(-event.getPitch());
        }
    }

    @SubscribeEvent
    public void onEntitySpawn(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof WitherBoss wither) {
            spawnLaserBeam((ServerLevel) event.getLevel(), wither.position());
        }
    }   
}
