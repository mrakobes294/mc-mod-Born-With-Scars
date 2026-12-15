package net.mcreator.bornwithscars.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;

import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber
public class AllDamageResistanceUpEffectProcedure {
	@SubscribeEvent
	public static void onEntityAttacked(LivingHurtEvent event) {
		if (event != null && event.getEntity() != null) {
			execute(event, event.getEntity());
		}
	}

	public static void execute(Entity entity) {
		execute(null, entity);
	}

	private static void execute(@Nullable Event event, Entity entity) {
		if (entity == null)
			return;
		if (entity instanceof Player && (entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new BornWithScarsModVariables.PlayerVariables())).perk_all_damage_resistance_up) {
			if (event instanceof net.minecraftforge.event.entity.living.LivingHurtEvent hurtEvent && net.mcreator.bornwithscars.BWSConfig.isEnabled("all_damage_resistance_up")) {
				double val = net.mcreator.bornwithscars.BWSConfig.getValue("all_damage_resistance_up");
				hurtEvent.setAmount((float) (hurtEvent.getAmount() * Math.max(0.0, 1.0 - val)));
			}
		}
	}
}
