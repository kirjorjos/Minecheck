package net.minecheck.loader.neoforge;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.Supplier;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
import net.minecheck.platform.api.BlockInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobSpawnType;
//?}
//? if 1.21.4 {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntitySpawnReason;
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import net.minecheck.platform.api.BlockInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntitySpawnReason;
//?}
//? if 1.21.11 || 26.1.2 {
import net.minecheck.platform.api.BlockInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
//?}
//? if 26.2 || 26.3 {
import net.minecheck.platform.api.BlockInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
//?}
          // Asked of the chunk, the same way `isChunkLoaded` answers: "does this column have a
          // height" is a property of the loaded chunk, not of one block in it.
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
  /** The level a read is scoped to: the named dimension when it is loaded, else the overworld. */
//? if 1.20.1 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseTag(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, ResourceLocation id, String what) {
    if (!registry.containsKey(id)) {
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
          return s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), command);
        });
  }

  @Override
  public boolean isPlayerOnline(String name) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOINSOMNIA)
              .set(false, null);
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
    ResourceLocation typeId = type == null ? null : ResourceLocation.tryParse(type);
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getDayTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
    return s == null
        ? null
        : s.getWorldPath(
            net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.nbt.CompoundTag rules =
              overworld().getGameRules().createTag();
          for (String key : rules.getAllKeys()) {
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              net.minecraft.world.level.block.Blocks.AIR);
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
                level.random,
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          return structure.loadStructure(level);
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            loaded -> {
              loaded.moveTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          MobSpawnType.COMMAND,
          null,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.load(tag);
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.setTag(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null ? null : nbtToMap(blockEntity.saveWithoutMetadata());
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().location().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getAllKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.getAsString();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.getAsLong();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.getAsInt();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.getAsByte();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getAsShort();
      }
      return n.getAsDouble();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 1.20.4 {
public class NeoForgeServerPlatform implements ServerPlatform {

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

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseTag(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, ResourceLocation id, String what) {
    if (!registry.containsKey(id)) {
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOINSOMNIA)
              .set(false, null);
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
    ResourceLocation typeId = type == null ? null : ResourceLocation.tryParse(type);
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getDayTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
    return s == null
        ? null
        : s.getWorldPath(
            net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.nbt.CompoundTag rules =
              overworld().getGameRules().createTag();
          for (String key : rules.getAllKeys()) {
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              net.minecraft.world.level.block.Blocks.AIR);
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
                level.random,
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          if (!structure.loadStructureInfo(level)) {
            return false;
          }
          structure.placeStructure(level);
          return true;
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            loaded -> {
              loaded.moveTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          MobSpawnType.COMMAND,
          null,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.load(tag);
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.setTag(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null ? null : nbtToMap(blockEntity.saveWithoutMetadata());
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().location().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getAllKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.getAsString();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.getAsLong();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.getAsInt();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.getAsByte();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getAsShort();
      }
      return n.getAsDouble();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 1.21 || 1.21.1 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
    return s == null ? null : s.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          StructureTemplate template = new StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              net.minecraft.world.level.block.Blocks.AIR);
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            StructureTemplate template = new StructureTemplate();
            template.load(
                level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level, pos, pos, new StructurePlaceSettings(), level.random, 2);
          } catch (java.io.IOException e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
            return false;
          }
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseTag(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, ResourceLocation id, String what) {
    if (!registry.containsKey(id)) {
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOINSOMNIA)
              .set(false, null);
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
    ResourceLocation typeId = type == null ? null : ResourceLocation.tryParse(type);
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getDayTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            loaded -> {
              loaded.moveTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.COMMAND, null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.loadWithComponents(tag, level.registryAccess());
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.set(
          net.minecraft.core.component.DataComponents.CUSTOM_DATA,
          net.minecraft.world.item.component.CustomData.of(tag));
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.saveWithoutMetadata(level.registryAccess()));
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().location().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getAllKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.getAsString();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.getAsLong();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.getAsInt();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.getAsByte();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getAsShort();
      }
      return n.getAsDouble();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 1.21.4 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
    return s == null ? null : s.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.nbt.CompoundTag rules = overworld().getGameRules().createTag();
          for (String key : rules.getAllKeys()) {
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              net.minecraft.world.level.block.Blocks.AIR);
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level
                    .registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem
                    .StructurePlaceSettings(),
                level.random,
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(
              pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          if (!structure.loadStructureInfo(level)) {
            return false;
          }
          structure.placeStructure(level);
          return true;
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseTag(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, ResourceLocation id, String what) {
    if (!registry.containsKey(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
    T entry = registry.get(id).map(net.minecraft.core.Holder.Reference::value).orElse(null);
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOINSOMNIA)
              .set(false, null);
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
    ResourceLocation typeId = type == null ? null : ResourceLocation.tryParse(type);
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getDayTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            EntitySpawnReason.COMMAND,
            loaded -> {
              loaded.moveTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          EntitySpawnReason.COMMAND,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.loadWithComponents(tag, level.registryAccess());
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.set(
          net.minecraft.core.component.DataComponents.CUSTOM_DATA,
          net.minecraft.world.item.component.CustomData.of(tag));
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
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
          ServerLevel level = levelNamed(dimension);
          if (level == null) {
            return null;
          }
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.saveWithoutMetadata(level.registryAccess()));
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    MinecraftServer s = requireServer();
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    net.minecraft.resources.ResourceLocation id =
        net.minecraft.resources.ResourceLocation.tryParse(dimension);
    if (id == null) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return s.getLevel(
        net.minecraft.resources.ResourceKey.create(
            net.minecraft.core.registries.Registries.DIMENSION, id));
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getAllKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.getAsString();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.getAsLong();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.getAsInt();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.getAsByte();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.getAsShort();
      }
      return n.getAsDouble();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
  }
}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
        : s.getWorldPath(
            net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.nbt.CompoundTag rules =
              overworld().getGameRules().createTag();
          for (String key : rules.keySet()) {
            out.put(key, rules.getStringOr(key, ""));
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              java.util.List.of(net.minecraft.world.level.block.Blocks.AIR));
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
                level.random,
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          if (!structure.loadStructureInfo(level)) {
            return false;
          }
          structure.placeStructure(level);
          return true;
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseCompoundFully(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, ResourceLocation id, String what) {
    if (!registry.containsKey(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
    T entry = registry.get(id).map(net.minecraft.core.Holder.Reference::value).orElse(null);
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE)
              .set(false, null);
          s.getGameRules()
              .getRule(net.minecraft.world.level.GameRules.RULE_DOINSOMNIA)
              .set(false, null);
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
    ResourceLocation typeId = type == null ? null : ResourceLocation.tryParse(type);
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getDayTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            EntitySpawnReason.COMMAND,
            loaded -> {
              loaded.snapTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          EntitySpawnReason.COMMAND,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.loadWithComponents(
            net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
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
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.set(
          net.minecraft.core.component.DataComponents.CUSTOM_DATA,
          net.minecraft.world.item.component.CustomData.of(tag));
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    ResourceLocation location = ResourceLocation.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.saveWithoutMetadata(level.registryAccess()));
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().location().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.keySet()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.value();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.value();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.value();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.value();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.value();
      }
      return n.doubleValue();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 1.21.11 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
        : s.getWorldPath(
            net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.world.level.gamerules.GameRules rules = overworld().getGameRules();
          rules.availableRules().forEach(rule -> putRule(out, rules, rule));
          return out;
        });
  }

  private static <T> void putRule(
      java.util.Map<String, String> out,
      net.minecraft.world.level.gamerules.GameRules rules,
      net.minecraft.world.level.gamerules.GameRule<T> rule) {
    out.put(rule.getIdentifier().getPath(), rule.serialize(rules.get(rule)));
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              java.util.List.of(net.minecraft.world.level.block.Blocks.AIR));
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
                level.getRandom(),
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          if (!structure.loadStructureInfo(level)) {
            return false;
          }
          structure.placeStructure(level);
          return true;
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseCompoundFully(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, Identifier id, String what) {
    if (!registry.containsKey(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
    T entry = registry.get(id).map(net.minecraft.core.Holder.Reference::value).orElse(null);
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          net.minecraft.world.level.gamerules.GameRules rules = s.overworld().getGameRules();
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_WEATHER, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS, false, s);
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
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.getTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getDayTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            EntitySpawnReason.COMMAND,
            loaded -> {
              loaded.snapTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          EntitySpawnReason.COMMAND,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.loadWithComponents(
            net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.set(
          net.minecraft.core.component.DataComponents.CUSTOM_DATA,
          net.minecraft.world.item.component.CustomData.of(tag));
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.saveWithoutMetadata(level.registryAccess()));
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().identifier().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.keySet()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.value();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.value();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.value();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.value();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.value();
      }
      return n.doubleValue();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 26.1.2 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
        : s.getWorldPath(
            net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.world.level.gamerules.GameRules rules = overworld().getGameRules();
          rules.availableRules().forEach(rule -> putRule(out, rules, rule));
          return out;
        });
  }

  private static <T> void putRule(
      java.util.Map<String, String> out,
      net.minecraft.world.level.gamerules.GameRules rules,
      net.minecraft.world.level.gamerules.GameRule<T> rule) {
    out.put(rule.getIdentifier().getPath(), rule.serialize(rules.get(rule)));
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              java.util.List.of(net.minecraft.world.level.block.Blocks.AIR));
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
                level.getRandom(),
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          if (!structure.loadStructureInfo(level)) {
            return false;
          }
          structure.placeStructure(level);
          return true;
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseCompoundFully(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, Identifier id, String what) {
    if (!registry.containsKey(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
    T entry = registry.get(id).map(net.minecraft.core.Holder.Reference::value).orElse(null);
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          net.minecraft.world.level.gamerules.GameRules rules = s.overworld().getGameRules();
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_WEATHER, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS, false, s);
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
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.entityTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.entityTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getOverworldClockTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            EntitySpawnReason.COMMAND,
            loaded -> {
              loaded.snapTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          EntitySpawnReason.COMMAND,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.loadWithComponents(
            net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.set(
          net.minecraft.core.component.DataComponents.CUSTOM_DATA,
          net.minecraft.world.item.component.CustomData.of(tag));
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.saveWithoutMetadata(level.registryAccess()));
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().identifier().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.keySet()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.value();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.value();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.value();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.value();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.value();
      }
      return n.doubleValue();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 26.2 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
        : s.getWorldPath(
            net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.world.level.gamerules.GameRules rules = overworld().getGameRules();
          rules.availableRules().forEach(rule -> putRule(out, rules, rule));
          return out;
        });
  }

  private static <T> void putRule(
      java.util.Map<String, String> out,
      net.minecraft.world.level.gamerules.GameRules rules,
      net.minecraft.world.level.gamerules.GameRule<T> rule) {
    out.put(rule.getIdentifier().getPath(), rule.serialize(rules.get(rule)));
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              java.util.List.of(net.minecraft.world.level.block.Blocks.AIR));
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
                level.getRandom(),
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          if (!structure.loadStructureInfo(level)) {
            return false;
          }
          structure.placeStructure(level);
          return true;
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseCompoundFully(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, Identifier id, String what) {
    if (!registry.containsKey(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
    T entry = registry.get(id).map(net.minecraft.core.Holder.Reference::value).orElse(null);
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          net.minecraft.world.level.gamerules.GameRules rules = s.overworld().getGameRules();
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_WEATHER, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS, false, s);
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
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.entityTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.entityTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getOverworldClockTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            new EntitySpawnRequest(EntitySpawnReason.COMMAND, false),
            loaded -> {
              loaded.snapTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          EntitySpawnReason.COMMAND,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.loadWithComponents(
            net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.set(
          net.minecraft.core.component.DataComponents.CUSTOM_DATA,
          net.minecraft.world.item.component.CustomData.of(tag));
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.saveWithoutMetadata(level.registryAccess()));
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().identifier().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.keySet()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.value();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.value();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.value();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.value();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.value();
      }
      return n.doubleValue();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
//? if 26.3 {
public class NeoForgeServerPlatform implements ServerPlatform {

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
        : s.getWorldPath(
            net.minecraft.world.level.storage.LevelResource.ROOT);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
          net.minecraft.world.level.gamerules.GameRules rules = overworld().getGameRules();
          rules.availableRules().forEach(rule -> putRule(out, rules, rule));
          return out;
        });
  }

  private static <T> void putRule(
      java.util.Map<String, String> out,
      net.minecraft.world.level.gamerules.GameRules rules,
      net.minecraft.world.level.gamerules.GameRule<T> rule) {
    out.put(rule.getIdentifier().getPath(), rule.serialize(rules.get(rule)));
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
          ServerLevel level = overworld();
          net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
              new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
          template.fillFromWorld(
              level,
              new BlockPos(x, y, z),
              new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              java.util.List.of(net.minecraft.world.level.block.Blocks.AIR));
          net.minecraft.nbt.CompoundTag tag = template.save(new net.minecraft.nbt.CompoundTag());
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
          ServerLevel level = overworld();
          try {
            net.minecraft.nbt.CompoundTag tag =
                net.minecraft.nbt.NbtIo.readCompressed(
                    new java.io.ByteArrayInputStream(structure),
                    net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template =
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate();
            template.load(
                level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK),
                tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(
                level,
                pos,
                pos,
                new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(),
                level.getRandom(),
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
          ServerLevel level = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          net.minecraft.world.level.block.state.properties.StructureMode structureMode =
              net.minecraft.world.level.block.state.properties.StructureMode.valueOf(mode);
          level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
          level.setBlockAndUpdate(
              pos,
              net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK
                  .defaultBlockState()
                  .setValue(net.minecraft.world.level.block.StructureBlock.MODE, structureMode));
          BlockEntity blockEntity = level.getBlockEntity(pos);
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          structure.setStructureName(name);
          structure.setStructureSize(new net.minecraft.core.Vec3i(sizeX, sizeY, sizeZ));
          structure.setStructurePos(new BlockPos(offsetX, 0, 0));
          structure.setIgnoreEntities(ignoreEntities);
          structure.setShowBoundingBox(showBoundingBox);
          structure.setMode(structureMode);
          structure.setChanged();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          BlockEntity blockEntity = overworld().getBlockEntity(new BlockPos(x, y, z));
          return blockEntity
                  instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure
              && structure.saveStructure();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          BlockEntity blockEntity = level.getBlockEntity(new BlockPos(x, y, z));
          if (!(blockEntity
              instanceof net.minecraft.world.level.block.entity.StructureBlockEntity structure)) {
            return false;
          }
          if (!structure.loadStructureInfo(level)) {
            return false;
          }
          structure.placeStructure(level);
          return true;
        });
  }

  private <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isSameThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.overworld();
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static CompoundTag parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new CompoundTag();
    }
    try {
      return TagParser.parseCompoundFully(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T> T requireRegistryEntry(
      Registry<T> registry, Identifier id, String what) {
    if (!registry.containsKey(id)) {
      throw new IllegalArgumentException("unknown " + what + ": " + id);
    }
    T entry = registry.get(id).map(net.minecraft.core.Holder.Reference::value).orElse(null);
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
            return s.getCommands().getDispatcher().execute(cmd, s.createCommandSourceStack());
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
    return onServerThread(() -> s.getPlayerList().getPlayerByName(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          net.minecraft.world.level.gamerules.GameRules rules = s.overworld().getGameRules();
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_MOBS, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.ADVANCE_WEATHER, false, s);
          rules.set(net.minecraft.world.level.gamerules.GameRules.SPAWN_PHANTOMS, false, s);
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
    ServerLevel level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    for (Entity entity : level.getAllEntities()) {
      if (typeId != null
          && !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.entityTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.getX(),
              entity.getY(),
              entity.getZ(),
              new java.util.HashSet<>(entity.entityTags())));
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
          ServerLevel overworld = s.overworld();
          return overworld != null && overworld.getChunkSource().getPendingTasksCount() == 0;
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getOverworldClockTime());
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
          ServerLevel level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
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
          ServerLevel level = overworld();
          if (!level.hasChunk(x >> 4, z >> 4)) {
            return null;
          }
          return level.getHeight(
              net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().hasChunk(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerLevel level = overworld();
          level.setChunkForced(chunkX, chunkZ, true);
          level.getChunk(chunkX, chunkZ);
          return level.hasChunk(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid entity id: " + id);
    }
    requireRegistryEntry(BuiltInRegistries.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            new EntitySpawnRequest(EntitySpawnReason.COMMAND, false),
            loaded -> {
              loaded.snapTo(x, y, z, loaded.getYRot(), loaded.getXRot());
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(entity.blockPosition()),
          EntitySpawnReason.COMMAND,
          null);
    }
    if (!level.tryAddFreshEntityWithPassengers(entity)) {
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid block id: " + id);
    }
    Block block = requireRegistryEntry(BuiltInRegistries.BLOCK, location, "block");
    ServerLevel level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.getBlockState(pos).isAir()) {
      return false;
    }
    BlockState state = block.defaultBlockState();
    if (!level.setBlock(pos, state, 3)) {
      return false;
    }
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        blockEntity.loadWithComponents(
            net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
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
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid item id: " + id);
    }
    Item item = requireRegistryEntry(BuiltInRegistries.ITEM, location, "item");
    ServerLevel level = overworld();
    ItemStack stack = new ItemStack(item);
    stack.setCount(count);
    CompoundTag tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.set(
          net.minecraft.core.component.DataComponents.CUSTOM_DATA,
          net.minecraft.world.item.component.CustomData.of(tag));
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    if (!level.addFreshEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    Identifier location = Identifier.tryParse(id);
    if (location == null) {
      throw new IllegalArgumentException("invalid structure id: " + id);
    }
    ServerLevel level = overworld();
    StructureTemplateManager manager = level.getStructureTemplateManager();
    StructureTemplate template =
        manager
            .get(location)
            .orElseThrow(() -> new IllegalArgumentException("unknown structure: " + id));
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, pos, settings, level.getRandom(), 2);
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
    ServerLevel level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          net.minecraft.core.BlockPos blockPos =
              new net.minecraft.core.BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.isLoaded(blockPos)) {
            return null;
          }
          net.minecraft.world.level.block.state.BlockState state = level.getBlockState(blockPos);
          net.minecraft.world.level.block.entity.BlockEntity blockEntity =
              level.getBlockEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null
                  ? null
                  : nbtToMap(blockEntity.saveWithoutMetadata(level.registryAccess()));
          return new net.minecheck.platform.api.BlockInfo(
              BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    for (ServerLevel level : server.getAllLevels()) {
      if (dimension.equals(level.dimension().identifier().toString())) {
        return level;
      }
    }
    if (!dimension.contains(":")) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return null;
  }

  private static java.util.Map<String, Object> nbtToMap(net.minecraft.nbt.CompoundTag compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.keySet()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.Tag tag) {
    if (tag == null) {
      return null;
    }
    if (tag instanceof net.minecraft.nbt.StringTag s) {
      return s.value();
    }
    if (tag instanceof net.minecraft.nbt.NumericTag n) {
      if (tag instanceof net.minecraft.nbt.LongTag l) {
        return l.value();
      }
      if (tag instanceof net.minecraft.nbt.IntTag i) {
        return i.value();
      }
      if (tag instanceof net.minecraft.nbt.ByteTag b) {
        return b.value();
      }
      if (tag instanceof net.minecraft.nbt.ShortTag sh) {
        return sh.value();
      }
      return n.doubleValue();
    }
    if (tag instanceof net.minecraft.nbt.CompoundTag c) {
      return nbtToMap(c);
    }
    if (tag instanceof net.minecraft.nbt.ListTag l) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (net.minecraft.nbt.Tag t : l) {
        out.add(nbtValue(t));
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.ByteArrayTag b) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (byte v : b.getAsByteArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.IntArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (int v : a.getAsIntArray()) {
        out.add(v);
      }
      return out;
    }
    if (tag instanceof net.minecraft.nbt.LongArrayTag a) {
      java.util.List<Object> out = new java.util.ArrayList<>();
      for (long v : a.getAsLongArray()) {
        out.add(v);
      }
      return out;
    }
    return null;
  }}
//?}
