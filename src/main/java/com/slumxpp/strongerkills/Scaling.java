package com.slumxpp.strongerkills;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class Scaling {
    /** Level currently applied to a mob, stored on the mob itself. */
    public static final String TAG = "strongerkills_level";

    private static final UUID HEALTH_ID = UUID.fromString("6f1c2a52-3b1e-4b8e-9d3a-0a1f5c7e2b01");
    private static final UUID ARMOR_ID = UUID.fromString("6f1c2a52-3b1e-4b8e-9d3a-0a1f5c7e2b02");
    private static final UUID SPEED_ID = UUID.fromString("6f1c2a52-3b1e-4b8e-9d3a-0a1f5c7e2b03");
    private static final UUID KB_ID = UUID.fromString("6f1c2a52-3b1e-4b8e-9d3a-0a1f5c7e2b04");

    public static boolean isAllowed(Mob mob) {
        String id = EntityType.getKey(mob.getType()).toString();
        return !Config.BLACKLIST.get().contains(id);
    }

    public static int appliedLevel(Entity e) {
        return e.getPersistentData().getInt(TAG);
    }

    /** Applies (or re-applies) the stat boosts for a level, keeping the mob's health percentage. */
    public static void apply(Mob mob, int level) {
        float oldMax = mob.getMaxHealth();
        float ratio = oldMax > 0 ? mob.getHealth() / oldMax : 1f;

        setModifier(mob, Attributes.MAX_HEALTH, HEALTH_ID, "Stronger Every Kill health",
                level * Config.HEALTH_PER_LEVEL.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        setModifier(mob, Attributes.ARMOR, ARMOR_ID, "Stronger Every Kill armor",
                Math.min(level * Config.ARMOR_PER_LEVEL.get(), Config.MAX_ARMOR_BONUS.get()), AttributeModifier.Operation.ADDITION);
        setModifier(mob, Attributes.MOVEMENT_SPEED, SPEED_ID, "Stronger Every Kill speed",
                Math.min(level * Config.SPEED_PER_LEVEL.get(), Config.MAX_SPEED_BONUS.get()), AttributeModifier.Operation.MULTIPLY_BASE);
        setModifier(mob, Attributes.KNOCKBACK_RESISTANCE, KB_ID, "Stronger Every Kill knockback",
                Math.min(level * Config.KNOCKBACK_RES_PER_LEVEL.get(), 1.0), AttributeModifier.Operation.ADDITION);

        mob.setHealth(Math.max(1f, ratio * mob.getMaxHealth()));
        mob.getPersistentData().putInt(TAG, level);
    }

    private static void setModifier(Mob mob, Attribute attr, UUID id, String name, double amount,
                                    AttributeModifier.Operation op) {
        AttributeInstance inst = mob.getAttribute(attr);
        if (inst == null) return;
        inst.removeModifier(id);
        if (amount != 0) inst.addPermanentModifier(new AttributeModifier(id, name, amount, op));
    }

    /** Re-levels every loaded mob (or only one type if {@code onlyType} is not null). */
    public static void refreshLoaded(MinecraftServer server, EntityType<?> onlyType) {
        LevelData data = LevelData.get(server);
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (!(e instanceof Mob mob) || !mob.isAlive() || !isAllowed(mob)) continue;
                if (onlyType != null && mob.getType() != onlyType) continue;
                int target = data.getLevel(mob.getType());
                if (appliedLevel(mob) != target) apply(mob, target);
            }
        }
    }
}
