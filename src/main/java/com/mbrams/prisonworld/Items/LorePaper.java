package com.mbrams.prisonworld.Items;

import com.mbrams.prisonworld.Screens.LoreScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class LorePaper extends Item {
    public LorePaper(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        Minecraft.getInstance().setScreen(new LoreScreen(Component.literal("Lore Paper")));
        return super.use(level, player, hand);
    }
}
