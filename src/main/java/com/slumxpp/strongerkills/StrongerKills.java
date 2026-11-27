package com.slumxpp.strongerkills;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Stronger Every Kill — every time you kill a mob, that mob type levels up
 * (more health, damage, armor, speed, knockback resistance).
 * Built for "One Punch Man but every mob gets stronger".
 */
@Mod(StrongerKills.MODID)
public class StrongerKills {
    public static final String MODID = "strongerkills";

    public StrongerKills() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        MinecraftForge.EVENT_BUS.register(MobEvents.class);
        MinecraftForge.EVENT_BUS.register(ModCommands.class);
    }
}
