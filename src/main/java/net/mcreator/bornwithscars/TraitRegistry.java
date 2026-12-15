package net.mcreator.bornwithscars;

import net.mcreator.bornwithscars.network.BornWithScarsModVariables.PlayerVariables;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class TraitRegistry {
	public record TraitDef(
		int id,
		String key,
		boolean isPositive,
		Predicate<PlayerVariables> getter,
		BiConsumer<PlayerVariables, Boolean> setter
	) {
		public boolean isEnabled() { return BWSConfig.isEnabled(key); }
		public int getCost() { return BWSConfig.getCost(key); }
	}

	public static final Map<Integer, TraitDef> BY_ID = new LinkedHashMap<>();
	public static final Map<String, TraitDef> BY_KEY = new LinkedHashMap<>();

	private static void register(int id, String key, boolean isPositive, Predicate<PlayerVariables> getter, BiConsumer<PlayerVariables, Boolean> setter) {
		TraitDef def = new TraitDef(id, key, isPositive, getter, setter);
		BY_ID.put(id, def);
		BY_KEY.put(key, def);
	}

	public static boolean hasConflict(PlayerVariables vars, TraitDef trait) {
		for (String exKey : BWSConfig.getExclusions(trait.key())) {
			TraitDef ex = BY_KEY.get(exKey);
			if (ex != null && ex.getter().test(vars)) return true;
		}
		for (TraitDef other : BY_ID.values()) {
			if (other.getter().test(vars) && BWSConfig.getExclusions(other.key()).contains(trait.key())) {
				return true;
			}
		}
		return false;
	}

	static {
		register(0, "all_damage_resistance_up",   true,  v -> v.perk_all_damage_resistance_up,   (v, b) -> v.perk_all_damage_resistance_up = b);
		register(1, "all_damage_resistance_down", false, v -> v.perk_all_damage_resistance_down, (v, b) -> v.perk_all_damage_resistance_down = b);
		register(2, "move_speed_up",              true,  v -> v.perk_move_speed_up,              (v, b) -> v.perk_move_speed_up = b);
		register(3, "move_speed_down",            false, v -> v.perk_move_speed_down,            (v, b) -> v.perk_move_speed_down = b);
		register(4, "all_damage_dealt_up",        true,  v -> v.perk_all_damage_dealt_up,        (v, b) -> v.perk_all_damage_dealt_up = b);
		register(5, "all_damage_dealt_down",      false, v -> v.perk_all_damage_dealt_down,      (v, b) -> v.perk_all_damage_dealt_down = b);
		register(6, "max_health_up",              true,  v -> v.perk_max_health_up,              (v, b) -> v.perk_max_health_up = b);
		register(7, "max_health_down",            false, v -> v.perk_max_health_down,            (v, b) -> v.perk_max_health_down = b);
		register(8, "hunger_rate_down",           true,  v -> v.perk_hunger_rate_down,           (v, b) -> v.perk_hunger_rate_down = b);
		register(9, "hunger_rate_up",             false, v -> v.perk_hunger_rate_up,             (v, b) -> v.perk_hunger_rate_up = b);
		register(10, "knockback_resistance_up",   true,  v -> v.perk_knockback_resistance_up,   (v, b) -> v.perk_knockback_resistance_up = b);
		register(11, "knockback_resistance_down", false, v -> v.perk_knockback_resistance_down, (v, b) -> v.perk_knockback_resistance_down = b);
		register(12, "swim_speed_up",             true,  v -> v.perk_swim_speed_up,             (v, b) -> v.perk_swim_speed_up = b);
		register(13, "swim_speed_down",           false, v -> v.perk_swim_speed_down,           (v, b) -> v.perk_swim_speed_down = b);
		register(14, "interaction_range_up",      true,  v -> v.perk_interaction_range_up,      (v, b) -> v.perk_interaction_range_up = b);
		register(15, "interaction_range_down",    false, v -> v.perk_interaction_range_down,    (v, b) -> v.perk_interaction_range_down = b);
		register(16, "attack_speed_up",           true,  v -> v.perk_attack_speed_up,           (v, b) -> v.perk_attack_speed_up = b);
		register(17, "attack_speed_down",         false, v -> v.perk_attack_speed_down,         (v, b) -> v.perk_attack_speed_down = b);
		register(18, "fall_damage_resistance_up",   true,  v -> v.perk_fall_damage_resistance_up,   (v, b) -> v.perk_fall_damage_resistance_up = b);
		register(19, "fall_damage_resistance_down", false, v -> v.perk_fall_damage_resistance_down, (v, b) -> v.perk_fall_damage_resistance_down = b);
		register(20, "fire_damage_resistance_up",   true,  v -> v.perk_fire_damage_resistance_up,   (v, b) -> v.perk_fire_damage_resistance_up = b);
		register(21, "fire_damage_resistance_down", false, v -> v.perk_fire_damage_resistance_down, (v, b) -> v.perk_fire_damage_resistance_down = b);
		register(22, "xp_gain_up",                  true,  v -> v.perk_xp_gain_up,                  (v, b) -> v.perk_xp_gain_up = b);
		register(23, "xp_gain_down",                false, v -> v.perk_xp_gain_down,                (v, b) -> v.perk_xp_gain_down = b);
		register(24, "critical_damage_dealt_up",    true,  v -> v.perk_critical_damage_dealt_up,    (v, b) -> v.perk_critical_damage_dealt_up = b);
		register(25, "jump_height_up",      true,  v -> v.perk_jump_height_up,      (v, b) -> v.perk_jump_height_up = b);
		register(26, "jump_height_down",    false, v -> v.perk_jump_height_down,    (v, b) -> v.perk_jump_height_down = b);
		register(27, "sneak_speed_up",      true,  v -> v.perk_sneak_speed_up,      (v, b) -> v.perk_sneak_speed_up = b);
		register(28, "sneak_speed_down",    false, v -> v.perk_sneak_speed_down,    (v, b) -> v.perk_sneak_speed_down = b);
		register(29, "pickup_radius_up",    true,  v -> v.perk_pickup_radius_up,    (v, b) -> v.perk_pickup_radius_up = b);
		register(30, "pickup_radius_down",  false, v -> v.perk_pickup_radius_down,  (v, b) -> v.perk_pickup_radius_down = b);
		register(31, "mining_speed_up",     true,  v -> v.perk_mining_speed_up,     (v, b) -> v.perk_mining_speed_up = b);
		register(32, "mining_speed_down",   false, v -> v.perk_mining_speed_down,   (v, b) -> v.perk_mining_speed_down = b);
		register(33, "oxygen_capacity_up",  true,  v -> v.perk_oxygen_capacity_up,  (v, b) -> v.perk_oxygen_capacity_up = b);
		register(34, "magic_damage_resistance_up",   true,  v -> v.perk_magic_damage_resistance_up,   (v, b) -> v.perk_magic_damage_resistance_up = b);
		register(35, "magic_damage_resistance_down", false, v -> v.perk_magic_damage_resistance_down, (v, b) -> v.perk_magic_damage_resistance_down = b);
		register(36, "meat_saturation_up",           true,  v -> v.perk_meat_saturation_up,           (v, b) -> v.perk_meat_saturation_up = b);
		register(37, "horseman",                     true,  v -> v.perk_horseman,                     (v, b) -> v.perk_horseman = b);
		register(38, "deaf",                         false, v -> v.perk_deaf,                         (v, b) -> v.perk_deaf = b);
	}
}
