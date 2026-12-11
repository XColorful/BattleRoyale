package xiao.battleroyale.compat.neoforge.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import xiao.battleroyale.api.network.INetworkHook;

import java.util.function.Consumer;

public class NeoNetworkHook implements INetworkHook {

    @Override
    public void openScreen(ServerPlayer player, MenuProvider containerSupplier, Consumer<FriendlyByteBuf> extraDataWriter) {
        // [26.4.0.16, ) openMenu 不再接收 writer，额外数据改由 MenuProvider#writeClientSideData 写出
        MenuProvider providerWithExtraData = new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return containerSupplier.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player pPlayer) {
                return containerSupplier.createMenu(containerId, inventory, pPlayer);
            }

            @Override
            public boolean shouldTriggerClientSideContainerClosingOnOpen() {
                return containerSupplier.shouldTriggerClientSideContainerClosingOnOpen();
            }

            @Override
            public void writeClientSideData(ServerPlayer pPlayer, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                containerSupplier.writeClientSideData(pPlayer, menu, buffer);
                extraDataWriter.accept(buffer);
            }
        };
        player.openMenu(providerWithExtraData);
    }
}
