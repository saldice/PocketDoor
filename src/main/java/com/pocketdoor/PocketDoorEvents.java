
package com.pocketdoor;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PocketDoor.MOD_ID)
public class PocketDoorEvents {

    @SubscribeEvent
    public static void onDoorClick(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel().getBlockState(event.getPos())
                .getBlock() instanceof DoorBlock)) {
            return;
        }

        event.setCanceled(true);

        if (event.getLevel().isClientSide()) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ServerLevel destination =
            player.serverLevel().getServer()
                .getLevel(PocketDoor.POCKET_WORLD);

        if (destination == null) {
            player.sendSystemMessage(
                Component.literal("Карманный мир не загружен!")
            );
            return;
        }

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                destination.setBlockAndUpdate(
                    new BlockPos(x, 79, z),
                    Blocks.STONE.defaultBlockState()
                );
            }
        }

        player.teleportTo(
            destination,
            0.5, 80, 0.5,
            player.getYRot(),
            player.getXRot()
        );
    }
}
