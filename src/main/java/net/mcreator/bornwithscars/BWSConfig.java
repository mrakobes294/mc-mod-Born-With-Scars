package net.mcreator.bornwithscars;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BWSConfig {
	public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
	public static final ForgeConfigSpec SPEC;

	public static final ForgeConfigSpec.DoubleValue STARTING_POINTS;
	public static final Map<String, TraitConfig> TRAITS = new LinkedHashMap<>();

	public record TraitConfig(
		ForgeConfigSpec.BooleanValue enabled,
		ForgeConfigSpec.IntValue cost,
		ForgeConfigSpec.DoubleValue value,
		ForgeConfigSpec.DoubleValue value2,
		ForgeConfigSpec.DoubleValue value3,
		ForgeConfigSpec.ConfigValue<List<? extends String>> exclusions
	) {}

	private static void register(String key, int defaultCost, double defaultValue, String valueComment, List<String> defaultExclusions) {
		register(key, defaultCost, defaultValue, valueComment, null, null, null, null, defaultExclusions);
	}

	private static void register(String key, int defaultCost,
								 double defaultValue, String valueComment,
								 Double defaultValue2, String value2Comment,
								 Double defaultValue3, String value3Comment,
								 List<String> defaultExclusions) {
		BUILDER.push(key);
		var enabled = BUILDER.comment("Enable or disable this trait").define("enabled", true);
		var cost = BUILDER.comment("Point cost (positive = costs points, negative = grants points)").defineInRange("cost", defaultCost, -10000, 10000);
		var value = BUILDER.comment(valueComment).defineInRange("value", defaultValue, -10000.0, 10000.0);
		var value2 = defaultValue2 != null ? BUILDER.comment(value2Comment).defineInRange("value2", defaultValue2, -10000.0, 10000.0) : null;
		var value3 = defaultValue3 != null ? BUILDER.comment(value3Comment).defineInRange("value3", defaultValue3, -10000.0, 10000.0) : null;
		var exclusions = BUILDER.comment("List of trait keys mutually exclusive with this trait").defineListAllowEmpty("exclusions", () -> defaultExclusions, o -> o instanceof String);
		BUILDER.pop();
		TRAITS.put(key, new TraitConfig(enabled, cost, value, value2, value3, exclusions));
	}

	public static boolean isEnabled(String key) { return TRAITS.containsKey(key) && TRAITS.get(key).enabled().get(); }
	public static int getCost(String key) { return TRAITS.containsKey(key) ? TRAITS.get(key).cost().get() : 0; }
	public static double getValue(String key) { return TRAITS.containsKey(key) ? TRAITS.get(key).value().get() : 0.0; }
	public static double getValue2(String key) {
		var t = TRAITS.get(key);
		return (t != null && t.value2() != null) ? t.value2().get() : 0.0;
	}
	public static double getValue3(String key) {
		var t = TRAITS.get(key);
		return (t != null && t.value3() != null) ? t.value3().get() : 0.0;
	}
	public static List<? extends String> getExclusions(String key) { return TRAITS.containsKey(key) ? TRAITS.get(key).exclusions().get() : List.of(); }

	static {
		BUILDER.push("General");
		STARTING_POINTS = BUILDER.comment("Default starting perk points for new players").defineInRange("starting_points", 0.0, 0.0, 10000.0);
		BUILDER.pop();

		BUILDER.push("Traits");
		register("all_damage_resistance_up", 8, 0.15, "Incoming damage reduction multiplier (0.15 = -15%)", List.of("all_damage_resistance_down"));
		register("all_damage_resistance_down", -8, 0.15, "Incoming damage increase multiplier (0.15 = +15%)", List.of("all_damage_resistance_up"));
		register("move_speed_up", 6, 0.25, "Movement speed bonus multiplier (0.25 = +25%)", List.of("move_speed_down", "sneak_speed_down"));
		register("move_speed_down", -8, 0.25, "Movement speed penalty multiplier (0.25 = -25%)", List.of("move_speed_up"));
		register("all_damage_dealt_up", 8, 0.20, "Outgoing damage bonus multiplier (0.20 = +20%)", List.of("all_damage_dealt_down"));
		register("all_damage_dealt_down", -8, 0.20, "Outgoing damage penalty multiplier (0.20 = -20%)", List.of("all_damage_dealt_up"));
		register("max_health_up", 4, 4.0, "Max health bonus in HP (4.0 = 2 hearts)", List.of("max_health_down"));
		register("max_health_down", -4, 4.0, "Max health penalty in HP (4.0 = 2 hearts)", List.of("max_health_up"));
		register("hunger_rate_down", 2, 0.33, "Food exhaustion reduction multiplier (0.33 = -33%)", List.of("hunger_rate_up"));
		register("hunger_rate_up", -4, 0.50, "Food exhaustion increase multiplier (0.50 = +50%)", List.of("hunger_rate_down"));
		register("knockback_resistance_up", 3, 0.50, "Knockback reduction multiplier (0.50 = -50%)", List.of("knockback_resistance_down"));
		register("knockback_resistance_down", -6, 2.0, "Knockback increase multiplier (2.0 = +200%)", List.of("knockback_resistance_up"));
		register("swim_speed_up", 3, 0.33, "Swim speed bonus multiplier (0.33 = +33%)", List.of("swim_speed_down"));
		register("swim_speed_down", -3, 0.33, "Swim speed penalty multiplier (0.33 = -33%)", List.of("swim_speed_up"));
		register("interaction_range_up", 11, 1.5, "Block and entity reach bonus in blocks (1.5 = +1.5 blocks)", List.of("interaction_range_down"));
		register("interaction_range_down", -13, 1.0, "Block and entity reach penalty in blocks (1.0 = -1.0 block)", List.of("interaction_range_up"));
		register("attack_speed_up", 4, 0.25, "Attack speed bonus multiplier (0.25 = +25%)", List.of("attack_speed_down"));
		register("attack_speed_down", -4, 0.25, "Attack speed penalty multiplier (0.25 = -25%)", List.of("attack_speed_up"));
		register("fall_damage_resistance_up", 5, 0.33, "Fall damage reduction multiplier (0.33 = -33%)", List.of("fall_damage_resistance_down"));
		register("fall_damage_resistance_down", -5, 0.33, "Fall damage increase multiplier (0.33 = +33%)", List.of("fall_damage_resistance_up"));
		register("fire_damage_resistance_up", 5, 0.33, "Fire damage reduction multiplier (0.33 = -33%)", List.of("fire_damage_resistance_down"));
		register("fire_damage_resistance_down", -5, 0.33, "Fire damage increase multiplier (0.33 = +33%)", List.of("fire_damage_resistance_up"));
		register("xp_gain_up", 10, 0.50, "Experience gain bonus multiplier (0.50 = +50%)", List.of("xp_gain_down"));
		register("xp_gain_down", -10, 0.50, "Experience gain penalty multiplier (0.50 = -50%)", List.of("xp_gain_up"));
		register("critical_damage_dealt_up", 12, 2.0, "Critical hit damage multiplier (vanilla default is 1.5)", List.of());
		register("jump_height_up", 4, 0.25, "Extra upward jump velocity (0.25 gives ~+2.0 blocks jump height)", List.of("jump_height_down"));
		register("jump_height_down", -16, 0.18, "Jump velocity penalty (0.18 reduces jump to ~0.50 blocks, half-slab only)", List.of("jump_height_up"));
		register("sneak_speed_up", 1, 0.25, "Sneaking movement speed bonus multiplier (0.25 = +25%)", List.of("sneak_speed_down"));
		register("sneak_speed_down", -2, 0.25, "Sneaking movement speed penalty multiplier (0.25 = -25%)", List.of("sneak_speed_up", "move_speed_up"));
		register("pickup_radius_up", 1, 1.5, "Extra item pickup radius in blocks (1.5 = +1.5 blocks)", List.of("pickup_radius_down"));
		register("pickup_radius_down", -1, 0.6, "Item pickup radius reduction in blocks (0.6 = leaves 0.4 blocks reach)", List.of("pickup_radius_up"));
		register("mining_speed_up", 8, 0.50, "Block mining speed bonus multiplier (0.50 = +50%)", List.of("mining_speed_down"));
		register("mining_speed_down", -8, 0.50, "Block mining speed penalty multiplier (0.50 = -50%)", List.of("mining_speed_up"));
		register("oxygen_capacity_up", 3, 0.50, "Underwater breath duration bonus multiplier (0.50 = +50%)", List.of());
		register("magic_damage_resistance_up", 5, 0.33, "Magic damage reduction multiplier (0.33 = -33%)", List.of("magic_damage_resistance_down"));
		register("magic_damage_resistance_down", -5, 0.33, "Magic damage increase multiplier (0.33 = +33%)", List.of("magic_damage_resistance_up"));
		register("meat_saturation_up", 2, 0.75, "Raw meat restoration efficiency relative to cooked meat (0.75 = 75% of cooked stats, no hunger debuff)", List.of());
		register("horseman", 3,
			0.15, "Mount movement speed bonus multiplier (0.15 = +15%)",
			0.25, "Mount max health bonus multiplier (0.25 = +25%)",
			0.15, "Mount jump strength bonus multiplier (0.15 gives ~+30% jump height)",
			List.of());
		register("deaf", -13, 1.0, "Mutes all world sounds except music and UI (1.0 = full)", List.of());
		BUILDER.pop();

		SPEC = BUILDER.build();
	}

	@SubscribeEvent
	public static void register(FMLConstructModEvent event) {
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC, "bornwithscars-common.toml");
	}
}
