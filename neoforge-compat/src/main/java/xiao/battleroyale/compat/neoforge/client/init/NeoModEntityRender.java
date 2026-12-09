package xiao.battleroyale.compat.neoforge.client.init;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.WritableRegistry;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import xiao.battleroyale.api.client.init.IModEntityRender;
import xiao.battleroyale.client.init.ModEntityRender;

public class NeoModEntityRender {

    private static final IModEntityRender MOD_ENTITY_RENDER = ModEntityRender.get();

    @SuppressWarnings("unchecked")
    @SubscribeEvent
    public static void onRegisterEntityRenderers(RegisterEvent event) {
        if (!event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
            return;
        }
        WritableRegistry<BlockEntityRendererProvider<?, ?>> registry =
                (WritableRegistry<BlockEntityRendererProvider<?, ?>>) (WritableRegistry<?>) event.getRegistry();
        MOD_ENTITY_RENDER.onRegisterEntityRenderers(registry);
    }
}
