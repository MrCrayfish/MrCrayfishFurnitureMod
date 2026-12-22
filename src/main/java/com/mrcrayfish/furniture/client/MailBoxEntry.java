package com.mrcrayfish.furniture.client;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/**
 * Author: MrCrayfish
 */
public record MailBoxEntry(UUID mailBoxId, String name, UUID ownerId, String ownerName)
{
    public static final StreamCodec<ByteBuf, MailBoxEntry> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, MailBoxEntry::mailBoxId,
            ByteBufCodecs.STRING_UTF8, MailBoxEntry::name,
            UUIDUtil.STREAM_CODEC, MailBoxEntry::ownerId,
            ByteBufCodecs.STRING_UTF8, MailBoxEntry::ownerName,
            MailBoxEntry::new);
}
