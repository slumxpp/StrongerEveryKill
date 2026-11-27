package com.slumxpp.strongerkills;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * /strongerkills list               - show mob levels
 * /strongerkills set <mob> <level>  - set a mob's level (great for testing or skipping ahead)
 * /strongerkills reset              - everything back to level 0
 */
public class ModCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("strongerkills")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("list").executes(ctx -> list(ctx.getSource())))
                .then(Commands.literal("reset").executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    LevelData.get(src.getServer()).resetAll();
                    Scaling.refreshLoaded(src.getServer(), null);
                    src.sendSuccess(() -> Component.literal("All mob levels reset to 0."), true);
                    return 1;
                }))
                .then(Commands.literal("set")
                        .then(Commands.argument("mob", ResourceArgument.resource(event.getBuildContext(), Registries.ENTITY_TYPE))
                                .then(Commands.argument("level", IntegerArgumentType.integer(0))
                                        .executes(ctx -> {
                                            CommandSourceStack src = ctx.getSource();
                                            EntityType<?> type = ResourceArgument.getResource(ctx, "mob", Registries.ENTITY_TYPE).value();
                                            int level = IntegerArgumentType.getInteger(ctx, "level");
                                            LevelData.get(src.getServer()).setLevel(type, level);
                                            Scaling.refreshLoaded(src.getServer(), Config.GLOBAL_SCALING.get() ? null : type);
                                            Component name = Config.GLOBAL_SCALING.get()
                                                    ? Component.literal("All mobs") : type.getDescription();
                                            src.sendSuccess(() -> Component.literal("").append(name)
                                                    .append(" set to Lv. " + level), true);
                                            return 1;
                                        })))));
    }

    private static int list(CommandSourceStack src) {
        LevelData data = LevelData.get(src.getServer());
        if (Config.GLOBAL_SCALING.get()) {
            src.sendSuccess(() -> Component.literal("All mobs: Lv. " + data.global()), false);
            return 1;
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(data.all().entrySet());
        entries.removeIf(e -> e.getValue() <= 0);
        if (entries.isEmpty()) {
            src.sendSuccess(() -> Component.literal("No mob has levelled up yet."), false);
            return 1;
        }
        entries.sort((a, b) -> b.getValue() - a.getValue());
        src.sendSuccess(() -> Component.literal("Strongest mobs:").withStyle(ChatFormatting.GOLD), false);
        for (Map.Entry<String, Integer> e : entries.subList(0, Math.min(15, entries.size()))) {
            Component name = EntityType.byString(e.getKey())
                    .map(t -> (Component) t.getDescription())
                    .orElse(Component.literal(e.getKey()));
            src.sendSuccess(() -> Component.literal(" - ").append(name)
                    .append(": Lv. " + e.getValue()).withStyle(ChatFormatting.YELLOW), false);
        }
        return 1;
    }
}
