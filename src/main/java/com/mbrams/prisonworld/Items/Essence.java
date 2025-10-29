package com.mbrams.prisonworld.Items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class Essence extends Item {
    public Essence(Properties properties) {
        super(properties.durability(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.getItemInHand(hand).hurtAndBreak(2, player, hand);

        player.giveExperienceLevels(20);
        return super.use(level, player, hand);
    }
}
