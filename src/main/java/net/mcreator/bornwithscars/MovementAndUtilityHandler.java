package net.mcreator.bornwithscars;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.tags.FluidTags;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

import java.util.UUID;

@Mod.EventBusSubscriber
public class MovementAndUtilityHandler {
    private static final UUID SNEAK_UP_UUID = UUID.fromString("21b2c3d4-1111-2222-3333-444455556678");
    private static final UUID SNEAK_DOWN_UUID = UUID.fromString("22b2c3d4-1111-2222-3333-444455556679");

    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            var mot = player.getDeltaMovement();
            if (vars.perk_jump_height_up && BWSConfig.isEnabled("jump_height_up")) {
                double boost = BWSConfig.getValue("jump_height_up");
                player.setDeltaMovement(mot.x, mot.y + boost, mot.z);
                if (!player.level().isClientSide()) player.hurtMarked = true;
            } else if (vars.perk_jump_height_down && BWSConfig.isEnabled("jump_height_down")) {
                double penalty = BWSConfig.getValue("jump_height_down");
                player.setDeltaMovement(mot.x, Math.max(0.0, mot.y - penalty), mot.z);
            }
        });
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (vars.perk_jump_height_up && BWSConfig.isEnabled("jump_height_up")) {
                // Компенсируем лишнюю высоту прыжка (~2 блока), чтобы не получать урон на ровном месте
                event.setDistance(Math.max(0.0f, event.getDistance() - 2.0f));
            }
        });
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (vars.perk_mining_speed_up && BWSConfig.isEnabled("mining_speed_up")) {
                double mult = 1.0 + BWSConfig.getValue("mining_speed_up");
                event.setNewSpeed((float) (event.getNewSpeed() * mult));
            }
            if (vars.perk_mining_speed_down && BWSConfig.isEnabled("mining_speed_down")) {
                double mult = Math.max(0.05, 1.0 - BWSConfig.getValue("mining_speed_down"));
                event.setNewSpeed((float) (event.getNewSpeed() * mult));
            }
        });
    }

    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        Player player = event.getEntity();

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (vars.perk_pickup_radius_down && BWSConfig.isEnabled("pickup_radius_down")) {
                double maxAllowed = Math.max(0.1, 1.0 - BWSConfig.getValue("pickup_radius_down"));
                var box = player.getBoundingBox().inflate(maxAllowed, 0.5, maxAllowed);
                if (!box.intersects(event.getItem().getBoundingBox())) {
                    event.setCanceled(true);
                }
            }
        });
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide()) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            // 1. Скорость в приседе (Shift)
            var speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speedAttr != null) {
                speedAttr.removeModifier(SNEAK_UP_UUID);
                speedAttr.removeModifier(SNEAK_DOWN_UUID);
                if (player.isCrouching()) {
                    if (vars.perk_sneak_speed_up && BWSConfig.isEnabled("sneak_speed_up")) {
                        speedAttr.addTransientModifier(new AttributeModifier(
                            SNEAK_UP_UUID, "bws_sneak_up", BWSConfig.getValue("sneak_speed_up"),
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
                    }
                    if (vars.perk_sneak_speed_down && BWSConfig.isEnabled("sneak_speed_down")) {
                        speedAttr.addTransientModifier(new AttributeModifier(
                            SNEAK_DOWN_UUID, "bws_sneak_down", -BWSConfig.getValue("sneak_speed_down"),
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
                    }
                }
            }

            // 2. Енот (увеличенный радиус подбора предметов)
            if (vars.perk_pickup_radius_up && BWSConfig.isEnabled("pickup_radius_up") && player.tickCount % 4 == 0) {
                double extra = BWSConfig.getValue("pickup_radius_up");
                var items = player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(1.0 + extra, 0.5 + extra * 0.5, 1.0 + extra));
                for (ItemEntity item : items) {
                    if (!item.hasPickUpDelay() && item.isAlive()) {
                        item.playerTouch(player);
                    }
                }
            }

            // 3. Кислород под водой (+30% длительности)
            if (vars.perk_oxygen_capacity_up && BWSConfig.isEnabled("oxygen_capacity_up")) {
                int air = player.getAirSupply();
                if (player.isEyeInFluid(FluidTags.WATER) && air > 0 && air < player.getMaxAirSupply()) {
                    double bonus = BWSConfig.getValue("oxygen_capacity_up");
                    double saveChance = bonus / (1.0 + bonus);
                    if (player.getRandom().nextDouble() < saveChance) {
                        player.setAirSupply(air + 1);
                    }
                }
            }
        });
    }
}
