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

public class TheyPistol extends Item {
    public TheyPistol(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        for (int i = 1; i < 81; i++) {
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
                    targetEntity.hurt(player.damageSources().playerAttack(player), 5);
                    CameraShakeHandler.applyShake(10F,0.4F);
                }
            }
        }

        if (player.getMainHandItem().getItem() == ModItems.THEYPISTOL.get()) {
            player.getCooldowns().addCooldown(player.getMainHandItem(), 30);
        }else {
            player.getCooldowns().addCooldown(player.getOffhandItem(), 30);
        }

        return super.use(level, player, hand);
    }
}
