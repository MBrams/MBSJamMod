package com.mbrams.prisonworld.Items;

import com.mbrams.prisonworld.Handlers.CameraReverseHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class TheyGlasses extends Item {
    public TheyGlasses(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            CameraReverseHandler.toggleCameraReverse();
        }

        if (level.isClientSide()) {
            int particlesCount = 81;
            double baseRadius = 1.0;

            for (int j = 1; j <= 5; j++) {
                for (int i = 0; i < particlesCount; i++) {
                    double angle = 2 * Math.PI * i / particlesCount;
                    double x = Math.cos(angle) * baseRadius * j;
                    double z = Math.sin(angle) * baseRadius * j;

                    level.addParticle(
                            ParticleTypes.GLOW,
                            player.getX() + x,
                            player.getY() + 1.5,
                            player.getZ() + z,
                            0, 0, 0
                    );
                }
            }
        }

        return InteractionResult.SUCCESS;
    }
}
