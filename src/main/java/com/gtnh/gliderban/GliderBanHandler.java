package com.gtnh.gliderban;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class GliderBanHandler {

    private static Class<?> gliderClass;
    private static boolean gliderClassChecked;

    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event == null || event.entityPlayer == null) {
            return;
        }
        if (event.action != Action.RIGHT_CLICK_AIR && event.action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.entityPlayer.worldObj == null || event.entityPlayer.worldObj.isRemote) {
            return;
        }

        ItemStack stack = event.entityPlayer.getCurrentEquippedItem();
        if (!isGlider(stack)) {
            return;
        }

        int dimId = event.entityPlayer.worldObj.provider.dimensionId;
        if (GliderBanConfig.isDimensionBlocked(dimId)) {
            event.setCanceled(true);
            sendBlockedMessage(event.entityPlayer, dimId);
        }
    }

    private static boolean isGlider(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        if (!gliderClassChecked) {
            gliderClassChecked = true;
            try {
                gliderClass = Class.forName("openblocks.common.item.ItemHangGlider");
            } catch (Throwable t) {
                gliderClass = null;
                GliderBanMod.LOG.info("OpenBlocks hang glider class not found; glider bans inactive.");
            }
        }
        if (gliderClass == null) {
            return false;
        }
        return gliderClass.isInstance(stack.getItem());
    }

    private static void sendBlockedMessage(EntityPlayer player, int dimId) {
        player.addChatMessage(new ChatComponentText("Hang gliders are disabled in this dimension (" + dimId + ")."));
    }
}
