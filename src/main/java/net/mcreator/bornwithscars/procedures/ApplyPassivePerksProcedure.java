package net.mcreator.bornwithscars.procedures;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

public class ApplyPassivePerksProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof Player) {
			if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
				var vars = living.getCapability(net.mcreator.bornwithscars.network.BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new net.mcreator.bornwithscars.network.BornWithScarsModVariables.PlayerVariables());
				// 1. move_speed
				var speedAttr = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
				if (speedAttr != null) {
					java.util.UUID speedUpUUID = java.util.UUID.fromString("a1b2c3d4-1111-2222-3333-444455556666");
					speedAttr.removeModifier(speedUpUUID);
					if (vars.perk_move_speed_up && net.mcreator.bornwithscars.BWSConfig.isEnabled("move_speed_up")) {
						speedAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(speedUpUUID, "bws_move_speed_up", net.mcreator.bornwithscars.BWSConfig.getValue("move_speed_up"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
					}
					java.util.UUID speedDownUUID = java.util.UUID.fromString("b1b2c3d4-1111-2222-3333-444455556667");
					speedAttr.removeModifier(speedDownUUID);
					if (vars.perk_move_speed_down && net.mcreator.bornwithscars.BWSConfig.isEnabled("move_speed_down")) {
						speedAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(speedDownUUID, "bws_move_speed_down", -net.mcreator.bornwithscars.BWSConfig.getValue("move_speed_down"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
					}
				}
				// 2. max_health
				var hpAttr = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
				if (hpAttr != null) {
					java.util.UUID hpUpUUID = java.util.UUID.fromString("c1b2c3d4-1111-2222-3333-444455556668");
					hpAttr.removeModifier(hpUpUUID);
					if (vars.perk_max_health_up && net.mcreator.bornwithscars.BWSConfig.isEnabled("max_health_up")) {
						hpAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(hpUpUUID, "bws_max_health_up", net.mcreator.bornwithscars.BWSConfig.getValue("max_health_up"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
						if (living.getMaxHealth() > living.getHealth())
							living.setHealth(living.getMaxHealth());
					}
					java.util.UUID hpDownUUID = java.util.UUID.fromString("d1b2c3d4-1111-2222-3333-444455556669");
					hpAttr.removeModifier(hpDownUUID);
					if (vars.perk_max_health_down && net.mcreator.bornwithscars.BWSConfig.isEnabled("max_health_down")) {
						hpAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(hpDownUUID, "bws_max_health_down", -net.mcreator.bornwithscars.BWSConfig.getValue("max_health_down"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
						if (living.getHealth() > living.getMaxHealth())
							living.setHealth(living.getMaxHealth());
					}
				}
				// 3. swim_speed
				var swimAttr = living.getAttribute(net.minecraftforge.common.ForgeMod.SWIM_SPEED.get());
				if (swimAttr != null) {
					java.util.UUID swimUpUUID = java.util.UUID.fromString("e1b2c3d4-1111-2222-3333-444455556670");
					swimAttr.removeModifier(swimUpUUID);
					if (vars.perk_swim_speed_up && net.mcreator.bornwithscars.BWSConfig.isEnabled("swim_speed_up")) {
						swimAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(swimUpUUID, "bws_swim_speed_up", net.mcreator.bornwithscars.BWSConfig.getValue("swim_speed_up"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
					}
					java.util.UUID swimDownUUID = java.util.UUID.fromString("f1b2c3d4-1111-2222-3333-444455556671");
					swimAttr.removeModifier(swimDownUUID);
					if (vars.perk_swim_speed_down && net.mcreator.bornwithscars.BWSConfig.isEnabled("swim_speed_down")) {
						swimAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(swimDownUUID, "bws_swim_speed_down", -net.mcreator.bornwithscars.BWSConfig.getValue("swim_speed_down"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
					}
				}
				// 4. interaction_range (block_reach + entity_reach)
				var blockReachAttr = living.getAttribute(net.minecraftforge.common.ForgeMod.BLOCK_REACH.get());
				var entityReachAttr = living.getAttribute(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get());
				java.util.UUID reachUpBlockUUID = java.util.UUID.fromString("11b2c3d4-1111-2222-3333-444455556672");
				java.util.UUID reachUpEntityUUID = java.util.UUID.fromString("12b2c3d4-1111-2222-3333-444455556673");
				java.util.UUID reachDownBlockUUID = java.util.UUID.fromString("13b2c3d4-1111-2222-3333-444455556674");
				java.util.UUID reachDownEntityUUID = java.util.UUID.fromString("14b2c3d4-1111-2222-3333-444455556675");
				if (blockReachAttr != null) {
					blockReachAttr.removeModifier(reachUpBlockUUID);
					blockReachAttr.removeModifier(reachDownBlockUUID);
					if (vars.perk_interaction_range_up && net.mcreator.bornwithscars.BWSConfig.isEnabled("interaction_range_up")) {
						blockReachAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(reachUpBlockUUID, "bws_block_reach_up", net.mcreator.bornwithscars.BWSConfig.getValue("interaction_range_up"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
					}
					if (vars.perk_interaction_range_down && net.mcreator.bornwithscars.BWSConfig.isEnabled("interaction_range_down")) {
						blockReachAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(reachDownBlockUUID, "bws_block_reach_down", -net.mcreator.bornwithscars.BWSConfig.getValue("interaction_range_down"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
					}
				}
				if (entityReachAttr != null) {
					entityReachAttr.removeModifier(reachUpEntityUUID);
					entityReachAttr.removeModifier(reachDownEntityUUID);
					if (vars.perk_interaction_range_up && net.mcreator.bornwithscars.BWSConfig.isEnabled("interaction_range_up")) {
						entityReachAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(reachUpEntityUUID, "bws_entity_reach_up", net.mcreator.bornwithscars.BWSConfig.getValue("interaction_range_up"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
					}
					if (vars.perk_interaction_range_down && net.mcreator.bornwithscars.BWSConfig.isEnabled("interaction_range_down")) {
						entityReachAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(reachDownEntityUUID, "bws_entity_reach_down", -net.mcreator.bornwithscars.BWSConfig.getValue("interaction_range_down"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
					}
				}
				// 5. attack_speed
				var atkSpeedAttr = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
				if (atkSpeedAttr != null) {
					java.util.UUID atkUpUUID = java.util.UUID.fromString("15b2c3d4-1111-2222-3333-444455556676");
					atkSpeedAttr.removeModifier(atkUpUUID);
					if (vars.perk_attack_speed_up && net.mcreator.bornwithscars.BWSConfig.isEnabled("attack_speed_up")) {
						atkSpeedAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(atkUpUUID, "bws_attack_speed_up", net.mcreator.bornwithscars.BWSConfig.getValue("attack_speed_up"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
					}
					java.util.UUID atkDownUUID = java.util.UUID.fromString("16b2c3d4-1111-2222-3333-444455556677");
					atkSpeedAttr.removeModifier(atkDownUUID);
					if (vars.perk_attack_speed_down && net.mcreator.bornwithscars.BWSConfig.isEnabled("attack_speed_down")) {
						atkSpeedAttr.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(atkDownUUID, "bws_attack_speed_down", -net.mcreator.bornwithscars.BWSConfig.getValue("attack_speed_down"),
								net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
					}
				}
			}
		}
	}
}
