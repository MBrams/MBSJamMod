package com.mbrams.prisonworld.Items;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.Objects;

public class TheyHeart extends Item {
    public TheyHeart(Properties properties) {
        super(properties.durability(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.getItemInHand(hand).hurtAndBreak(1, player, hand);

        Objects.requireNonNull(player.getAttributes().getInstance(Attributes.MAX_HEALTH))
                .setBaseValue(Objects.requireNonNull(player.getAttributes().getInstance(Attributes.MAX_HEALTH)).getValue() + 2);

        return super.use(level, player, hand);
    }
}
