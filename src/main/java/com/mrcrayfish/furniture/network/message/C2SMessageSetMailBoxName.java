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
public record C2SMessageSetMailBoxName(String name, BlockPos pos) implements CustomPacketPayload
{
    public static final Type<C2SMessageSetMailBoxName> TYPE = new Type<>(Reference.id("set_mail_box_name"));
    public static final StreamCodec<ByteBuf, C2SMessageSetMailBoxName> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(32), C2SMessageSetMailBoxName::name,
            BlockPos.STREAM_CODEC, C2SMessageSetMailBoxName::pos,
            C2SMessageSetMailBoxName::new);

    @Override
    public Type<C2SMessageSetMailBoxName> type()
    {
        return TYPE;
    }
}
