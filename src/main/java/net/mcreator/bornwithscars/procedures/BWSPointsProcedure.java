package net.mcreator.bornwithscars.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;

import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.DoubleArgumentType;

public class BWSPointsProcedure {
	public static void execute(CommandContext<CommandSourceStack> arguments, Entity entity) {
		if (entity == null)
			return;
		double _setval = Math.max(0, Math.min(10000, DoubleArgumentType.getDouble(arguments, "desired_starting_perk_points")));
		entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
			capability.desired_starting_perk_points = _setval;
			capability.starting_perk_points = _setval;
			capability.syncPlayerVariables(entity);
		});
	}
}
