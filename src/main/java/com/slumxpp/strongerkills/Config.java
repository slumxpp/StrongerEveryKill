package com.slumxpp.strongerkills;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public class Config {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    // Scaling
    public static final ForgeConfigSpec.BooleanValue GLOBAL_SCALING;
    public static final ForgeConfigSpec.BooleanValue PLAYER_KILLS_ONLY;
    public static final ForgeConfigSpec.IntValue MAX_LEVEL;
    public static final ForgeConfigSpec.DoubleValue HEALTH_PER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_PER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue ARMOR_PER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue MAX_ARMOR_BONUS;
    public static final ForgeConfigSpec.DoubleValue SPEED_PER_LEVEL;
    public static final ForgeConfigSpec.DoubleValue MAX_SPEED_BONUS;
    public static final ForgeConfigSpec.DoubleValue KNOCKBACK_RES_PER_LEVEL;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;

    // Messages
    public static final ForgeConfigSpec.BooleanValue ANNOUNCE_KILLS;
    public static final ForgeConfigSpec.IntValue MILESTONE_EVERY;

    // One Punch
    public static final ForgeConfigSpec.BooleanValue ONE_PUNCH_ENABLED;
    public static final ForgeConfigSpec.BooleanValue ONE_PUNCH_BARE_HAND_ONLY;
    public static final ForgeConfigSpec.DoubleValue ONE_PUNCH_DAMAGE;

    static {
        B.comment("How mobs get stronger").push("scaling");
        GLOBAL_SCALING = B.comment("false = each mob type has its own level (kill zombies -> zombies get stronger).",
                        "true = ANY kill makes EVERY mob stronger.")
                .define("globalScaling", false);
        PLAYER_KILLS_ONLY = B.comment("Only kills made by a player count.")
                .define("playerKillsOnly", true);
        MAX_LEVEL = B.comment("Highest level a mob type can reach. 0 = unlimited.")
                .defineInRange("maxLevel", 0, 0, 100000);
        HEALTH_PER_LEVEL = B.comment("Extra max health per level, as a fraction of base health (0.25 = +25% per kill).")
                .defineInRange("healthPerLevel", 0.25, 0.0, 100.0);
        DAMAGE_PER_LEVEL = B.comment("Extra damage per level, as a fraction (0.10 = +10% per kill). Works for melee, arrows, fireballs and creeper explosions.")
                .defineInRange("damagePerLevel", 0.10, 0.0, 100.0);
        ARMOR_PER_LEVEL = B.comment("Armor points added per level.")
                .defineInRange("armorPerLevel", 0.5, 0.0, 100.0);
        MAX_ARMOR_BONUS = B.comment("Cap on bonus armor points.")
                .defineInRange("maxArmorBonus", 20.0, 0.0, 1000.0);
        SPEED_PER_LEVEL = B.comment("Extra movement speed per level, as a fraction (0.01 = +1% per kill).")
                .defineInRange("speedPerLevel", 0.01, 0.0, 10.0);
        MAX_SPEED_BONUS = B.comment("Cap on bonus speed (0.5 = at most +50%).")
                .defineInRange("maxSpeedBonus", 0.5, 0.0, 10.0);
        KNOCKBACK_RES_PER_LEVEL = B.comment("Knockback resistance per level (1.0 total = immune).")
                .defineInRange("knockbackResistancePerLevel", 0.02, 0.0, 1.0);
        BLACKLIST = B.comment("Mob IDs that never get stronger, e.g. [\"minecraft:ender_dragon\"]")
                .defineList("blacklist", List.of(), o -> o instanceof String);
        B.pop();

        B.comment("On-screen messages").push("messages");
        ANNOUNCE_KILLS = B.comment("Show '<Mob> are now Lv. X' above the hotbar after each kill.")
                .define("announceKills", true);
        MILESTONE_EVERY = B.comment("Every N levels, post a big chat warning + dragon growl. 0 = off.")
                .defineInRange("milestoneEvery", 10, 0, 100000);
        B.pop();

        B.comment("One Punch Man power for players").push("onePunch");
        ONE_PUNCH_ENABLED = B.comment("Player melee hits deal onePunchDamage.")
                .define("enabled", true);
        ONE_PUNCH_BARE_HAND_ONLY = B.comment("Only when punching with an empty main hand.")
                .define("bareHandOnly", true);
        ONE_PUNCH_DAMAGE = B.comment("Damage of one punch (before the mob's armor). Mobs survive the punch once their health outgrows this.")
                .defineInRange("damage", 1000.0, 1.0, 1.0E9);
        B.pop();
    }

    public static final ForgeConfigSpec SPEC = B.build();
}
