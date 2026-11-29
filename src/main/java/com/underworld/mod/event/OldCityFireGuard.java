package com.underworld.mod.event;

import com.underworld.mod.world.UnderWorldSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class OldCityFireGuard {
    private OldCityFireGuard() {}

    public static boolean isIgnitingItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.FLINT_AND_STEEL)
                || stack.is(Items.FIRE_CHARGE)
                || stack.is(Items.LAVA_BUCKET)
                || stack.is(Items.CAMPFIRE)
                || stack.is(Items.SOUL_CAMPFIRE)) {
            return true;
        }
        return stack.getItem() instanceof BucketItem bucket
                && bucket.getFluid().is(FluidTags.LAVA);
    }

    public static void confiscateIgnitingItems(ServerPlayer player) {
        Inventory inv = player.getInventory();
        List<ItemStack> removed = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (isIgnitingItem(stack)) {
                removed.add(stack.copy());
                inv.setItem(i, ItemStack.EMPTY);
            }
        }
        ItemStack carried = player.containerMenu.getCarried();
        if (isIgnitingItem(carried)) {
            removed.add(carried.copy());
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
        if (!removed.isEmpty()) {
            UnderWorldSavedData.get(player.serverLevel()).addConfiscatedOldCityItems(player.getUUID(), removed);
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
            player.displayClientMessage(
                    Component.translatable("message.under_world.old_city_items_removed").withStyle(ChatFormatting.GOLD),
                    false
            );
        }
    }

    public static void restoreIgnitingItems(ServerPlayer player) {
        List<ItemStack> stored = UnderWorldSavedData.get(player.serverLevel()).popConfiscatedOldCityItems(player.getUUID());
        if (stored.isEmpty()) {
            return;
        }
        Inventory inv = player.getInventory();
        for (ItemStack stack : stored) {
            if (stack.isEmpty()) continue;
            if (!inv.add(stack.copy())) {
                player.drop(stack.copy(), false);
            }
        }
        inv.setChanged();
        player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(
                Component.translatable("message.under_world.old_city_items_returned").withStyle(ChatFormatting.GREEN),
                false
        );
    }
}
