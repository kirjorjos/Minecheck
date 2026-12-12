package net.minecheck.platform.yarn;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.Supplier;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
//? if 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
import net.minecheck.platform.api.BlockInfo;
//?}
          // 1.20.2 made executeWithPrefix void. The dispatcher is what it called, and it still
          // returns the command's result count, which scripts assert on.
    // `time set` reports the players it changed, so a world already at that time answers 0. The
    // command having run is success; only an unknown command is a failure.
    // Same no-op rule as setWorldTime: `weather clear` answers 0 when it is already clear.
          // The same forced ticket `forceload add` sets, so the chunk stays loaded for the rest of
          // the run; reading it through makes the load synchronous rather than a later tick.
  /**
   * The server's own view of the block, with the block entity's saved NBT — see
   * {@link net.minecheck.platform.api.ServerPlatform#getBlock}.
   */
  /**
   * The same read scoped to {@code dimension}, or to the overworld when it is {@code null} - see
   * {@link net.minecheck.platform.api.ServerPlatform#getBlock(BlockPosition, String)}. The answer
   * is {@code null} when that dimension is not loaded, the same "no answer yet" the unnamed read
   * reports for an unloaded position.
   */
  /** The world a read is scoped to: the named dimension when it is loaded, else the overworld. */
//? if 1.21 || 1.21.1 {
public class YarnServerPlatform implements ServerPlatform {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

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

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    return s == null ? null : s.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          net.minecraft.structure.StructureTemplate template =
              new net.minecraft.structure.StructureTemplate();
          template.setAuthor("Minecheck");
          template.saveFromWorld(
              world,
              new net.minecraft.util.math.BlockPos(x, y, z),
              new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              net.minecraft.block.Blocks.AIR);
          net.minecraft.nbt.NbtCompound tag = template.writeNbt(new net.minecraft.nbt.NbtCompound());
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
            net.minecraft.nbt.NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
            net.minecraft.structure.StructureTemplate template =
                new net.minecraft.structure.StructureTemplate();
            template.readNbt(
                world
                    .getRegistryManager()
                    .get(net.minecraft.registry.RegistryKeys.BLOCK)
                    .getReadOnlyWrapper(),
                tag);
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
            return template.place(
                world,
                pos,
                pos,
                new net.minecraft.structure.StructurePlacementData(),
                world.getRandom(),
                2);
          } catch (java.io.IOException e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
            return false;
          }
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isOnThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerWorld overworld() {
    MinecraftServer s = requireServer();
    ServerWorld world = s.getWorld(net.minecraft.world.World.OVERWORLD);
    if (world == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return world;
  }

  private static NbtCompound parseNbt(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return NbtHelper.fromNbtProviderString(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(Registry<T> registry, Identifier id, String what) {
    if (!registry.containsId(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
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
          String cmd = command.startsWith("/") ? command.substring(1) : command;
          try {
            return s.getCommandManager().getDispatcher().execute(cmd, s.getCommandSource());
          } catch (CommandSyntaxException e) {
            LOG.warning(String.format("Minecheck: command failed: %s: %s", cmd, e.getMessage()));
            return 0;
          }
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
          s.getGameRules().get(net.minecraft.world.GameRules.DO_INSOMNIA).set(false, null);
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
    for (Entity entity : world.iterateEntities()) {
      if (typeId != null && !Registries.ENTITY_TYPE.getId(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getCommandTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registries.ENTITY_TYPE.getId(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getCommandTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld overworld = s.getWorld(net.minecraft.world.World.OVERWORLD);
          return overworld != null && overworld.getChunkManager().getPendingTasks() == 0;
        });
  }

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
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
            return null;
          }
          return world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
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
    requireRegistryEntry(Registries.ENTITY_TYPE, identifier, "entity type");
    ServerWorld world = overworld();
    NbtCompound compound = parseNbt(nbt);
    compound.putString("id", identifier.toString());
    Entity entity =
        EntityType.loadEntityWithPassengers(
            compound,
            world,
            loaded -> {
              loaded.refreshPositionAndAngles(x, y, z, loaded.getYaw(), loaded.getPitch());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof MobEntity mob) {
      mob.initialize(
          world, world.getLocalDifficulty(entity.getBlockPos()), SpawnReason.COMMAND, null);
    }
    if (!world.spawnNewEntityAndPassengers(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    return entity.getId();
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
    net.minecraft.block.Block block = requireRegistryEntry(Registries.BLOCK, identifier, "block");
    ServerWorld world = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !world.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.getDefaultState();
    if (!world.setBlockState(pos, state, 3)) {
      return false;
    }
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.readComponentlessNbt(compound, world.getRegistryManager());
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
    Item item = requireRegistryEntry(Registries.ITEM, identifier, "item");
    ServerWorld world = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      stack.set(
          net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
          net.minecraft.component.type.NbtComponent.of(compound));
    }
    ItemEntity itemEntity = new ItemEntity(world, x, y, z, stack);
    if (!world.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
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
    StructureTemplateManager manager = world.getStructureTemplateManager();
    StructureTemplate template =
        manager
            .getTemplate(identifier)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlacementData placementData = new StructurePlacementData().setIgnoreEntities(true);
    return template.place(world, pos, pos, placementData, world.getRandom(), 2);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    return getBlock(pos, null);
  }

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
              blockEntity == null ? null : nbtToMap(blockEntity.createNbt(world.getRegistryManager()));
          return new net.minecheck.platform.api.BlockInfo(
              net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerWorld world : server.getWorlds()) {
      if (dimension.equals(world.getRegistryKey().getValue().toString())) {
        return world;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 1.21.4 {
public class YarnServerPlatform implements ServerPlatform {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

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

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    return s == null ? null : s.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.nbt.NbtCompound rules = overworld().getGameRules().toNbt();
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
          net.minecraft.structure.StructureTemplate template =
              new net.minecraft.structure.StructureTemplate();
          template.setAuthor("Minecheck");
          template.saveFromWorld(
              world,
              new net.minecraft.util.math.BlockPos(x, y, z),
              new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              net.minecraft.block.Blocks.AIR);
          net.minecraft.nbt.NbtCompound tag =
              template.writeNbt(new net.minecraft.nbt.NbtCompound());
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
            net.minecraft.nbt.NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
            net.minecraft.structure.StructureTemplate template =
                new net.minecraft.structure.StructureTemplate();
            template.readNbt(
                world.getRegistryManager().getOrThrow(net.minecraft.registry.RegistryKeys.BLOCK),
                tag);
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
            return template.place(
                world,
                pos,
                pos,
                new net.minecraft.structure.StructurePlacementData(),
                world.getRandom(),
                2);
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
          BlockEntity blockEntity = world.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
            return false;
          }
          structure.setTemplateName(name);
          structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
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
          BlockEntity blockEntity =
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
          BlockEntity blockEntity =
              world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
              && structure.loadStructure(world);
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isOnThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerWorld overworld() {
    MinecraftServer s = requireServer();
    ServerWorld world = s.getWorld(net.minecraft.world.World.OVERWORLD);
    if (world == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return world;
  }

  private static NbtCompound parseNbt(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return NbtHelper.fromNbtProviderString(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(Registry<T> registry, Identifier id, String what) {
    if (!registry.containsId(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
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
          String cmd = command.startsWith("/") ? command.substring(1) : command;
          try {
            return s.getCommandManager().getDispatcher().execute(cmd, s.getCommandSource());
          } catch (CommandSyntaxException e) {
            LOG.warning(String.format("Minecheck: command failed: %s: %s", cmd, e.getMessage()));
            return 0;
          }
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
          s.getGameRules().get(net.minecraft.world.GameRules.DO_INSOMNIA).set(false, null);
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
    for (Entity entity : world.iterateEntities()) {
      if (typeId != null && !Registries.ENTITY_TYPE.getId(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getCommandTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registries.ENTITY_TYPE.getId(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getCommandTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld overworld = s.getWorld(net.minecraft.world.World.OVERWORLD);
          return overworld != null && overworld.getChunkManager().getPendingTasks() == 0;
        });
  }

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
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
            return null;
          }
          return world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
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
    requireRegistryEntry(Registries.ENTITY_TYPE, identifier, "entity type");
    ServerWorld world = overworld();
    NbtCompound compound = parseNbt(nbt);
    compound.putString("id", identifier.toString());
    Entity entity =
        EntityType.loadEntityWithPassengers(
            compound,
            world,
            SpawnReason.COMMAND,
            loaded -> {
              loaded.refreshPositionAndAngles(x, y, z, loaded.getYaw(), loaded.getPitch());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof MobEntity mob) {
      mob.initialize(
          world, world.getLocalDifficulty(entity.getBlockPos()), SpawnReason.COMMAND, null);
    }
    if (!world.spawnNewEntityAndPassengers(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    return entity.getId();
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
    net.minecraft.block.Block block = requireRegistryEntry(Registries.BLOCK, identifier, "block");
    ServerWorld world = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !world.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.getDefaultState();
    if (!world.setBlockState(pos, state, 3)) {
      return false;
    }
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.readComponentlessNbt(compound, world.getRegistryManager());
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
    Item item = requireRegistryEntry(Registries.ITEM, identifier, "item");
    ServerWorld world = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      stack.set(
          net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
          net.minecraft.component.type.NbtComponent.of(compound));
    }
    ItemEntity itemEntity = new ItemEntity(world, x, y, z, stack);
    if (!world.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    return getBlock(pos, null);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    if (server == null) {
      return null;
    }
    return onServerThread(
        () -> {
          ServerWorld world = worldNamed(dimension);
          if (world == null) {
            return null;
          }
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!world.getChunkManager().isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            return null;
          }
          BlockState state = world.getBlockState(blockPos);
          BlockEntity blockEntity = world.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.createNbt(world.getRegistryManager()));
          return new net.minecheck.platform.api.BlockInfo(
              Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
        });
  }

  private ServerWorld worldNamed(String dimension) {
    MinecraftServer s = requireServer();
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    net.minecraft.util.Identifier id = net.minecraft.util.Identifier.tryParse(dimension);
    if (id == null) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return s.getWorld(
        net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.WORLD, id));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerWorld world = overworld();
    StructureTemplateManager manager = world.getStructureTemplateManager();
    StructureTemplate template =
        manager
            .getTemplate(identifier)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlacementData placementData = new StructurePlacementData().setIgnoreEntities(true);
    return template.place(world, pos, pos, placementData, world.getRandom(), 2);
  }
}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
public class YarnServerPlatform implements ServerPlatform {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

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

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    return s == null
        ? null
        : s.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.nbt.NbtCompound rules = overworld().getGameRules().toNbt();
          for (String key : rules.getKeys()) {
            out.put(key, rules.getString(key, ""));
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
          net.minecraft.structure.StructureTemplate template =
              new net.minecraft.structure.StructureTemplate();
          template.setAuthor("Minecheck");
          template.saveFromWorld(
              world,
              new net.minecraft.util.math.BlockPos(x, y, z),
              new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              java.util.List.of(net.minecraft.block.Blocks.AIR));
          net.minecraft.nbt.NbtCompound tag =
              template.writeNbt(new net.minecraft.nbt.NbtCompound());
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
            net.minecraft.nbt.NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
            net.minecraft.structure.StructureTemplate template =
                new net.minecraft.structure.StructureTemplate();
            template.readNbt(
                world.getRegistryManager()
                    .getOrThrow(net.minecraft.registry.RegistryKeys.BLOCK),
                tag);
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
            return template.place(
                world,
                pos,
                pos,
                new net.minecraft.structure.StructurePlacementData(),
                world.getRandom(),
                2);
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
          BlockEntity blockEntity = world.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
            return false;
          }
          structure.setTemplateName(name);
          structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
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
          BlockEntity blockEntity =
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
          BlockEntity blockEntity =
              world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
              && structure.loadStructure(world);
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isOnThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerWorld overworld() {
    MinecraftServer s = requireServer();
    ServerWorld world = s.getWorld(net.minecraft.world.World.OVERWORLD);
    if (world == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return world;
  }

  private static NbtCompound parseNbt(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return NbtHelper.fromNbtProviderString(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(Registry<T> registry, Identifier id, String what) {
    if (!registry.containsId(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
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
          String cmd = command.startsWith("/") ? command.substring(1) : command;
          try {
            return s.getCommandManager().getDispatcher().execute(cmd, s.getCommandSource());
          } catch (CommandSyntaxException e) {
            LOG.warning(String.format("Minecheck: command failed: %s: %s", cmd, e.getMessage()));
            return 0;
          }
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
          s.getGameRules().get(net.minecraft.world.GameRules.DO_INSOMNIA).set(false, null);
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
    for (Entity entity : world.iterateEntities()) {
      if (typeId != null && !Registries.ENTITY_TYPE.getId(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getCommandTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registries.ENTITY_TYPE.getId(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getCommandTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld overworld = s.getWorld(net.minecraft.world.World.OVERWORLD);
          return overworld != null && overworld.getChunkManager().getPendingTasks() == 0;
        });
  }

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
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
            return null;
          }
          return world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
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
    requireRegistryEntry(Registries.ENTITY_TYPE, identifier, "entity type");
    ServerWorld world = overworld();
    NbtCompound compound = parseNbt(nbt);
    compound.putString("id", identifier.toString());
    Entity entity =
        EntityType.loadEntityWithPassengers(
            compound,
            world,
            SpawnReason.COMMAND,
            loaded -> {
              loaded.refreshPositionAndAngles(x, y, z, loaded.getYaw(), loaded.getPitch());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof MobEntity mob) {
      mob.initialize(
          world, world.getLocalDifficulty(entity.getBlockPos()), SpawnReason.COMMAND, null);
    }
    if (!world.spawnNewEntityAndPassengers(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    return entity.getId();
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
    net.minecraft.block.Block block = requireRegistryEntry(Registries.BLOCK, identifier, "block");
    ServerWorld world = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !world.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.getDefaultState();
    if (!world.setBlockState(pos, state, 3)) {
      return false;
    }
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.readComponentlessData(
            net.minecraft.storage.NbtReadView.create(
                net.minecraft.util.ErrorReporter.EMPTY, world.getRegistryManager(), compound));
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
    Item item = requireRegistryEntry(Registries.ITEM, identifier, "item");
    ServerWorld world = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      stack.set(
          net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
          net.minecraft.component.type.NbtComponent.of(compound));
    }
    ItemEntity itemEntity = new ItemEntity(world, x, y, z, stack);
    if (!world.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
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
    StructureTemplateManager manager = world.getStructureTemplateManager();
    StructureTemplate template =
        manager
            .getTemplate(identifier)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlacementData placementData = new StructurePlacementData().setIgnoreEntities(true);
    return template.place(world, pos, pos, placementData, world.getRandom(), 2);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    return getBlock(pos, null);
  }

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
              blockEntity == null ? null : nbtToMap(blockEntity.createNbt(world.getRegistryManager()));
          return new net.minecheck.platform.api.BlockInfo(
              net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerWorld world : server.getWorlds()) {
      if (dimension.equals(world.getRegistryKey().getValue().toString())) {
        return world;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 1.21.11 {
public class YarnServerPlatform implements ServerPlatform {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("Minecheck");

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

  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    return s == null
        ? null
        : s.getSavePath(net.minecraft.util.WorldSavePath.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.world.rule.GameRules rules = overworld().getGameRules();
          rules.streamRules().forEach(rule -> putRule(out, rules, rule));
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
          net.minecraft.structure.StructureTemplate template =
              new net.minecraft.structure.StructureTemplate();
          template.setAuthor("Minecheck");
          template.saveFromWorld(
              world,
              new net.minecraft.util.math.BlockPos(x, y, z),
              new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              java.util.List.of(net.minecraft.block.Blocks.AIR));
          net.minecraft.nbt.NbtCompound tag =
              template.writeNbt(new net.minecraft.nbt.NbtCompound());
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
            net.minecraft.nbt.NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtSizeTracker.ofUnlimitedBytes());
            net.minecraft.structure.StructureTemplate template =
                new net.minecraft.structure.StructureTemplate();
            template.readNbt(
                world.getRegistryManager()
                    .getOrThrow(net.minecraft.registry.RegistryKeys.BLOCK),
                tag);
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
            return template.place(
                world,
                pos,
                pos,
                new net.minecraft.structure.StructurePlacementData(),
                world.getRandom(),
                2);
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
          BlockEntity blockEntity = world.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure)) {
            return false;
          }
          structure.setTemplateName(name);
          structure.setSize(new net.minecraft.util.math.Vec3i(sizeX, sizeY, sizeZ));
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
          BlockEntity blockEntity =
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
          BlockEntity blockEntity =
              world.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.block.entity.StructureBlockBlockEntity structure
              && structure.loadStructure(world);
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isOnThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerWorld overworld() {
    MinecraftServer s = requireServer();
    ServerWorld world = s.getWorld(net.minecraft.world.World.OVERWORLD);
    if (world == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return world;
  }

  private static NbtCompound parseNbt(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return NbtHelper.fromNbtProviderString(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(Registry<T> registry, Identifier id, String what) {
    if (!registry.containsId(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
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
          String cmd = command.startsWith("/") ? command.substring(1) : command;
          try {
            return s.getCommandManager().getDispatcher().execute(cmd, s.getCommandSource());
          } catch (CommandSyntaxException e) {
            LOG.warning(String.format("Minecheck: command failed: %s: %s", cmd, e.getMessage()));
            return 0;
          }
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

  private static <T> void putRule(
      java.util.Map<String, String> out,
      net.minecraft.world.rule.GameRules rules,
      net.minecraft.world.rule.GameRule<T> rule) {
    out.put(rule.getId().getPath(), rule.getValueName(rules.getValue(rule)));
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          net.minecraft.world.rule.GameRules rules = s.getOverworld().getGameRules();
          rules.setValue(net.minecraft.world.rule.GameRules.DO_MOB_SPAWNING, false, s);
          rules.setValue(net.minecraft.world.rule.GameRules.ADVANCE_TIME, false, s);
          rules.setValue(net.minecraft.world.rule.GameRules.ADVANCE_WEATHER, false, s);
          rules.setValue(net.minecraft.world.rule.GameRules.SPAWN_PHANTOMS, false, s);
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
    for (Entity entity : world.iterateEntities()) {
      if (typeId != null && !Registries.ENTITY_TYPE.getId(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getCommandTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registries.ENTITY_TYPE.getId(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getCommandTags())));
    }
    return java.util.List.copyOf(out);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld overworld = s.getWorld(net.minecraft.world.World.OVERWORLD);
          return overworld != null && overworld.getChunkManager().getPendingTasks() == 0;
        });
  }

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
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
            return null;
          }
          return world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z);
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
    requireRegistryEntry(Registries.ENTITY_TYPE, identifier, "entity type");
    ServerWorld world = overworld();
    NbtCompound compound = parseNbt(nbt);
    compound.putString("id", identifier.toString());
    Entity entity =
        EntityType.loadEntityWithPassengers(
            compound,
            world,
            SpawnReason.COMMAND,
            loaded -> {
              loaded.refreshPositionAndAngles(x, y, z, loaded.getYaw(), loaded.getPitch());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof MobEntity mob) {
      mob.initialize(
          world, world.getLocalDifficulty(entity.getBlockPos()), SpawnReason.COMMAND, null);
    }
    if (!world.spawnNewEntityAndPassengers(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    return entity.getId();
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
    net.minecraft.block.Block block = requireRegistryEntry(Registries.BLOCK, identifier, "block");
    ServerWorld world = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !world.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.getDefaultState();
    if (!world.setBlockState(pos, state, 3)) {
      return false;
    }
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.readComponentlessData(
            net.minecraft.storage.NbtReadView.create(
                net.minecraft.util.ErrorReporter.EMPTY, world.getRegistryManager(), compound));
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
    Item item = requireRegistryEntry(Registries.ITEM, identifier, "item");
    ServerWorld world = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    NbtCompound compound = parseNbt(nbt);
    if (!compound.isEmpty()) {
      stack.set(
          net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
          net.minecraft.component.type.NbtComponent.of(compound));
    }
    ItemEntity itemEntity = new ItemEntity(world, x, y, z, stack);
    if (!world.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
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
    StructureTemplateManager manager = world.getStructureTemplateManager();
    StructureTemplate template =
        manager
            .getTemplate(identifier)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlacementData placementData = new StructurePlacementData().setIgnoreEntities(true);
    return template.place(world, pos, pos, placementData, world.getRandom(), 2);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    return getBlock(pos, null);
  }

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
              blockEntity == null ? null : nbtToMap(blockEntity.createNbt(world.getRegistryManager()));
          return new net.minecheck.platform.api.BlockInfo(
              net.minecraft.registry.Registries.BLOCK.getId(state.getBlock()).toString(), nbt);
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerWorld world : server.getWorlds()) {
      if (dimension.equals(world.getRegistryKey().getValue().toString())) {
        return world;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.NbtCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtByteArray b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtIntArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (el instanceof net.minecraft.nbt.NbtLongArray a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
