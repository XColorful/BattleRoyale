package xiao.battleroyale.client.init;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import xiao.battleroyale.api.client.init.IModEntityRender;
import xiao.battleroyale.client.renderer.block.EntitySpawnerRenderer;
import xiao.battleroyale.client.renderer.block.LootSpawnerRenderer;
import xiao.battleroyale.init.registry.ModBlocks;

public class ModEntityRender implements IModEntityRender {

    private static final ModEntityRender INSTANCE = new ModEntityRender();

    public static ModEntityRender get() {
        return INSTANCE;
    }

    private ModEntityRender() {}

    @Override
    public void onRegisterEntityRenderers(WritableRegistry<BlockEntityRendererProvider<?, ?>> registry) {
        register(registry, ModBlocks.LOOT_SPAWNER_BE.get(), LootSpawnerRenderer::new);
        register(registry, ModBlocks.ENTITY_SPAWNER_BE.get(), EntitySpawnerRenderer::new);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void register(
            WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
            BlockEntityType<? extends T> type,
            BlockEntityRendererProvider<T, S> renderer) {
        Registry.register(registry,
                ResourceKey.create(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)),
                renderer);
    }
}
