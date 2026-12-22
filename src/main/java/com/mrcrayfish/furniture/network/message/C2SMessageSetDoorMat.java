package com.mrcrayfish.furniture.network.message;

import com.mrcrayfish.furniture.Reference;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Author: MrCrayfish
 */
public record C2SMessageSetDoorMat(BlockPos pos, String message) implements CustomPacketPayload
{
    public static final Type<C2SMessageSetDoorMat> TYPE = new Type<>(Reference.id("set_door_mat"));
    public static final StreamCodec<ByteBuf, C2SMessageSetDoorMat> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, C2SMessageSetDoorMat::pos,
            ByteBufCodecs.stringUtf8(64), C2SMessageSetDoorMat::message,
            C2SMessageSetDoorMat::new);

    @Override
    public Type<C2SMessageSetDoorMat> type()
    {
        return TYPE;
    }
}
