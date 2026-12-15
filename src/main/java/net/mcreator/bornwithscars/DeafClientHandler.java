package net.mcreator.bornwithscars;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class DeafClientHandler {
    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        var sound = event.getSound();
        if (sound == null) return;

        SoundSource src = sound.getSource();
        if (src == SoundSource.MUSIC || src == SoundSource.MASTER) return;

        var player = Minecraft.getInstance().player;
        if (player == null) return;

        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (!vars.perk_deaf || !BWSConfig.isEnabled("deaf")) return;

            double mute = Math.min(1.0, Math.max(0.0, BWSConfig.getValue("deaf")));
            if (mute <= 0.0) return;

            if (mute >= 1.0) {
                event.setSound(null);
            } else {
                float newVol = (float) (sound.getVolume() * (1.0 - mute));
                event.setSound(new SimpleSoundInstance(
                    sound.getLocation(), src, newVol, sound.getPitch(),
                    Minecraft.getInstance().level != null ? Minecraft.getInstance().level.random : net.minecraft.util.RandomSource.create(),
                    sound.isLooping(), sound.getDelay(), sound.getAttenuation(),
                    sound.getX(), sound.getY(), sound.getZ(), sound.isRelative()
                ));
            }
        });
    }
}
