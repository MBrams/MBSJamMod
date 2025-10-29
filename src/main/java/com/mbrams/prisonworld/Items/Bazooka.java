package com.mbrams.prisonworld.Items;

import com.mbrams.prisonworld.Entities.RocketEntity;
import com.mbrams.prisonworld.Sounds.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Bazooka extends Item {
    public Bazooka(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        ItemStack rocketStack = findRockets(player);

        if (rocketStack.isEmpty()) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            RocketEntity rocket = new RocketEntity(level, player);
            rocket.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.0F, 1.0F);
            level.addFreshEntity(rocket);

            if (!player.getAbilities().instabuild) {
                rocketStack.shrink(1);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.BAZOOKA_SHOT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            itemstack.hurtAndBreak(1, player, hand);

            if (player.getMainHandItem().getItem() == ModItems.BAZOOKA.get()) {
                player.getCooldowns().addCooldown(player.getMainHandItem(), 16);
            }else {
                player.getCooldowns().addCooldown(player.getOffhandItem(), 16);
            }
            player.knockback(1.0F, -player.getViewVector(0).x, -player.getViewVector(0).z);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return super.use(level, player, hand);
    }

    private ItemStack findRockets(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() == ModItems.ROCKET.get()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
