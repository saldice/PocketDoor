package com.pocketdoor;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PocketDoor.MOD_ID)
public class PocketDoorEvents {

    @SubscribeEvent
    public static void onDoorClick(PlayerInteractEvent.RightClickBlock event) {

        if (event.getLevel().isClientSide()) {
            return;
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ServerLevel current = player.serverLevel();
        BlockPos clicked = event.getPos();

        // Возвращение в обычный мир
        if (current.dimension().equals(PocketDoor.POCKET_WORLD.location())
                && current.getBlockState(clicked).is(Blocks.GLOWSTONE)) {

            event.setCanceled(true);

            ServerLevel overworld =
                player.getServer().getLevel(Level.OVERWORLD);

            if (overworld == null) {
                return;
            }

            BlockPos spawn = overworld.getSharedSpawnPos();

            int y = overworld.getHeight(
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                spawn.getX(), spawn.getZ()
            );

            player.teleportTo(
                overworld,
                spawn.getX() + 0.5,
                y,
                spawn.getZ() + 0.5,
                player.getYRot(),
                player.getXRot()
            );

            return;
        }

        // Вход через нашу дверь
        if (current.getBlockState(clicked).getBlock()
                != PocketDoor.POCKET_DOOR.get()) {
            return;
        }

        event.setCanceled(true);

        ServerLevel destination =
            player.getServer().getLevel(PocketDoor.POCKET_WORLD);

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

        destination.setBlockAndUpdate(
            new BlockPos(0, 79, 0),
            Blocks.GLOWSTONE.defaultBlockState()
        );

        player.teleportTo(
            destination,
            0.5, 80, 0.5,
            player.getYRot(),
            player.getXRot()
        );
    }
}
