
/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.bornwithscars.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.common.extensions.IForgeMenuType;

import net.minecraft.world.inventory.MenuType;

import net.mcreator.bornwithscars.world.inventory.PerksGUIMenu;
import net.mcreator.bornwithscars.BornWithScarsMod;

public class BornWithScarsModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.MENU_TYPES, BornWithScarsMod.MODID);
	public static final RegistryObject<MenuType<PerksGUIMenu>> PERKS_GUI = REGISTRY.register("perks_gui", () -> IForgeMenuType.create(PerksGUIMenu::new));
}
