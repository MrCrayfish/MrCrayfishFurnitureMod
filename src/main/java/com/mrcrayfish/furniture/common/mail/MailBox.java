package com.mrcrayfish.furniture.common.mail;

import com.mrcrayfish.furniture.client.MailBoxEntry;
import net.minecraft.core.UUIDUtil;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Author: MrCrayfish
 */
public class MailBox
{
    public static final Codec<MailBox> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("MailBoxUUID").forGetter(MailBox::getId),
            Codec.STRING.fieldOf("MailBoxName").forGetter(MailBox::getName),
            UUIDUtil.CODEC.fieldOf("OwnerUUID").forGetter(MailBox::getOwnerId),
            Codec.STRING.fieldOf("OwnerName").forGetter(MailBox::getOwnerName),
            Codec.LONG.xmap(BlockPos::of, BlockPos::asLong).fieldOf("Pos").forGetter(MailBox::getPos),
            Level.RESOURCE_KEY_CODEC.fieldOf("World").forGetter(MailBox::getLevelResourceKey),
            Mail.CODEC.listOf().optionalFieldOf("MailStorage", List.of()).forGetter(MailBox::getMailStorage)
    ).apply(instance, (id, name, ownerId, ownerName, pos, level, mail) -> {
        MailBox mailBox = new MailBox(id, name, ownerId, ownerName, pos, level);
        mailBox.mailStorage.addAll(mail);
        return mailBox;
    }));

    private UUID id;
    private String name;
    private UUID ownerId;
    private String ownerName;
    private BlockPos pos;
    private ResourceKey<Level> levelResourceKey = Level.OVERWORLD;
    private List<Mail> mailStorage = new ArrayList<>();

    public MailBox(UUID id, String name, UUID ownerId, String ownerName, BlockPos pos, ResourceKey<Level> levelResourceKey)
    {
        this.id = id;
        this.name = name;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.pos = pos;
        this.levelResourceKey = levelResourceKey;
    }

    public UUID getId()
    {
        return id;
    }

    public String getName()
    {
        return this.name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public UUID getOwnerId()
    {
        return this.ownerId;
    }

    public String getOwnerName()
    {
        return this.ownerName;
    }

    public BlockPos getPos()
    {
        return this.pos;
    }

    public ResourceKey<Level> getLevelResourceKey()
    {
        return levelResourceKey;
    }

    public void addMail(Mail mail)
    {
        this.mailStorage.add(mail);
    }

    public List<Mail> getMailStorage()
    {
        return this.mailStorage;
    }

    public int getMailCount()
    {
        return this.mailStorage.size();
    }

    public MailBoxEntry createEntry()
    {
        return new MailBoxEntry(this.id, this.name, this.ownerId, this.ownerName);
    }
}
