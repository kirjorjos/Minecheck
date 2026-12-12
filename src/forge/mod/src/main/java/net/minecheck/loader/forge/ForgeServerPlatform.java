package net.minecheck.loader.forge;
import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
//? if 1.4.7 {
import net.minecheck.platform.api.BlockInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import net.minecheck.platform.api.EntityInfo;
import net.minecheck.platform.api.ServerPlatformBase;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
//?}
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
import net.minecheck.platform.api.BlockInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Logger;
import net.minecheck.platform.api.EntityInfo;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
import net.minecheck.platform.api.BlockInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Logger;
import net.minecheck.platform.api.EntityInfo;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;
//?}
//? if 1.12 || 1.12.2 {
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
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 {
import net.minecheck.platform.api.BlockInfo;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
//?}
//? if 1.19 || 1.19.2 {
import net.minecheck.platform.api.BlockInfo;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
import net.minecheck.platform.api.BlockInfo;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
//?}
//? if 1.21.4 {
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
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
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import net.minecheck.platform.api.BlockInfo;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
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
//?}
//? if 26.1 || 26.1.1 || 26.1.2 {
import net.minecheck.platform.api.BlockInfo;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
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
//?}
//? if 26.2 || 26.3 {
import net.minecheck.platform.api.BlockInfo;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecheck.platform.api.ServerPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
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
//?}
/**
 * The server-side half of the Forge platform.
 *
 * <p>Every action is executed on the server thread: the script engine is driven from the server
 * tick, but a client's integrated server is queried from the client thread, so the marshaling here
 * is what makes one implementation serve both.
 *
 * <p>1.7.10's server has no {@code submit} and no {@code isCallingFromMinecraftThread}, so the
 * marshaling is its own: calls made off the server thread are queued and run from {@link
 * #setServer}, which the tick hook calls on the server thread once per tick. That is one tick of
 * latency for a cross-thread call, which is what a caller waiting on the answer pays; it is bounded
 * by {@link #WAIT_SECONDS} so a stopped server reports an error instead of hanging the caller for
 * ever.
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
  /** The chunk provider of a server world, which is the only one that answers about chunks. */
  /**
   * A registry id as this line reads it: trimmed and lower-cased, so {@code minecraft:Gold_Block}
   * is a name error and not a crash in the parser.
   */
              // The raw command: `/summon` arrives in 1.8, and this line's aliases rewrite the
              // id inside it, so it is read before the rewrite.
              // 1.4.7's command manager answers void, where the newer lines answer the result
              // count;
              // reaching here means the command was dispatched, which is the success this API
              // reports.
              // The six-argument teleport (position and rotation) arrives after this line: the
              // angles
              // are dropped here and the position still lands, which is the part the scene pins.
              // A client script's `/tp @s ...` names the player the client drives, but this side's
              // sender is the console, which has no entity: `@s` resolves against the lone player
              // before dispatch, or the command reports success and nothing moves.
          // The two rules this line's own game loop reads, and the two later lines add. The later
          // pair changes no behaviour here — nothing reads them — but a fixture queries them, and a
          // rule that does not exist reads as whatever the world saved: created as `false` the
          // query answers what the run actually guarantees (weather and insomnia are pinned by the
          // run's own clock).
    // Players keep their own list on this line: the first thing a script asks for is the player
    // that just joined, which is not in the loaded-entity list until the world ticks it.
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
  // ------------------------------------------------------------ checkpoints
            // This line's world does not build a tile when a block is written, so the block is
            // installed with one here; without it the block cannot be configured or triggered.
          // This line has no column-top query, so the column is scanned from the build limit down
          // and the first block that is not air is the surface. The answer is one above it — the
          // height a player standing there stands at — which is what the newer lines' top position
          // is.
  /** The chunk a world coordinate falls in, for a load-before-use call. */
          // Reading the chunk through makes the load synchronous rather than a later tick. This
          // line has no forced-chunk ticket exposed in its API, so the chunk is loaded but not held
          // against unload.
    // The template is read by this line's own type table, which keys on the CamelCase name, so the
    // id is translated before it reaches it.
    // This line's reader takes a *saved* entity, not a script's field list: it reads `Pos`,
    // `Motion` and `Rotation` out of the tag without checking that they are there, so a tag of
    // nothing but `NoAI` answered `IndexOutOfBoundsException: Index: 0, Size: 0` and the spawn
    // failed. A blank instance of the type is written out first, and the script's fields are merged
    // over the top of it — the same shape a chunk save would have produced.
    // The public writer, which is the one chunk saving uses: it writes `Pos`, `Motion`,
    // `Rotation` and the flags this line's reader expects, and delegates the type's own fields to
    // the protected `writeEntityToNBT`.
    // The chunk is read through first: this line's spawn answers false for a position in a chunk
    // that is not loaded, and a script may name a spot far from any player.
    // A field the spawn declared that this line has no storage for stays readable through
    // `data get entity` (see LegacyCommandShim#rememberSpawnTag).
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
public class ForgeServerPlatform extends ServerPlatformBase {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return JsonToNbt.parse(nbt);
    } catch (Exception e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  @Override
  public int runCommand(String command) {
    return onServerThread(
        (Supplier<Integer>)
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
                  LegacyCommandShim.translate(
                      command.startsWith("/") ? command.substring(1) : command);
              WorldServer world = s.worldServerForDimension(0);
              Integer given = LegacyCommandShim.give(world, line);
              if (given != null) {
                return given;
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
                java.util.List connected = s.getConfigurationManager().playerEntityList;
                if (!connected.isEmpty()) {
                  line =
                      line.replace(
                          "@s",
                          ((net.minecraft.entity.player.EntityPlayerMP) connected.get(0)).username);
                }
              }
              s.getCommandManager().executeCommand(s, line);
              return 1;
            });
  }

  @Override
  public boolean isPlayerOnline(String name) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> s.getConfigurationManager().getPlayerForUsername(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          WorldServer level = overworld();
          net.minecraft.world.GameRules rules = level.getGameRules();
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          rules.setOrCreateGameRule("doWeatherCycle", "false");
          rules.setOrCreateGameRule("doInsomnia", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.entityId, entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.entityId, entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
      out.add(new EntityInfo(entity.entityId, actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.ChunkCoordinates spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.posX >> 4, spawn.posZ >> 4);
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
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.setWorldTime(ticks);
          LOG.info(
              "Minecheck: the world time is set to "
                  + ticks
                  + " and reads "
                  + level.getWorldTime());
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
    WorldServer level = s.worldServerForDimension(0);
    if (level == null || level.getGameRules().getGameRuleBooleanValue("doDaylightCycle")) {
      return;
    }
    heldTotalTime = level.getWorldInfo().getWorldTotalTime();
  }

  public void holdWorldTime() {
    long total = heldTotalTime;
    heldTotalTime = -1L;
    MinecraftServer s = server;
    if (total < 0L || s == null) {
      return;
    }
    WorldServer level = s.worldServerForDimension(0);
    if (level == null) {
      return;
    }
    long added = level.getWorldInfo().getWorldTotalTime() - total;
    if (added <= 0L) {
      return;
    }
    level.setWorldTime(Math.floorMod(level.getWorldTime() - added, 24000L));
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
    return runCommand("weather " + weather) > 0;
  }


  @Override
  public java.nio.file.Path worldDirectory() {
    if (server == null) {
      return null;
    }
    return onServerThread(
        () -> {
          java.io.File levelDat = overworld().getSaveHandler().getMapFileFromName("level.dat");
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
          net.minecraft.world.GameRules rules = overworld().getGameRules();
          for (String rule : rules.getRules()) {
            out.put(rule, rules.getGameRuleStringValue(rule));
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
          NBTTagCompound tag =
              net.minecheck.loader.forge.structure.LegacyStructureNbt.capture(
                  overworld(), x, y, z, sizeX, sizeY, sizeZ, ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.CompressedStreamTools.writeCompressed(tag, out);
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
            NBTTagCompound tag =
                net.minecraft.nbt.CompressedStreamTools.readCompressed(
                    new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.forge.structure.LegacyStructureNbt.place(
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
          WorldServer level = overworld();
          level.setBlockAndMetadata(
              x, y, z, net.minecheck.loader.forge.structure.MinecheckStructureCompat.BLOCK_ID, 3);
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(level, x, y, z);
          if (tile == null) {
            tile = new net.minecheck.loader.forge.structure.TileEntityLegacyStructure();
            tile.xCoord = x;
            tile.yCoord = y;
            tile.zCoord = z;
            tile.setWorldObj(level);
            level.setBlockTileEntity(x, y, z, tile);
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), x, y, z);
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(x, y, z)) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().loadChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    String name = legacy == null ? location.substring(location.indexOf(':') + 1) : legacy;
    Entity blank = EntityList.createEntityByName(name, level);
    if (blank == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    NBTTagCompound full = new NBTTagCompound();
    blank.writeToNBT(full);
    for (Object raw : tag.getTags()) {
      NBTBase child = (NBTBase) raw;
      full.setTag(child.getName(), child);
    }
    full.setString("id", name);
    Entity entity = EntityList.createEntityFromNBT(full, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().loadChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(entity)) {
      throw new IllegalStateException("failed to spawn entity " + id);
    }
    LegacyCommandShim.rememberSpawnTag(entity.entityId, tag);
    return entity.entityId;
  }

  @Override
  public boolean spawnBlock(String id, int x, int y, int z, String nbt, boolean replace) {
    return onServerThread(() -> spawnBlockOnServerThread(id, x, y, z, nbt, replace));
  }

  private boolean spawnBlockOnServerThread(
      String id, int x, int y, int z, String nbt, boolean replace) {
    String location = parseId(id, "block");
    Block block = MinecheckNames.block(location);
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(x, y, z)) {
      return false;
    }
    if (!level.setBlockAndMetadataWithNotify(x, y, z, block.blockID, 0)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.hasNoTags()) {
      TileEntity blockEntity = level.getBlockTileEntity(x, y, z);
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Item registered = MinecheckNames.item(location);
    if (registered == null) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack(registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.hasNoTags()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().loadChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(itemEntity)) {
      throw new IllegalStateException("failed to spawn item drop " + id);
    }
    return itemEntity.entityId;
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
    WorldServer level = levelNamed(dimension);
    if (level == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block = Block.blocksList[level.getBlockId(pos.x(), pos.y(), pos.z())];
          TileEntity blockEntity = level.getBlockTileEntity(pos.x(), pos.y(), pos.z());
          String blockId = block == null ? "minecraft:air" : MinecheckNames.blockId(block);
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.7.10 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.func_150315_a(nbt);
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
          WorldServer world = s.worldServerForDimension(0);
          java.util.List<String> filled = LegacyCommandShim.expandFillForServer(line);
          if (filled != null) {
            int result = 0;
            for (String piece : filled) {
              result = s.getCommandManager().executeCommand(s, piece);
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
            java.util.List connected = s.getConfigurationManager().playerEntityList;
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.EntityPlayerMP) connected.get(0))
                          .getCommandSenderName());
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
    return onServerThread(() -> s.getConfigurationManager().getPlayerByUsername(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          WorldServer level = overworld();
          net.minecraft.world.GameRules rules = level.getGameRules();
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.ChunkCoordinates spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.posX >> 4, spawn.posZ >> 4);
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
          WorldServer level = overworld();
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
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldDirectory().toPath());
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
          NBTTagCompound rules = overworld().getGameRules().writeGameRulesToNBT();
          for (Object rawKey : rules.getKeySet()) {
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
          NBTTagCompound tag =
              net.minecheck.loader.forge.structure.LegacyStructureNbt.capture(
                  overworld(), x, y, z, sizeX, sizeY, sizeZ, ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.CompressedStreamTools.writeCompressed(tag, out);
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
            NBTTagCompound tag =
                net.minecraft.nbt.CompressedStreamTools.readCompressed(
                    new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.forge.structure.LegacyStructureNbt.place(
                overworld(), x, y, z, tag);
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
          WorldServer level = overworld();
          level.setBlock(
              x, y, z, net.minecheck.loader.forge.structure.MinecheckStructureCompat.BLOCK, 0, 3);
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(level, x, y, z);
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), x, y, z);
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(x, y, z)) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().loadChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().loadChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(entity)) {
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(x, y, z)) {
      return false;
    }
    if (!level.setBlock(x, y, z, block, 0, 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(x, y, z);
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered = Item.itemRegistry.getObject(location);
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().loadChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(itemEntity)) {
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block = world.getBlock(pos.x(), pos.y(), pos.z());
          TileEntity blockEntity = world.getTileEntity(pos.x(), pos.y(), pos.z());
          String blockId = Block.blockRegistry.getNameForObject(block);
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.8 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.getTagFromJson(nbt);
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
          WorldServer world = s.worldServerForDimension(0);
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
            java.util.List connected = s.getConfigurationManager().playerEntityList;
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.EntityPlayerMP) connected.get(0))
                          .getGameProfile()
                          .getName());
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
    return onServerThread(() -> s.getConfigurationManager().getPlayerByUsername(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          WorldServer level = overworld();
          net.minecraft.world.GameRules rules = level.getGameRules();
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.BlockPos spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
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
          WorldServer level = overworld();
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
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldDirectory().toPath());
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
          NBTTagCompound rules = overworld().getGameRules().writeToNBT();
          for (Object rawKey : rules.getKeySet()) {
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
          NBTTagCompound tag =
              net.minecheck.loader.forge.structure.LegacyStructureNbt.capture(
                  overworld(),
                  new net.minecraft.util.BlockPos(x, y, z),
                  sizeX,
                  sizeY,
                  sizeZ,
                  ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.CompressedStreamTools.writeCompressed(tag, out);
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
            NBTTagCompound tag =
                net.minecraft.nbt.CompressedStreamTools.readCompressed(
                    new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.forge.structure.LegacyStructureNbt.place(
                overworld(), new net.minecraft.util.BlockPos(x, y, z), tag);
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
          net.minecraft.util.BlockPos pos = new net.minecraft.util.BlockPos(x, y, z);
          WorldServer level = overworld();
          level.setBlockState(
              pos,
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.BLOCK.getDefaultState(),
              3);
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(level, pos);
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.BlockPos(x, y, z));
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.BlockPos(x, y, z));
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(new net.minecraft.util.BlockPos(x, y, z))) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().provideChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(entity)) {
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(new net.minecraft.util.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(new net.minecraft.util.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered = Item.itemRegistry.getObject(location);
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(itemEntity)) {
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block =
              world
                  .getBlockState(new net.minecraft.util.BlockPos(pos.x(), pos.y(), pos.z()))
                  .getBlock();
          TileEntity blockEntity =
              world.getTileEntity(new net.minecraft.util.BlockPos(pos.x(), pos.y(), pos.z()));
          Object rawBlockId = Block.blockRegistry.getNameForObject(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.8.8 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.getTagFromJson(nbt);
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
          WorldServer world = s.worldServerForDimension(0);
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
            java.util.List connected = s.getConfigurationManager().playerEntityList;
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
    return onServerThread(() -> s.getConfigurationManager().getPlayerByUsername(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          WorldServer level = overworld();
          net.minecraft.world.GameRules rules = level.getGameRules();
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.BlockPos spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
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
          WorldServer level = overworld();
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
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldDirectory().toPath());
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
          NBTTagCompound rules = overworld().getGameRules().writeToNBT();
          for (Object rawKey : rules.getKeySet()) {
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
          NBTTagCompound tag =
              net.minecheck.loader.forge.structure.LegacyStructureNbt.capture(
                  overworld(),
                  new net.minecraft.util.BlockPos(x, y, z),
                  sizeX,
                  sizeY,
                  sizeZ,
                  ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.CompressedStreamTools.writeCompressed(tag, out);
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
            NBTTagCompound tag =
                net.minecraft.nbt.CompressedStreamTools.readCompressed(
                    new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.forge.structure.LegacyStructureNbt.place(
                overworld(), new net.minecraft.util.BlockPos(x, y, z), tag);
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
          net.minecraft.util.BlockPos pos = new net.minecraft.util.BlockPos(x, y, z);
          WorldServer level = overworld();
          level.setBlockState(
              pos,
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.BLOCK.getDefaultState(),
              3);
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(level, pos);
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.BlockPos(x, y, z));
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.BlockPos(x, y, z));
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(new net.minecraft.util.BlockPos(x, y, z))) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().provideChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(entity)) {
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(new net.minecraft.util.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(new net.minecraft.util.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered =
        Item.itemRegistry.getObject(
            new net.minecraft.util.ResourceLocation(MinecheckNames.legacyId(location)));
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(itemEntity)) {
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block =
              world
                  .getBlockState(new net.minecraft.util.BlockPos(pos.x(), pos.y(), pos.z()))
                  .getBlock();
          TileEntity blockEntity =
              world.getTileEntity(new net.minecraft.util.BlockPos(pos.x(), pos.y(), pos.z()));
          Object rawBlockId = Block.blockRegistry.getNameForObject(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.8.9 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.getTagFromJson(nbt);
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
          if (line.contains("@s")) {
            java.util.List connected = s.getConfigurationManager().playerEntityList;
            if (!connected.isEmpty()) {
              line =
                  line.replace(
                      "@s",
                      ((net.minecraft.entity.player.EntityPlayerMP) connected.get(0)).getName());
            }
          }
          WorldServer world = s.worldServerForDimension(0);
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
          return s.getCommandManager().executeCommand(s, line);
        });
  }

  @Override
  public boolean isPlayerOnline(String name) {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(() -> s.getConfigurationManager().getPlayerByUsername(name) != null);
  }

  @Override
  public void applyDeterministicRules() {
    onServerThread(
        () -> {
          WorldServer level = overworld();
          net.minecraft.world.GameRules rules = level.getGameRules();
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.BlockPos spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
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
          WorldServer level = overworld();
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
  public java.nio.file.Path worldDirectory() {
    MinecraftServer s = server;
    if (s == null) {
      return null;
    }
    return onServerThread(() -> overworld().getSaveHandler().getWorldDirectory().toPath());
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
          NBTTagCompound rules = overworld().getGameRules().writeToNBT();
          for (Object rawKey : rules.getKeySet()) {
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
          NBTTagCompound tag =
              net.minecheck.loader.forge.structure.LegacyStructureNbt.capture(
                  overworld(),
                  new net.minecraft.util.BlockPos(x, y, z),
                  sizeX,
                  sizeY,
                  sizeZ,
                  ignoreEntities);
          java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
          try {
            net.minecraft.nbt.CompressedStreamTools.writeCompressed(tag, out);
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
            NBTTagCompound tag =
                net.minecraft.nbt.CompressedStreamTools.readCompressed(
                    new java.io.ByteArrayInputStream(structure));
            return net.minecheck.loader.forge.structure.LegacyStructureNbt.place(
                overworld(), new net.minecraft.util.BlockPos(x, y, z), tag);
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
          net.minecraft.util.BlockPos pos = new net.minecraft.util.BlockPos(x, y, z);
          WorldServer level = overworld();
          level.setBlockState(
              pos,
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.BLOCK.getDefaultState(),
              3);
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(level, pos);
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.BlockPos(x, y, z));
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
          net.minecheck.loader.forge.structure.TileEntityLegacyStructure tile =
              net.minecheck.loader.forge.structure.MinecheckStructureCompat.at(
                  overworld(), new net.minecraft.util.BlockPos(x, y, z));
          return tile != null && tile.load();
        });
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(new net.minecraft.util.BlockPos(x, y, z))) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().provideChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(entity)) {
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(new net.minecraft.util.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(new net.minecraft.util.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered =
        Item.itemRegistry.getObject(
            new net.minecraft.util.ResourceLocation(MinecheckNames.legacyId(location)));
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(itemEntity)) {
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block =
              world
                  .getBlockState(new net.minecraft.util.BlockPos(pos.x(), pos.y(), pos.z()))
                  .getBlock();
          TileEntity blockEntity =
              world.getTileEntity(new net.minecraft.util.BlockPos(pos.x(), pos.y(), pos.z()));
          Object rawBlockId = Block.blockRegistry.getNameForObject(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.9 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.getTagFromJson(nbt);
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
          WorldServer world = s.worldServerForDimension(0);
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
          int result =
              s.getCommandManager()
                  .executeCommand(
                      s, LegacyCommandShim.substituteSelf(line, LegacyCommandShim.selfName(world)));
          return Math.max(1, result);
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
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.math.BlockPos spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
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
          WorldServer level = overworld();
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
  public java.util.Map<String, String> gameRules() {
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return out;
    }
    net.minecraft.nbt.NBTTagCompound rules = s.getEntityWorld().getGameRules().writeToNBT();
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
    if (s == null || s.getEntityWorld() == null) {
      return null;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
    net.minecraft.world.gen.structure.template.Template template =
        new net.minecraft.world.gen.structure.template.Template();
    template.takeBlocksFromWorld(
        world,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.init.Blocks.AIR);
    net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
    template.write(tag);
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
    if (s == null || structure == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
          new net.minecraft.world.gen.structure.template.PlacementSettings());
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
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getEntityWorld().getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getEntityWorld().getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.load();
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().provideChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(entity)) {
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered =
        Item.REGISTRY.getObject(
            new net.minecraft.util.ResourceLocation(MinecheckNames.legacyId(location)));
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(itemEntity)) {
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
    WorldServer level = overworld();
    TemplateManager manager = level.getStructureTemplateManager();
    MinecraftServer server = level.getMinecraftServer();
    Template template = null;
    for (String candidate : legacyTemplatePaths(path)) {
      template =
          loadTemplate(
              manager, server, new net.minecraft.util.ResourceLocation(namespace, candidate));
      if (template != null) {
        break;
      }
    }
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    template.addBlocksToWorld(
        level,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new PlacementSettings().setIgnoreEntities(true));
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

  private static Template loadTemplate(
      TemplateManager manager, MinecraftServer server, net.minecraft.util.ResourceLocation id) {
    try {
      return manager.getTemplate(server, id);
    } catch (RuntimeException e) {
      return null;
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block =
              world
                  .getBlockState(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()))
                  .getBlock();
          TileEntity blockEntity =
              world.getTileEntity(
                  new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
          Object rawBlockId = Block.REGISTRY.getNameForObject(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.9.4 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.getTagFromJson(nbt);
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
          WorldServer world = s.worldServerForDimension(0);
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
          int result =
              s.getCommandManager()
                  .executeCommand(
                      s, LegacyCommandShim.substituteSelf(line, LegacyCommandShim.selfName(world)));
          return Math.max(1, result);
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
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.math.BlockPos spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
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
          WorldServer level = overworld();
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
  public java.util.Map<String, String> gameRules() {
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return out;
    }
    net.minecraft.nbt.NBTTagCompound rules = s.getEntityWorld().getGameRules().writeToNBT();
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
    if (s == null || s.getEntityWorld() == null) {
      return null;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
    if (s == null || structure == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
          new net.minecraft.world.gen.structure.template.PlacementSettings());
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
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
    structure.setMode(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getEntityWorld().getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getEntityWorld().getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.load();
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().provideChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(entity)) {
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered =
        Item.REGISTRY.getObject(
            new net.minecraft.util.ResourceLocation(MinecheckNames.legacyId(location)));
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
    if (!level.spawnEntityInWorld(itemEntity)) {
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
    WorldServer level = overworld();
    TemplateManager manager = level.getStructureTemplateManager();
    MinecraftServer server = level.getMinecraftServer();
    Template template = null;
    for (String candidate : legacyTemplatePaths(path)) {
      template =
          loadTemplate(
              manager, server, new net.minecraft.util.ResourceLocation(namespace, candidate));
      if (template != null) {
        break;
      }
    }
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    template.addBlocksToWorld(
        level,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new PlacementSettings().setIgnoreEntities(true));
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

  private static Template loadTemplate(
      TemplateManager manager, MinecraftServer server, net.minecraft.util.ResourceLocation id) {
    try {
      return manager.getTemplate(server, id);
    } catch (RuntimeException e) {
      return null;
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block =
              world
                  .getBlockState(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()))
                  .getBlock();
          TileEntity blockEntity =
              world.getTileEntity(
                  new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
          Object rawBlockId = Block.REGISTRY.getNameForObject(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.10.2 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().worldServerForDimension(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.getTagFromJson(nbt);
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
          WorldServer world = s.worldServerForDimension(0);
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
          int result =
              s.getCommandManager()
                  .executeCommand(
                      s, LegacyCommandShim.substituteSelf(line, LegacyCommandShim.selfName(world)));
          return Math.max(1, result);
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
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
  }

  @Override
  public boolean isWorldGenSettled() {
    MinecraftServer s = server;
    if (s == null) {
      return false;
    }
    return onServerThread(
        () -> {
          WorldServer level = s.worldServerForDimension(0);
          if (level == null) {
            return false;
          }
          net.minecraft.util.math.BlockPos spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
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
          WorldServer level = overworld();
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
  public java.util.Map<String, String> gameRules() {
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return out;
    }
    net.minecraft.nbt.NBTTagCompound rules = s.getEntityWorld().getGameRules().writeToNBT();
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
    if (s == null || s.getEntityWorld() == null) {
      return null;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
    if (s == null || structure == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.world.WorldServer world = (net.minecraft.world.WorldServer) s.getEntityWorld();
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
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getEntityWorld().getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.MinecraftServer s = server;
    if (s == null || s.getEntityWorld() == null) {
      return false;
    }
    net.minecraft.tileentity.TileEntity tile =
        s.getEntityWorld().getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.tileentity.TileEntityStructure structure
        && structure.load();
  }

  @Override
  public Integer groundHeight(int x, int z) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().provideChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered =
        Item.REGISTRY.getObject(
            new net.minecraft.util.ResourceLocation(MinecheckNames.legacyId(location)));
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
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
    WorldServer level = overworld();
    TemplateManager manager = level.getStructureTemplateManager();
    MinecraftServer server = level.getMinecraftServer();
    Template template = null;
    for (String candidate : legacyTemplatePaths(path)) {
      template =
          loadTemplate(
              manager, server, new net.minecraft.util.ResourceLocation(namespace, candidate));
      if (template != null) {
        break;
      }
    }
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    template.addBlocksToWorld(
        level,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new PlacementSettings().setIgnoreEntities(true));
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

  private static Template loadTemplate(
      TemplateManager manager, MinecraftServer server, net.minecraft.util.ResourceLocation id) {
    try {
      return manager.getTemplate(server, id);
    } catch (RuntimeException e) {
      return null;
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block =
              world
                  .getBlockState(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()))
                  .getBlock();
          TileEntity blockEntity =
              world.getTileEntity(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
          Object rawBlockId = Block.REGISTRY.getNameForObject(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.11 || 1.11.2 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final long WAIT_SECONDS = 10;

  private volatile MinecraftServer server;

  private volatile Thread serverThread;

  private final ConcurrentLinkedQueue<Runnable> pending = new ConcurrentLinkedQueue<>();

  private static volatile ForgeServerPlatform current;

  public static ForgeServerPlatform current() {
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

  private WorldServer overworld() {
    WorldServer level = requireServer().getWorld(0);
    if (level == null) {
      throw new IllegalStateException("overworld not available yet");
    }
    return level;
  }

  private static ChunkProviderServer chunks(WorldServer level) {
    return (ChunkProviderServer) level.getChunkProvider();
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

  private static NBTTagCompound parseTag(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NBTTagCompound();
    }
    try {
      return (NBTTagCompound) JsonToNBT.getTagFromJson(nbt);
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
          WorldServer world = s.getWorld(0);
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
          int result =
              s.getCommandManager()
                  .executeCommand(
                      s, LegacyCommandShim.substituteSelf(line, LegacyCommandShim.selfName(world)));
          return Math.max(1, result);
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
          rules.setOrCreateGameRule("doMobSpawning", "false");
          rules.setOrCreateGameRule("doDaylightCycle", "false");
          rules.setOrCreateGameRule("doWeatherCycle", "false");
          return null;
        });
  }

  @Override
  public List<EntityInfo> findEntities(String type, String tag) {
    return onServerThread(() -> findEntitiesOnServerThread(type, tag));
  }

  private List<EntityInfo> findEntitiesOnServerThread(String type, String tag) {
    String typeId = type == null ? null : parseId(type, "entity type");
    WorldServer level = overworld();
    List<EntityInfo> out = new ArrayList<>();
    Map<Integer, Entity> entities = new LinkedHashMap<>();
    for (Object o : level.loadedEntityList) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Object o : level.playerEntities) {
      Entity entity = (Entity) o;
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead) {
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
              entity.getEntityId(), actual, entity.posX, entity.posY, entity.posZ, tags));
    }
    return Collections.unmodifiableList(out);
  }

  private static String entityId(Entity entity) {
    String legacy = EntityList.getEntityString(entity);
    if (legacy == null) {
      return "minecraft:player";
    }
    return MinecheckNames.modernEntityId(legacy);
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
          net.minecraft.util.math.BlockPos spawn = level.getSpawnPoint();
          return chunks(level).chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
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
          WorldServer level = overworld();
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
          if (!chunks(level).chunkExists(x >> 4, z >> 4)) {
            return null;
          }
          for (int y = level.getHeight() - 1; y >= 0; y--) {
            if (!level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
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
    return onServerThread(() -> chunks(overworld()).chunkExists(chunkX, chunkZ));
  }

  @Override
  public boolean loadChunk(int chunkX, int chunkZ) {
    return onServerThread(
        () -> {
          WorldServer level = overworld();
          level.getChunkProvider().provideChunk(chunkX, chunkZ);
          return chunks(level).chunkExists(chunkX, chunkZ);
        });
  }

  @Override
  public int spawnEntity(String id, double x, double y, double z, String nbt) {
    return onServerThread(() -> spawnEntityOnServerThread(id, x, y, z, nbt));
  }

  private int spawnEntityOnServerThread(String id, double x, double y, double z, String nbt) {
    String location = parseId(id, "entity type");
    WorldServer level = overworld();
    NBTTagCompound tag = parseTag(nbt);
    String legacy = MinecheckNames.legacyEntityId(location);
    tag.setString("id", legacy == null ? location.substring(location.indexOf(':') + 1) : legacy);
    Entity entity = EntityList.createEntityFromNBT(tag, level);
    if (entity == null) {
      throw new IllegalArgumentException("unknown entity type: " + id);
    }
    entity.setPosition(x, y, z);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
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
    Block block = Block.getBlockFromName(MinecheckNames.legacyId(location));
    if (block == null) {
      throw new IllegalArgumentException("unknown block: " + id);
    }
    WorldServer level = overworld();
    if (!replace && !level.isAirBlock(new net.minecraft.util.math.BlockPos(x, y, z))) {
      return false;
    }
    if (!level.setBlockState(
        new net.minecraft.util.math.BlockPos(x, y, z), block.getDefaultState(), 3)) {
      return false;
    }
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      TileEntity blockEntity = level.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
      if (blockEntity != null) {
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        blockEntity.readFromNBT(tag);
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
    Object registered =
        Item.REGISTRY.getObject(
            new net.minecraft.util.ResourceLocation(MinecheckNames.legacyId(location)));
    if (!(registered instanceof Item)) {
      throw new IllegalArgumentException("unknown item: " + id);
    }
    WorldServer level = overworld();
    ItemStack stack = new ItemStack((Item) registered, count, 0);
    NBTTagCompound tag = parseTag(nbt);
    if (!tag.getKeySet().isEmpty()) {
      stack.setTagCompound(tag);
    }
    EntityItem itemEntity = new EntityItem(level, x, y, z, stack);
    level.getChunkProvider().provideChunk(floorChunk(x), floorChunk(z));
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
    WorldServer level = overworld();
    TemplateManager manager = level.getStructureTemplateManager();
    MinecraftServer server = level.getMinecraftServer();
    Template template = null;
    for (String candidate : legacyTemplatePaths(path)) {
      template =
          loadTemplate(
              manager, server, new net.minecraft.util.ResourceLocation(namespace, candidate));
      if (template != null) {
        break;
      }
    }
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    template.addBlocksToWorld(
        level,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new PlacementSettings().setIgnoreEntities(true));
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

  private static Template loadTemplate(
      TemplateManager manager, MinecraftServer server, net.minecraft.util.ResourceLocation id) {
    try {
      return manager.getTemplate(server, id);
    } catch (RuntimeException e) {
      return null;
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
    WorldServer world = levelNamed(dimension);
    if (world == null) {
      return null;
    }
    return onServerThread(
        () -> {
          if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
            return null;
          }
          Block block =
              world
                  .getBlockState(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()))
                  .getBlock();
          TileEntity blockEntity =
              world.getTileEntity(new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
          Object rawBlockId = Block.REGISTRY.getNameForObject(block);
          String blockId = rawBlockId == null ? null : rawBlockId.toString();
          NBTTagCompound blockEntityTag = new NBTTagCompound();
          if (blockEntity != null) {
            blockEntity.writeToNBT(blockEntityTag);
          }
          return new BlockInfo(
              MinecheckNames.modernId(blockId == null ? "minecraft:air" : blockId),
              blockEntity == null ? null : MinecheckNames.toMap(blockEntityTag));
        });
  }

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
}
//?}
//? if 1.12 || 1.12.2 {
public class ForgeServerPlatform implements ServerPlatform {

  private static final java.util.logging.Logger LOG =
      java.util.logging.Logger.getLogger("minecheck");

  private volatile MinecraftServer server;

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
    java.util.Map<Integer, Entity> entities = new java.util.LinkedHashMap<>();
    for (Entity entity : level.loadedEntityList) {
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : level.playerEntities) {
      entities.put(entity.getEntityId(), entity);
    }
    for (Entity entity : entities.values()) {
      if (entity.isDead
          || (entity instanceof EntityLiving && ((EntityLiving) entity).getHealth() <= 0)) {
        continue;
      }
      ResourceLocation actual = EntityList.getKey(entity);
      if (actual == null && entity instanceof net.minecraft.entity.player.EntityPlayer) {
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
          if (!level.getChunkProvider().chunkExists(x >> 4, z >> 4)) {
            return null;
          }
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
      template = loadBundledTemplate(location);
    }
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    template.addBlocksToWorld(level, new BlockPos(x, y, z), new PlacementSettings(), 2);
    return true;
  }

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

  private static Template loadTemplate(
      TemplateManager manager, MinecraftServer server, ResourceLocation id) {
    try {
      return manager.get(server, id);
    } catch (RuntimeException e) {
      return null;
    }
  }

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
      }
    }
    return null;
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
//?}
//? if 1.14.4 {
public class ForgeServerPlatform implements ServerPlatform {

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

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.getLevel(net.minecraft.world.level.dimension.DimensionType.OVERWORLD);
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
          return s.getCommands().performCommand(s.createCommandSourceStack(), line);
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
    for (Entity entity : (Iterable<Entity>) level.getEntities()::iterator) {
      if (entity.removed
          || (entity instanceof net.minecraft.world.entity.LivingEntity living
              && !living.isAlive())) {
        continue;
      }
      if (typeId != null && !Registry.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registry.ENTITY_TYPE.getKey(entity.getType()).toString(),
              entity.x,
              entity.y,
              entity.z,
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
          ServerLevel overworld =
              s.getLevel(net.minecraft.world.level.dimension.DimensionType.OVERWORLD);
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
        : s.getStorageSource().getBaseDir().resolve(s.getLevelName());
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
              new net.minecraft.core.BlockPos(sizeX, sizeY, sizeZ),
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
            template.load(tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(level, pos, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), 2);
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
          structure.setStructureSize(new net.minecraft.core.BlockPos(sizeX, sizeY, sizeZ));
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
          return structure.loadStructure();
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
    requireRegistryEntry(Registry.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            loaded -> {
              loaded.moveTo(x, y, z, loaded.yRot, loaded.xRot);
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(
              new BlockPos((int) entity.x, (int) entity.y, (int) entity.z)),
          MobSpawnType.COMMAND,
          null,
          null);
    }
    if (!level.addFreshEntity(entity)) {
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
    Block block = requireRegistryEntry(Registry.BLOCK, location, "block");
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
    Item item = requireRegistryEntry(Registry.ITEM, location, "item");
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
    StructureManager manager = level.getStructureManager();
    StructureTemplate template = manager.get(location);
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, settings, 2);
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
                  : nbtToMap(blockEntity.save(new net.minecraft.nbt.CompoundTag()));
          return new net.minecheck.platform.api.BlockInfo(
              net.minecraft.core.Registry.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    net.minecraft.resources.ResourceLocation id =
        net.minecraft.resources.ResourceLocation.tryParse(dimension);
    if (id == null) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    net.minecraft.world.level.dimension.DimensionType type =
        net.minecraft.world.level.dimension.DimensionType.getByName(id);
    return type == null ? null : server.getLevel(type);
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
//? if 1.15.2 {
public class ForgeServerPlatform implements ServerPlatform {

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

  private ServerLevel overworld() {
    MinecraftServer s = requireServer();
    ServerLevel level = s.getLevel(net.minecraft.world.level.dimension.DimensionType.OVERWORLD);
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
          return s.getCommands().performCommand(s.createCommandSourceStack(), line);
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
    for (Entity entity : (Iterable<Entity>) level.getEntities()::iterator) {
      if (entity.removed
          || (entity instanceof net.minecraft.world.entity.LivingEntity living
              && !living.isAlive())) {
        continue;
      }
      if (typeId != null && !Registry.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registry.ENTITY_TYPE.getKey(entity.getType()).toString(),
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
          ServerLevel overworld =
              s.getLevel(net.minecraft.world.level.dimension.DimensionType.OVERWORLD);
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
        : s.getStorageSource().getBaseDir().resolve(s.getLevelName());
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
              new net.minecraft.core.BlockPos(sizeX, sizeY, sizeZ),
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
            template.load(tag);
            BlockPos pos = new BlockPos(x, y, z);
            return template.placeInWorld(level, pos, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), 2);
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
          structure.setStructureSize(new net.minecraft.core.BlockPos(sizeX, sizeY, sizeZ));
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
          return structure.loadStructure();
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
    requireRegistryEntry(Registry.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            loaded -> {
              loaded.moveTo(x, y, z, loaded.yRot, loaded.xRot);
              return loaded;
            });
    if (entity == null) {
      throw new IllegalArgumentException("entity type cannot be spawned directly: " + id);
    }
    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(
          level,
          level.getCurrentDifficultyAt(
              new BlockPos((int) entity.getX(), (int) entity.getY(), (int) entity.getZ())),
          MobSpawnType.COMMAND,
          null,
          null);
    }
    if (!level.addFreshEntity(entity)) {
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
    Block block = requireRegistryEntry(Registry.BLOCK, location, "block");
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
    Item item = requireRegistryEntry(Registry.ITEM, location, "item");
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
    StructureManager manager = level.getStructureManager();
    StructureTemplate template = manager.get(location);
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
    BlockPos pos = new BlockPos(x, y, z);
    StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true);
    return template.placeInWorld(level, pos, settings, 2);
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
                  : nbtToMap(blockEntity.save(new net.minecraft.nbt.CompoundTag()));
          return new net.minecheck.platform.api.BlockInfo(
              net.minecraft.core.Registry.BLOCK.getKey(state.getBlock()).toString(), nbt);
        });
  }

  private ServerLevel levelNamed(String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return overworld();
    }
    net.minecraft.resources.ResourceLocation id =
        net.minecraft.resources.ResourceLocation.tryParse(dimension);
    if (id == null) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    net.minecraft.world.level.dimension.DimensionType type =
        net.minecraft.world.level.dimension.DimensionType.getByName(id);
    return type == null ? null : server.getLevel(type);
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
//? if 1.16.4 || 1.16.5 {
public class ForgeServerPlatform implements ServerPlatform {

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
          return s.getCommands().performCommand(s.createCommandSourceStack(), line);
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
      if (entity.removed
          || (entity instanceof net.minecraft.world.entity.LivingEntity living
              && !living.isAlive())) {
        continue;
      }
      if (typeId != null && !Registry.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registry.ENTITY_TYPE.getKey(entity.getType()).toString(),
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
        : s.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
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
              new net.minecraft.core.BlockPos(sizeX, sizeY, sizeZ),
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
            template.load(tag);
            BlockPos pos = new BlockPos(x, y, z);
            template.placeInWorld(level, pos, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), level.random);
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
          structure.setStructureSize(new net.minecraft.core.BlockPos(sizeX, sizeY, sizeZ));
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
    requireRegistryEntry(Registry.ENTITY_TYPE, location, "entity type");
    ServerLevel level = overworld();
    CompoundTag tag = parseTag(nbt);
    tag.putString("id", location.toString());
    Entity entity =
        EntityType.loadEntityRecursive(
            tag,
            level,
            loaded -> {
              loaded.moveTo(x, y, z, loaded.yRot, loaded.xRot);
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
    Block block = requireRegistryEntry(Registry.BLOCK, location, "block");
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
        blockEntity.load(state, tag);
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
    Item item = requireRegistryEntry(Registry.ITEM, location, "item");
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
    StructureManager manager = level.getStructureManager();
    StructureTemplate template = manager.get(location);
    if (template == null) {
      throw new IllegalArgumentException("unknown structure: " + id);
    }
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
                  : nbtToMap(blockEntity.save(new net.minecraft.nbt.CompoundTag()));
          return new net.minecheck.platform.api.BlockInfo(
              net.minecraft.core.Registry.BLOCK.getKey(state.getBlock()).toString(), nbt);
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
//? if 1.18.1 || 1.18.2 {
public class ForgeServerPlatform implements ServerPlatform {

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
          String line = command.startsWith("/") ? command.substring(1) : command;
          return s.getCommands().performCommand(s.createCommandSourceStack(), line);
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
      if (typeId != null && !Registry.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registry.ENTITY_TYPE.getKey(entity.getType()).toString(),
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
            template.load(tag);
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
    requireRegistryEntry(Registry.ENTITY_TYPE, location, "entity type");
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
    Block block = requireRegistryEntry(Registry.BLOCK, location, "block");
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
    Item item = requireRegistryEntry(Registry.ITEM, location, "item");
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
    StructureManager manager = level.getStructureManager();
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
              net.minecraft.core.Registry.BLOCK.getKey(state.getBlock()).toString(), nbt);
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
//? if 1.19 || 1.19.2 {
public class ForgeServerPlatform implements ServerPlatform {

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
      if (typeId != null && !Registry.ENTITY_TYPE.getKey(entity.getType()).equals(typeId)) {
        continue;
      }
      if (tag != null && !entity.getTags().contains(tag)) {
        continue;
      }
      out.add(
          new net.minecheck.platform.api.EntityInfo(
              entity.getId(),
              Registry.ENTITY_TYPE.getKey(entity.getType()).toString(),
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
            template.load(tag);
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
    requireRegistryEntry(Registry.ENTITY_TYPE, location, "entity type");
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
    Block block = requireRegistryEntry(Registry.BLOCK, location, "block");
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
    Item item = requireRegistryEntry(Registry.ITEM, location, "item");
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
              net.minecraft.core.Registry.BLOCK.getKey(state.getBlock()).toString(), nbt);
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
//? if 1.19.3 || 1.19.4 || 1.20.1 {
public class ForgeServerPlatform implements ServerPlatform {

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
public class ForgeServerPlatform implements ServerPlatform {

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
public class ForgeServerPlatform implements ServerPlatform {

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
public class ForgeServerPlatform implements ServerPlatform {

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
public class ForgeServerPlatform implements ServerPlatform {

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
//? if 26.1 || 26.1.1 || 26.1.2 {
public class ForgeServerPlatform implements ServerPlatform {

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
public class ForgeServerPlatform implements ServerPlatform {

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
public class ForgeServerPlatform implements ServerPlatform {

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
