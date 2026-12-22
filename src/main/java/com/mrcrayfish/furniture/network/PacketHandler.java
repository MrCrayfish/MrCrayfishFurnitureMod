package com.mrcrayfish.furniture.network;

import com.mrcrayfish.furniture.network.message.*;
import com.mrcrayfish.furniture.network.play.ServerPlayHandler;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.BiConsumer;

/**
 * Author: MrCrayfish
 */
public class PacketHandler
{
    public static void init()
    {
        toServer(C2SMessageLockCrate.TYPE, C2SMessageLockCrate.STREAM_CODEC, ServerPlayHandler::handleLockCrateMessage);
        toServer(C2SMessageSendMail.TYPE, C2SMessageSendMail.STREAM_CODEC, ServerPlayHandler::handleSendMailMessage);
        toServer(C2SMessageSetMailBoxName.TYPE, C2SMessageSetMailBoxName.STREAM_CODEC, ServerPlayHandler::handleSetMailBoxNameMessage);
        toServer(C2SMessageOpenMailBox.TYPE, C2SMessageOpenMailBox.STREAM_CODEC, ServerPlayHandler::handleOpenMailBoxMessage);
        toServer(C2SMessageSetDoorMat.TYPE, C2SMessageSetDoorMat.STREAM_CODEC, ServerPlayHandler::handleSetDoorMatMessage);
        PayloadTypeRegistry.clientboundPlay().register(S2CMessageFlipGrill.TYPE, S2CMessageFlipGrill.STREAM_CODEC);
    }

    public static void sendToTracking(BlockEntity blockEntity, CustomPacketPayload message)
    {
        PlayerLookup.tracking(blockEntity).forEach(player -> ServerPlayNetworking.send(player, message));
    }

    private static <T extends CustomPacketPayload> void toServer(CustomPacketPayload.Type<T> type, StreamCodec<ByteBuf, T> codec, BiConsumer<ServerPlayer, T> handler)
    {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (message, context) -> handler.accept(context.player(), message));
    }
}
