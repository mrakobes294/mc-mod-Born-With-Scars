package net.mcreator.bornwithscars.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.entity.Entity;

import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber
public class HungerRateUpEffectProcedure {
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			execute(event, event.player);
		}
	}

	public static void execute(Entity entity) {
		execute(null, entity);
	}

	private static void execute(@Nullable Event event, Entity entity) {
		if (entity == null)
			return;
		if ((entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new BornWithScarsModVariables.PlayerVariables())).perk_hunger_rate_up) {
			if (!entity.level().isClientSide() && entity.tickCount % 40 == 0 && net.mcreator.bornwithscars.BWSConfig.isEnabled("hunger_rate_up")) {
				if (entity instanceof net.minecraft.world.entity.player.Player player) {
					float current = player.getFoodData().getExhaustionLevel();
					float last = player.getPersistentData().getFloat("bws_last_exhaustion");
					if (current > last + 0.01f || (current < last && current > 0.01f)) {
						player.causeFoodExhaustion((float) net.mcreator.bornwithscars.BWSConfig.getValue("hunger_rate_up"));
						current = player.getFoodData().getExhaustionLevel();
					}
					player.getPersistentData().putFloat("bws_last_exhaustion", current);
				}
			}
		}
	}
}
