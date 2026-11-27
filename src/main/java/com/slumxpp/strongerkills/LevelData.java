package com.slumxpp.strongerkills;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** Mob levels saved with the world (data/strongerkills_levels.dat). */
public class LevelData extends SavedData {
    private static final String NAME = "strongerkills_levels";

    private final Map<String, Integer> levels = new HashMap<>();
    private int globalLevel = 0;

    public static LevelData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(LevelData::load, LevelData::new, NAME);
    }

    public static LevelData load(CompoundTag tag) {
        LevelData data = new LevelData();
        CompoundTag lv = tag.getCompound("levels");
        for (String key : lv.getAllKeys()) data.levels.put(key, lv.getInt(key));
        data.globalLevel = tag.getInt("global");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag lv = new CompoundTag();
        levels.forEach(lv::putInt);
        tag.put("levels", lv);
        tag.putInt("global", globalLevel);
        return tag;
    }

    private static String key(EntityType<?> type) {
        return EntityType.getKey(type).toString();
    }

    private static int cap(int level) {
        int max = Config.MAX_LEVEL.get();
        return max > 0 ? Math.min(level, max) : level;
    }

    public int getLevel(EntityType<?> type) {
        if (Config.GLOBAL_SCALING.get()) return globalLevel;
        return levels.getOrDefault(key(type), 0);
    }

    /** Registers a kill and returns the new level. */
    public int addKill(EntityType<?> type) {
        if (Config.GLOBAL_SCALING.get()) {
            globalLevel = cap(globalLevel + 1);
        } else {
            levels.put(key(type), cap(levels.getOrDefault(key(type), 0) + 1));
        }
        setDirty();
        return getLevel(type);
    }

    public void setLevel(EntityType<?> type, int level) {
        if (Config.GLOBAL_SCALING.get()) globalLevel = cap(level);
        else levels.put(key(type), cap(level));
        setDirty();
    }

    public void resetAll() {
        levels.clear();
        globalLevel = 0;
        setDirty();
    }

    public Map<String, Integer> all() {
        return levels;
    }

    public int global() {
        return globalLevel;
    }
}
