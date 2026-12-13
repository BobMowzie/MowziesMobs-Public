package com.bobmowzie.mowziesmobs.server.item;

import com.bobmowzie.mowziesmobs.platform.item.MMItemExtensions;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.bobmowzie.mowziesmobs.server.entity.MowzieEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ItemMobRemover extends Item implements MMItemExtensions {
    public ItemMobRemover(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof MowzieEntity) {
            if (!entity.level().isClientSide()) {
                entity.discard() ;
            }
            return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        tooltip.accept(Component.translatable(getDescriptionId() + ".text.0").setStyle(ItemHandler.TOOLTIP_STYLE));
    }
}