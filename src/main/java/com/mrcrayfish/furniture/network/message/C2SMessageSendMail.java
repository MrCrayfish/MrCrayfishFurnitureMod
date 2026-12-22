package com.mrcrayfish.furniture.network.message;

import com.mrcrayfish.furniture.Reference;
import net.minecraft.core.UUIDUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

/**
 * Author: MrCrayfish
 */
public record C2SMessageSendMail(UUID playerId, UUID mailBoxId) implements CustomPacketPayload
{
    public static final Type<C2SMessageSendMail> TYPE = new Type<>(Reference.id("send_mail"));
    public static final StreamCodec<ByteBuf, C2SMessageSendMail> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, C2SMessageSendMail::playerId,
            UUIDUtil.STREAM_CODEC, C2SMessageSendMail::mailBoxId,
            C2SMessageSendMail::new);

    @Override
    public Type<C2SMessageSendMail> type()
    {
        return TYPE;
    }
}
