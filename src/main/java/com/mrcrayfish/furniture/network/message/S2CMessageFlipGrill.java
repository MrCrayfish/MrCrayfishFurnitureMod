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
public record S2CMessageFlipGrill(BlockPos pos, int position) implements CustomPacketPayload
{
    public static final Type<S2CMessageFlipGrill> TYPE = new Type<>(Reference.id("flip_grill"));
    public static final StreamCodec<ByteBuf, S2CMessageFlipGrill> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, S2CMessageFlipGrill::pos,
            ByteBufCodecs.VAR_INT, S2CMessageFlipGrill::position,
            S2CMessageFlipGrill::new);

    @Override
    public Type<S2CMessageFlipGrill> type()
    {
        return TYPE;
    }
}
