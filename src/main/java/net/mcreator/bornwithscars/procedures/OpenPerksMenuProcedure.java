package net.mcreator.bornwithscars.procedures;

import net.minecraftforge.network.NetworkHooks;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;

import net.mcreator.bornwithscars.world.inventory.PerksGUIMenu;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

import io.netty.buffer.Unpooled;

public class OpenPerksMenuProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		ResetAllPerksProcedure.execute(entity);
		{
			boolean _setval = false;
			entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(capability -> {
				capability.has_chosen_perks = _setval;
				capability.syncPlayerVariables(entity);
			});
		}
		entity.getCapability(net.mcreator.bornwithscars.network.BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
			vars.perk_points = (vars.starting_perk_points >= 0) ? vars.starting_perk_points : net.mcreator.bornwithscars.BWSConfig.STARTING_POINTS.get();
			vars.syncPlayerVariables(entity);
		});
		if (entity instanceof ServerPlayer _ent) {
			BlockPos _bpos = BlockPos.containing(x, y, z);
			NetworkHooks.openScreen((ServerPlayer) _ent, new MenuProvider() {
				@Override
				public Component getDisplayName() {
					return Component.literal("PerksGUI");
				}

				@Override
				public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
					return new PerksGUIMenu(id, inventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(_bpos));
				}
			}, _bpos);
		}
	}
}
