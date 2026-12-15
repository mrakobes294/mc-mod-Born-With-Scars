package net.mcreator.bornwithscars.network;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.world.entity.player.Player;
import net.minecraft.network.FriendlyByteBuf;

import net.mcreator.bornwithscars.procedures.OnPlaySelectedProcedure;
import net.mcreator.bornwithscars.TraitRegistry;
import net.mcreator.bornwithscars.BornWithScarsMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class PerksGUIButtonMessage {
    private final int buttonID;

    public PerksGUIButtonMessage(int buttonID) {
        this.buttonID = buttonID;
    }

    public PerksGUIButtonMessage(FriendlyByteBuf buffer) {
        this.buttonID = buffer.readInt();
    }

    public static void buffer(PerksGUIButtonMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.buttonID);
    }

    public static void handler(PerksGUIButtonMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            Player entity = context.getSender();
            if (entity == null) return;

            if (message.buttonID == -1) {
                OnPlaySelectedProcedure.execute(entity);
                return;
            }

            var trait = TraitRegistry.BY_ID.get(message.buttonID);
            if (trait == null || !trait.isEnabled()) return;

            entity.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
                boolean selected = trait.getter().test(vars);
                int cost = trait.getCost();

                if (selected) {
                    trait.setter().accept(vars, false);
                    vars.perk_points += cost;
                    vars.syncPlayerVariables(entity);
                } else if (!TraitRegistry.hasConflict(vars, trait)) {
                    trait.setter().accept(vars, true);
                    vars.perk_points -= cost;
                    vars.syncPlayerVariables(entity);
                }
            });
        });
        context.setPacketHandled(true);
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        BornWithScarsMod.addNetworkMessage(PerksGUIButtonMessage.class, PerksGUIButtonMessage::buffer, PerksGUIButtonMessage::new, PerksGUIButtonMessage::handler);
    }
}

