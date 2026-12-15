package net.mcreator.bornwithscars;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.DamageTypeTags;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

@Mod.EventBusSubscriber
public class CombatAndXpHandler {

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            // 1. Урон от падения
            if (event.getSource().is(DamageTypeTags.IS_FALL)) {
                if (vars.perk_fall_damage_resistance_up && BWSConfig.isEnabled("fall_damage_resistance_up")) {
                    double val = BWSConfig.getValue("fall_damage_resistance_up");
                    event.setAmount((float) (event.getAmount() * Math.max(0.0, 1.0 - val)));
                }
                if (vars.perk_fall_damage_resistance_down && BWSConfig.isEnabled("fall_damage_resistance_down")) {
                    double val = BWSConfig.getValue("fall_damage_resistance_down");
                    event.setAmount((float) (event.getAmount() * (1.0 + val)));
                }
            }

            // 2. Урон от огня
            if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
                if (vars.perk_fire_damage_resistance_up && BWSConfig.isEnabled("fire_damage_resistance_up")) {
                    double val = BWSConfig.getValue("fire_damage_resistance_up");
                    event.setAmount((float) (event.getAmount() * Math.max(0.0, 1.0 - val)));
                }
                if (vars.perk_fire_damage_resistance_down && BWSConfig.isEnabled("fire_damage_resistance_down")) {
                    double val = BWSConfig.getValue("fire_damage_resistance_down");
                    event.setAmount((float) (event.getAmount() * (1.0 + val)));
                }
            }
        });
    }

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        if (!event.isVanillaCritical()) return;
        Player player = event.getEntity();

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (vars.perk_critical_damage_dealt_up && BWSConfig.isEnabled("critical_damage_dealt_up")) {
                event.setDamageModifier((float) BWSConfig.getValue("critical_damage_dealt_up"));
            }
        });
    }

    @SubscribeEvent
    public static void onPickupXp(PlayerXpEvent.PickupXp event) {
        Player player = event.getEntity();
        var orb = event.getOrb();
        if (orb.value <= 0) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            double mult = 1.0;
            if (vars.perk_xp_gain_up && BWSConfig.isEnabled("xp_gain_up")) {
                mult += BWSConfig.getValue("xp_gain_up");
            }
            if (vars.perk_xp_gain_down && BWSConfig.isEnabled("xp_gain_down")) {
                mult = Math.max(0.0, mult - BWSConfig.getValue("xp_gain_down"));
            }
            if (mult == 1.0) return;

            double exact = orb.value * mult + player.getPersistentData().getDouble("bws_xp_remainder");
            int finalXp = (int) Math.floor(exact);
            player.getPersistentData().putDouble("bws_xp_remainder", exact - finalXp);
            orb.value = finalXp;
        });
    }
}
