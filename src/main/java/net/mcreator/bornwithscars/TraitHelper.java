package net.mcreator.bornwithscars;

import net.minecraft.world.entity.player.Player;
import net.mcreator.bornwithscars.TraitRegistry.TraitDef;
import net.mcreator.bornwithscars.network.BornWithScarsModVariables;
import net.mcreator.bornwithscars.procedures.ApplyPassivePerksProcedure;
import net.mcreator.bornwithscars.procedures.ResetAllPerksProcedure;

import java.util.ArrayList;
import java.util.List;

public class TraitHelper {

    public static List<TraitDef> getActiveTraits(Player player) {
        List<TraitDef> active = new ArrayList<>();
        player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            for (TraitDef trait : TraitRegistry.BY_ID.values()) {
                if (trait.getter().test(vars)) {
                    active.add(trait);
                }
            }
        });
        return active;
    }

    public static List<String> getActiveTraitKeys(Player player) {
        return getActiveTraits(player).stream().map(TraitDef::key).toList();
    }

    public static boolean setTrait(Player player, TraitDef trait, boolean state) {
        var cap = player.getCapability(BornWithScarsModVariables.PLAYER_VARIABLES_CAPABILITY, null).resolve();
        if (cap.isEmpty()) return false;
        var vars = cap.get();

        if (trait.getter().test(vars) == state) return false;

        if (state) {
            trait.setter().accept(vars, true);
            vars.has_chosen_perks = true;
            vars.syncPlayerVariables(player);
            ApplyPassivePerksProcedure.execute(player);
        } else {
            List<TraitDef> remaining = getActiveTraits(player);
            remaining.remove(trait);

            ResetAllPerksProcedure.execute(player);
            for (TraitDef t : remaining) {
                t.setter().accept(vars, true);
            }
            vars.syncPlayerVariables(player);
            ApplyPassivePerksProcedure.execute(player);
        }
        return true;
    }
}
