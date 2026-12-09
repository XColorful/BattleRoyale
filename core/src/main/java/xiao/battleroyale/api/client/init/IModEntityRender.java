package xiao.battleroyale.api.client.init;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.WritableRegistry;

public interface IModEntityRender {

    void onRegisterEntityRenderers(WritableRegistry<BlockEntityRendererProvider<?, ?>> registry);
}
