package net.mcreator.bornwithscars.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

public class BWSResetProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		ResetAllPerksProcedure.execute(entity);
		entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
			capability.has_chosen_perks = false;
			capability.syncPlayerVariables(entity);
		});
	}
}
