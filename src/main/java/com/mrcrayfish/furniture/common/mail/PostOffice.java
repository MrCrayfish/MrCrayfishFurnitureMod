package com.mrcrayfish.furniture.common.mail;

import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.core.UUIDUtil;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mrcrayfish.furniture.FurnitureConfig;
import com.mrcrayfish.furniture.Reference;
import com.mrcrayfish.furniture.tileentity.MailBoxBlockEntity;
import com.mrcrayfish.furniture.util.BlockEntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Author: MrCrayfish
 */
public class PostOffice extends SavedData
{
    private record PlayerMailBoxes(UUID playerId, List<MailBox> mailBoxes)
    {
        // Every mail box used to be saved next to its id, which it also knows itself
        private static final Codec<MailBox> NAMED_MAIL_BOX = MailBox.CODEC.fieldOf("MailBox").codec();

        private static final Codec<PlayerMailBoxes> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("PlayerUUID").forGetter(PlayerMailBoxes::playerId),
                NAMED_MAIL_BOX.listOf().optionalFieldOf("MailBoxes", List.of()).forGetter(PlayerMailBoxes::mailBoxes)
        ).apply(instance, PlayerMailBoxes::new));
    }

    private static final Codec<PostOffice> CODEC = PlayerMailBoxes.CODEC.listOf().optionalFieldOf("PlayerMailBoxes", List.of()).codec()
            .xmap(PostOffice::new, PostOffice::getPlayerMailBoxes);

    private static final SavedDataType<PostOffice> TYPE = new SavedDataType<>(Reference.id("post_office"), PostOffice::new, CODEC, null);

    private final Map<UUID, Map<UUID, MailBox>> playerMailboxMap = new HashMap<>();

    public PostOffice() {}

    private PostOffice(List<PlayerMailBoxes> saved)
    {
        saved.forEach(player -> {
            Map<UUID, MailBox> mailBoxes = this.playerMailboxMap.computeIfAbsent(player.playerId(), uuid -> new HashMap<>());
            player.mailBoxes().forEach(mailBox -> mailBoxes.put(mailBox.getId(), mailBox));
        });
    }

    private List<PlayerMailBoxes> getPlayerMailBoxes()
    {
        return this.playerMailboxMap.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> new PlayerMailBoxes(entry.getKey(), List.copyOf(entry.getValue().values())))
                .toList();
    }

    public static void registerMailBox(ServerPlayer player, UUID mailBoxId, String name, BlockPos pos)
    {
        PostOffice office = get(player.level().getServer());
        Map<UUID, MailBox> mailBoxMap = office.playerMailboxMap.computeIfAbsent(player.getUUID(), uuid -> new HashMap<>());
        mailBoxMap.put(mailBoxId, new MailBox(mailBoxId, name, player.getUUID(), player.getName().getString(), pos, player.level().dimension()));
        office.setDirty();
    }

    public static void unregisterMailBox(MinecraftServer server, UUID playerId, UUID mailBoxId)
    {
        PostOffice office = get(server);
        Map<UUID, MailBox> mailBoxMap = office.playerMailboxMap.computeIfAbsent(playerId, uuid -> new HashMap<>());
        mailBoxMap.remove(mailBoxId);
        office.setDirty();
    }

    public static List<MailBox> getMailBoxes(ServerPlayer playerEntity)
    {
        PostOffice office = get(playerEntity.level().getServer());
        return office.playerMailboxMap.values().stream().flatMap(map -> map.values().stream()).collect(Collectors.toList());
    }

    public static boolean sendMailToPlayer(MinecraftServer server, UUID playerId, UUID mailBoxId, Mail mail)
    {
        PostOffice office = get(server);
        Map<UUID, MailBox> mailBoxMap = office.playerMailboxMap.computeIfAbsent(playerId, uuid -> new HashMap<>());
        if(mailBoxMap.containsKey(mailBoxId))
        {
            if(mailBoxMap.get(mailBoxId).getMailCount() < FurnitureConfig.get().maxMailQueue())
            {
                mailBoxMap.get(mailBoxId).addMail(mail);
                office.setDirty();
                return true;
            }
        }
        return false;
    }

    /**
     * Gets a supplier which provides mail for the specified mail box. Every time you call
     * {@link Supplier#get} it will remove mail from the queue. You should also not store this
     * supplier as it holds the MinecraftServer instance.
     *
     * @param playerId
     * @param mailBoxId
     * @return
     */
    public static Supplier<Mail> getMailForPlayerMailBox(MinecraftServer server, UUID playerId, UUID mailBoxId)
    {
        return () ->
        {
            PostOffice office = get(server);
            if(office.playerMailboxMap.containsKey(playerId))
            {
                Map<UUID, MailBox> mailBoxMap = office.playerMailboxMap.get(playerId);
                if(mailBoxMap.containsKey(mailBoxId))
                {
                    MailBox mailBox = mailBoxMap.get(mailBoxId);
                    List<Mail> mailStorage = mailBox.getMailStorage();
                    if(!mailStorage.isEmpty())
                    {
                        office.setDirty();
                        return mailStorage.remove(0);
                    }
                }
            }
            return null;
        };
    }

    public static boolean setMailBoxName(MinecraftServer server, UUID playerId, UUID mailBoxId, String name)
    {
        name = name.trim();
        if(name.trim().isEmpty())
            return false;

        PostOffice office = get(server);
        if(!office.playerMailboxMap.containsKey(playerId))
            return false;

        Map<UUID, MailBox> mailBoxMap = office.playerMailboxMap.get(playerId);
        if(!mailBoxMap.containsKey(mailBoxId))
            return false;

        MailBox mailBox = mailBoxMap.get(mailBoxId);
        mailBox.setName(name);

        ServerLevel level = server.getLevel(mailBox.getLevelResourceKey());
        if(level == null || !level.isLoaded(mailBox.getPos()))
            return false;

        if(!(level.getBlockEntity(mailBox.getPos()) instanceof MailBoxBlockEntity mailBoxBlockEntity))
            return false;

        mailBoxBlockEntity.setMailBoxName(name);
        BlockEntityUtil.sendUpdatePacket(mailBoxBlockEntity);
        return true;
    }

    public static boolean isRegistered(MinecraftServer server, UUID playerId, UUID mailBoxId)
    {
        PostOffice office = get(server);
        if(office.playerMailboxMap.containsKey(playerId))
        {
            return office.playerMailboxMap.get(playerId).containsKey(mailBoxId);
        }
        return false;
    }

    private static PostOffice get(MinecraftServer server)
    {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /*
     * Cleans up invalid mail boxes or mail boxes removed by other means than a player.
     */
    public static void tick(MinecraftServer server)
    {
        if(server.getTickCount() % 1200 == 0)
        {
            PostOffice office = get(server);
            office.playerMailboxMap.values().forEach(map ->
            {
                Predicate<MailBox> removePredicate = mailBox ->
                {
                    BlockPos pos = mailBox.getPos();
                    ServerLevel level = server.getLevel(mailBox.getLevelResourceKey());
                    if(level != null)
                    {
                        if(level.isLoaded(pos))
                        {
                            if(level.getBlockEntity(pos) instanceof MailBoxBlockEntity mailBoxBlockEntity)
                            {
                                return mailBoxBlockEntity.getId() == null || !Objects.equals(mailBoxBlockEntity.getId(), mailBox.getId());
                            }
                            return true;
                        }
                        return false;
                    }
                    return true;
                };
                if(map.values().removeIf(removePredicate))
                {
                    office.setDirty();
                }
            });
        }
    }
}
