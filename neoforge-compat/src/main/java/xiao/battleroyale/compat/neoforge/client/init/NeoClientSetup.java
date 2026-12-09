package xiao.battleroyale.compat.neoforge.client.init;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import xiao.battleroyale.BattleRoyale;
import xiao.battleroyale.api.client.init.IClientSetup;
import xiao.battleroyale.client.init.ClientSetup;

public class NeoClientSetup {

    private static final IClientSetup CLIENT_SETUP = ClientSetup.get();

    @SuppressWarnings({"unchecked", "rawtypes"})
    @SubscribeEvent
    public static void registerScreens(RegisterEvent event) {
        if (!event.getRegistryKey().equals(ClientRegistries.MENU_SCREEN)) {
            return;
        }
        WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> registry =
                (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) (WritableRegistry<?>) event.getRegistry();
        for (IClientSetup.ScreenRegistration<?, ?> registration : CLIENT_SETUP.getScreenRegistrations()) {
            try {
                ResourceKey<MenuScreens.ScreenConstructor<?, ?>> key = ResourceKey.create(
                        ClientRegistries.MENU_SCREEN,
                        BuiltInRegistries.MENU.getKey(registration.menuType()));
                Registry.register(registry, key, (MenuScreens.ScreenConstructor) registration.factory());
            } catch (Exception e) {
                BattleRoyale.LOGGER.error("Failed to register screen for menu type: {}", registration.menuType().toString(), e);
            }
        }
    }
}
