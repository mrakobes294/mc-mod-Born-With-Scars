CurseForge - https://www.curseforge.com/minecraft/mc-mods/born-with-scars

Modrinth - https://modrinth.com/mod/born-with-scars

# Born With Scars: Survivor Traits

A Minecraft 1.20.1 (Forge) mod inspired by *Project Zomboid*. Customize your character before starting your journey by balancing positive and negative traits.

> [!NOTE]
> **Looking for documentation for a specific mod version?**  
> This main `README` always reflects the **latest version** (`v1.2.0`).  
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

## 🆔 Trait IDs & Keys Reference

Use either the **Numeric ID** or the **Config Key** in `/bws add` and `/bws remove` commands (tab-completion suggests keys with localized tooltips).

### Positive Traits

| ID | Config Key | English Name | Russian Name |
| :-: | :--- | :--- | :--- |
| `0` | `all_damage_resistance_up` | Rhino Toughness | Стойкость носорога |
| `2` | `move_speed_up` | Light Step | Лёгкость шага |
| `4` | `all_damage_dealt_up` | Born Killer | Прирождённый убийца |
| `6` | `max_health_up` | Strong Heart | Крепкое сердце |
| `8` | `hunger_rate_down` | Tortoise Metabolism | Черепаший метаболизм |
| `10` | `knockback_resistance_up` | Knight's Stance | Рыцарская стойка |
| `12` | `swim_speed_up` | Galley Escapee | Беглец с галер |
| `14` | `interaction_range_up` | Long-Armed | Рукастый |
| `16` | `attack_speed_up` | Nimble Brawler | Проворный драчун |
| `18` | `fall_damage_resistance_up` | Cat Paws | Кошачьи лапки |
| `20` | `fire_damage_resistance_up` | Fire-Hardened | Закалённый огнём |
| `22` | `xp_gain_up` | Soul-Drinker | Поглотитель душ |
| `24` | `critical_damage_dealt_up` | Executioner's Might | Палаческая мощь |
| `25` | `jump_height_up` | Spring-Legged | Пружинистые ноги |
| `27` | `sneak_speed_up` | Tomb Raider | Расхититель гробниц |
| `29` | `pickup_radius_up` | Scavenger | Барахольщик-собиратель |
| `31` | `mining_speed_up` | Hard-Labor Bred | Привыкший к каторге |
| `33` | `oxygen_capacity_up` | Pearl Diver | Искатель жемчуга |
| `34` | `magic_damage_resistance_up` | Prayer-Kept | Хранимый молитвой |
| `36` | `meat_saturation_up` | Predator's Stomach | Желудок хищника |
| `37` | `horseman` | Beloved Rider | Любимый наездник |

### Negative Traits

| ID | Config Key | English Name | Russian Name |
| :-: | :--- | :--- | :--- |
| `1` | `all_damage_resistance_down` | Glass Body | Стеклянное тело |
| `3` | `move_speed_down` | Weary Step | Уставший шаг |
| `5` | `all_damage_dealt_down` | Pacifist | Пацифист |
| `7` | `max_health_down` | Weak Heart | Хилое сердце |
| `9` | `hunger_rate_up` | Heavy Eater | Знатный обжора |
| `11` | `knockback_resistance_down` | Buckling Stance | Подкошенная стойка |
| `13` | `swim_speed_down` | Dog-Paddler | Гребущий по-собачьи |
| `15` | `interaction_range_down` | Short-Armed | Короткие руки |
| `17` | `attack_speed_down` | Sluggish Fighter | Ленивый боец |
| `19` | `fall_damage_resistance_down` | Crystal Heels | Хрустальные пятки |
| `21` | `fire_damage_resistance_down` | Pyrophobic | Огнебоязнь |
| `23` | `xp_gain_down` | Soul-Parter | Упокоитель душ |
| `26` | `jump_height_down` | Unbending Knees | Несгибаемые колени |
| `28` | `sneak_speed_down` | Stiff-Backed | Негнущаяся спина |
| `30` | `pickup_radius_down` | Picky Scavenger | Брезгливый собиратель |
| `32` | `mining_speed_down` | Soft-Handed | Белоручка |
| `35` | `magic_damage_resistance_down` | Long-Cursed | Давно проклятый |
| `38` | `deaf` | Deaf | Глухой |

## 🛠️ Developer & Contributor Notes

This project is built with **MCreator 2023.4 (Minecraft 1.20.1 / Forge 47.2.0)** combined with custom Java classes. If you plan to modify the codebase or build an addon, keep these project-specific design choices in mind:

* **Custom Localization Pipeline (`lang_backup/`):** Do **not** edit translations inside MCreator's built-in Localization tab or directly in `src/main/resources/assets/bornwithscars/lang/` — MCreator overwrites those files on code regeneration. Instead, edit `lang_backup/en_us.json` and `lang_backup/ru_ru.json` in the project root. A custom `processResources` hook at the bottom of `build.gradle` automatically copies them into the compiled `.jar`.
* **Hybrid Trait Execution (Procedures + Event Handlers):**
  * Attribute-based traits (health, speed, attack speed, reach, knockback) and lifecycle triggers (join, reset, death) are handled through locked Java procedures (`ApplyPassivePerks`, `OpenPerksMenu`, etc.).
  * Complex event-driven mechanics are separated into standalone `@Mod.EventBusSubscriber` Java classes (`CombatAndXpHandler`, `MovementAndUtilityHandler`, etc.) that read player capability flags (`BornWithScarsModVariables`) and query `BWSConfig` directly.
* **Locked GUI Class (`PerksGUIScreen.java`):** The selection screen (`PerksGUIScreen`) is completely custom-written and locked against MCreator regeneration. Any UI layout, tooltip wrapping, or rendering changes must be made directly in Java.
* **Server-Synced Config (`BWSConfig.java`):** Registered as `ModConfig.Type.SERVER` (`bornwithscars-server.toml`) on `FMLConstructModEvent`. All trait costs, multipliers, and mutual exclusion lists are read dynamically at runtime, so server changes automatically propagate to clients without custom sync packets.
* **Centralized Trait Registry & Helper (`TraitRegistry.java` & `TraitHelper.java`):** All 39 traits are mapped in `TraitRegistry` (`BY_ID` and `BY_KEY` with getter/setter lambdas and exclusion checks). Use `TraitHelper` (`getActiveTraits`, `setTrait`) when querying or modifying traits programmatically — it automatically syncs `BornWithScarsModVariables` and recalculates passive attributes.
* **Custom Brigadier Commands (`BWSCommand.java`) & Locked Procedures:** Command registration (`/bws`) is handled manually via `RegisterCommandsEvent` with dynamic tab-completion tooltips. Core lifecycle procedures (`BWSChooseProcedure`, `BWSPointsProcedure`, `BWSResetProcedure`, `ResetAllPerksProcedure`, etc.) are written in pure Java and locked in MCreator to prevent code-gen overwrites.
* **Locked GUI Class (`PerksGUIScreen.java`):** The selection screen (`PerksGUIScreen`) is completely custom-written and locked against MCreator regeneration. It handles dynamic font scaling for long localized trait names, suppresses vanilla tutorial toasts while open, and manages tooltip wrapping and rendering directly in Java.