package com.slumxpp.strongerkills;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MobEvents {

    /** Every mob that spawns or loads in gets its type's current level. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Mob mob) || !Scaling.isAllowed(mob)) return;
        MinecraftServer server = event.getLevel().getServer();
        if (server == null) return;

        int level = LevelData.get(server).getLevel(mob.getType());
        if (Scaling.appliedLevel(mob) != level) Scaling.apply(mob, level);
    }

    /** A kill levels up that mob type and upgrades every living one that's loaded. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) return;
        if (!(dead instanceof Mob mob) || !Scaling.isAllowed(mob)) return;

        Entity killer = event.getSource().getEntity();
        if (Config.PLAYER_KILLS_ONLY.get() && !(killer instanceof Player)) return;

        MinecraftServer server = dead.getServer();
        if (server == null) return;

        LevelData data = LevelData.get(server);
        int before = data.getLevel(mob.getType());
        int now = data.addKill(mob.getType());
        if (now == before) return; // hit maxLevel

        Scaling.refreshLoaded(server, Config.GLOBAL_SCALING.get() ? null : mob.getType());
        announce(server, killer, mob, now);
    }

    private static void announce(MinecraftServer server, Entity killer, Mob mob, int level) {
        boolean global = Config.GLOBAL_SCALING.get();
        Component who = global ? Component.literal("All mobs") : mob.getType().getDescription().copy();

        if (Config.ANNOUNCE_KILLS.get() && killer instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal("")
                    .append(who.copy())
                    .append(" → Lv. " + level)
                    .withStyle(ChatFormatting.RED), true);
        }

        int every = Config.MILESTONE_EVERY.get();
        if (every > 0 && level % every == 0) {
            int hp = (int) Math.round(level * Config.HEALTH_PER_LEVEL.get() * 100);
            int dmg = (int) Math.round(level * Config.DAMAGE_PER_LEVEL.get() * 100);
            Component msg = Component.literal("⚠ ")
                    .append(who.copy())
                    .append(" reached Lv. " + level + "! ")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                    .append(Component.literal("(+" + hp + "% health, +" + dmg + "% damage)")
                            .withStyle(ChatFormatting.YELLOW));
            server.getPlayerList().broadcastSystemMessage(msg, false);
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                p.playNotifySound(SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 0.6f, 1.0f);
            }
        }
    }

    /** One Punch for players, and the damage boost for levelled mobs (melee, arrows, explosions). */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        DamageSource source = event.getSource();
        Entity attacker = source.getEntity();

        if (attacker instanceof Player player && !(target instanceof Player)
                && Config.ONE_PUNCH_ENABLED.get() && source.is(DamageTypes.PLAYER_ATTACK)
                && (!Config.ONE_PUNCH_BARE_HAND_ONLY.get() || player.getMainHandItem().isEmpty())) {
            event.setAmount(Math.max(event.getAmount(), Config.ONE_PUNCH_DAMAGE.get().floatValue()));
            return;
        }

        if (attacker instanceof Mob mob) {
            int level = Scaling.appliedLevel(mob);
            if (level > 0) {
                event.setAmount((float) (event.getAmount() * (1.0 + level * Config.DAMAGE_PER_LEVEL.get())));
            }
        }
    }
}
