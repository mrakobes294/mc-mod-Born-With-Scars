package net.mcreator.bornwithscars.command;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegisterCommandsEvent;

import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import net.mcreator.bornwithscars.TraitRegistry;
import net.mcreator.bornwithscars.TraitRegistry.TraitDef;
import net.mcreator.bornwithscars.TraitHelper;
import net.mcreator.bornwithscars.procedures.BWSResetProcedure;
import net.mcreator.bornwithscars.procedures.BWSPointsProcedure;
import net.mcreator.bornwithscars.procedures.BWSChooseProcedure;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

@Mod.EventBusSubscriber
public class BWSCommand {

    private static void notifyTarget(CommandSourceStack source, ServerPlayer target, Component message) {
        if (source.getEntity() != target) {
            target.sendSystemMessage(message);
        }
    }

    private static void suggestTraits(SuggestionsBuilder builder, Collection<TraitDef> traits) {
        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (TraitDef trait : traits) {
            String key = trait.key();
            String idStr = String.valueOf(trait.id());
            if (key.toLowerCase(Locale.ROOT).startsWith(remaining) || idStr.startsWith(remaining)) {
                Component tooltip = Component.translatable("gui.bornwithscars.trait." + key)
                        .append(Component.literal(" (ID: " + idStr + ")"));
                builder.suggest(key, tooltip);
            }
        }
    }

    private static final SuggestionProvider<CommandSourceStack> ALL_TRAITS_SUGGESTIONS = (ctx, builder) -> {
        suggestTraits(builder, TraitRegistry.BY_ID.values());
        return builder.buildFuture();
    };

    private static final SuggestionProvider<CommandSourceStack> PLAYER_TRAITS_SUGGESTIONS = (ctx, builder) -> {
        try {
            Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
            if (targets.size() == 1) {
                ServerPlayer single = targets.iterator().next();
                suggestTraits(builder, TraitHelper.getActiveTraits(single));
                return builder.buildFuture();
            }
        } catch (Exception ignored) {
        }
        suggestTraits(builder, TraitRegistry.BY_ID.values());
        return builder.buildFuture();
    };

    private static TraitDef findTrait(String input) {
        try {
            int id = Integer.parseInt(input);
            return TraitRegistry.BY_ID.get(id);
        } catch (NumberFormatException e) {
            return TraitRegistry.BY_KEY.get(input);
        }
    }
    @SubscribeEvent
    public static void registerCommand(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("bws")
            .requires(s -> s.hasPermission(2))

            // /bws reset <targets>
            .then(Commands.literal("reset")
                .then(Commands.argument("targets", EntityArgument.players()).executes(ctx -> {
                    Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                    Component msg = Component.translatable("command.bornwithscars.reset");
                    for (ServerPlayer player : targets) {
                        BWSResetProcedure.execute(player);
                        notifyTarget(ctx.getSource(), player, msg);
                    }
                    ctx.getSource().sendSuccess(() -> msg, true);
                    return targets.size();
                })))

            // /bws choose <targets>
            .then(Commands.literal("choose")
                .then(Commands.argument("targets", EntityArgument.players()).executes(ctx -> {
                    Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                    Component msg = Component.translatable("command.bornwithscars.choose");
                    for (ServerPlayer player : targets) {
                        BWSChooseProcedure.execute(player.level(), player.getX(), player.getY(), player.getZ(), player);
                        notifyTarget(ctx.getSource(), player, msg);
                    }
                    ctx.getSource().sendSuccess(() -> msg, true);
                    return targets.size();
                })))

            // /bws points <targets> <points>
            .then(Commands.literal("points")
                .then(Commands.argument("targets", EntityArgument.players())
                    .then(Commands.argument("desired_starting_perk_points", DoubleArgumentType.doubleArg(0, 10000)).executes(ctx -> {
                        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                        double points = Math.max(0, Math.min(10000, DoubleArgumentType.getDouble(ctx, "desired_starting_perk_points")));
                        Component msg = Component.translatable("command.bornwithscars.points").append(Component.literal(" " + points));

                        for (ServerPlayer player : targets) {
                            BWSPointsProcedure.execute(ctx, player);
                            notifyTarget(ctx.getSource(), player, msg);
                        }
                        ctx.getSource().sendSuccess(() -> msg, true);
                        return targets.size();
                    }))))

            // /bws list <target> (только хосту)
            .then(Commands.literal("list")
                .then(Commands.argument("target", EntityArgument.player()).executes(ctx -> {
                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                    List<TraitDef> active = TraitHelper.getActiveTraits(target);

                    if (active.isEmpty()) {
                        ctx.getSource().sendSuccess(() -> Component.translatable("command.bornwithscars.list.empty", target.getDisplayName()), false);
                        return 1;
                    }

                    MutableComponent listComp = Component.empty();
                    for (int i = 0; i < active.size(); i++) {
                        TraitDef t = active.get(i);
                        listComp.append(Component.translatable("gui.bornwithscars.trait." + t.key()))
                                .append(Component.literal(" (" + t.id() + ")"));
                        if (i < active.size() - 1) listComp.append(Component.literal(", "));
                    }

                    ctx.getSource().sendSuccess(() -> Component.translatable("command.bornwithscars.list", target.getDisplayName(), listComp), false);
                    return 1;
                })))
            // /bws add <targets> <trait>
            .then(Commands.literal("add")
                .then(Commands.argument("targets", EntityArgument.players())
                    .then(Commands.argument("trait", StringArgumentType.word()).suggests(ALL_TRAITS_SUGGESTIONS).executes(ctx -> {
                        String raw = StringArgumentType.getString(ctx, "trait");
                        TraitDef trait = findTrait(raw);
                        if (trait == null) {
                            ctx.getSource().sendFailure(Component.translatable("command.bornwithscars.trait_not_found", raw));
                            return 0;
                        }
                        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                        Component traitName = Component.translatable("gui.bornwithscars.trait." + trait.key());
                        Component successMsg = Component.translatable("command.bornwithscars.add", traitName);
                        int changed = 0;

                        for (ServerPlayer player : targets) {
                            if (TraitHelper.setTrait(player, trait, true)) {
                                changed++;
                                notifyTarget(ctx.getSource(), player, successMsg);
                            } else if (targets.size() == 1) {
                                ctx.getSource().sendFailure(Component.translatable("command.bornwithscars.already_has", player.getDisplayName(), traitName));
                                return 0;
                            }
                        }

                        if (changed == 0) {
                            ctx.getSource().sendFailure(Component.translatable("command.bornwithscars.already_has_all", traitName));
                            return 0;
                        }

                        ctx.getSource().sendSuccess(() -> successMsg, true);
                        return changed;
                    }))))

            // /bws remove <targets> <trait>
            .then(Commands.literal("remove")
                .then(Commands.argument("targets", EntityArgument.players())
                    .then(Commands.argument("trait", StringArgumentType.word()).suggests(PLAYER_TRAITS_SUGGESTIONS).executes(ctx -> {
                        String raw = StringArgumentType.getString(ctx, "trait");
                        TraitDef trait = findTrait(raw);
                        if (trait == null) {
                            ctx.getSource().sendFailure(Component.translatable("command.bornwithscars.trait_not_found", raw));
                            return 0;
                        }
                        Collection<ServerPlayer> targets = EntityArgument.getPlayers(ctx, "targets");
                        Component traitName = Component.translatable("gui.bornwithscars.trait." + trait.key());
                        Component successMsg = Component.translatable("command.bornwithscars.remove", traitName);
                        int changed = 0;

                        for (ServerPlayer player : targets) {
                            if (TraitHelper.setTrait(player, trait, false)) {
                                changed++;
                                notifyTarget(ctx.getSource(), player, successMsg);
                            } else if (targets.size() == 1) {
                                ctx.getSource().sendFailure(Component.translatable("command.bornwithscars.does_not_have", player.getDisplayName(), traitName));
                                return 0;
                            }
                        }

                        if (changed == 0) {
                            ctx.getSource().sendFailure(Component.translatable("command.bornwithscars.does_not_have_all", traitName));
                            return 0;
                        }

                        ctx.getSource().sendSuccess(() -> successMsg, true);
                        return changed;
                    }))))
        );
    }
}
