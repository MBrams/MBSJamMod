package com.mbrams.prisonworld.Items;

import com.mbrams.prisonworld.Handlers.CameraShakeHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TheyEye extends Item {
    public TheyEye(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        for (int i = 1; i < 21; i++) {
            level.addParticle(
                    ParticleTypes.GLOW,
                    player.getEyePosition().x + player.getViewVector(0).x * i / 3,
                    player.getEyePosition().y + player.getViewVector(0).y * i / 2,
                    player.getEyePosition().z + player.getViewVector(0).z * i / 3,
                    0,
                    0,
                    0);

            Vec3 eyePos = player.getEyePosition();
            Vec3 viewVector = player.getViewVector(1.0F);

            double rayLength = i;

            Vec3 endPos = eyePos.add(viewVector.x * rayLength, viewVector.y * rayLength, viewVector.z * rayLength);

            HitResult hitResult = level.clip(new ClipContext(
                    eyePos,
                    endPos,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player
            ));

            Vec3 hitPos = hitResult.getLocation();

            AABB searchArea = AABB.ofSize(hitPos, 1.0, 1.0, 1.0);

            List<Entity> entities = level.getEntities(null, searchArea);

            if (!entities.isEmpty()) {
                Entity targetEntity = entities.get(0);
                if (targetEntity != player) {
                    targetEntity.hurt(player.damageSources().playerAttack(player), 48);
                    CameraShakeHandler.applyShake(20F,0.7F);
                }
            }
        }

        if (player.getMainHandItem().getItem() == ModItems.THEYEYE.get()) {
            player.getCooldowns().addCooldown(player.getMainHandItem(), 600);
        }else {
            player.getCooldowns().addCooldown(player.getOffhandItem(), 600);
        }

        return super.use(level, player, hand);
    }
}
