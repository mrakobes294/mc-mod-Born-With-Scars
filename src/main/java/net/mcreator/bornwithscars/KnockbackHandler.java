package net.mcreator.bornwithscars;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraft.world.entity.player.Player;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

@Mod.EventBusSubscriber
public class KnockbackHandler {
    @SubscribeEvent
    public static void onKnockback(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player player) {
            player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
                if (vars.perk_knockback_resistance_up && BWSConfig.isEnabled("knockback_resistance_up")) {
                    double val = BWSConfig.getValue("knockback_resistance_up");
                    event.setStrength((float) (event.getStrength() * Math.max(0.0, 1.0 - val)));
                }
                if (vars.perk_knockback_resistance_down && BWSConfig.isEnabled("knockback_resistance_down")) {
                    double val = BWSConfig.getValue("knockback_resistance_down");
                    event.setStrength((float) (event.getStrength() * (1.0 + val)));
                }
            });
        }
    }
}
