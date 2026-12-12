package net.minecheck.loader.legacyfabric;
import net.minecheck.platform.api.BlockInfo;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.logging.Logger;
import net.minecheck.platform.api.EntityInfo;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
//? if 1.4.7 {
import java.util.Collections;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.minecheck.platform.api.ServerPlatformBase;
//?}
//? if 1.7.10 {
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.nbt.StringNbtReader;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.world.level.LevelProperties;
//?}
//? if 1.9.4 || 1.10.2 || 1.11.2 {
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.block.Blocks;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.structure.Structure;
import net.minecraft.structure.StructurePlacementData;
//?}
//? if 1.12.2 {
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.structure.Structure;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.util.Identifier;
//?}
/**
 * The server-side half of the Legacy Fabric platform.
 *
 * <p>Every action is executed on the server thread: the script engine is driven from the server
 * tick, but a client's integrated server is queried from the client thread, so the marshaling here
 * is what makes one implementation serve both.
 *
 * <p>This line has no {@code submit} and no {@code isOnThread}, so the marshaling is its own: calls
 * made off the server thread are queued and run from {@link #setServer}, which the tick hook calls
 * on the server thread once per tick. That is one tick of latency for a cross-thread call, which is
 * what a caller waiting on the answer pays; it is bounded by {@link #WAIT_SECONDS} so a stopped
 * server reports an error instead of hanging the caller for ever.
 */
  /** How long a caller waits for its queued server-thread action to run. */
  /** The thread the server ticks on, learned from the first tick the hook reports. */
  /** Calls made off the server thread, drained at the end of the next server tick. */
  /** The process's server platform, so the client platform can hand it server-thread work. */
        // The caller has already been failed through its future; one bad action must not stop the
        // rest of the queue from running.
    // Before the first tick there is no server thread to hand work to, and nothing else is running
    // on the world either, so the call runs where it is.
    // A latch rather than a future: on Java 7 JvmDowngrader rewrites `CompletableFuture` to a stub
    // that only carries the static factories, so `new CompletableFuture<>()` does not survive the
    // downgrade.
  /**
   * A registry id as this line reads it: trimmed and lower-cased, so {@code minecraft:Gold_Block}
   * is a name error and not a crash in the parser.
   *
   * <p>A plain string, not an identifier: on this line {@code Identifier} is a client class and the
   * dedicated server cannot load it at all.
   */
      // The script bridge hands over SNBT (`{NoAI:true}`), whose keys are unquoted; the reader
      // accepts both forms.
          // The raw command: `/summon` arrives in 1.8, and this line's aliases rewrite the
          // id inside it, so it is read before the rewrite.
          // This line has no `/fill`: the shim expands one into the setblocks that build it, and
          // each of those is written through the same world helper a single setblock takes.
          // This line has no `/setblock` (and no `/fill`, which the shim expands into setblocks),
          // so the block is written through the world instead of the command table.
          // This line's give drops the stack on the ground and drops the tag argument, so gives
          // are answered here, straight into the inventory.
          // The six-argument teleport (position and rotation) arrives after this line: the angles
          // are dropped here and the position still lands, which is the part the scene pins.
          // A client script's `/tp @s ...` names the player the client drives, but this side's
          // sender is the console, which has no entity: `@s` resolves against the lone player
          // before dispatch, or the command reports success and nothing moves.
          // This line's command API returns nothing: a command that parses and runs has
          // succeeded, and a bad one throws before reaching here. One is the count a caller
          // that checks `result > 0` expects.
  /**
   * Applies a chat command this line's command table cannot run, for the server's command hook.
   *
   * <p>Only the block-writing lines are answered here; every other command is left to vanilla.
   * Returns {@code true} when the line was consumed.
   */
    // This line's operator list is a raw set of names on the player manager, and `canCheat` is the
    // permission a command itself checks.
      // An unknown name is a failed command, not a broken connection: vanilla answers the line
      // itself, and the packet handler must not throw or the player is dropped.
          // doWeatherCycle arrives in 1.11 and doInsomnia in 1.15; this line knows neither rule and
          // its manager rejects an unknown name, so each is set only when it exists. Weather is
          // pinned by the run's own clock instead.
    // Players keep their own list on this line: the first thing a script asks for is the player
    // that
    // just joined, which is not in the loaded-entity list until the world ticks it.
      // A removed entity stays listed until the next tick; it is not something a client observes.
  /**
   * The 1.13-style id of an entity.
   *
   * <p>1.7.10 names its entity types in CamelCase and without a namespace ({@code Zombie}), and it
   * has no id for the player class, so both are translated here rather than leaking this line's
   * spelling into a script.
   */
      // The player is the one entity this line registers no type for; the newer lines answer
      // `minecraft:player` for it.
          // The chunk the level spawned in, not chunk 0,0: this line's world spawns its player away
          // from the origin, so 0,0 is generated but unloaded until something forces it.
  // ------------------------------------------------------------ checkpoints
          // This line has no column-top query, so the column is scanned from the build limit down
          // and the first block that is not air is the surface. The answer is one above it — the
          // height a player standing there stands at — which is what the newer lines' top position
          // is.
  /** The chunk a world coordinate falls in, for a load-before-use call. */
          // Reading the chunk through makes the load synchronous rather than a later tick. This
          // line has no forced-chunk ticket exposed in its API, so the chunk is loaded but not held
          // against unload.
    // The world itself, not `time set`: this line's command manager keeps its own copy, so the
    // world a checkpoint reads back would never have seen the command.
  /** Total world time at the start of the tick, or -1 when nothing is being held. */
  /**
   * Remembers how many ticks the world has run, before it runs the next one.
   *
   * <p>1.4.7 advances the day time on every server tick and never consults {@code doDaylightCycle},
   * where the newer lines stop when the cycle is off. The run pins the cycle off, so the tick it
   * adds is taken back in {@link #holdWorldTime()}; the total time is the count of ticks the world
   * itself ran, so a {@code time set} or a restore in between is left alone.
   */
  /** Takes back the day-time ticks the world ran since {@link #rememberWorldTime()}. */
    // The template is read by this line's own type table, which keys on the CamelCase name, so the
    // id is translated before it reaches it.
      // A summon reaches here through the shim, which rewrites the id into the CamelCase name this
      // line's table is keyed on (`summon Pig`); parseId lower-cased it, so the name is mapped back
      // to the id the table lists it under. Read as a bare id, it spawned nothing at all.
    // This far back an entity's tag carries its position, motion and rotation, and the loader reads
    // all three unconditionally: a tag without them throws before the entity exists. They are
    // written from the spawn position, so the loader starts where the script asked.
    // The chunk is read through first: this line's spawn answers false for a position in a chunk
    // that is not loaded, and a script may name a spot far from any player.
    // The tag is kept for the parts this line has no system to hold (see dataGetEntity).
    // 1.7.10 has no block states: a block is placed with its metadata, and every id a script names
    // is placed at metadata 0, which is what the newer lines' default state resolves to.
  /**
   * Places a vanilla structure template.
   *
   * <p>This line predates bundled templates: 1.7.10 has no {@code assets/minecraft/structures}, and
   * its world generator builds villages and temples from code. There is nothing to stamp, so the
   * name is reported as unknown rather than silently doing nothing — the same answer a name that
   * does not exist gets on the newer lines.
   */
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
          // No block states here: the block, placed with its metadata, is what the newer lines' state
          // resolves to, and the id a script reads is the block's own.
            // This line writes a block entity's NBT into a compound and answers nothing.
  /** The world a read is scoped to: only the overworld can be named before 1.16. */
//? if 1.4.7 {
public class LegacyFabricServerPlatform extends ServerPlatformBase {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile LegacyFabricServerPlatform current;

  public static LegacyFabricServerPlatform current() {
    return current;
  }

  public void setServer(MinecraftServer server) {
    current = this;
    this.server = server;
    if (server == null) {
      return;
    }
    serverThread = Thread.currentThread();
    Runnable task;
    while ((task = pending.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: queued server action failed: " + e);
      }
    }
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  public <T> T onServerThread(Supplier<T> action) {
    requireServer();
    Thread thread = serverThread;
    if (thread == null || thread == Thread.currentThread()) {
      return action.get();
    }
    Object[] value = new Object[1];
    Throwable[] failure = new Throwable[1];
    CountDownLatch done = new CountDownLatch(1);
    pending.add(
        () -> {
          try {
            value[0] = action.get();
          } catch (Throwable t) {
            failure[0] = t;
          } finally {
            done.countDown();
          }
        });
    try {
      if (!done.await(WAIT_SECONDS, TimeUnit.SECONDS)) {
        throw new IllegalStateException("the server did not reach the action in time");
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while waiting for the server", e);
    }
    Throwable cause = failure[0];
    if (cause != null) {
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IllegalStateException(cause);
    }
    @SuppressWarnings("unchecked")
    T result = (T) value[0];
    return result;
  }

  private ServerWorld overworld() {
    ServerWorld level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static String parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    String trimmed = id.trim().toLowerCase(java.util.Locale.ROOT);
    if (!trimmed.matches("([a-z0-9_.\\-]+:)?[a-z0-9_./\\-]+")) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id);
    }
    return trimmed;
  }

  private static NbtCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return LegacyJsonToNbt.parseSnbt(nbt);
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          LegacyCommandShim.Summon summon = LegacyCommandShim.parseSummon(command);
          if (summon != null) {
            int spawned =
                spawnEntityOnServerThread(summon.id, summon.x, summon.y, summon.z, summon.nbt);
            if (spawned < 0) {
              LOG.warning("Minecheck: the summon of " + summon.id + " spawned nothing");
            }
            return spawned >= 0 ? 1 : 0;
          }
          String line =
              LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
          ServerWorld world = s.getWorld(0);
          java.util.List<String> filled = LegacyCommandShim.expandFillForServer(line);
          if (filled != null) {
            int placed = 0;
            for (String piece : filled) {
              Integer done = LegacyCommandShim.setBlock(world, piece);
              if (done != null) {
                placed += done;
              }
            }
            return placed;
          }
          Integer killed = LegacyCommandShim.killCommand(world, line);
          if (killed != null) {
            return killed;
          }
          Integer rule = LegacyCommandShim.gameruleValue(world, line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(world, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(world, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(world, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(world, line);
          if (conditional != null) {
            return conditional;
          }
          Integer placed = LegacyCommandShim.setBlock(world, line);
          if (placed != null) {
            return placed;
          }
          Integer gave = LegacyCommandShim.give(null, line);
          if (gave != null) {
            return gave;
          }
          String[] parts = line.trim().split("\\s+");
          if (parts.length == 7 && parts[0].equals("tp")) {
            line = String.join(" ", java.util.Arrays.copyOf(parts, 5));
          }
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerManager().players;
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.ServerPlayerEntity) connected.get(0)).username);
            }
          }
          ((net.minecraft.server.command.CommandRegistry) s.getCommandManager())
              .executeCommand(s, line);
          return 1;
        });
  }

  public static boolean handleChatCommand(
      net.minecraft.entity.player.ServerPlayerEntity player, String command) {
    if (player == null || player.world == null) {
      return false;
    }
    MinecraftServer s = LegacyFabricEntrypoint.server();
    String line = command.startsWith("/") ? command.substring(1) : command;
    boolean allowed =
        s != null
            && player.username != null
            && (s.getPlayerManager().getAdmins().contains(player.username)
                || s.getPlayerManager().canCheat(player.username));
    if (!allowed) {
      return false;
    }
    try {
      if (LegacyCommandShim.setBlock(player.world, line) != null) {
        return true;
      }
      return LegacyCommandShim.give(player, line) != null;
    } catch (IllegalArgumentException e) {
      LOG.warning("Minecheck: " + e.getMessage());
      return false;
    }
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
          ServerWorld level = overworld();
          setRule(level, "doMobSpawning");
          setRule(level, "doDaylightCycle");
          setRule(level, "doWeatherCycle");
          return null;
        });
  }

  private static void setRule(ServerWorld level, String rule) {
    if (level.getGameRules().contains(rule)) {
      level.getGameRules().setGameRule(rule, "false");
    }
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    ServerWorld level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.id, entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.id, entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.removed) {
        continue;
      }
      String actual = entityId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      java.util.Set<String> tags = LegacyCommandShim.tagsOf(entity);
      if (tag != null && !tags.contains(tag)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.id,
              actual.toString(),
              entity.x,
              LegacyEntitySpace.feetY(entity),
              entity.z,
              tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return LegacyFabricNbt.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          BlockPos spawn = level.getWorldSpawnPos();
          return level.getChunkProvider().chunkExists(spawn.x >> 4, spawn.z >> 4);
        });
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    if (server == null) {
      return null;
    }
    return onServerThread(
        () -> {
          java.io.File levelDat = overworld().getSaveHandler().getDataFile("level.dat");
          java.io.File dir = levelDat == null ? null : levelDat.getParentFile();
          return dir == null ? null : dir.toPath();
        });
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    if (server == null) {
      return java.util.Collections.emptyMap();
    }
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
          net.minecraft.world.GameRuleManager rules = overworld().getGameRules();
          for (String rule : rules.method_4670()) {
            out.put(rule, rules.getString(rule));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return runCommand("gamerule " + name + " " + value) > 0;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    if (server == null) {
      return null;
    }
    return onServerThread(
        () -> {
          NbtCompound tag =
              net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
                  overworld(), x, y, z, sizeX, sizeY, sizeZ, ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (Exception e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    if (server == null || structure == null) {
      return false;
    }
    return onServerThread(
        () -> {
          try {
            NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
                overworld(), x, y, z, tag);
          } catch (Exception e) {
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
    if (server == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          level.method_3673(
              x,
              y,
              z,
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK_ID,
              3);
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  level, x, y, z);
          if (tile == null) {
            return false;
          }
          tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    if (server == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), x, y, z);
          return tile != null && tile.save();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    if (server == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), x, y, z);
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (!level.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getEffectiveHeight() - 1; y >= 0; y--) {
            if (!level.isAir(x, y, z)) {
              return y + 1;
            }
          }
          return 0;
        });
  }

  private static int floorChunk(double coordinate) {
    return (int) Math.floor(coordinate) >> 4;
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
          ServerWorld level = overworld();
          level.getChunkProvider().getOrGenerateChunk(chunkX, chunkZ);
          return level.getChunkProvider().chunkExists(chunkX, chunkZ);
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          level.setTimeOfDay(ticks);
          LOG.info(
              "Minecheck: the world time is set to "
                  + ticks
                  + " and reads "
                  + level.getTimeOfDay());
          return true;
        });
  }

  private volatile long heldTotalTime = -1L;

  public void rememberWorldTime() {
    heldTotalTime = -1L;
    MinecraftServer s = server;
    if (s == null) {
      return;
    }
    ServerWorld level = s.getWorld(0);
    if (level == null || level.getGameRules().getBoolean("doDaylightCycle")) {
      return;
    }
    heldTotalTime = level.getLevelProperties().getTime();
  }

  public void holdWorldTime() {
    long total = heldTotalTime;
    heldTotalTime = -1L;
    MinecraftServer s = server;
    if (total < 0L || s == null) {
      return;
    }
    ServerWorld level = s.getWorld(0);
    if (level == null) {
      return;
    }
    long added = level.getLevelProperties().getTime() - total;
    if (added <= 0L) {
      return;
    }
    level.setTimeOfDay(Math.floorMod(level.getTimeOfDay() - added, 24000L));
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    return runCommand("weather " + weather) > 0;
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    try {
      return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
    } catch (RuntimeException e) {
      LOG.log(java.util.logging.Level.WARNING, "Minecheck: spawnEntity(" + id + ") failed", e);
      throw e;
    }
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    ServerWorld level = overworld();
    NbtCompound tag = parseTag(nbt);
    String legacy = LegacyFabricNbt.legacyEntityId(location);
    if (legacy == null && !location.contains(":")) {
      legacy = LegacyFabricNbt.legacyEntityId(LegacyFabricNbt.modernEntityId(id.trim()));
    }
    tag.putString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    net.minecraft.nbt.NbtList pos = new net.minecraft.nbt.NbtList();
    pos.addItem(new net.minecraft.nbt.NbtDouble("", x));
    pos.addItem(new net.minecraft.nbt.NbtDouble("", y));
    pos.addItem(new net.minecraft.nbt.NbtDouble("", z));
    tag.put("Pos", pos);
    net.minecraft.nbt.NbtList motion = new net.minecraft.nbt.NbtList();
    for (int i = 0; i < 3; i++) {
      motion.addItem(new net.minecraft.nbt.NbtDouble("", 0.0));
    }
    tag.put("Motion", motion);
    net.minecraft.nbt.NbtList rotation = new net.minecraft.nbt.NbtList();
    rotation.addItem(new net.minecraft.nbt.NbtFloat("", 0.0f));
    rotation.addItem(new net.minecraft.nbt.NbtFloat("", 0.0f));
    tag.put("Rotation", rotation);
    Entity entity = EntityType.createInstanceFromNbt(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.updatePosition(x, y, z);
    level.getChunkProvider().getOrGenerateChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    LegacyCommandShim.rememberSpawnTag(entity.id, tag);
    return entity.id;
  }

  @Override
  public boolean spawnBlock(String id, int x, int y, int z, String nbt, boolean replace) {
    return onServerThread(() -> spawnBlockOnServerThread(id, x, y, z, nbt, replace));
  }

  private boolean spawnBlockOnServerThread(
      String id, int x, int y, int z, String nbt, boolean replace) {
    String location = parseId(id, "block");
    Block block = LegacyFabricNames.block(location);
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    ServerWorld level = overworld();
    if (!replace && !level.isAir(x, y, z)) {
      return false;
    }
    if (!LegacyFabricNames.setBlock(level, x, y, z, block)) {
      return false;
    }
    NbtCompound tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(x, y, z);
      if (blockEntity != null) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        blockEntity.fromNbt(tag);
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
    String location = parseId(id, "item");
    Item registered = LegacyFabricNames.item(location);
    if (registered == null) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    ServerWorld level = overworld();
    ItemStack stack = new ItemStack(registered, count, 0);
    NbtCompound tag = parseTag(nbt);
    if (!tag.isEmpty()) {
      stack.setNbt(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    level.getChunkProvider().getOrGenerateChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.id;
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(
        () -> {
          throw new IllegalArgumentException(
              "unknown structure: " + id + " (this line has no bundled structure templates)");
        });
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
    ServerWorld level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          int blockIdRaw = level.getBlock(blockPos.x, blockPos.y, blockPos.z);
          Block block =
              blockIdRaw >= 0 && blockIdRaw < Block.BLOCKS.length ? Block.BLOCKS[blockIdRaw] : null;
          BlockEntity blockEntity = level.getBlockEntity(blockPos.x, blockPos.y, blockPos.z);
          String blockId = LegacyFabricNames.blockId(block);
          NbtCompound blockEntityTag = new NbtCompound();
          if (blockEntity != null) {
            blockEntity.toNbt(blockEntityTag);
          }
          return new BlockInfo(
              LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }
}
//?}
//? if 1.7.10 {
public class LegacyFabricServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile LegacyFabricServerPlatform current;

  public static LegacyFabricServerPlatform current() {
    return current;
  }

  public void setServer(MinecraftServer server) {
    current = this;
    this.server = server;
    if (server == null) {
      return;
    }
    serverThread = Thread.currentThread();
    Runnable task;
    while ((task = pending.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: queued server action failed: " + e);
      }
    }
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  public <T> T onServerThread(Supplier<T> action) {
    requireServer();
    Thread thread = serverThread;
    if (thread == null || thread == Thread.currentThread()) {
      return action.get();
    }
    CompletableFuture<T> done = new CompletableFuture<>();
    pending.add(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    try {
      return done.get(WAIT_SECONDS, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      throw new IllegalStateException("the server did not reach the action in time", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while waiting for the server", e);
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IllegalStateException(cause);
    }
  }

  private ServerWorld overworld() {
    ServerWorld level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static String parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    String trimmed = id.trim().toLowerCase(java.util.Locale.ROOT);
    if (!trimmed.matches("([a-z0-9_.\\-]+:)?[a-z0-9_./\\-]+")) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id);
    }
    return trimmed;
  }

  private static NbtCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return (NbtCompound) StringNbtReader.method_7377(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          String line =
              LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
          ServerWorld world = s.getWorld(0);
          java.util.List<String> filled = LegacyCommandShim.expandFillForServer(line);
          if (filled != null) {
            int result = 0;
            for (String piece : filled) {
              result = s.getCommandManager().execute(s, piece);
            }
            return result;
          }
          Integer killed = LegacyCommandShim.killCommand(world, line);
          if (killed != null) {
            return killed;
          }
          Integer rule = LegacyCommandShim.gameruleValue(world, line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(world, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(world, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(world, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(world, line);
          if (conditional != null) {
            return conditional;
          }
          String[] parts = line.trim().split("\\s+");
          if (parts.length == 7 && parts[0].equals("tp")) {
            line = String.join(" ", java.util.Arrays.copyOf(parts, 5));
          }
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerManager().players;
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.ServerPlayerEntity) connected.get(0))
                          .getGameProfile()
                          .getName());
            }
          }
          return s.getCommandManager().execute(s, line);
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
          ServerWorld level = overworld();
          setRule(level, "doMobSpawning");
          setRule(level, "doDaylightCycle");
          setRule(level, "doWeatherCycle");
          return null;
        });
  }

  private static void setRule(ServerWorld level, String rule) {
    if (level.getGameRules().contains(rule)) {
      level.getGameRules().setGameRule(rule, "false");
    }
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    ServerWorld level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.removed) {
        continue;
      }
      String actual = entityId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      java.util.Set<String> tags = LegacyCommandShim.tagsOf(entity);
      if (tag != null && !tags.contains(tag)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.x,
              LegacyEntitySpace.feetY(entity),
              entity.z,
              tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return LegacyFabricNbt.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          BlockPos spawn = level.getWorldSpawnPos();
          return level.getChunkProvider().chunkExists(spawn.x >> 4, spawn.z >> 4);
        });
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldFolder().toPath());
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer s = server;
    if (s == null) {
      return java.util.Collections.emptyMap();
    }
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
          NbtCompound rules = overworld().getGameRules().getNbt();
          for (Object rawKey : rules.getKeys()) {
            out.put((String) rawKey, rules.getString((String) rawKey));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return runCommand("gamerule " + name + " " + value) > 0;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          NbtCompound tag =
              net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
                  overworld(), x, y, z, sizeX, sizeY, sizeZ, ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (Exception e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    MinecraftServer s = server;
    if (s == null || structure == null) {
      return false;
    }
    return onServerThread(
        () -> {
          try {
            NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
                overworld(), x, y, z, tag);
          } catch (Exception e) {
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          level.setBlock(
              x,
              y,
              z,
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK,
              0,
              3);
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  level, x, y, z);
          if (tile == null) {
            return false;
          }
          tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), x, y, z);
          return tile != null && tile.save();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), x, y, z);
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (!level.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getEffectiveHeight() - 1; y >= 0; y--) {
            if (!level.isAir(x, y, z)) {
              return y + 1;
            }
          }
          return 0;
        });
  }

  private static int floorChunk(double coordinate) {
    return (int) Math.floor(coordinate) >> 4;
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
          ServerWorld level = overworld();
          level.getChunkProvider().getOrGenerateChunk(chunkX, chunkZ);
          return level.getChunkProvider().chunkExists(chunkX, chunkZ);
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
    return runCommand("time set " + ticks) > 0;
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    return runCommand("weather " + weather) > 0;
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    ServerWorld level = overworld();
    NbtCompound tag = parseTag(nbt);
    String legacy = LegacyFabricNbt.legacyEntityId(location);
    tag.putString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityType.createInstanceFromNbt(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.updatePosition(x, y, z);
    level.getChunkProvider().getOrGenerateChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(entity)) {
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
    String location = parseId(id, "block");
    Block block = Block.get(location);
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    ServerWorld level = overworld();
    if (!replace && !level.isAir(x, y, z)) {
      return false;
    }
    if (!level.setBlock(x, y, z, block, 0, 3)) {
      return false;
    }
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(x, y, z);
      if (blockEntity != null) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        blockEntity.fromNbt(tag);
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
    String location = parseId(id, "item");
    Object registered = Item.REGISTRY.get(location);
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    ServerWorld level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      stack.setNbt(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    level.getChunkProvider().getOrGenerateChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getEntityId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(
        () -> {
          throw new IllegalArgumentException(
              "unknown structure: " + id + " (this line has no bundled structure templates)");
        });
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
    ServerWorld level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block = level.getBlock(blockPos.x, blockPos.y, blockPos.z);
          BlockEntity blockEntity = level.getBlockEntity(blockPos.x, blockPos.y, blockPos.z);
          String blockId = Block.REGISTRY.getId(block);
          NbtCompound blockEntityTag = new NbtCompound();
          if (blockEntity != null) {
            blockEntity.toNbt(blockEntityTag);
          }
          return new BlockInfo(
              LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }
}
//?}
//? if 1.8 {
public class LegacyFabricServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile LegacyFabricServerPlatform current;

  public static LegacyFabricServerPlatform current() {
    return current;
  }

  public void setServer(MinecraftServer server) {
    current = this;
    this.server = server;
    if (server == null) {
      return;
    }
    serverThread = Thread.currentThread();
    Runnable task;
    while ((task = pending.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: queued server action failed: " + e);
      }
    }
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  public <T> T onServerThread(Supplier<T> action) {
    requireServer();
    Thread thread = serverThread;
    if (thread == null || thread == Thread.currentThread()) {
      return action.get();
    }
    CompletableFuture<T> done = new CompletableFuture<>();
    pending.add(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    try {
      return done.get(WAIT_SECONDS, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      throw new IllegalStateException("the server did not reach the action in time", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while waiting for the server", e);
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IllegalStateException(cause);
    }
  }

  private ServerWorld overworld() {
    ServerWorld level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static String parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    String trimmed = id.trim().toLowerCase(java.util.Locale.ROOT);
    if (!trimmed.matches("([a-z0-9_.\\-]+:)?[a-z0-9_./\\-]+")) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id);
    }
    return trimmed;
  }

  private static NbtCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return (NbtCompound) StringNbtReader.parse(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          String line =
              LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
          ServerWorld world = s.getWorld(0);
          Integer rule = LegacyCommandShim.gameruleValue(world, line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(world, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(world, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(world, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(world, line);
          if (conditional != null) {
            return conditional;
          }
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerManager().players;
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.ServerPlayerEntity) connected.get(0))
                          .getGameProfile()
                          .getName());
            }
          }
          return s.getCommandManager().execute(s, line);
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
          ServerWorld level = overworld();
          setRule(level, "doMobSpawning");
          setRule(level, "doDaylightCycle");
          setRule(level, "doWeatherCycle");
          return null;
        });
  }

  private static void setRule(ServerWorld level, String rule) {
    if (level.getGameRules().contains(rule)) {
      level.getGameRules().setGameRule(rule, "false");
    }
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    ServerWorld level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.removed) {
        continue;
      }
      String actual = entityId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      java.util.Set<String> tags = LegacyCommandShim.tagsOf(entity);
      if (tag != null && !tags.contains(tag)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.x,
              LegacyEntitySpace.feetY(entity),
              entity.z,
              tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return LegacyFabricNbt.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          BlockPos spawn = level.getSpawnPos();
          return level.getChunkProvider().chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
        });
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldFolder().toPath());
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer s = server;
    if (s == null) {
      return java.util.Collections.emptyMap();
    }
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
          NbtCompound rules = overworld().getGameRules().getNbt();
          for (Object rawKey : rules.getKeys()) {
            out.put((String) rawKey, rules.getString((String) rawKey));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return runCommand("gamerule " + name + " " + value) > 0;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          NbtCompound tag =
              net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
                  overworld(),
                  new net.minecraft.util.math.BlockPos(x, y, z),
                  sizeX,
                  sizeY,
                  sizeZ,
                  ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (Exception e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    MinecraftServer s = server;
    if (s == null || structure == null) {
      return false;
    }
    return onServerThread(
        () -> {
          try {
            NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
                overworld(), new net.minecraft.util.math.BlockPos(x, y, z), tag);
          } catch (Exception e) {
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
          ServerWorld level = overworld();
          level.setBlockState(
              pos,
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK
                  .getDefaultState(),
              3);
          if (level.getBlockEntity(pos) == null) {
            level.setBlockEntity(
                pos, new net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity());
          }
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, pos);
          if (tile == null) {
            return false;
          }
          tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.math.BlockPos(x, y, z));
          return tile != null && tile.save();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.math.BlockPos(x, y, z));
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (!level.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getEffectiveHeight() - 1; y >= 0; y--) {
            if (!level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
              return y + 1;
            }
          }
          return 0;
        });
  }

  private static int floorChunk(double coordinate) {
    return (int) Math.floor(coordinate) >> 4;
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
          ServerWorld level = overworld();
          level.getChunkProvider().getChunk(chunkX, chunkZ);
          return level.getChunkProvider().chunkExists(chunkX, chunkZ);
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
    return runCommand("time set " + ticks) > 0;
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          LevelProperties props = overworld().getLevelProperties();
          if (props.isThundering()) {
            return "thunder";
          }
          return props.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    boolean queued = runCommand("weather " + weather + " 1000000") > 0;
    onServerThread(
        () -> {
          LevelProperties props = overworld().getLevelProperties();
          boolean wet = "rain".equals(weather) || "thunder".equals(weather);
          props.setRaining(wet);
          props.setRainTime(1000000);
          props.setThundering("thunder".equals(weather));
          props.setThunderTime(1000000);
          return true;
        });
    return queued;
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    ServerWorld level = overworld();
    NbtCompound tag = parseTag(nbt);
    String legacy = LegacyFabricNbt.legacyEntityId(location);
    tag.putString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityType.createInstanceFromNbt(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.updatePosition(x, y, z);
    level.getChunkProvider().getChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(entity)) {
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
    String location = parseId(id, "block");
    Block block = Block.get(location);
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    ServerWorld level = overworld();
    if (!replace && !level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        blockEntity.fromNbt(tag);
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
    String location = parseId(id, "item");
    Item item = Item.getFromId(location);
    if (item == null) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    ServerWorld level = overworld();
    ItemStack stack = new ItemStack(item, count, 0);
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      stack.setNbt(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    level.getChunkProvider().getChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getEntityId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(
        () -> {
          throw new IllegalArgumentException(
              "unknown structure: " + id + " (this line has no bundled structure templates)");
        });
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
    ServerWorld level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block = level.getBlockState(blockPos).getBlock();
          BlockEntity blockEntity = level.getBlockEntity(blockPos);
          Object rawBlockId = Block.REGISTRY.getIdentifier(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NbtCompound blockEntityTag = new NbtCompound();
          if (blockEntity != null) {
            blockEntity.toNbt(blockEntityTag);
          }
          return new BlockInfo(
              LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }
}
//?}
//? if 1.8.8 || 1.8.9 {
public class LegacyFabricServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile LegacyFabricServerPlatform current;

  public static LegacyFabricServerPlatform current() {
    return current;
  }

  public void setServer(MinecraftServer server) {
    current = this;
    this.server = server;
    if (server == null) {
      return;
    }
    serverThread = Thread.currentThread();
    Runnable task;
    while ((task = pending.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: queued server action failed: " + e);
      }
    }
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  public <T> T onServerThread(Supplier<T> action) {
    requireServer();
    Thread thread = serverThread;
    if (thread == null || thread == Thread.currentThread()) {
      return action.get();
    }
    CompletableFuture<T> done = new CompletableFuture<>();
    pending.add(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    try {
      return done.get(WAIT_SECONDS, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      throw new IllegalStateException("the server did not reach the action in time", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while waiting for the server", e);
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IllegalStateException(cause);
    }
  }

  private ServerWorld overworld() {
    ServerWorld level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static String parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    String trimmed = id.trim().toLowerCase(java.util.Locale.ROOT);
    if (!trimmed.matches("([a-z0-9_.\\-]+:)?[a-z0-9_./\\-]+")) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id);
    }
    return trimmed;
  }

  private static NbtCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return (NbtCompound) StringNbtReader.parse(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          String line =
              LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
          ServerWorld world = s.getWorld(0);
          Integer rule = LegacyCommandShim.gameruleValue(world, line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(world, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(world, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(world, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(world, line);
          if (conditional != null) {
            return conditional;
          }
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerManager().getPlayers();
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.ServerPlayerEntity) connected.get(0))
                          .getGameProfile()
                          .getName());
            }
          }
          return s.getCommandManager().execute(s, line);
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
          ServerWorld level = overworld();
          setRule(level, "doMobSpawning");
          setRule(level, "doDaylightCycle");
          setRule(level, "doWeatherCycle");
          return null;
        });
  }

  private static void setRule(ServerWorld level, String rule) {
    if (level.getGameRules().contains(rule)) {
      level.getGameRules().setGameRule(rule, "false");
    }
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    ServerWorld level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.removed) {
        continue;
      }
      String actual = entityId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      java.util.Set<String> tags = LegacyCommandShim.tagsOf(entity);
      if (tag != null && !tags.contains(tag)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.x,
              LegacyEntitySpace.feetY(entity),
              entity.z,
              tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return LegacyFabricNbt.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          BlockPos spawn = level.getSpawnPos();
          return level.getChunkProvider().chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
        });
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldFolder().toPath());
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    MinecraftServer s = server;
    if (s == null) {
      return java.util.Collections.emptyMap();
    }
    return onServerThread(
        () -> {
          java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
          NbtCompound rules = overworld().getGameRules().getNbt();
          for (Object rawKey : rules.getKeys()) {
            out.put((String) rawKey, rules.getString((String) rawKey));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return runCommand("gamerule " + name + " " + value) > 0;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          NbtCompound tag =
              net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
                  overworld(),
                  new net.minecraft.util.math.BlockPos(x, y, z),
                  sizeX,
                  sizeY,
                  sizeZ,
                  ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (Exception e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    MinecraftServer s = server;
    if (s == null || structure == null) {
      return false;
    }
    return onServerThread(
        () -> {
          try {
            NbtCompound tag =
                net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
                overworld(), new net.minecraft.util.math.BlockPos(x, y, z), tag);
          } catch (Exception e) {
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
          ServerWorld level = overworld();
          level.setBlockState(
              pos,
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK
                  .getDefaultState(),
              3);
          if (level.getBlockEntity(pos) == null) {
            level.setBlockEntity(
                pos, new net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity());
          }
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, pos);
          if (tile == null) {
            return false;
          }
          tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.math.BlockPos(x, y, z));
          return tile != null && tile.save();
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
              net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.math.BlockPos(x, y, z));
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (!level.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getEffectiveHeight() - 1; y >= 0; y--) {
            if (!level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
              return y + 1;
            }
          }
          return 0;
        });
  }

  private static int floorChunk(double coordinate) {
    return (int) Math.floor(coordinate) >> 4;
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
          ServerWorld level = overworld();
          level.getChunkProvider().getChunk(chunkX, chunkZ);
          return level.getChunkProvider().chunkExists(chunkX, chunkZ);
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
    return runCommand("time set " + ticks) > 0;
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          LevelProperties props = overworld().getLevelProperties();
          if (props.isThundering()) {
            return "thunder";
          }
          return props.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    boolean queued = runCommand("weather " + weather + " 1000000") > 0;
    onServerThread(
        () -> {
          LevelProperties props = overworld().getLevelProperties();
          boolean wet = "rain".equals(weather) || "thunder".equals(weather);
          props.setRaining(wet);
          props.setRainTime(1000000);
          props.setThundering("thunder".equals(weather));
          props.setThunderTime(1000000);
          return true;
        });
    return queued;
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    ServerWorld level = overworld();
    NbtCompound tag = parseTag(nbt);
    String legacy = LegacyFabricNbt.legacyEntityId(location);
    tag.putString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityType.createInstanceFromNbt(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.updatePosition(x, y, z);
    level.getChunkProvider().getChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(entity)) {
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
    String location = parseId(id, "block");
    Block block = Block.get(location);
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    ServerWorld level = overworld();
    if (!replace && !level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        blockEntity.fromNbt(tag);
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
    String location = parseId(id, "item");
    Item item = Item.getFromId(location);
    if (item == null) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    ServerWorld level = overworld();
    ItemStack stack = new ItemStack(item, count, 0);
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      stack.setNbt(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    level.getChunkProvider().getChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.getEntityId();
  }

  @Override
  public boolean spawnStructure(String id, int x, int y, int z) {
    return onServerThread(
        () -> {
          throw new IllegalArgumentException(
              "unknown structure: " + id + " (this line has no bundled structure templates)");
        });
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
    ServerWorld level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block = level.getBlockState(blockPos).getBlock();
          BlockEntity blockEntity = level.getBlockEntity(blockPos);
          Object rawBlockId = Block.REGISTRY.getIdentifier(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NbtCompound blockEntityTag = new NbtCompound();
          if (blockEntity != null) {
            blockEntity.toNbt(blockEntityTag);
          }
          return new BlockInfo(
              LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }
}
//?}
//? if 1.9.4 {
public class LegacyFabricServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile LegacyFabricServerPlatform current;

  public static LegacyFabricServerPlatform current() {
    return current;
  }

  public void setServer(MinecraftServer server) {
    current = this;
    this.server = server;
    if (server == null) {
      return;
    }
    serverThread = Thread.currentThread();
    Runnable task;
    while ((task = pending.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: queued server action failed: " + e);
      }
    }
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  public <T> T onServerThread(Supplier<T> action) {
    requireServer();
    Thread thread = serverThread;
    if (thread == null || thread == Thread.currentThread()) {
      return action.get();
    }
    CompletableFuture<T> done = new CompletableFuture<>();
    pending.add(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    try {
      return done.get(WAIT_SECONDS, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      throw new IllegalStateException("the server did not reach the action in time", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while waiting for the server", e);
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IllegalStateException(cause);
    }
  }

  private ServerWorld overworld() {
    ServerWorld level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static String parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    String trimmed = id.trim().toLowerCase(java.util.Locale.ROOT);
    if (!trimmed.matches("([a-z0-9_.\\-]+:)?[a-z0-9_./\\-]+")) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id);
    }
    return trimmed;
  }

  private static NbtCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return (NbtCompound) StringNbtReader.parse(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          String line =
              LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
          ServerWorld world = s.getWorld(0);
          Integer rule = LegacyCommandShim.gameruleValue(world, line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(world, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(world, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(world, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(world, line);
          if (conditional != null) {
            return conditional;
          }
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerManager().getPlayers();
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.ServerPlayerEntity) connected.get(0))
                          .getGameProfile()
                          .getName());
            }
          }
          int result = s.getCommandManager().execute(s, line);
          return Math.max(1, result);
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
          ServerWorld level = overworld();
          setRule(level, "doMobSpawning");
          setRule(level, "doDaylightCycle");
          setRule(level, "doWeatherCycle");
          return null;
        });
  }

  private static void setRule(ServerWorld level, String rule) {
    if (level.getGameRules().contains(rule)) {
      level.getGameRules().setGameRule(rule, "false");
    }
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    ServerWorld level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.removed) {
        continue;
      }
      String actual = entityId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      java.util.Set<String> tags = LegacyCommandShim.tagsOf(entity);
      if (tag != null && !tags.contains(tag)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.x,
              LegacyEntitySpace.feetY(entity),
              entity.z,
              tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return LegacyFabricNbt.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          BlockPos spawn = level.getSpawnPos();
          return level.getChunkProvider().getLoadedChunk(spawn.getX() >> 4, spawn.getZ() >> 4)
              != null;
        });
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldFolder().toPath());
  }

  @Override
  public Map<String, String> gameRules() {
    MinecraftServer s = server;
    if (s == null) {
      return Map.of();
    }
    return onServerThread(
        () -> {
          Map<String, String> out = new LinkedHashMap<>();
          NbtCompound rules = overworld().getGameRules().getNbt();
          for (String key : rules.getKeys()) {
            out.put(key, rules.getString(key));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          overworld().getGameRules().setGameRule(name, value);
          return true;
        });
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          Structure structure = new Structure();
          structure.saveFromWorld(
              overworld(),
              new BlockPos(x, y, z),
              new BlockPos(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              Blocks.AIR);
          NbtCompound tag = structure.method_11891(new NbtCompound());
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (java.io.IOException e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    MinecraftServer s = server;
    if (s == null || structure == null) {
      return false;
    }
    return onServerThread(
        () -> {
          try {
            NbtCompound tag = NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            Structure template = new Structure();
            template.method_11897(tag);
            template.method_11882(overworld(), new BlockPos(x, y, z), new StructurePlacementData());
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          StructureBlockEntity.class_2739 structureMode =
              StructureBlockEntity.class_2739.valueOf(mode);
          world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
          world.setBlockState(
              pos,
              Blocks.STRUCTURE_BLOCK
                  .getDefaultState()
                  .with(StructureBlock.field_12799, structureMode),
              3);
          BlockEntity tile = world.getBlockEntity(pos);
          if (!(tile instanceof StructureBlockEntity)) {
            return false;
          }
          StructureBlockEntity structure = (StructureBlockEntity) tile;
          structure.method_11673(name);
          structure.method_11677(new BlockPos(offsetX, 0, 0));
          structure.method_11679(new BlockPos(sizeX, sizeY, sizeZ));
          structure.method_11675(ignoreEntities);
          structure.method_11669(structureMode);
          structure.markDirty();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return false;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return false;
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (level.getChunkProvider().getLoadedChunk(x >> 4, z >> 4) == null) {
            return null;
          }
          for (int y = level.getEffectiveHeight() - 1; y >= 0; y--) {
            if (!level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
              return y + 1;
            }
          }
          return 0;
        });
  }

  private static int floorChunk(double coordinate) {
    return (int) Math.floor(coordinate) >> 4;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> overworld().getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null);
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          level.getChunkProvider().getOrGenerateChunks(chunkX, chunkZ);
          return level.getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null;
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
    return runCommand("time set " + ticks) > 0;
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    return runCommand("weather " + weather) > 0;
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    ServerWorld level = overworld();
    NbtCompound tag = parseTag(nbt);
    String legacy = LegacyFabricNbt.legacyEntityId(location);
    tag.putString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityType.createInstanceFromNbt(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.updatePosition(x, y, z);
    level.getChunkProvider().getOrGenerateChunks(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(entity)) {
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
    String location = parseId(id, "block");
    Block block = Block.get(location);
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    ServerWorld level = overworld();
    if (!replace && !level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        blockEntity.fromNbt(tag);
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
    String location = parseId(id, "item");
    Item item = Item.getFromId(location);
    if (item == null) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    ServerWorld level = overworld();
    ItemStack stack = new ItemStack(item, count, 0);
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      stack.setNbt(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    level.getChunkProvider().getOrGenerateChunks(floorChunk(x), floorChunk(z));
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
    String identifier = parseId(id, "structure");
    int colon = identifier.indexOf(':');
    String namespace = colon < 0 ? "minecraft" : identifier.substring(0, colon);
    String path = colon < 0 ? identifier : identifier.substring(colon + 1);
    MinecraftServer s = requireServer();
    ServerWorld level = overworld();
    net.minecraft.structure.class_2763 manager = level.method_12783();
    net.minecraft.structure.Structure structure = null;
    for (String candidate : legacyTemplatePaths(path)) {
      try {
        structure =
            manager.method_11861(s, new net.minecraft.util.Identifier(namespace, candidate));
      } catch (RuntimeException e) {
        structure = null;
      }
      if (structure != null) {
        break;
      }
    }
    if (structure == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    structure.method_11882(
        level,
        new BlockPos(x, y, z),
        new net.minecraft.structure.StructurePlacementData().method_11870(true));
    return true;
  }

  private static List<String> legacyTemplatePaths(String path) {
    List<String> out = new ArrayList<>();
    out.add(path);
    int slash = path.indexOf('/');
    if (slash > 0) {
      String group = path.substring(0, slash);
      out.add(group + "/" + group + "_" + path.substring(slash + 1));
    }
    out.add(path.replace('/', '_'));
    return out;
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
    ServerWorld level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block = level.getBlockState(blockPos).getBlock();
          BlockEntity blockEntity = level.getBlockEntity(blockPos);
          Object rawBlockId = Block.REGISTRY.getIdentifier(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NbtCompound blockEntityTag = new NbtCompound();
          if (blockEntity != null) {
            blockEntity.toNbt(blockEntityTag);
          }
          return new BlockInfo(
              LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }
}
//?}
//? if 1.10.2 || 1.11.2 {
public class LegacyFabricServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile LegacyFabricServerPlatform current;

  public static LegacyFabricServerPlatform current() {
    return current;
  }

  public void setServer(MinecraftServer server) {
    current = this;
    this.server = server;
    if (server == null) {
      return;
    }
    serverThread = Thread.currentThread();
    Runnable task;
    while ((task = pending.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: queued server action failed: " + e);
      }
    }
  }

  private MinecraftServer requireServer() {
    MinecraftServer s = server;
    if (s == null) {
      throw new IllegalStateException("MinecraftServer not available yet");
    }
    return s;
  }

  public <T> T onServerThread(Supplier<T> action) {
    requireServer();
    Thread thread = serverThread;
    if (thread == null || thread == Thread.currentThread()) {
      return action.get();
    }
    CompletableFuture<T> done = new CompletableFuture<>();
    pending.add(
        () -> {
          try {
            done.complete(action.get());
          } catch (Throwable t) {
            done.completeExceptionally(t);
          }
        });
    try {
      return done.get(WAIT_SECONDS, TimeUnit.SECONDS);
    } catch (TimeoutException e) {
      throw new IllegalStateException("the server did not reach the action in time", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while waiting for the server", e);
    } catch (ExecutionException e) {
      Throwable cause = e.getCause();
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IllegalStateException(cause);
    }
  }

  private ServerWorld overworld() {
    ServerWorld level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static String parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    String trimmed = id.trim().toLowerCase(java.util.Locale.ROOT);
    if (!trimmed.matches("([a-z0-9_.\\-]+:)?[a-z0-9_./\\-]+")) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id);
    }
    return trimmed;
  }

  private static NbtCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return (NbtCompound) StringNbtReader.parse(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          String line =
              LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
          ServerWorld world = s.getWorld(0);
          Integer rule = LegacyCommandShim.gameruleValue(world, line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(world, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(world, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(world, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(world, line);
          if (conditional != null) {
            return conditional;
          }
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerManager().getPlayers();
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.ServerPlayerEntity) connected.get(0))
                          .getGameProfile()
                          .getName());
            }
          }
          int result = s.getCommandManager().execute(s, line);
          return Math.max(1, result);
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
          ServerWorld level = overworld();
          setRule(level, "doMobSpawning");
          setRule(level, "doDaylightCycle");
          setRule(level, "doWeatherCycle");
          return null;
        });
  }

  private static void setRule(ServerWorld level, String rule) {
    if (level.getGameRules().contains(rule)) {
      level.getGameRules().setGameRule(rule, "false");
    }
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    ServerWorld level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.removed) {
        continue;
      }
      String actual = entityId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      java.util.Set<String> tags = LegacyCommandShim.tagsOf(entity);
      if (tag != null && !tags.contains(tag)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual.toString(),
              entity.x,
              LegacyEntitySpace.feetY(entity),
              entity.z,
              tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return LegacyFabricNbt.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          BlockPos spawn = level.getSpawnPos();
          return level.getChunkProvider().getLoadedChunk(spawn.getX() >> 4, spawn.getZ() >> 4)
              != null;
        });
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldFolder().toPath());
  }

  @Override
  public Map<String, String> gameRules() {
    MinecraftServer s = server;
    if (s == null) {
      return Map.of();
    }
    return onServerThread(
        () -> {
          Map<String, String> out = new LinkedHashMap<>();
          NbtCompound rules = overworld().getGameRules().getNbt();
          for (String key : rules.getKeys()) {
            out.put(key, rules.getString(key));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          overworld().getGameRules().setGameRule(name, value);
          return true;
        });
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          Structure structure = new Structure();
          structure.saveFromWorld(
              overworld(),
              new BlockPos(x, y, z),
              new BlockPos(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              Blocks.AIR);
          NbtCompound tag = structure.method_11891(new NbtCompound());
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (java.io.IOException e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    MinecraftServer s = server;
    if (s == null || structure == null) {
      return false;
    }
    return onServerThread(
        () -> {
          try {
            NbtCompound tag = NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            Structure template = new Structure();
            template.method_11897(tag);
            template.method_11882(overworld(), new BlockPos(x, y, z), new StructurePlacementData());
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          StructureBlockEntity.class_2739 structureMode =
              StructureBlockEntity.class_2739.valueOf(mode);
          world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
          world.setBlockState(
              pos,
              Blocks.STRUCTURE_BLOCK
                  .getDefaultState()
                  .with(StructureBlock.field_12799, structureMode),
              3);
          BlockEntity tile = world.getBlockEntity(pos);
          if (!(tile instanceof StructureBlockEntity)) {
            return false;
          }
          StructureBlockEntity structure = (StructureBlockEntity) tile;
          structure.method_11673(name);
          structure.method_11677(new BlockPos(offsetX, 0, 0));
          structure.method_11679(new BlockPos(sizeX, sizeY, sizeZ));
          structure.method_11675(ignoreEntities);
          structure.method_13349(showBoundingBox);
          structure.method_11669(structureMode);
          structure.markDirty();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          BlockEntity tile = overworld().getBlockEntity(new BlockPos(x, y, z));
          if (!(tile instanceof StructureBlockEntity)) {
            return false;
          }
          ((StructureBlockEntity) tile).method_13332();
          return true;
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          BlockEntity tile = overworld().getBlockEntity(new BlockPos(x, y, z));
          return tile instanceof StructureBlockEntity
              && ((StructureBlockEntity) tile).method_13333();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (level.getChunkProvider().getLoadedChunk(x >> 4, z >> 4) == null) {
            return null;
          }
          for (int y = level.getEffectiveHeight() - 1; y >= 0; y--) {
            if (!level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
              return y + 1;
            }
          }
          return 0;
        });
  }

  private static int floorChunk(double coordinate) {
    return (int) Math.floor(coordinate) >> 4;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> overworld().getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null);
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          level.getChunkProvider().getOrGenerateChunks(chunkX, chunkZ);
          return level.getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null;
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
    return runCommand("time set " + ticks) > 0;
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    return runCommand("weather " + weather) > 0;
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    ServerWorld level = overworld();
    NbtCompound tag = parseTag(nbt);
    String legacy = LegacyFabricNbt.legacyEntityId(location);
    tag.putString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityType.createInstanceFromNbt(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.updatePosition(x, y, z);
    level.getChunkProvider().getOrGenerateChunks(floorChunk(x), floorChunk(z));
    if (!level.spawnEntity(entity)) {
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
    String location = parseId(id, "block");
    Block block = Block.get(location);
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    ServerWorld level = overworld();
    if (!replace && !level.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        blockEntity.fromNbt(tag);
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
    String location = parseId(id, "item");
    Item item = Item.getFromId(location);
    if (item == null) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    ServerWorld level = overworld();
    ItemStack stack = new ItemStack(item, count, 0);
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      stack.setNbt(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
    level.getChunkProvider().getOrGenerateChunks(floorChunk(x), floorChunk(z));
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
    String identifier = parseId(id, "structure");
    int colon = identifier.indexOf(':');
    String namespace = colon < 0 ? "minecraft" : identifier.substring(0, colon);
    String path = colon < 0 ? identifier : identifier.substring(colon + 1);
    MinecraftServer s = requireServer();
    ServerWorld level = overworld();
    net.minecraft.structure.class_2763 manager = level.method_12783();
    net.minecraft.structure.Structure structure = null;
    for (String candidate : legacyTemplatePaths(path)) {
      try {
        structure =
            manager.method_11861(s, new net.minecraft.util.Identifier(namespace, candidate));
      } catch (RuntimeException e) {
        structure = null;
      }
      if (structure != null) {
        break;
      }
    }
    if (structure == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    structure.method_11882(
        level,
        new BlockPos(x, y, z),
        new net.minecraft.structure.StructurePlacementData().method_11870(true));
    return true;
  }

  private static List<String> legacyTemplatePaths(String path) {
    List<String> out = new ArrayList<>();
    out.add(path);
    int slash = path.indexOf('/');
    if (slash > 0) {
      String group = path.substring(0, slash);
      out.add(group + "/" + group + "_" + path.substring(slash + 1));
    }
    out.add(path.replace('/', '_'));
    return out;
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
    ServerWorld level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block = level.getBlockState(blockPos).getBlock();
          BlockEntity blockEntity = level.getBlockEntity(blockPos);
          Object rawBlockId = Block.REGISTRY.getIdentifier(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NbtCompound blockEntityTag = new NbtCompound();
          if (blockEntity != null) {
            blockEntity.toNbt(blockEntityTag);
          }
          return new BlockInfo(
              LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }
}
//?}
//? if 1.12.2 {
public class LegacyFabricServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private volatile MinecraftServer server;

  private static volatile LegacyFabricServerPlatform current;

  public static LegacyFabricServerPlatform current() {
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
    if (s.isOnThread()) {
      return action.get();
    }
    java.util.concurrent.CompletableFuture<T> done = new java.util.concurrent.CompletableFuture<>();
    s.submit(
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
    ServerWorld level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static Identifier parseId(String id, String what) {
    if (id == null) {
      throw new IllegalArgumentException("invalid " + what + " id: null");
    }
    try {
      return new Identifier(id.trim().toLowerCase(java.util.Locale.ROOT));
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("invalid " + what + " id: " + id, e);
    }
  }

  private static NbtCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return StringNbtReader.parse(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        () -> {
          MinecraftServer s = requireServer();
          String line =
              LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
          ServerWorld world = s.getWorld(0);
          Integer rule = LegacyCommandShim.gameruleValue(world, line);
          if (rule != null) {
            return rule;
          }
          Integer entity = LegacyCommandShim.executeIfEntity(world, line);
          if (entity != null) {
            return entity;
          }
          Integer data = LegacyCommandShim.dataGetEntity(world, line);
          if (data != null) {
            return data;
          }
          Integer tagged = LegacyCommandShim.tagCommand(world, line);
          if (tagged != null) {
            return tagged;
          }
          Integer conditional = LegacyCommandShim.executeIfBlock(world, line);
          if (conditional != null) {
            return conditional;
          }
          if (line.contains("@s")) {
            java.util.List connected = s.getPlayerManager().getPlayers();
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.ServerPlayerEntity) connected.get(0))
                          .getGameProfile()
                          .getName());
            }
          }
          return s.getCommandManager().execute(s, line);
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
          ServerWorld level = overworld();
          level.getGameRules().setGameRule("doMobSpawning", "false");
          level.getGameRules().setGameRule("doDaylightCycle", "false");
          level.getGameRules().setGameRule("doWeatherCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    Identifier typeId = type == null ? null : parseId(type, "entity type");
    ServerWorld level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Entity entity : level.loadedEntities) {
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : level.playerEntities) {
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.removed) {
        continue;
      }
      Identifier actual = EntityType.getId(entity);
      if (actual == null && entity instanceof net.minecraft.entity.player.PlayerEntity) {
        actual = new Identifier("minecraft", "player");
      }
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      if (tag != null && !entity.getScoreboardTags().contains(tag)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return List.copyOf(out);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld level = s.getWorld(0);
          if (level == null) {
            return false;
          }
          BlockPos spawn = level.getSpawnPos();
          return level.getChunkProvider().isChunkGenerated(spawn.getX() >> 4, spawn.getZ() >> 4);
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (!level.getChunkProvider().isChunkGenerated(x >> 4, z >> 4)) {
            return null;
          }
          return level.getTopPosition(new BlockPos(x, 0, z)).getY();
        });
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> overworld().getChunkProvider().isChunkGenerated(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          level.getChunkProvider().getOrGenerateChunks(chunkX, chunkZ);
          return level.getChunkProvider().isChunkGenerated(chunkX, chunkZ);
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
    return runCommand("time set " + ticks) > 0;
  }

  @Override
  public String weather() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          ServerWorld level = overworld();
          if (level.isThundering()) {
            return "thunder";
          }
          return level.isRaining() ? "rain" : "clear";
        });
  }

  @Override
  public boolean setWeather(String weather) {
    return runCommand("weather " + weather) > 0;
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    Identifier location = parseId(id, "entity type");
    ServerWorld level = overworld();
    NbtCompound tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity = EntityType.createInstanceFromNbt(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.updatePosition(x, y, z);
    if (!level.spawnEntity(entity)) {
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
    Identifier location = parseId(id, "block");
    Block block = Block.get(location.toString());
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    ServerWorld level = overworld();
    BlockPos pos = new BlockPos(x, y, z);
    if (!replace && !level.isAir(pos)) {
      return false;
    }
    BlockState state = block.getDefaultState();
    if (!level.setBlockState(pos, state, 3)) {
      return false;
    }
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      if (blockEntity != null) {
        tag.putInt("x", x);
        tag.putInt("y", y);
        tag.putInt("z", z);
        blockEntity.fromNbt(tag);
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
    Identifier location = parseId(id, "item");
    Item item = Item.REGISTRY.get(location);
    if (item == null) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    ServerWorld level = overworld();
    ItemStack stack = new ItemStack(item, count);
    NbtCompound tag = parseTag(nbt);
    if (!tag.getKeys().isEmpty()) {
      stack.setNbt(tag);
    }
    ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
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
    Identifier location = parseId(id, "structure");
    ServerWorld level = overworld();
    NbtCompound template = null;
    for (String path : legacyStructurePaths(location.getPath())) {
      template = loadBundledStructure(location.getNamespace(), path);
      if (template != null) {
        break;
      }
    }
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    placeTemplate(level, template, new BlockPos(x, y, z));
    return true;
  }

  private static List<String> legacyStructurePaths(String path) {
    List<String> out = new ArrayList<>();
    out.add(path);
    int slash = path.indexOf('/');
    if (slash > 0) {
      String group = path.substring(0, slash);
      out.add(group + "/" + group + "_" + path.substring(slash + 1));
    }
    out.add(path.replace('/', '_'));
    return out;
  }

  private static NbtCompound loadBundledStructure(String namespace, String path) {
    String asset = "/assets/" + namespace + "/structures/" + path + ".nbt";
    try (java.io.InputStream in = MinecraftServer.class.getResourceAsStream(asset)) {
      if (in == null) {
        return null;
      }
      return net.minecraft.nbt.NbtIo.readCompressed(in);
    } catch (Exception e) {
      return null;
    }
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldFolder().toPath());
  }

  @Override
  public Map<String, String> gameRules() {
    MinecraftServer s = server;
    if (s == null) {
      return Map.of();
    }
    return onServerThread(
        () -> {
          Map<String, String> out = new LinkedHashMap<>();
          NbtCompound rules = overworld().getGameRules().getNbt();
          for (String key : rules.getKeys()) {
            out.put(key, rules.getString(key));
          }
          return out;
        });
  }

  @Override
  public boolean setGameRule(String name, String value) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          overworld().getGameRules().setGameRule(name, value);
          return true;
        });
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(
        () -> {
          Structure structure = new Structure();
          structure.saveFromWorld(
              overworld(),
              new BlockPos(x, y, z),
              new BlockPos(sizeX, sizeY, sizeZ),
              !ignoreEntities,
              Blocks.AIR);
          NbtCompound tag = structure.method_11891(new NbtCompound());
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            NbtIo.writeCompressed(tag, out);
            return out.toByteArray();
          } catch (java.io.IOException e) {
            LOG.log(java.util.logging.Level.WARNING, "Minecheck: could not write structure NBT", e);
            return null;
          }
        });
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    MinecraftServer s = server;
    if (s == null || structure == null) {
      return false;
    }
    return onServerThread(
        () -> {
          try {
            NbtCompound tag = NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
            Structure template = new Structure();
            template.method_11897(tag);
            template.method_11882(overworld(), new BlockPos(x, y, z), new StructurePlacementData());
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          ServerWorld world = overworld();
          BlockPos pos = new BlockPos(x, y, z);
          StructureBlockEntity.class_2739 structureMode =
              StructureBlockEntity.class_2739.valueOf(mode);
          world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
          world.setBlockState(
              pos,
              Blocks.STRUCTURE_BLOCK
                  .getDefaultState()
                  .with(StructureBlock.field_12799, structureMode),
              3);
          BlockEntity tile = world.getBlockEntity(pos);
          if (!(tile instanceof StructureBlockEntity)) {
            return false;
          }
          StructureBlockEntity structure = (StructureBlockEntity) tile;
          structure.method_11673(name);
          structure.method_11677(new BlockPos(offsetX, 0, 0));
          structure.method_11679(new BlockPos(sizeX, sizeY, sizeZ));
          structure.method_11675(ignoreEntities);
          structure.method_13349(showBoundingBox);
          structure.method_11669(structureMode);
          structure.markDirty();
          return true;
        });
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          BlockEntity tile = overworld().getBlockEntity(new BlockPos(x, y, z));
          if (!(tile instanceof StructureBlockEntity)) {
            return false;
          }
          ((StructureBlockEntity) tile).method_13332();
          return true;
        });
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          BlockEntity tile = overworld().getBlockEntity(new BlockPos(x, y, z));
          return tile instanceof StructureBlockEntity
              && ((StructureBlockEntity) tile).method_13333();
        });
  }

  private static void placeTemplate(ServerWorld level, NbtCompound template, BlockPos origin) {
    NbtList blocks = template.getList("blocks", 10);
    NbtList palette = template.getList("palette", 10);
    for (int i = 0; i < blocks.size(); i++) {
      NbtCompound entry = (NbtCompound) blocks.get(i);
      int stateIndex = entry.getInt("state");
      if (stateIndex < 0 || stateIndex >= palette.size()) {
        continue;
      }
      NbtCompound paletteEntry = (NbtCompound) palette.get(stateIndex);
      Block block = Block.get(paletteEntry.getString("Name"));
      if (block == null) {
        continue;
      }
      NbtList pos = entry.getList("pos", 3);
      BlockPos at = origin.add(pos.getInt(0), pos.getInt(1), pos.getInt(2));
      level.setBlockState(at, block.getDefaultState(), 2);
      NbtCompound blockEntityTag =
          entry.get("nbt") instanceof NbtCompound ? (NbtCompound) entry.get("nbt") : null;
      if (blockEntityTag != null) {
        BlockEntity blockEntity = level.getBlockEntity(at);
        if (blockEntity != null) {
          blockEntity.fromNbt(blockEntityTag);
        }
      }
    }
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
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          BlockState state = world.getBlockState(blockPos);
          BlockEntity blockEntity = world.getBlockEntity(blockPos);
          Identifier blockId = Block.REGISTRY.getIdentifier(state.getBlock());
          return new BlockInfo(
              LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId.toString()),
              blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntity.toNbt(new NbtCompound())));
        });
  }

  private ServerWorld levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank() || "minecraft:overworld".equals(dimension)) {
      return overworld();
    }
    throw new IllegalArgumentException(
        "unknown dimension: "
            + dimension
            + " (this Minecraft version names dimensions by number, so only the overworld has an"
            + " id)");
  }
}
//?}
