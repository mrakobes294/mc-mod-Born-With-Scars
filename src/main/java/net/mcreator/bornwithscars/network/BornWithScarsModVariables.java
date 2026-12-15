package net.mcreator.bornwithscars.network;

import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;

import net.mcreator.bornwithscars.BornWithScarsMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BornWithScarsModVariables {
	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		BornWithScarsMod.addNetworkMessage(PlayerVariablesSyncMessage.class, PlayerVariablesSyncMessage::buffer, PlayerVariablesSyncMessage::new, PlayerVariablesSyncMessage::handler);
	}

	@SubscribeEvent
	public static void init(RegisterCapabilitiesEvent event) {
		event.register(PlayerVariables.class);
	}

	@Mod.EventBusSubscriber
	public static class EventBusVariableHandlers {
		@SubscribeEvent
		public static void onPlayerLoggedInSyncPlayerVariables(PlayerEvent.PlayerLoggedInEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerRespawnedSyncPlayerVariables(PlayerEvent.PlayerRespawnEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerChangedDimensionSyncPlayerVariables(PlayerEvent.PlayerChangedDimensionEvent event) {
			if (!event.getEntity().level().isClientSide())
				((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables())).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void clonePlayer(PlayerEvent.Clone event) {
			event.getOriginal().revive();
			PlayerVariables original = ((PlayerVariables) event.getOriginal().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
			PlayerVariables clone = ((PlayerVariables) event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
			clone.has_chosen_perks = original.has_chosen_perks;
			clone.perk_points = original.perk_points;
			clone.perk_all_damage_dealt_up = original.perk_all_damage_dealt_up;
			clone.perk_all_damage_dealt_down = original.perk_all_damage_dealt_down;
			clone.perk_hunger_rate_up = original.perk_hunger_rate_up;
			clone.perk_hunger_rate_down = original.perk_hunger_rate_down;
			clone.perk_all_damage_resistance_up = original.perk_all_damage_resistance_up;
			clone.perk_all_damage_resistance_down = original.perk_all_damage_resistance_down;
			clone.perk_move_speed_up = original.perk_move_speed_up;
			clone.perk_move_speed_down = original.perk_move_speed_down;
			clone.perk_max_health_up = original.perk_max_health_up;
			clone.perk_max_health_down = original.perk_max_health_down;
			clone.starting_perk_points = original.starting_perk_points;
			clone.desired_starting_perk_points = original.desired_starting_perk_points;
			clone.perk_fall_damage_resistance_up = original.perk_fall_damage_resistance_up;
			clone.perk_fall_damage_resistance_down = original.perk_fall_damage_resistance_down;
			clone.perk_knockback_resistance_up = original.perk_knockback_resistance_up;
			clone.perk_knockback_resistance_down = original.perk_knockback_resistance_down;
			clone.perk_jump_height_up = original.perk_jump_height_up;
			clone.perk_jump_height_down = original.perk_jump_height_down;
			clone.perk_swim_speed_up = original.perk_swim_speed_up;
			clone.perk_swim_speed_down = original.perk_swim_speed_down;
			clone.perk_deaf = original.perk_deaf;
			clone.perk_pickup_radius_up = original.perk_pickup_radius_up;
			clone.perk_pickup_radius_down = original.perk_pickup_radius_down;
			clone.perk_sneak_speed_up = original.perk_sneak_speed_up;
			clone.perk_sneak_speed_down = original.perk_sneak_speed_down;
			clone.perk_interaction_range_up = original.perk_interaction_range_up;
			clone.perk_interaction_range_down = original.perk_interaction_range_down;
			clone.perk_attack_speed_up = original.perk_attack_speed_up;
			clone.perk_attack_speed_down = original.perk_attack_speed_down;
			clone.perk_xp_gain_up = original.perk_xp_gain_up;
			clone.perk_xp_gain_down = original.perk_xp_gain_down;
			clone.perk_mining_speed_up = original.perk_mining_speed_up;
			clone.perk_mining_speed_down = original.perk_mining_speed_down;
			clone.perk_fire_damage_resistance_up = original.perk_fire_damage_resistance_up;
			clone.perk_fire_damage_resistance_down = original.perk_fire_damage_resistance_down;
			clone.perk_magic_damage_resistance_up = original.perk_magic_damage_resistance_up;
			clone.perk_magic_damage_resistance_down = original.perk_magic_damage_resistance_down;
			clone.perk_critical_damage_dealt_up = original.perk_critical_damage_dealt_up;
			clone.perk_meat_saturation_up = original.perk_meat_saturation_up;
			clone.perk_oxygen_capacity_up = original.perk_oxygen_capacity_up;
			clone.perk_horseman = original.perk_horseman;
			if (!event.isWasDeath()) {
			}
		}
	}

	public static final Capability<PlayerVariables> PLAYER_VARIABLES_CAPABILITY = CapabilityManager.get(new CapabilityToken<PlayerVariables>() {
	});

	@Mod.EventBusSubscriber
	private static class PlayerVariablesProvider implements ICapabilitySerializable<Tag> {
		@SubscribeEvent
		public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
			if (event.getObject() instanceof Player && !(event.getObject() instanceof FakePlayer))
				event.addCapability(new ResourceLocation("born_with_scars", "player_variables"), new PlayerVariablesProvider());
		}

		private final PlayerVariables playerVariables = new PlayerVariables();
		private final LazyOptional<PlayerVariables> instance = LazyOptional.of(() -> playerVariables);

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
			return cap == PLAYER_VARIABLES_CAPABILITY ? instance.cast() : LazyOptional.empty();
		}

		@Override
		public Tag serializeNBT() {
			return playerVariables.writeNBT();
		}

		@Override
		public void deserializeNBT(Tag nbt) {
			playerVariables.readNBT(nbt);
		}
	}

	public static class PlayerVariables {
		public boolean has_chosen_perks = false;
		public double perk_points = 0.0;
		public boolean perk_all_damage_dealt_up = false;
		public boolean perk_all_damage_dealt_down = false;
		public boolean perk_hunger_rate_up = false;
		public boolean perk_hunger_rate_down = false;
		public boolean perk_all_damage_resistance_up = false;
		public boolean perk_all_damage_resistance_down = false;
		public boolean perk_move_speed_up = false;
		public boolean perk_move_speed_down = false;
		public boolean perk_max_health_up = false;
		public boolean perk_max_health_down = false;
		public double starting_perk_points = -1.0;
		public double desired_starting_perk_points = 0.0;
		public boolean perk_fall_damage_resistance_up = false;
		public boolean perk_fall_damage_resistance_down = false;
		public boolean perk_knockback_resistance_up = false;
		public boolean perk_knockback_resistance_down = false;
		public boolean perk_jump_height_up = false;
		public boolean perk_jump_height_down = false;
		public boolean perk_swim_speed_up = false;
		public boolean perk_swim_speed_down = false;
		public boolean perk_deaf = false;
		public boolean perk_pickup_radius_up = false;
		public boolean perk_pickup_radius_down = false;
		public boolean perk_sneak_speed_up = false;
		public boolean perk_sneak_speed_down = false;
		public boolean perk_interaction_range_up = false;
		public boolean perk_interaction_range_down = false;
		public boolean perk_attack_speed_up = false;
		public boolean perk_attack_speed_down = false;
		public boolean perk_xp_gain_up = false;
		public boolean perk_xp_gain_down = false;
		public boolean perk_mining_speed_up = false;
		public boolean perk_mining_speed_down = false;
		public boolean perk_fire_damage_resistance_up = false;
		public boolean perk_fire_damage_resistance_down = false;
		public boolean perk_magic_damage_resistance_up = false;
		public boolean perk_magic_damage_resistance_down = false;
		public boolean perk_critical_damage_dealt_up = false;
		public boolean perk_meat_saturation_up = false;
		public boolean perk_oxygen_capacity_up = false;
		public boolean perk_horseman = false;

		public void syncPlayerVariables(Entity entity) {
			if (entity instanceof ServerPlayer serverPlayer)
				BornWithScarsMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> serverPlayer), new PlayerVariablesSyncMessage(this));
		}

		public Tag writeNBT() {
			CompoundTag nbt = new CompoundTag();
			nbt.putBoolean("has_chosen_perks", has_chosen_perks);
			nbt.putDouble("perk_points", perk_points);
			nbt.putBoolean("perk_all_damage_dealt_up", perk_all_damage_dealt_up);
			nbt.putBoolean("perk_all_damage_dealt_down", perk_all_damage_dealt_down);
			nbt.putBoolean("perk_hunger_rate_up", perk_hunger_rate_up);
			nbt.putBoolean("perk_hunger_rate_down", perk_hunger_rate_down);
			nbt.putBoolean("perk_all_damage_resistance_up", perk_all_damage_resistance_up);
			nbt.putBoolean("perk_all_damage_resistance_down", perk_all_damage_resistance_down);
			nbt.putBoolean("perk_move_speed_up", perk_move_speed_up);
			nbt.putBoolean("perk_move_speed_down", perk_move_speed_down);
			nbt.putBoolean("perk_max_health_up", perk_max_health_up);
			nbt.putBoolean("perk_max_health_down", perk_max_health_down);
			nbt.putDouble("starting_perk_points", starting_perk_points);
			nbt.putDouble("desired_starting_perk_points", desired_starting_perk_points);
			nbt.putBoolean("perk_fall_damage_resistance_up", perk_fall_damage_resistance_up);
			nbt.putBoolean("perk_fall_damage_resistance_down", perk_fall_damage_resistance_down);
			nbt.putBoolean("perk_knockback_resistance_up", perk_knockback_resistance_up);
			nbt.putBoolean("perk_knockback_resistance_down", perk_knockback_resistance_down);
			nbt.putBoolean("perk_jump_height_up", perk_jump_height_up);
			nbt.putBoolean("perk_jump_height_down", perk_jump_height_down);
			nbt.putBoolean("perk_swim_speed_up", perk_swim_speed_up);
			nbt.putBoolean("perk_swim_speed_down", perk_swim_speed_down);
			nbt.putBoolean("perk_deaf", perk_deaf);
			nbt.putBoolean("perk_pickup_radius_up", perk_pickup_radius_up);
			nbt.putBoolean("perk_pickup_radius_down", perk_pickup_radius_down);
			nbt.putBoolean("perk_sneak_speed_up", perk_sneak_speed_up);
			nbt.putBoolean("perk_sneak_speed_down", perk_sneak_speed_down);
			nbt.putBoolean("perk_interaction_range_up", perk_interaction_range_up);
			nbt.putBoolean("perk_interaction_range_down", perk_interaction_range_down);
			nbt.putBoolean("perk_attack_speed_up", perk_attack_speed_up);
			nbt.putBoolean("perk_attack_speed_down", perk_attack_speed_down);
			nbt.putBoolean("perk_xp_gain_up", perk_xp_gain_up);
			nbt.putBoolean("perk_xp_gain_down", perk_xp_gain_down);
			nbt.putBoolean("perk_mining_speed_up", perk_mining_speed_up);
			nbt.putBoolean("perk_mining_speed_down", perk_mining_speed_down);
			nbt.putBoolean("perk_fire_damage_resistance_up", perk_fire_damage_resistance_up);
			nbt.putBoolean("perk_fire_damage_resistance_down", perk_fire_damage_resistance_down);
			nbt.putBoolean("perk_magic_damage_resistance_up", perk_magic_damage_resistance_up);
			nbt.putBoolean("perk_magic_damage_resistance_down", perk_magic_damage_resistance_down);
			nbt.putBoolean("perk_critical_damage_dealt_up", perk_critical_damage_dealt_up);
			nbt.putBoolean("perk_meat_saturation_up", perk_meat_saturation_up);
			nbt.putBoolean("perk_oxygen_capacity_up", perk_oxygen_capacity_up);
			nbt.putBoolean("perk_horseman", perk_horseman);
			return nbt;
		}

		public void readNBT(Tag Tag) {
			CompoundTag nbt = (CompoundTag) Tag;
			has_chosen_perks = nbt.getBoolean("has_chosen_perks");
			perk_points = nbt.getDouble("perk_points");
			perk_all_damage_dealt_up = nbt.getBoolean("perk_all_damage_dealt_up");
			perk_all_damage_dealt_down = nbt.getBoolean("perk_all_damage_dealt_down");
			perk_hunger_rate_up = nbt.getBoolean("perk_hunger_rate_up");
			perk_hunger_rate_down = nbt.getBoolean("perk_hunger_rate_down");
			perk_all_damage_resistance_up = nbt.getBoolean("perk_all_damage_resistance_up");
			perk_all_damage_resistance_down = nbt.getBoolean("perk_all_damage_resistance_down");
			perk_move_speed_up = nbt.getBoolean("perk_move_speed_up");
			perk_move_speed_down = nbt.getBoolean("perk_move_speed_down");
			perk_max_health_up = nbt.getBoolean("perk_max_health_up");
			perk_max_health_down = nbt.getBoolean("perk_max_health_down");
			starting_perk_points = nbt.getDouble("starting_perk_points");
			desired_starting_perk_points = nbt.getDouble("desired_starting_perk_points");
			perk_fall_damage_resistance_up = nbt.getBoolean("perk_fall_damage_resistance_up");
			perk_fall_damage_resistance_down = nbt.getBoolean("perk_fall_damage_resistance_down");
			perk_knockback_resistance_up = nbt.getBoolean("perk_knockback_resistance_up");
			perk_knockback_resistance_down = nbt.getBoolean("perk_knockback_resistance_down");
			perk_jump_height_up = nbt.getBoolean("perk_jump_height_up");
			perk_jump_height_down = nbt.getBoolean("perk_jump_height_down");
			perk_swim_speed_up = nbt.getBoolean("perk_swim_speed_up");
			perk_swim_speed_down = nbt.getBoolean("perk_swim_speed_down");
			perk_deaf = nbt.getBoolean("perk_deaf");
			perk_pickup_radius_up = nbt.getBoolean("perk_pickup_radius_up");
			perk_pickup_radius_down = nbt.getBoolean("perk_pickup_radius_down");
			perk_sneak_speed_up = nbt.getBoolean("perk_sneak_speed_up");
			perk_sneak_speed_down = nbt.getBoolean("perk_sneak_speed_down");
			perk_interaction_range_up = nbt.getBoolean("perk_interaction_range_up");
			perk_interaction_range_down = nbt.getBoolean("perk_interaction_range_down");
			perk_attack_speed_up = nbt.getBoolean("perk_attack_speed_up");
			perk_attack_speed_down = nbt.getBoolean("perk_attack_speed_down");
			perk_xp_gain_up = nbt.getBoolean("perk_xp_gain_up");
			perk_xp_gain_down = nbt.getBoolean("perk_xp_gain_down");
			perk_mining_speed_up = nbt.getBoolean("perk_mining_speed_up");
			perk_mining_speed_down = nbt.getBoolean("perk_mining_speed_down");
			perk_fire_damage_resistance_up = nbt.getBoolean("perk_fire_damage_resistance_up");
			perk_fire_damage_resistance_down = nbt.getBoolean("perk_fire_damage_resistance_down");
			perk_magic_damage_resistance_up = nbt.getBoolean("perk_magic_damage_resistance_up");
			perk_magic_damage_resistance_down = nbt.getBoolean("perk_magic_damage_resistance_down");
			perk_critical_damage_dealt_up = nbt.getBoolean("perk_critical_damage_dealt_up");
			perk_meat_saturation_up = nbt.getBoolean("perk_meat_saturation_up");
			perk_oxygen_capacity_up = nbt.getBoolean("perk_oxygen_capacity_up");
			perk_horseman = nbt.getBoolean("perk_horseman");
		}
	}

	public static class PlayerVariablesSyncMessage {
		private final PlayerVariables data;

		public PlayerVariablesSyncMessage(FriendlyByteBuf buffer) {
			this.data = new PlayerVariables();
			this.data.readNBT(buffer.readNbt());
		}

		public PlayerVariablesSyncMessage(PlayerVariables data) {
			this.data = data;
		}

		public static void buffer(PlayerVariablesSyncMessage message, FriendlyByteBuf buffer) {
			buffer.writeNbt((CompoundTag) message.data.writeNBT());
		}

		public static void handler(PlayerVariablesSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer()) {
					PlayerVariables variables = ((PlayerVariables) Minecraft.getInstance().player.getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables()));
					variables.has_chosen_perks = message.data.has_chosen_perks;
					variables.perk_points = message.data.perk_points;
					variables.perk_all_damage_dealt_up = message.data.perk_all_damage_dealt_up;
					variables.perk_all_damage_dealt_down = message.data.perk_all_damage_dealt_down;
					variables.perk_hunger_rate_up = message.data.perk_hunger_rate_up;
					variables.perk_hunger_rate_down = message.data.perk_hunger_rate_down;
					variables.perk_all_damage_resistance_up = message.data.perk_all_damage_resistance_up;
					variables.perk_all_damage_resistance_down = message.data.perk_all_damage_resistance_down;
					variables.perk_move_speed_up = message.data.perk_move_speed_up;
					variables.perk_move_speed_down = message.data.perk_move_speed_down;
					variables.perk_max_health_up = message.data.perk_max_health_up;
					variables.perk_max_health_down = message.data.perk_max_health_down;
					variables.starting_perk_points = message.data.starting_perk_points;
					variables.desired_starting_perk_points = message.data.desired_starting_perk_points;
					variables.perk_fall_damage_resistance_up = message.data.perk_fall_damage_resistance_up;
					variables.perk_fall_damage_resistance_down = message.data.perk_fall_damage_resistance_down;
					variables.perk_knockback_resistance_up = message.data.perk_knockback_resistance_up;
					variables.perk_knockback_resistance_down = message.data.perk_knockback_resistance_down;
					variables.perk_jump_height_up = message.data.perk_jump_height_up;
					variables.perk_jump_height_down = message.data.perk_jump_height_down;
					variables.perk_swim_speed_up = message.data.perk_swim_speed_up;
					variables.perk_swim_speed_down = message.data.perk_swim_speed_down;
					variables.perk_deaf = message.data.perk_deaf;
					variables.perk_pickup_radius_up = message.data.perk_pickup_radius_up;
					variables.perk_pickup_radius_down = message.data.perk_pickup_radius_down;
					variables.perk_sneak_speed_up = message.data.perk_sneak_speed_up;
					variables.perk_sneak_speed_down = message.data.perk_sneak_speed_down;
					variables.perk_interaction_range_up = message.data.perk_interaction_range_up;
					variables.perk_interaction_range_down = message.data.perk_interaction_range_down;
					variables.perk_attack_speed_up = message.data.perk_attack_speed_up;
					variables.perk_attack_speed_down = message.data.perk_attack_speed_down;
					variables.perk_xp_gain_up = message.data.perk_xp_gain_up;
					variables.perk_xp_gain_down = message.data.perk_xp_gain_down;
					variables.perk_mining_speed_up = message.data.perk_mining_speed_up;
					variables.perk_mining_speed_down = message.data.perk_mining_speed_down;
					variables.perk_fire_damage_resistance_up = message.data.perk_fire_damage_resistance_up;
					variables.perk_fire_damage_resistance_down = message.data.perk_fire_damage_resistance_down;
					variables.perk_magic_damage_resistance_up = message.data.perk_magic_damage_resistance_up;
					variables.perk_magic_damage_resistance_down = message.data.perk_magic_damage_resistance_down;
					variables.perk_critical_damage_dealt_up = message.data.perk_critical_damage_dealt_up;
					variables.perk_meat_saturation_up = message.data.perk_meat_saturation_up;
					variables.perk_oxygen_capacity_up = message.data.perk_oxygen_capacity_up;
					variables.perk_horseman = message.data.perk_horseman;
				}
			});
			context.setPacketHandled(true);
		}
	}
}
