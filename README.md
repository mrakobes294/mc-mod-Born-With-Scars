CurseForge - https://www.curseforge.com/minecraft/mc-mods/born-with-scars

Modrinth - https://modrinth.com/mod/born-with-scars

# Born With Scars: Survivor Traits

A Minecraft 1.20.1 (Forge) mod inspired by *Project Zomboid*. Customize your character before starting your journey by balancing positive and negative traits.

> [!NOTE]
> **Looking for documentation for a specific mod version?**  
> This main `README` always reflects the **latest version** (`v1.0.0`).  
> If you are playing on an older release or building a modpack around a specific version, check the **[Releases](../../releases)** page — each release tag preserves the exact trait list and configuration guide for that version.

---

## 📋 Default Traits List

> **Note:** All values below reflect the default configuration. Positive cost values (`cost > 0`) spend trait points, while negative cost values (`cost < 0`) grants trait points.
Each trait is configured under its own `[Traits.<trait_id>]` sub-table using its Config ID from the tables above:

```toml
[Traits.all_damage_resistance_up]
	# Enable or disable this trait
	enabled = true
	# Point cost (positive = costs points, negative = grants points)
	# Range: -10000 ~ 10000
	cost = 8
	# Incoming damage reduction multiplier (0.15 = -15%)
	# Range: -10000.0 ~ 10000.0
	value = 0.15
	# List of trait keys mutually exclusive with this trait
	exclusions = ["all_damage_resistance_down"]
```

* **`enabled`**: Set to `false` to hide and disable the trait in the selection menu.
* **`cost`**: Controls point economy:
  * **Positive numbers** (e.g., `8`): The trait costs points to buy.
  * **Negative numbers** (e.g., `-8`): Picking the trait grants points to spend elsewhere.
  * **`0`**: Makes the trait completely free.
* **`value`** (and `value2`, `value3` for `horseman`): Adjusts the numerical strength of the trait. Check the inline comment above `value` in the `.toml` file to see whether it acts as a percentage multiplier (`0.20` = `20%`) or a flat number (`4.0` = `4 HP` / `2 hearts`).
* **`exclusions`**: A list of trait Config IDs (`["id_1", "id_2"]`) that cannot be equipped alongside this trait. Leave empty (`[]`) to allow any combination.

## 🛠️ Developer & Contributor Notes

This project is built with **MCreator 2023.4 (Minecraft 1.20.1 / Forge 47.2.0)** combined with custom Java classes. If you plan to modify the codebase or build an addon, keep these project-specific design choices in mind:

* **Custom Localization Pipeline (`lang_backup/`):** Do **not** edit translations inside MCreator's built-in Localization tab or directly in `src/main/resources/assets/bornwithscars/lang/` — MCreator overwrites those files on code regeneration. Instead, edit `lang_backup/en_us.json` and `lang_backup/ru_ru.json` in the project root. A custom `processResources` hook at the bottom of `build.gradle` automatically copies them into the compiled `.jar`.
* **Hybrid Trait Execution (Procedures + Event Handlers):**
  * Attribute-based traits (health, speed, attack speed, reach, knockback) and lifecycle triggers (join, reset, death) are handled through MCreator procedures (`ApplyPassivePerks`, `OpenPerksMenu`, etc.).
  * Complex event-driven mechanics are separated into standalone `@Mod.EventBusSubscriber` Java classes (`CombatAndXpHandler`, `MovementAndUtilityHandler`, etc.) that read player capability flags (`BornWithScarsModVariables`) and query `BWSConfig` directly.
* **Locked GUI Class (`PerksGUIScreen.java`):** The selection screen (`PerksGUIScreen`) is completely custom-written and locked against MCreator regeneration. Any UI layout, tooltip wrapping, or rendering changes must be made directly in Java.
* **Server-Synced Config (`BWSConfig.java`):** Registered as `ModConfig.Type.SERVER` (`bornwithscars-server.toml`) on `FMLConstructModEvent`. All trait costs, multipliers, and mutual exclusion lists are read dynamically at runtime, so server changes automatically propagate to clients without custom sync packets.
