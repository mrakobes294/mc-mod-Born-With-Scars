package net.mcreator.bornwithscars.procedures;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

public class ResetAllPerksProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof Player) {
			if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
				var speed = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
				if (speed != null) {
					speed.removeModifier(java.util.UUID.fromString("a1b2c3d4-1111-2222-3333-444455556666"));
					speed.removeModifier(java.util.UUID.fromString("b1b2c3d4-1111-2222-3333-444455556667"));
				}
				var hp = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
				if (hp != null) {
					hp.removeModifier(java.util.UUID.fromString("c1b2c3d4-1111-2222-3333-444455556668"));
					hp.removeModifier(java.util.UUID.fromString("d1b2c3d4-1111-2222-3333-444455556669"));
					if (living.getHealth() > living.getMaxHealth())
						living.setHealth(living.getMaxHealth());
				}
				var swim = living.getAttribute(net.minecraftforge.common.ForgeMod.SWIM_SPEED.get());
				if (swim != null) {
					swim.removeModifier(java.util.UUID.fromString("e1b2c3d4-1111-2222-3333-444455556670"));
					swim.removeModifier(java.util.UUID.fromString("f1b2c3d4-1111-2222-3333-444455556671"));
				}
				var blockReach = living.getAttribute(net.minecraftforge.common.ForgeMod.BLOCK_REACH.get());
				if (blockReach != null) {
					blockReach.removeModifier(java.util.UUID.fromString("11b2c3d4-1111-2222-3333-444455556672"));
					blockReach.removeModifier(java.util.UUID.fromString("13b2c3d4-1111-2222-3333-444455556674"));
				}
				var entityReach = living.getAttribute(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get());
				if (entityReach != null) {
					entityReach.removeModifier(java.util.UUID.fromString("12b2c3d4-1111-2222-3333-444455556673"));
					entityReach.removeModifier(java.util.UUID.fromString("14b2c3d4-1111-2222-3333-444455556675"));
				}
				var atkSpeed = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
				if (atkSpeed != null) {
					atkSpeed.removeModifier(java.util.UUID.fromString("15b2c3d4-1111-2222-3333-444455556676"));
					atkSpeed.removeModifier(java.util.UUID.fromString("16b2c3d4-1111-2222-3333-444455556677"));
				}
			}
			entity.getCapability(net.mcreator.bornwithscars.network.BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
				for (var trait : net.mcreator.bornwithscars.TraitRegistry.BY_ID.values()) {
					trait.setter().accept(vars, false);
				}
				vars.syncPlayerVariables(entity);
			});
		}
	}
}
