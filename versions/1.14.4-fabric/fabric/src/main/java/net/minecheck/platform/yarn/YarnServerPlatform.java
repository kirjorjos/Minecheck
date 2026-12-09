package net.minecheck.platform.yarn;

import net.minecheck.platform.api.BlockInfo;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.Supplier;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.Structure;
import net.minecraft.structure.StructureManager;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;

public class YarnServerPlatform implements ServerPlatform {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("minecheck");

  private volatile MinecraftServer server;

  public void setServer(MinecraftServer server) {
    this.server = server;
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isOnThread()) {
      return action.get();
    }
    // Not MinecraftServer#submit: 1.16.5 only inherits it from ThreadExecutor, and the runtime
    // method lookup on the server class fails there. execute(Runnable) is the same seam without the
    // signature that moved.
    java.util.concurrent.CompletableFuture<T> done = new java.util.concurrent.CompletableFuture<>();
    s.execute(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    return done.join();
  }

  private ServerWorld overworld() {
    MinecraftServer s = requireServer();
    ServerWorld world = s.getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD);
    if (world == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return world;
  }

  private static CompoundTag parseNbt(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return StringNbtReader.parse(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(Registry<T> registry, Identifier id, String what) {
    // A null get is the answer: 1.16.5's Registry has no containsId on the interface, and
    // calling it was a NoSuchMethodError at runtime rather than a compile error.
    T entry = registry.get(id);
    if (entry == null) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
    return entry;
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          String line = command.startsWith("/") ? command.substring(1) : command;
          return s.getCommandManager().execute(s.getCommandSource(), line);
        });
  }

  @Override
  public boolean isPlayerOnline(String name) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> s.getPlayerManager().getPlayer(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          s.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, null);
          s.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
          s.getGameRules().get(net.minecraft.world.GameRules.DO_WEATHER_CYCLE).set(false, null);
          // 1.14 has no insomnia rule; it arrives in 1.15. Mob spawning is off anyway.
          return null;
        });
  }

  @Override
  public java.util.List<net.minecheck.platform.api.EntityInfo> findEntities(
      String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private java.util.List<net.minecheck.platform.api.EntityInfo> findEntitiesOnServerThread(
      String type, String tag) {
    Identifier typeId = type == null ? null : Identifier.tryParse(type);
    ServerWorld world = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    // 1.15 has no iterateEntities: the same list comes from a typeless entity query.
    for (Entity entity : world.getEntities((net.minecraft.entity.EntityType<?>) null, e -> true)) {
      // 1.16.5 keeps an entity until the tick after it was removed, and a dying mob stays listed
      // for
      // its death animation. Neither is observable as present on a client, so neither is a match.
      if (entity.removed
          || (entity instanceof net.minecraft.entity.LivingEntity living && !living.isAlive())) {
        continue;
      }
      if (typeId != null && !Registry.ENTITY_TYPE.getId(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getScoreboardTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getEntityId(),
              Registry.ENTITY_TYPE.getId(entity.getType()).toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return java.util.List.copyOf(out);
  }

  /** Loaded-chunk count seen on the previous poll, and how many polls in a row it has held. */
  private int lastLoadedChunks = -1;

  private int quietPolls;

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld overworld = s.getWorld(net.minecraft.world.dimension.DimensionType.OVERWORLD);
          if (overworld == null) {
            return false;
          }
          // 1.15 exposes no pending-task count. Two observables stand in for it: the spawn chunk,
          // which vanilla keeps loaded through its START ticket, is generated — and the manager has
          // stopped taking chunks on. A region still being generated grows every few ticks; a
          // finished one sits still. Asking for chunk (0, 0) instead can never answer, because the
          // spawn region sits wherever the seed put it and a server with no player online loads
          // nothing else.
          net.minecraft.server.world.ServerChunkManager chunks = overworld.getChunkManager();
          net.minecraft.util.math.BlockPos spawn = overworld.getSpawnPos();
          boolean spawnReady =
              chunks.getChunk(
                      spawn.getX() >> 4,
                      spawn.getZ() >> 4,
                      net.minecraft.world.chunk.ChunkStatus.FULL,
                      false)
                  != null;
          int loaded = chunks.getLoadedChunkCount();
          quietPolls = loaded == lastLoadedChunks ? quietPolls + 1 : 0;
          lastLoadedChunks = loaded;
          return spawnReady && quietPolls >= QUIET_POLLS;
        });
  }

  /**
   * How many consecutive polls without a new chunk count as "generation has stopped taking work".
   */
  private static final int QUIET_POLLS = 20;

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getTimeOfDay());
  }

  @Override
  public boolean setWorldTime(long ticks) {
    runCommand("time set " + ticks);
    return true;
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          if (world.isThundering()) {
            return "thunder";
          }
          return world.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    runCommand("weather " + weather);
    return true;
  }

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    return s == null ? null : s.getLevelStorage().getSavesDirectory().resolve(s.getLevelName());
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.nbt.CompoundTag rules = overworld().getGameRules().toNbt();
          for (String key : rules.getKeys()) {
            out.put(key, rules.getString(key));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    runCommand("gamerule " + name + " " + value);
    return true;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          net.minecraft.structure.Structure template =
              new net.minecraft.structure.Structure();
          template.setAuthor("Minecheck");
          template.method_15174(
              world,
              new net.minecraft.util.math.BlockPos(x, y, z),
              new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              net.minecraft.block.Blocks.AIR);
          net.minecraft.nbt.CompoundTag tag = template.toTag(new net.minecraft.nbt.CompoundTag());
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (java.io.IOException e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(
        () -> {
          if (structure == null) {
            return false;
          }
          ServerWorld world = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            net.minecraft.structure.Structure template =
                new net.minecraft.structure.Structure();
            template.fromTag(tag);
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
            template.place(world, pos, new net.minecraft.structure.StructurePlacementData());
      return true;
          } catch (java.io.IOException e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
            return false;
          }
        });
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
          net.minecraft.block.enums.StructureBlockMode structureMode =
              net.minecraft.block.enums.StructureBlockMode.valueOf(mode);
          world.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
          world.setBlockState(
              pos,
              net.minecraft.block.Blocks.STRUCTURE_BLOCK
                  .getDefaultState()
                  .with(net.minecraft.block.StructureBlock.MODE, structureMode),
              3);
          net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setSize(new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ));
          structure.setOffset(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.markDirty();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          net.minecraft.block.entity.BlockEntity blockEntity =
              overworld().getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          net.minecraft.block.entity.BlockEntity blockEntity =
              world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
              && structure.loadStructure();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
            return null;
          }
          // One above the chunk's `sampleHeightmap`, which on this version reports the highest
          // blocking block rather than the first air above it. See the client's `groundHeight`.
          return world
                  .getChunk(x >> 4, z >> 4)
                  .sampleHeightmap(
                      net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x & 15, z & 15)
              + 1;
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().getChunkManager().isChunkLoaded(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          // The same forced ticket `forceload add` sets, so the chunk stays loaded for the rest of
          // the run; reading it through makes the load synchronous rather than a later tick.
          world.setChunkForced(chunkX, chunkZ, true);
          world.getChunk(chunkX, chunkZ);
          return world.getChunkManager().isChunkLoaded(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(Registry.ENTITY_TYPE, identifier, "entity type");
    ServerWorld world = overworld();
    CompoundTag compound = parseNbt(nbt);
    compound.putString("id", identifier.toString());
    Entity entity =
        EntityType.loadEntityWithPassengers(
            compound,
            world,
            loaded -> {
              loaded.refreshPositionAndAngles(x, y, z, loaded.getYaw(1.0f), loaded.getPitch(1.0f));
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof MobEntity mob) {
      mob.initialize(
          world, world.getLocalDifficulty(entity.getBlockPos()), SpawnType.COMMAND, null, null);
    }
    if (!world.spawnEntity(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    return entity.getEntityId();
  }

  @Override
  public boolean spawnBlock(String id, int x, int y, int z, String nbt, boolean replace) {
    return onServerThread(() -> spawnBlockOnServerThread(id, x, y, z, nbt, replace));
  }

  private boolean spawnBlockOnServerThread(
      String id, int x, int y, int z, String nbt, boolean replace) {
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    net.minecraft.block.Block block = requireRegistryEntry(Registry.BLOCK, identifier, "block");
    ServerWorld world = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !world.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.getDefaultState();
    if (!world.setBlockState(pos, state, 3)) {
      return false;
    }
    CompoundTag compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.fromTag(compound);
      }
    }
    return true;
  }

  @Override
  public int spawnItemDrop(String id, int count, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnItemDropOnServerThread(id, count, x, y, z, nbt));
  }

  private int spawnItemDropOnServerThread(
      String id, int count, double x, double y, double z, String nbt) {
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(Registry.ITEM, identifier, "item");
    ServerWorld world = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      stack.setTag(compound);
    }
    ItemEntity itemEntity = new ItemEntity(world, x, y, z, stack);
    if (!world.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getEntityId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerWorld world = overworld();
    StructureManager manager = world.getStructureManager();
    Structure template = manager.getStructure(identifier);
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlacementData placementData = new StructurePlacementData().setIgnoreEntities(true);
    // 1.15's Structure#place is void: it reports nothing, so a placed template is a success.
    template.place(world, pos, placementData);
    return true;
  }

  /**
   * The server's own view of the block, with the block entity's saved NBT — see
   * {@link net.minecheck.platform.api.ServerPlatform#getBlock}.
   */
  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    return getBlock(pos, null);
  }

  /**
   * The same read scoped to {@code dimension}, or to the overworld when it is {@code null} - see
   * {@link net.minecheck.platform.api.ServerPlatform#getBlock(BlockPosition, String)}. The answer
   * is {@code null} when that dimension is not loaded, the same "no answer yet" the unnamed read
   * reports for an unloaded position.
   */
  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    if (server == null) {
      return null;
    }
    ServerWorld world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.util.math.BlockPos blockPos =
              new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z());
          if (!world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            return null;
          }
          net.minecraft.block.BlockState state = world.getBlockState(blockPos);
          net.minecraft.block.entity.BlockEntity blockEntity = world.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.toTag(new net.minecraft.nbt.CompoundTag()));
          return new net.minecheck.platform.api.BlockInfo(
              net.minecraft.util.registry.Registry.BLOCK.getId(state.getBlock()).toString(), nbt);
        });
  }

  /** The world a read is scoped to: the named dimension when it is loaded, else the overworld. */
  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    net.minecraft.util.Identifier id = net.minecraft.util.Identifier.tryParse(dimension);
    if (id == null) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    try {
      net.minecraft.world.dimension.DimensionType type =
          net.minecraft.world.dimension.DimensionType.byId(id);
      return type == null ? null : server.getWorld(type);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("unknown dimension: " + dimension, e);
    }
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.StringTag s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNumberTag n) {
      if (el instanceof net.minecraft.nbt.LongTag l) {
        return l.getLong();
      }
      if (el instanceof net.minecraft.nbt.IntTag i) {
        return i.getInt();
      }
      if (el instanceof net.minecraft.nbt.ByteTag b) {
        return b.getByte();
      }
      if (el instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getShort();
      }
      return n.getDouble();
    }
    if (el instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
