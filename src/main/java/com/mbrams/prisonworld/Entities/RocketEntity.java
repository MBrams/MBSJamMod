package com.mbrams.prisonworld.Entities;

import com.mbrams.prisonworld.Items.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;

public class RocketEntity extends AbstractArrow {
    private static final ItemStack DEFAULT_ARROW_STACK = new ItemStack(ModItems.ROCKET.get());

    public RocketEntity(EntityType<? extends RocketEntity> entityType, Level level) {
        super(entityType, level);
    }

    public RocketEntity(Level level, double x, double y, double z) {
        super(ModEntities.ROCKET.get(), x, y, z, level, DEFAULT_ARROW_STACK, DEFAULT_ARROW_STACK);
    }

    public RocketEntity(Level level, LivingEntity shooter) {
        super(ModEntities.ROCKET.get(), shooter, level, DEFAULT_ARROW_STACK, DEFAULT_ARROW_STACK);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 4.0F, Level.ExplosionInteraction.TNT);
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 4.0F, Level.ExplosionInteraction.TNT);
            this.discard();
        }
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.ROCKET.get());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                        this.getX() + this.random.nextGaussian() * 0.1,
                        this.getY() + this.random.nextGaussian() * 0.1,
                        this.getZ() + this.random.nextGaussian() * 0.1,
                        0, 0, 0);
            }
        }
    }

    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }
}