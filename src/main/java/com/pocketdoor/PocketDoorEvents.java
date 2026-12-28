package com.pocketdoor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockStateProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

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

        // Возвращение из карманного мира
        if (current.dimension().equals(PocketDoor.POCKET_WORLD)
                && current.getBlockState(clicked).is(Blocks.GLOWSTONE)) {

            event.setCanceled(true);

            ServerLevel overworld =
                player.getServer().getLevel(Level.OVERWORLD);

            if (overworld == null) {
                return;
            }

            BlockPos spawn = overworld.getSharedSpawnPos();

            player.teleportTo(
                overworld,
                spawn.getX() + 0.5,
                spawn.getY() + 1,
                spawn.getZ() + 0.5,
                player.getYRot(),
                player.getXRot()
            );

            return;
        }

        // Проверяем, что нажали именно нашу дверь
        if (current.getBlockState(clicked).getBlock()
                != PocketDoor.POCKET_DOOR.get()) {
            return;
        }

        event.setCanceled(true);

        // Верхняя и нижняя половины двери должны иметь один номер
        BlockPos doorPos = clicked;

        if (current.getBlockState(clicked)
                .getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)
                == DoubleBlockHalf.UPPER) {
            doorPos = clicked.below();
        }

        // Получаем уникальный номер комнаты
        int roomId = PocketRoomData.getRoomId(
            player.getServer(),
            current.dimension().location(),
            doorPos
        );

        ServerLevel destination =
            player.getServer().getLevel(PocketDoor.POCKET_WORLD);

        if (destination == null) {
            player.sendSystemMessage(
                Component.literal("Карманный мир не загружен!")
            );
            return;
        }

        // Каждая комната находится на отдельной площадке
        int roomX = roomId * 32;

        BlockPos roomCenter = new BlockPos(roomX, 79, 0);

        // Создаём площадку только при первом посещении
        if (destination.isEmptyBlock(roomCenter)) {
            for (int x = -4; x <= 4; x++) {
                for (int z = -4; z <= 4; z++) {
                    destination.setBlockAndUpdate(
                        new BlockPos(roomX + x, 79, z),
                        Blocks.STONE.defaultBlockState()
                    );
                }
            }

            destination.setBlockAndUpdate(
                new BlockPos(roomX + 4, 79, 4),
                Blocks.GLOWSTONE.defaultBlockState()
            );
        }

        player.teleportTo(
            destination,
            roomX + 0.5,
            80,
            0.5,
            player.getYRot(),
            player.getXRot()
        );
    }
}
