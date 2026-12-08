package net.minecheck.loader.forge;

import net.minecraft.nbt.NBTTagString;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTBase;
import java.lang.reflect.Method;
import net.minecheck.platform.api.BlockInfo;
import java.util.function.Supplier;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class ForgeServerPlatform implements ServerPlatform {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("minecheck");

  private volatile MinecraftServer server;

  /** The process's server platform, so the client platform can hand it server-thread work. */
  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
    return current;
  }

  public void setServer(MinecraftServer server) {
    current = this;
    this.server = server;
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  public <T> T onServerThread(Supplier<T> action) {
    MinecraftServer s = requireServer();
    if (s.isCallingFromMinecraftThread()) {
      return action.get();
    }
    java.util.concurrent.CompletableFuture<T> done = new java.util.concurrent.CompletableFuture<>();
    s.addScheduledTask(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    return done.join();
  }

  private WorldServer overworld() {
    WorldServer level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  /**
   * 1.12.2 resource locations are strict: they must be lower-case and non-empty. Trim and lower the
   * id first, so {@code minecraft:Gold_Block} is a name error and not a crash in the parser.
   */
  private static ResourceLocation parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    String trimmed = id.trim().toLowerCase(java.util.Locale.ROOT);
    try {
      return new ResourceLocation(trimmed);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id, e);
    }
  }

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return JsonToNBT.getTagFromJson(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static <T extends net.minecraftforge.registries.IForgeRegistryEntry<T>>
      T requireRegistryEntry(
          net.minecraftforge.registries.IForgeRegistry<T> registry,
          ResourceLocation id,
          String what) {
    T entry = registry.getValue(id);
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
          line = LegacyCommandShim.translate(line);
          Integer rule = LegacyCommandShim.gameruleValue(s.getWorld(0), line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(s, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(s, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(s, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(s.getWorld(0), line);
          if (conditional != null) {
            return conditional;
          }
          // A client script's `/tp @s ...` names the player the client drives, but this side's
          // sender is the console, which has no entity: `@s` resolves against the lone player
          // before dispatch, or the command reports success and nothing moves.
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerList().getPlayers();
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.EntityPlayerMP) connected.get(0)).getName());
            }
          }
          return s.getCommandManager().executeCommand(s, line);
        });
  }

  @Override
  public boolean isPlayerOnline(String name) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> s.getPlayerList().getPlayerByUsername(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          WorldServer level = overworld();
          net.minecraft.world.GameRules rules = level.getGameRules();
          // 1.12.2 has no insomnia rule; it arrives in 1.15, and mob spawning is off anyway.
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          rules.setOrCreateGameRule("doWeatherCycle", "false");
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
    ResourceLocation typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
    // Players keep their own list on 1.12.2: the first thing a script asks for is the player that
    // just joined, which is not in the loaded-entity list until the world ticks it.
    java.util.Map<Integer, Entity> entities = new java.util.LinkedHashMap<>();
    for (Entity entity : level.loadedEntityList) {
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : level.playerEntities) {
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      // 1.12.2 keeps a removed entity in the list until the next tick, and a dying mob stays listed
      // for its death animation. Neither is something a client can observe as present.
      if (entity.isDead
          || (entity instanceof EntityLiving && ((EntityLiving) entity).getHealth() <= 0)) {
        continue;
      }
      ResourceLocation actual = EntityList.getKey(entity);
      if (actual == null && entity instanceof net.minecraft.entity.player.EntityPlayer) {
        // 1.12.2 has no registry entry for the player class, so the entity that joined first is the
        // one a script cannot name.
        actual = new ResourceLocation("minecraft", "player");
      }
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.posX,
              entity.posY,
              entity.posZ,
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
          WorldServer level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          // The chunk the level spawned in, not chunk 0,0: a 1.12.2 world spawns its player away
          // from the origin and keeps only the spawn area loaded, so 0,0 is generated but unloaded
          // until a script teleports there and waits for it.
          net.minecraft.util.math.BlockPos spawn = level.getSpawnPoint();
          return level.getChunkProvider().chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
        });
  }

  @Override
  public Long worldTime() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getWorldTime() % 24000L);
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
          WorldServer level = overworld();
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
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getWorld(0) == null) {
      return null;
    }
    return s.getWorld(0).getSaveHandler().getWorldDirectory().toPath();
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getWorld(0) == null) {
      return out;
    }
    net.minecraft.nbt.NBTTagCompound rules = s.getWorld(0).getGameRules().writeToNBT();
    for (String key : rules.getKeySet()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    runCommand("gamerule " + name + " " + value);
    return true;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getWorld(0) == null) {
      return null;
    }
    net.minecraft.world.WorldServer world = s.getWorld(0);
    net.minecraft.world.gen.structure.template.Template template =
        new net.minecraft.world.gen.structure.template.Template();
    template.takeBlocksFromWorld(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.init.Blocks.AIR);
    net.minecraft.nbt.NBTTagCompound tag =
        template.writeToNBT(new net.minecraft.nbt.NBTTagCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.CompressedStreamTools.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || structure == null || s.getWorld(0) == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = s.getWorld(0);
    try {
      net.minecraft.nbt.NBTTagCompound tag =
          net.minecraft.nbt.CompressedStreamTools.readCompressed(
              new java.io.ByteArrayInputStream(structure));
      net.minecraft.world.gen.structure.template.Template template =
          new net.minecraft.world.gen.structure.template.Template();
      template.read(tag);
      template.addBlocksToWorld(
          world,
          new net.minecraft.util.math.BlockPos(x, y, z),
          new net.minecraft.world.gen.structure.template.PlacementSettings(),
          2);
      return true;
    } catch (java.io.IOException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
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
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getWorld(0) == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = s.getWorld(0);
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.tileentity.TileEntityStructure.Mode structureMode =
        net.minecraft.tileentity.TileEntityStructure.Mode.valueOf(mode);
    world.setBlockState(pos, net.minecraft.init.Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        net.minecraft.init.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .withProperty(net.minecraft.block.BlockStructure.MODE, structureMode),
        3);
    net.minecraft.tileentity.TileEntity tile = world.getTileEntity(pos);
    if (!(tile instanceof net.minecraft.tileentity.TileEntityStructure structure)) {
      return false;
    }
    structure.setName(name);
    structure.setSize(new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ));
    structure.setPosition(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.setIgnoresEntities(ignoreEntities);
    structure.setShowBoundingBox(showBoundingBox);
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getWorld(0) == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getWorld(0).getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getWorld(0) == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getWorld(0).getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.load();
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          // Asked of the chunk, the same way `isChunkLoaded` answers: "does this column have a
          // height" is a property of the loaded chunk, not of one block in it.
          if (!level.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          // 1.12.2's heightmap already reports the first air block above the surface, which is
          // the height the newer lines get from MOTION_BLOCKING plus one.
          return level.getHeight(x, z);
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().getChunkProvider().chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          // Reading the chunk through makes the load synchronous rather than a later tick. 1.12.2
          // has no per-chunk forced ticket exposed without Forge's ticket manager, so the load is
          // not held against unload the way `forceload add` holds it.
          level.getChunk(chunkX, chunkZ);
          return level.getChunkProvider().chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    ResourceLocation location = parseId(id, "entity type");
    requireRegistryEntry(ForgeRegistries.ENTITIES, location, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    tag.setString("id", location.toString());
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    entity.setPosition(x, y, z);
    if (entity instanceof EntityLiving) {
      ((EntityLiving) entity)
          .onInitialSpawn(level.getDifficultyForLocation(new BlockPos(entity)), null);
      applyAttributeBases((EntityLiving) entity, tag);
    }
    if (!level.spawnEntity(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    return entity.getEntityId();
  }

  /**
   * Applies the attribute base values a script asked for at spawn. 1.12.2 reads only attribute
   * <em>modifiers</em> from an entity tag, so a base such as knockback resistance was dropped and
   * the punch target slid out from under the crosshair on the first hit.
   */
  private static void applyAttributeBases(EntityLiving entity, NBTTagCompound tag) {
    if (!tag.hasKey("Attributes", 9)) {
      return;
    }
    net.minecraft.nbt.NBTTagList list = tag.getTagList("Attributes", 10);
    for (int i = 0; i < list.tagCount(); i++) {
      NBTTagCompound entry = list.getCompoundTagAt(i);
      net.minecraft.entity.ai.attributes.IAttributeInstance instance =
          entity.getAttributeMap().getAttributeInstanceByName(entry.getString("Name"));
      if (instance != null && entry.hasKey("Base")) {
        instance.setBaseValue(entry.getDouble("Base"));
      }
    }
  }

  @Override
  public boolean spawnBlock(String id, int x, int y, int z, String nbt, boolean replace) {
    return onServerThread(() -> spawnBlockOnServerThread(id, x, y, z, nbt, replace));
  }

  private boolean spawnBlockOnServerThread(
      String id, int x, int y, int z, String nbt, boolean replace) {
    ResourceLocation location = parseId(id, "block");
    Block block = requireRegistryEntry(ForgeRegistries.BLOCKS, location, "block");
    WorldServer level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.isAirBlock(pos)) {
      return false;
    }
    IBlockState state = block.getDefaultState();
    if (!level.setBlockState(pos, state, 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity tile = level.getTileEntity(pos);
      if (tile != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        tile.readFromNBT(tag);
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
    ResourceLocation location = parseId(id, "item");
    Item item = requireRegistryEntry(ForgeRegistries.ITEMS, location, "item");
    WorldServer level = overworld();
    ItemStack stack = new ItemStack(item, count);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    if (!level.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getEntityId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(() -> spawnStructureOnServerThread(id, x, y, z));
  }

  private boolean spawnStructureOnServerThread(String id, int x, int y, int z) {
    ResourceLocation location = parseId(id, "structure");
    WorldServer level = overworld();
    TemplateManager manager = level.getStructureTemplateManager();
    MinecraftServer server = level.getMinecraftServer();
    Template template = null;
    for (String path : legacyTemplatePaths(location.getPath())) {
      template = loadTemplate(manager, server, new ResourceLocation(location.getNamespace(), path));
      if (template != null) {
        break;
      }
    }
    if (template == null) {
      // A dedicated server in a development run has no vanilla assets in its resource pack, so
      // every
      // template answers null there; the structure files still ship with the game.
      template = loadBundledTemplate(location);
    }
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    template.addBlocksToWorld(level, new BlockPos(x, y, z), new PlacementSettings(), 2);
    return true;
  }

  /**
   * The names a structure can go by on 1.12.2, given the name a fixture uses. 1.13 renamed the
   * structure files: the group's own name left the file ({@code igloo/igloo_top} became {@code
   * igloo/top}), and a part that used to be a directory became a flat id.
   */
  private static java.util.List<String> legacyTemplatePaths(String path) {
    java.util.List<String> out = new java.util.ArrayList<>();
    out.add(path);
    int slash = path.indexOf('/');
    if (slash > 0) {
      String group = path.substring(0, slash);
      out.add(group + "/" + group + "_" + path.substring(slash + 1));
    }
    out.add(path.replace('/', '_'));
    return out;
  }

  /** A template, or {@code null} when this line has none under that name. */
  private static Template loadTemplate(
      TemplateManager manager, MinecraftServer server, ResourceLocation id) {
    try {
      return manager.get(server, id);
    } catch (RuntimeException e) {
      return null;
    }
  }

  /** A structure's template read out of the game jar, or {@code null} when it is not there. */
  private static Template loadBundledTemplate(ResourceLocation location) {
    for (String path : legacyTemplatePaths(location.getPath())) {
      String asset = "/assets/" + location.getNamespace() + "/structures/" + path + ".nbt";
      for (Class<?> anchor : new Class<?>[] {MinecraftServer.class, ForgeServerPlatform.class}) {
        java.io.InputStream in = anchor.getResourceAsStream(asset);
        if (in == null) {
          in = openClasspathEntry(asset.substring(1));
        }
        if (in == null) {
          continue;
        }
        try (java.io.InputStream stream = in) {
          Template template = new Template();
          template.read(net.minecraft.nbt.CompressedStreamTools.readCompressed(stream));
          return template;
        } catch (java.io.IOException e) {
          return null;
        }
      }
    }
    return null;
  }

  /** An entry of whichever classpath jar carries it, or {@code null} when none does. */
  private static java.io.InputStream openClasspathEntry(String entryName) {
    String classpath = System.getProperty("java.class.path", "");
    for (String element : classpath.split(java.io.File.pathSeparator)) {
      try {
        java.nio.file.Path path = java.nio.file.Paths.get(element);
        if (!java.nio.file.Files.isRegularFile(path)) {
          continue;
        }
        final java.util.zip.ZipFile jar = new java.util.zip.ZipFile(path.toFile());
        java.util.zip.ZipEntry entry = jar.getEntry(entryName);
        if (entry == null) {
          jar.close();
          continue;
        }
        java.io.InputStream raw = jar.getInputStream(entry);
        return new java.io.FilterInputStream(raw) {
          @Override
          public void close() throws java.io.IOException {
            super.close();
            jar.close();
          }
        };
      } catch (RuntimeException | java.io.IOException e) {
        // Not a readable jar: the next classpath entry may have the file.
      }
    }
    return null;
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!world.isBlockLoaded(blockPos)) {
            return null;
          }
          net.minecraft.block.state.IBlockState state = world.getBlockState(blockPos);
          TileEntity blockEntity = world.getTileEntity(blockPos);
          java.util.Map<String, Object> nbt =
              blockEntity == null ? null : nbtToMap(blockEntity.writeToNBT(new NBTTagCompound()));
          return new net.minecheck.platform.api.BlockInfo(
              LegacyCommandShim.modernId(Block.REGISTRY.getNameForObject(state.getBlock()).toString()),
              nbt);
        });
  }

  /** The world a read is scoped to: only the overworld can be named before 1.16. */
  private WorldServer levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }

  private static java.util.Map<String, Object> nbtToMap(NBTTagCompound compound) {
    java.util.Map<String, Object> out = new java.util.HashMap<>();
    for (String key : compound.getKeySet()) {
      out.put(key, nbtValue(compound.getTag(key)));
    }
    return out;
  }

  private static Object nbtValue(NBTBase tag) {
    if (tag == null) {
      return null;
    }
    switch (tag.getId()) {
      case 1:
        return ((NBTTagByte) tag).getByte();
      case 2:
        return ((NBTTagShort) tag).getShort();
      case 3:
        return ((NBTTagInt) tag).getInt();
      case 4:
        return ((NBTTagLong) tag).getLong();
      case 5:
        return ((NBTTagFloat) tag).getFloat();
      case 6:
        return ((NBTTagDouble) tag).getDouble();
      case 7:
        {
          java.util.List<Object> out = new java.util.ArrayList<>();
          for (byte value : ((NBTTagByteArray) tag).getByteArray()) {
            out.add(value);
          }
          return out;
        }
      case 8:
        return ((NBTTagString) tag).getString();
      case 9:
        {
          NBTTagList list = (NBTTagList) tag;
          java.util.List<Object> out = new java.util.ArrayList<>();
          for (int i = 0; i < list.tagCount(); i++) {
            out.add(nbtValue(list.get(i)));
          }
          return out;
        }
      case 10:
        return nbtToMap((NBTTagCompound) tag);
      case 11:
        {
          java.util.List<Object> out = new java.util.ArrayList<>();
          for (int value : ((NBTTagIntArray) tag).getIntArray()) {
            out.add(value);
          }
          return out;
        }
      case 12:
        {
          // The long-array tag's accessor is not in every 1.12.2 build's MCP mapping set, so it is
          // read reflectively; a build without it simply leaves the key out of the map.
          java.util.List<Object> out = new java.util.ArrayList<>();
          try {
            Method longs = tag.getClass().getMethod("getLongArray");
            for (long value : (long[]) longs.invoke(tag)) {
              out.add(value);
            }
          } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
          }
          return out;
        }
      default:
        return null;
    }
  }}
