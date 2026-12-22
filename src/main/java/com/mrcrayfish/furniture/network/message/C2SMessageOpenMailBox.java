package com.mrcrayfish.furniture.network.message;

import com.mrcrayfish.furniture.Reference;
import net.minecraft.core.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Author: MrCrayfish
 */
public record C2SMessageOpenMailBox(BlockPos pos) implements CustomPacketPayload
{
    public static final Type<C2SMessageOpenMailBox> TYPE = new Type<>(Reference.id("open_mail_box"));
    public static final StreamCodec<ByteBuf, C2SMessageOpenMailBox> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, C2SMessageOpenMailBox::pos,
            C2SMessageOpenMailBox::new);

    @Override
    public Type<C2SMessageOpenMailBox> type()
    {
        return TYPE;
    }
}
