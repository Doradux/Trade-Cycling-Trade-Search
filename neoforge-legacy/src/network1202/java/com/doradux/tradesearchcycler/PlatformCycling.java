package com.doradux.tradesearchcycler;
import de.maxhenkel.tradecycling.ForgeTradeCyclingMod;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.INetworkDirection;
import net.neoforged.neoforge.network.PlayNetworkDirection;
final class PlatformCycling {
    static void send() {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) connection.send(PlayNetworkDirection.PLAY_TO_SERVER.buildPacket(new INetworkDirection.PacketData(new FriendlyByteBuf(Unpooled.buffer()), 0), ForgeTradeCyclingMod.CYCLE_TRADES_PACKET));
    }
}
