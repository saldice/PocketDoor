package com.pocketdoor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class PocketRoomData extends SavedData {

    private final Map<String, Integer> rooms = new HashMap<>();
    private int nextId = 0;

    public static PocketRoomData load(CompoundTag tag) {
        PocketRoomData data = new PocketRoomData();

        data.nextId = tag.getInt("NextId");

        CompoundTag savedRooms = tag.getCompound("Rooms");

        for (String key : savedRooms.getAllKeys()) {
            data.rooms.put(key, savedRooms.getInt(key));
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("NextId", nextId);

        CompoundTag savedRooms = new CompoundTag();

        for (Map.Entry<String, Integer> entry : rooms.entrySet()) {
            savedRooms.putInt(entry.getKey(), entry.getValue());
        }

        tag.put("Rooms", savedRooms);
        return tag;
    }

    public static int getRoomId(
            MinecraftServer server,
            ResourceLocation dimension,
            BlockPos doorPos) {

        PocketRoomData data =
            server.overworld().getDataStorage().computeIfAbsent(
                PocketRoomData::load,
                PocketRoomData::new,
                "pocketdoor_rooms"
            );

        String key = dimension.toString() + "_" + doorPos.asLong();

        if (!data.rooms.containsKey(key)) {
            data.rooms.put(key, data.nextId++);
            data.setDirty();
        }

        return data.rooms.get(key);
    }
}
