package com.underworld.mod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class UnderWorldSavedData extends SavedData {
    private static final String DATA_NAME = "under_world_data";

    private boolean friendHasJoined = false;
    private boolean friendInTabList = false;
    @Nullable
    private UUID friendEntityUuid = null;
    private boolean eventsPaused = false;
    /** Whether the puzzle in The House is already solved. Persisted: on a dedicated server the
     *  static flag died with the JVM and the gate silently re-locked after every restart. */
    private boolean housePuzzleSolved = false;
    private int eventCooldownTicks = 600;
    private int ambientChatTimerTicks = 1200;
    private int friendStalkCooldownTicks = 900;
    private int truthCooldownTicks = 12000;
    private int structureEventCooldownTicks = 1200;
    private long funWorldDayTime = 1000L;
    private long coralReefDayTime = 1000L;
    private final Map<UUID, BlockPos> returnPositions = new HashMap<>();
    private final Map<UUID, Integer> errorReturnTimers = new HashMap<>();
    private final Set<UUID> pendingTruthPillars = new HashSet<>();
    private final Set<String> spawnedLoreStructures = new HashSet<>();
    private final Map<UUID, List<ItemStack>> confiscatedOldCityItems = new HashMap<>();
    private final Map<UUID, Integer> hallReturnTimers = new HashMap<>();
    private final Map<UUID, List<CompoundTag>> confiscatedHallItems = new HashMap<>();
    private final Set<UUID> voidProjectBookPlayers = new HashSet<>();
    private final Set<UUID> pendingNetherWarps = new HashSet<>();
    /** Tamed workers, per owner: their UUID and the last place they stood, per dimension. */
    private final Map<UUID, List<String>> workerPets = new HashMap<>();

    public UnderWorldSavedData() {}

    public static UnderWorldSavedData get(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            return new UnderWorldSavedData();
        }
        return overworld.getDataStorage().computeIfAbsent(
                UnderWorldSavedData::load,
                UnderWorldSavedData::new,
                DATA_NAME
        );
    }

    public static UnderWorldSavedData get(ServerLevel level) {
        return get(level.getServer());
    }

    public static UnderWorldSavedData load(CompoundTag tag) {
        UnderWorldSavedData data = new UnderWorldSavedData();
        data.friendHasJoined = tag.getBoolean("FriendHasJoined");
        data.friendInTabList = tag.getBoolean("FriendInTabList");
        if (tag.hasUUID("FriendEntityUuid")) {
            data.friendEntityUuid = tag.getUUID("FriendEntityUuid");
        }
        data.eventsPaused = tag.getBoolean("EventsPaused");
        data.housePuzzleSolved = tag.getBoolean("HousePuzzleSolved");
        CompoundTag pets = tag.getCompound("WorkerPets");
        for (String ownerKey : pets.getAllKeys()) {
            try {
                UUID owner = UUID.fromString(ownerKey);
                ListTag list = pets.getList(ownerKey, 8);
                List<String> entries = new ArrayList<>();
                for (int i = 0; i < list.size(); i++) {
                    entries.add(list.getString(i));
                }
                data.workerPets.put(owner, entries);
            } catch (IllegalArgumentException ignored) {
            }
        }
        data.eventCooldownTicks = tag.contains("EventCooldownTicks") ? tag.getInt("EventCooldownTicks") : 600;
        data.ambientChatTimerTicks = tag.contains("AmbientChatTimerTicks") ? tag.getInt("AmbientChatTimerTicks") : 1200;
        data.friendStalkCooldownTicks = tag.contains("FriendStalkCooldownTicks") ? tag.getInt("FriendStalkCooldownTicks") : 900;
        data.truthCooldownTicks = tag.contains("TruthCooldownTicks") ? tag.getInt("TruthCooldownTicks") : 12000;
        data.structureEventCooldownTicks = tag.contains("StructureEventCooldownTicks") ? tag.getInt("StructureEventCooldownTicks") : 1200;
        data.funWorldDayTime = tag.contains("FunWorldDayTime") ? tag.getLong("FunWorldDayTime") : 1000L;
        data.coralReefDayTime = tag.contains("CoralReefDayTime") ? tag.getLong("CoralReefDayTime") : 1000L;

        if (tag.contains("ReturnPositions", 10)) {
            CompoundTag returns = tag.getCompound("ReturnPositions");
            for (String key : returns.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    CompoundTag posTag = returns.getCompound(key);
                    data.returnPositions.put(uuid, new BlockPos(posTag.getInt("x"), posTag.getInt("y"), posTag.getInt("z")));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (tag.contains("ErrorReturnTimers", 10)) {
            CompoundTag timers = tag.getCompound("ErrorReturnTimers");
            for (String key : timers.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int ticks = timers.getInt(key);
                    if (ticks > 0) {
                        data.errorReturnTimers.put(uuid, ticks);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (tag.contains("PendingTruthPillars", Tag.TAG_LIST)) {
            ListTag list = tag.getList("PendingTruthPillars", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                try {
                    data.pendingTruthPillars.add(UUID.fromString(list.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (tag.contains("SpawnedLoreStructures", Tag.TAG_LIST)) {
            ListTag loreList = tag.getList("SpawnedLoreStructures", Tag.TAG_STRING);
            for (int i = 0; i < loreList.size(); i++) {
                data.spawnedLoreStructures.add(loreList.getString(i));
            }
        }
        if (tag.contains("ConfiscatedOldCityItems", Tag.TAG_COMPOUND)) {
            CompoundTag confiscated = tag.getCompound("ConfiscatedOldCityItems");
            for (String key : confiscated.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    ListTag itemList = confiscated.getList(key, Tag.TAG_COMPOUND);
                    List<ItemStack> stacks = new ArrayList<>();
                    for (int i = 0; i < itemList.size(); i++) {
                        ItemStack s = ItemStack.of(itemList.getCompound(i));
                        if (!s.isEmpty()) {
                            stacks.add(s);
                        }
                    }
                    if (!stacks.isEmpty()) {
                        data.confiscatedOldCityItems.put(uuid, stacks);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (tag.contains("HallReturnTimers", Tag.TAG_COMPOUND)) {
            CompoundTag hallTimers = tag.getCompound("HallReturnTimers");
            for (String key : hallTimers.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int ticks = hallTimers.getInt(key);
                    if (ticks > 0) {
                        data.hallReturnTimers.put(uuid, ticks);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (tag.contains("ConfiscatedHallItems", Tag.TAG_COMPOUND)) {
            CompoundTag hallItems = tag.getCompound("ConfiscatedHallItems");
            for (String key : hallItems.getAllKeys()) {
                try {
                    UUID uuid = UUID.fromString(key);
                    ListTag itemList = hallItems.getList(key, Tag.TAG_COMPOUND);
                    List<CompoundTag> entries = new ArrayList<>();
                    for (int i = 0; i < itemList.size(); i++) {
                        entries.add(itemList.getCompound(i).copy());
                    }
                    if (!entries.isEmpty()) {
                        data.confiscatedHallItems.put(uuid, entries);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (tag.contains("VoidProjectBookPlayers", Tag.TAG_LIST)) {
            ListTag bookList = tag.getList("VoidProjectBookPlayers", Tag.TAG_STRING);
            for (int i = 0; i < bookList.size(); i++) {
                try {
                    data.voidProjectBookPlayers.add(UUID.fromString(bookList.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (tag.contains("PendingNetherWarps", Tag.TAG_LIST)) {
            ListTag netherList = tag.getList("PendingNetherWarps", Tag.TAG_STRING);
            for (int i = 0; i < netherList.size(); i++) {
                try {
                    data.pendingNetherWarps.add(UUID.fromString(netherList.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("FriendHasJoined", this.friendHasJoined);
        tag.putBoolean("FriendInTabList", this.friendInTabList);
        if (this.friendEntityUuid != null) {
            tag.putUUID("FriendEntityUuid", this.friendEntityUuid);
        }
        tag.putBoolean("EventsPaused", this.eventsPaused);
        tag.putBoolean("HousePuzzleSolved", this.housePuzzleSolved);
        tag.putInt("EventCooldownTicks", this.eventCooldownTicks);
        tag.putInt("AmbientChatTimerTicks", this.ambientChatTimerTicks);
        tag.putInt("FriendStalkCooldownTicks", this.friendStalkCooldownTicks);
        tag.putInt("TruthCooldownTicks", this.truthCooldownTicks);
        tag.putInt("StructureEventCooldownTicks", this.structureEventCooldownTicks);
        tag.putLong("FunWorldDayTime", this.funWorldDayTime);
        tag.putLong("CoralReefDayTime", this.coralReefDayTime);

        CompoundTag returns = new CompoundTag();
        for (Map.Entry<UUID, BlockPos> entry : this.returnPositions.entrySet()) {
            CompoundTag posTag = new CompoundTag();
            posTag.putInt("x", entry.getValue().getX());
            posTag.putInt("y", entry.getValue().getY());
            posTag.putInt("z", entry.getValue().getZ());
            returns.put(entry.getKey().toString(), posTag);
        }
        tag.put("ReturnPositions", returns);

        CompoundTag timers = new CompoundTag();
        for (Map.Entry<UUID, Integer> entry : this.errorReturnTimers.entrySet()) {
            if (entry.getValue() > 0) {
                timers.putInt(entry.getKey().toString(), entry.getValue());
            }
        }
        tag.put("ErrorReturnTimers", timers);

        ListTag pendingPillars = new ListTag();
        for (UUID uuid : this.pendingTruthPillars) {
            pendingPillars.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("PendingTruthPillars", pendingPillars);

        ListTag loreList = new ListTag();
        for (String loreKey : this.spawnedLoreStructures) {
            loreList.add(StringTag.valueOf(loreKey));
        }
        tag.put("SpawnedLoreStructures", loreList);

        CompoundTag confiscated = new CompoundTag();
        for (Map.Entry<UUID, List<ItemStack>> entry : this.confiscatedOldCityItems.entrySet()) {
            List<ItemStack> list = entry.getValue();
            if (list == null || list.isEmpty()) continue;
            ListTag itemList = new ListTag();
            for (ItemStack s : list) {
                if (!s.isEmpty()) {
                    itemList.add(s.save(new CompoundTag()));
                }
            }
            if (!itemList.isEmpty()) {
                confiscated.put(entry.getKey().toString(), itemList);
            }
        }
        tag.put("ConfiscatedOldCityItems", confiscated);

        CompoundTag hallTimers = new CompoundTag();
        for (Map.Entry<UUID, Integer> entry : this.hallReturnTimers.entrySet()) {
            if (entry.getValue() > 0) {
                hallTimers.putInt(entry.getKey().toString(), entry.getValue());
            }
        }
        tag.put("HallReturnTimers", hallTimers);

        CompoundTag hallItems = new CompoundTag();
        for (Map.Entry<UUID, List<CompoundTag>> entry : this.confiscatedHallItems.entrySet()) {
            List<CompoundTag> list = entry.getValue();
            if (list == null || list.isEmpty()) continue;
            ListTag itemList = new ListTag();
            for (CompoundTag c : list) {
                itemList.add(c.copy());
            }
            if (!itemList.isEmpty()) {
                hallItems.put(entry.getKey().toString(), itemList);
            }
        }
        tag.put("ConfiscatedHallItems", hallItems);

        ListTag bookList = new ListTag();
        for (UUID uuid : this.voidProjectBookPlayers) {
            bookList.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("VoidProjectBookPlayers", bookList);

        ListTag netherList = new ListTag();
        for (UUID uuid : this.pendingNetherWarps) {
            netherList.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("PendingNetherWarps", netherList);

        CompoundTag pets = new CompoundTag();
        for (Map.Entry<UUID, List<String>> entry : this.workerPets.entrySet()) {
            ListTag list = new ListTag();
            for (String value : entry.getValue()) {
                list.add(StringTag.valueOf(value));
            }
            pets.put(entry.getKey().toString(), list);
        }
        tag.put("WorkerPets", pets);
        return tag;
    }

    public boolean hasFriendJoined() {
        return this.friendHasJoined;
    }

    public void setFriendHasJoined(boolean friendHasJoined) {
        this.friendHasJoined = friendHasJoined;
        setDirty();
    }

    public boolean isFriendInTabList() {
        return this.friendInTabList;
    }

    public void setFriendInTabList(boolean friendInTabList) {
        this.friendInTabList = friendInTabList;
        setDirty();
    }

    @Nullable
    public UUID getFriendEntityUuid() {
        return this.friendEntityUuid;
    }

    public void setFriendEntityUuid(@Nullable UUID friendEntityUuid) {
        this.friendEntityUuid = friendEntityUuid;
        setDirty();
    }

    public boolean isHousePuzzleSolved() {
        return this.housePuzzleSolved;
    }

    public void setHousePuzzleSolved(boolean solved) {
        this.housePuzzleSolved = solved;
        this.setDirty();
    }

    // ------------------------------------------------------------------ worker pets

    /**
     * Remembers a pet so he can be fetched later.
     *
     * <p>Finding him by scanning a dimension only works while he happens to be loaded, and
     * that is exactly the bug: you step into a portal, he is out of range, his chunk unloads,
     * and there is nothing left to find. The UUID plus the block he was standing on is enough
     * to load him back from disk when needed.
     */
    public void rememberWorkerPet(UUID owner, UUID pet, ResourceLocation dimension, BlockPos pos) {
        List<String> entries = this.workerPets.computeIfAbsent(owner, k -> new ArrayList<>());
        String id = pet.toString();
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).startsWith(id)) {
                entries.remove(i);
                break;
            }
        }
        entries.add(id + "|" + dimension + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ());
        // a player can only reasonably own a handful; keep the list bounded regardless
        while (entries.size() > 8) {
            entries.remove(0);
        }
        setDirty();
    }

    /** Every pet recorded for this owner: {@code uuid|dimension|x|y|z}. */
    public List<String> getWorkerPets(UUID owner) {
        List<String> entries = this.workerPets.get(owner);
        return entries == null ? List.of() : List.copyOf(entries);
    }

    public void forgetWorkerPet(UUID owner, UUID pet) {
        List<String> entries = this.workerPets.get(owner);
        if (entries == null) {
            return;
        }
        String id = pet.toString();
        entries.removeIf(entry -> entry.startsWith(id));
        if (entries.isEmpty()) {
            this.workerPets.remove(owner);
        }
        setDirty();
    }

    public void forgetWorkerPets(UUID owner) {
        if (this.workerPets.remove(owner) != null) {
            setDirty();
        }
    }

    public boolean areEventsPaused() {
        return this.eventsPaused;
    }

    public void setEventsPaused(boolean eventsPaused) {
        this.eventsPaused = eventsPaused;
        setDirty();
    }

    public int getEventCooldownTicks() {
        return this.eventCooldownTicks;
    }

    public void setEventCooldownTicks(int eventCooldownTicks) {
        this.eventCooldownTicks = Math.max(0, eventCooldownTicks);
        setDirty();
    }

    public int getAmbientChatTimerTicks() {
        return this.ambientChatTimerTicks;
    }

    public void setAmbientChatTimerTicks(int ambientChatTimerTicks) {
        this.ambientChatTimerTicks = Math.max(0, ambientChatTimerTicks);
        setDirty();
    }

    public int getFriendStalkCooldownTicks() {
        return this.friendStalkCooldownTicks;
    }

    public void setFriendStalkCooldownTicks(int ticks) {
        this.friendStalkCooldownTicks = Math.max(0, ticks);
        setDirty();
    }

    public int getTruthCooldownTicks() {
        return this.truthCooldownTicks;
    }

    public void setTruthCooldownTicks(int ticks) {
        this.truthCooldownTicks = Math.max(0, ticks);
        setDirty();
    }

    public long getFunWorldDayTime() {
        return this.funWorldDayTime;
    }

    public void setFunWorldDayTime(long funWorldDayTime) {
        this.funWorldDayTime = Math.max(0L, funWorldDayTime);
        setDirty();
    }

    public long getCoralReefDayTime() {
        return this.coralReefDayTime;
    }

    public void setCoralReefDayTime(long coralReefDayTime) {
        this.coralReefDayTime = Math.max(0L, coralReefDayTime);
        setDirty();
    }

    public void markTruthPillarPending(UUID playerId) {
        this.pendingTruthPillars.add(playerId);
        setDirty();
    }

    public boolean hasPendingTruthPillar(UUID playerId) {
        return this.pendingTruthPillars.contains(playerId);
    }

    public boolean consumePendingTruthPillar(UUID playerId) {
        boolean removed = this.pendingTruthPillars.remove(playerId);
        if (removed) {
            setDirty();
        }
        return removed;
    }

    public void saveReturnPos(UUID playerId, BlockPos pos) {
        this.returnPositions.put(playerId, pos.immutable());
        setDirty();
    }

    @Nullable
    public BlockPos getReturnPos(UUID playerId) {
        return this.returnPositions.get(playerId);
    }

    public void setErrorReturnTimer(UUID playerId, int ticks) {
        if (ticks <= 0) {
            this.errorReturnTimers.remove(playerId);
        } else {
            this.errorReturnTimers.put(playerId, ticks);
        }
        setDirty();
    }

    public int getErrorReturnTimer(UUID playerId) {
        return this.errorReturnTimers.getOrDefault(playerId, 0);
    }

    public void clearErrorReturnTimer(UUID playerId) {
        if (this.errorReturnTimers.remove(playerId) != null) {
            setDirty();
        }
    }

    public int getStructureEventCooldownTicks() {
        return this.structureEventCooldownTicks;
    }

    public void setStructureEventCooldownTicks(int ticks) {
        this.structureEventCooldownTicks = Math.max(0, ticks);
        setDirty();
    }

    public boolean hasLoreStructureSpawned(String key) {
        return this.spawnedLoreStructures.contains(key);
    }

    public void markLoreStructureSpawned(String key) {
        if (this.spawnedLoreStructures.add(key)) {
            setDirty();
        }
    }

    public void addConfiscatedOldCityItems(UUID playerId, List<ItemStack> items) {
        if (items.isEmpty()) return;
        this.confiscatedOldCityItems.computeIfAbsent(playerId, k -> new ArrayList<>()).addAll(items);
        setDirty();
    }

    public List<ItemStack> popConfiscatedOldCityItems(UUID playerId) {
        List<ItemStack> removed = this.confiscatedOldCityItems.remove(playerId);
        if (removed != null && !removed.isEmpty()) {
            setDirty();
            return removed;
        }
        return List.of();
    }

    public void setHallReturnTimer(UUID playerId, int ticks) {
        if (ticks <= 0) {
            this.hallReturnTimers.remove(playerId);
        } else {
            this.hallReturnTimers.put(playerId, ticks);
        }
        setDirty();
    }

    public int getHallReturnTimer(UUID playerId) {
        return this.hallReturnTimers.getOrDefault(playerId, 0);
    }

    public void clearHallReturnTimer(UUID playerId) {
        if (this.hallReturnTimers.remove(playerId) != null) {
            setDirty();
        }
    }

    public void setConfiscatedHallItems(UUID playerId, List<CompoundTag> slotEntries) {
        if (slotEntries.isEmpty()) {
            this.confiscatedHallItems.remove(playerId);
        } else {
            this.confiscatedHallItems.put(playerId, new ArrayList<>(slotEntries));
        }
        setDirty();
    }

    public List<CompoundTag> popConfiscatedHallItems(UUID playerId) {
        List<CompoundTag> removed = this.confiscatedHallItems.remove(playerId);
        if (removed != null && !removed.isEmpty()) {
            setDirty();
            return removed;
        }
        return List.of();
    }

    public boolean hasVoidProjectBook(UUID playerId) {
        return this.voidProjectBookPlayers.contains(playerId);
    }

    public void markVoidProjectBook(UUID playerId) {
        if (this.voidProjectBookPlayers.add(playerId)) {
            setDirty();
        }
    }

    public void markPendingNetherWarp(UUID playerId) {
        if (this.pendingNetherWarps.add(playerId)) {
            setDirty();
        }
    }

    public boolean hasPendingNetherWarp(UUID playerId) {
        return this.pendingNetherWarps.contains(playerId);
    }

    public boolean consumePendingNetherWarp(UUID playerId) {
        boolean removed = this.pendingNetherWarps.remove(playerId);
        if (removed) {
            setDirty();
        }
        return removed;
    }
}
