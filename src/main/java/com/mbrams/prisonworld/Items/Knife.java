package com.mbrams.prisonworld.Items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Knife extends Item {
    public Knife(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        stack.getItem().setDamage(stack, 0);
        return false;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        assert player != null;
        player.hurt(player.damageSources().generic(),1f);
        return super.use(level, player, hand);
    }
}
