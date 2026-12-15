package net.mcreator.bornwithscars.procedures;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;

public class BWSResetProcedureProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		ResetAllPerksProcedure.execute(entity);
		if (entity instanceof Player _player && !_player.level().isClientSide())
			_player.displayClientMessage(Component.literal(Component.translatable("command.bornwithscars.reset").getString()), false);
	}
}
