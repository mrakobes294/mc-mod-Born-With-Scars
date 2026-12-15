package net.mcreator.bornwithscars.procedures;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

public class OnPlaySelectedProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if ((entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new BornWithScarsModVariables.PlayerVariables())).perk_points >= 0) {
			{
				boolean _setval = true;
				entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
					capability.has_chosen_perks = _setval;
					capability.syncPlayerVariables(entity);
				});
			}
			ApplyPassivePerksProcedure.execute(entity);
			if (entity instanceof Player _player)
				_player.closeContainer();
		}
	}
}
