package net.mcreator.bornwithscars;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.SimpleContainer;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

import java.util.UUID;

@Mod.EventBusSubscriber
public class SpecialPerksHandler {
    private static final UUID MOUNT_HP_UUID = UUID.fromString("31b2c3d4-1111-2222-3333-444455556680");
    private static final UUID MOUNT_SPEED_UUID = UUID.fromString("32b2c3d4-1111-2222-3333-444455556681");
    private static final UUID MOUNT_JUMP_UUID = UUID.fromString("33b2c3d4-1111-2222-3333-444455556682");

    // 1. Сопротивление / уязвимость к магическому урону
    @SubscribeEvent
    public static void onMagicHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        var src = event.getSource();
        if (!src.is(DamageTypes.MAGIC) && !src.is(DamageTypes.INDIRECT_MAGIC)) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (vars.perk_magic_damage_resistance_up && BWSConfig.isEnabled("magic_damage_resistance_up")) {
                double val = BWSConfig.getValue("magic_damage_resistance_up");
                event.setAmount((float) (event.getAmount() * Math.max(0.0, 1.0 - val)));
            }
            if (vars.perk_magic_damage_resistance_down && BWSConfig.isEnabled("magic_damage_resistance_down")) {
                double val = BWSConfig.getValue("magic_damage_resistance_down");
                event.setAmount((float) (event.getAmount() * (1.0 + val)));
            }
        });
    }

    // 2. Сыроед: сырое мясо без отравления и почти как приготовленное (не выше жареного)
    @SubscribeEvent
    public static void onEatRawMeat(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        ItemStack stack = event.getItem();
        var food = stack.getFoodProperties(player);
        if (food == null || !food.isMeat()) return;

        // Ищем рецепт жарки в печи: если предмет жарится в еду — значит он сырой!
        var level = player.level();
        var cookedOpt = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SimpleContainer(stack.copyWithCount(1)), level)
                .map(r -> r.getResultItem(level.registryAccess()));
        if (cookedOpt.isEmpty() || cookedOpt.get().getFoodProperties(player) == null) return;

        var cookedFood = cookedOpt.get().getFoodProperties(player);

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (!vars.perk_meat_saturation_up || !BWSConfig.isEnabled("meat_saturation_up")) return;

            // Снимаем отравление голодом от сырой курицы (но не от гнилой плоти)
            if (!stack.is(Items.ROTTEN_FLESH)) {
                player.removeEffect(MobEffects.HUNGER);
            }

            double eff = Math.min(0.95, Math.max(0.1, BWSConfig.getValue("meat_saturation_up")));
            int targetNutrition = (int) Math.round(cookedFood.getNutrition() * eff);
            int extraNutrition = Math.max(0, Math.min(cookedFood.getNutrition() - 1, targetNutrition) - food.getNutrition());

            float rawSatPoints = food.getNutrition() * food.getSaturationModifier() * 2.0f;
            float cookedSatPoints = cookedFood.getNutrition() * cookedFood.getSaturationModifier() * 2.0f;
            float targetSatPoints = Math.min(cookedSatPoints - 0.5f, cookedSatPoints * (float) eff);
            float extraSatPoints = Math.max(0.0f, targetSatPoints - rawSatPoints);

            if (extraNutrition > 0 || extraSatPoints > 0.0f) {
                var foodData = player.getFoodData();
                foodData.setFoodLevel(Math.min(20, foodData.getFoodLevel() + extraNutrition));
                float newSat = Math.min(foodData.getFoodLevel(), foodData.getSaturationLevel() + extraSatPoints);
                foodData.setSaturation(newSat);
            }
        });
    }

    // 3. Наездник: снятие/выдача бонусов при посадке и спешивании
    @SubscribeEvent
    public static void onEntityMount(EntityMountEvent event) {
        if (!(event.getEntityMounting() instanceof Player player)) return;
        if (!(event.getEntityBeingMounted() instanceof LivingEntity mount)) return;

        if (event.isDismounting()) {
            removeMountModifiers(mount);
            return;
        }

        if (event.isMounting()) {
            player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
                if (vars.perk_horseman && BWSConfig.isEnabled("horseman")) {
                    applyMountModifiers(mount);
                }
            });
        }
    }

    @SubscribeEvent
    public static void onMountJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity mount = event.getEntity();
        if (!(mount.getControllingPassenger() instanceof Player player)) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (vars.perk_horseman && BWSConfig.isEnabled("horseman")) {
                double jumpBonus = BWSConfig.getValue3("horseman");
                var mot = mount.getDeltaMovement();
                mount.setDeltaMovement(mot.x, mot.y * (1.0 + jumpBonus), mot.z);
                mount.hurtMarked = true;
            }
        });
    }

    @SubscribeEvent
    public static void onRiderTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        var vehicle = player.getVehicle();
        if (vehicle == null) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            boolean active = vars.perk_horseman && BWSConfig.isEnabled("horseman");
            if (vehicle instanceof LivingEntity mount) {
                if (active) applyMountModifiers(mount);
                else removeMountModifiers(mount);
            } else if (vehicle instanceof Boat boat && active) {
                // Ускорение лодки (+15% к горизонтальной скорости при гребле)
                if (player.zza > 0.01f) {
                    double speedBonus = BWSConfig.getValue("horseman");
                    var mot = boat.getDeltaMovement();
                    double boost = 1.0 + (speedBonus * 0.06);
                    boat.setDeltaMovement(mot.x * boost, mot.y, mot.z * boost);
                }
            }
        });
    }

    private static void applyMountModifiers(LivingEntity mount) {
        double speedBonus = BWSConfig.getValue("horseman");
        double hpBonus = BWSConfig.getValue2("horseman");
        double jumpBonus = BWSConfig.getValue3("horseman");

        var hp = mount.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null && hp.getModifier(MOUNT_HP_UUID) == null) {
            float oldMax = mount.getMaxHealth();
            hp.addTransientModifier(new AttributeModifier(MOUNT_HP_UUID, "bws_horseman_hp", hpBonus, AttributeModifier.Operation.MULTIPLY_TOTAL));
            float diff = mount.getMaxHealth() - oldMax;
            if (diff > 0) mount.setHealth(Math.min(mount.getMaxHealth(), mount.getHealth() + diff));
        }

        var speed = mount.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(MOUNT_SPEED_UUID) == null) {
            speed.addTransientModifier(new AttributeModifier(MOUNT_SPEED_UUID, "bws_horseman_speed", speedBonus, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        var jump = mount.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null && jump.getModifier(MOUNT_JUMP_UUID) == null) {
            jump.addTransientModifier(new AttributeModifier(MOUNT_JUMP_UUID, "bws_horseman_jump", jumpBonus, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }
    
    private static void removeMountModifiers(LivingEntity mount) {
        var hp = mount.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null && hp.getModifier(MOUNT_HP_UUID) != null) {
            hp.removeModifier(MOUNT_HP_UUID);
            if (mount.getHealth() > mount.getMaxHealth()) mount.setHealth(mount.getMaxHealth());
        }
        var speed = mount.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(MOUNT_SPEED_UUID);

        var jump = mount.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null) jump.removeModifier(MOUNT_JUMP_UUID);
    }
}