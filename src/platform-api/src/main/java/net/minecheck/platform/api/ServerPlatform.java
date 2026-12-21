package net.minecheck.platform.api;

/**
 * Dedicated-server operations backed by the running loader's Minecraft server.
 *
 * <p>All methods are called on the server thread (the script engine is driven from the server tick
 * event), so command execution needs no marshaling.
 */
public interface ServerPlatform {

  /**
   * Execute a console command exactly as if typed at the server console.
   *
   * @param command the command WITHOUT the leading {@code /}
   * @return the command result count (what {@code executeWithPrefix} returns); 0 for commands that
   *     ran nothing or failed
   */
  int runCommand(String command);

  /** True if a player with the given name is currently online. */
  boolean isPlayerOnline(String name);

  /**
   * Spawn an entity by registry id at a position, optionally applying NBT (SNBT string, may be
   * empty).
   *
   * @return the spawned entity's network id
   * @throws IllegalArgumentException if the entity id is unknown or the NBT is invalid
   */
  int spawnEntity(String id, double x, double y, double z, String nbt);

  /**
   * Set a block by registry id at a position, optionally applying NBT to the block entity (SNBT
   * string, may be empty). When {@code replace} is false the block is only set if the target
   * position is currently air.
   *
   * @return true if the block was set
   * @throws IllegalArgumentException if the block id is unknown or the NBT is invalid
   */
  boolean spawnBlock(String id, int x, int y, int z, String nbt, boolean replace);

  /**
   * Spawn an item entity (item drop) by item registry id with a count and optional stack NBT (SNBT
   * string, may be empty).
   *
   * @return the spawned item entity's network id
   * @throws IllegalArgumentException if the item id is unknown or the NBT is invalid
   */
  int spawnItemDrop(String id, int count, double x, double y, double z, String nbt);

  /**
   * Place a structure template by id (e.g. {@code minecraft:igloo/top}) at a position.
   *
   * @return true if the template was found and placed
   * @throws IllegalArgumentException if the template id is unknown
   */
  boolean spawnStructure(String id, int x, int y, int z);

  /**
   * Read the block at integer position {@code pos} as <em>this server</em> knows it: its registry
   * id and, when the block has one, the block entity's saved NBT compound.
   *
   * <p>This is the server's own state, not the partial update tag a client is sent: a tank's
   * contents and a machine's stored energy live only here, which is why a capability suite has to
   * assert them on this side rather than through {@link ClientPlatform#getBlock(BlockPosition)}. A
   * client that hosts the world can read the same data with {@link
   * ClientPlatform#getServerBlock(BlockPosition)}.
   *
   * @return the block and its block entity's save NBT, or {@code null} when that position is not
   *     loaded (the same "no answer yet" a client read reports, never a guess)
   */
  BlockInfo getBlock(BlockPosition pos);

  /**
   * The same read scoped to {@code dimension} — a dimension id such as {@code
   * "minecraft:the_nether"}, or {@code null} for the overworld, which is what {@link
   * #getBlock(BlockPosition)} reads.
   *
   * <p>A script standing in another dimension — the Nether, the End, or one a mod adds — reads a
   * position there by naming it; without the name the overworld is what answers, and a position
   * that only exists in the other dimension reads as air.
   *
   * <p>Default: the unnamed read, so a platform that has not learned to resolve dimensions keeps
   * the overworld answer rather than failing to build. This is the one copy every loader is
   * expected to override as it is ported.
   *
   * @return the block and its block entity's save NBT, or {@code null} when that dimension is not
   *     loaded or the position is not loaded in it
   * @throws IllegalArgumentException if {@code dimension} is not a dimension id
   */
  default BlockInfo getBlock(BlockPosition pos, String dimension) {
    return ReflectiveServer.getBlock(this, pos, dimension);
  }

  /**
   * Apply the deterministic-world gamerules (mob spawning, daylight cycle, weather cycle, insomnia
   * all disabled) to every loaded dimension. Called by the loader right after the server starts,
   * before any script runs, so a test world matches the client-side {@code createWorld}
   * deterministic defaults (spec §9.3).
   */
  void applyDeterministicRules();

  /**
   * Query live entities in the overworld. At most one of {@code type} / {@code tag} is normally
   * given ({@code null} = no filter), but both may be combined (entities matching the type AND
   * carrying the tag). Returns an immutable list of the matching entities' info. An unknown type
   * yields an empty list rather than an error.
   *
   * @param type entity type registry id to filter by (e.g. {@code "minecraft:cow"}), or {@code
   *     null} for any type
   * @param tag scoreboard tag to filter by, or {@code null} for any tag
   */
  java.util.List<EntityInfo> findEntities(String type, String tag);

  /**
   * The y of the first air block above the surface at block column {@code (x, z)} in the overworld,
   * read from the vanilla {@code MOTION_BLOCKING} heightmap — where a player standing on that
   * column would stand.
   *
   * <p>Mirrors {@link ClientPlatform#groundHeight(int, int)}, including {@code null} for a column
   * whose chunk is not loaded: an unloaded chunk's heightmap has no answer, so a script that needs
   * the height of a column away from the player has to load it first.
   */
  Integer groundHeight(int x, int z);

  /**
   * True when the overworld has the chunk at chunk coordinates {@code (chunkX, chunkZ)} loaded —
   * generated and ticking, by any route (a player nearby, a forced chunk, an earlier read).
   */
  boolean isChunkLoaded(int chunkX, int chunkZ);

  /**
   * Whether the dimension {@code dimension} (or the overworld when null/blank) has the chunk at
   * chunk coordinates {@code (chunkX, chunkZ)} loaded.
   */
  default boolean isChunkLoaded(int chunkX, int chunkZ, String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return isChunkLoaded(chunkX, chunkZ);
    }
    return ReflectiveServer.isChunkLoaded(this, chunkX, chunkZ, dimension);
  }

  /** Inverse of {@link #isChunkLoaded(int, int)}. */
  default boolean isChunkUnloaded(int chunkX, int chunkZ) {
    return !isChunkLoaded(chunkX, chunkZ);
  }

  /** Inverse of {@link #isChunkLoaded(int, int, String)}. */
  default boolean isChunkUnloaded(int chunkX, int chunkZ, String dimension) {
    return !isChunkLoaded(chunkX, chunkZ, dimension);
  }

  /**
   * Force-load the chunk at chunk coordinates {@code (chunkX, chunkZ)} in the overworld and return
   * true once it is loaded.
   *
   * <p>This is the platform's replacement for the {@code forceload} command, which only exists from
   * 1.14: it marks the chunk forced (the same ticket vanilla's command adds, so it stays loaded for
   * the rest of the run) and reads it through once so the load is not left to a later tick. A
   * fixture that summons into or queries a fixed column calls this instead of hoping the spawn
   * region covers it.
   *
   * <p>Server-only by nature: a client cannot make the server send it a chunk, which is why there
   * is no client-side counterpart — see {@link ClientPlatform#isChunkLoaded(int, int)}.
   */
  boolean loadChunk(int chunkX, int chunkZ);

  /**
   * The overworld's daylight time, in ticks: {@code 0} is sunrise, {@code 6000} noon, {@code 18000}
   * midnight. {@code null} when this server has no overworld.
   */
  Long worldTime();

  /**
   * Sets the overworld's daylight time, so a phase can start from a pinned time instead of from
   * whatever the clock happened to reach. False when the server refused the change.
   */
  boolean setWorldTime(long ticks);

  /** The overworld's weather as {@code "clear"}, {@code "rain"} or {@code "thunder"}. */
  String weather();

  /** Sets the overworld's weather. False when the server refused the change. */
  boolean setWeather(String weather);

  /**
   * The directory of the server's world, where a structure block's saved {@code .nbt} file lives.
   * {@code null} when the server has not started yet.
   */
  default java.nio.file.Path worldDirectory() {
    return null;
  }

  /** The gamerules that make a test deterministic, as name to textual value. */
  default java.util.Map<String, String> gameRules() {
    return java.util.Map.of();
  }

  /** Sets one gamerule on the overworld; false when the server has no overworld. */
  default boolean setGameRule(String name, String value) {
    return false;
  }

  /** Places and configures a structure block directly, without a command. */
  default boolean configureStructureBlock(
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
    return false;
  }

  /** Triggers SAVE on the structure block at that position. */
  default boolean saveStructureBlock(int x, int y, int z) {
    return false;
  }

  /** Triggers LOAD on the structure block at that position. */
  default boolean loadStructureBlock(int x, int y, int z) {
    return false;
  }

  /** Captures a region through the structure-template API; compressed structure NBT. */
  default byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return null;
  }

  /** Places a captured structure payload at {@code (x,y,z)}. */
  default boolean placeStructure(int x, int y, int z, byte[] structure) {
    return false;
  }

  /**
   * True once this server's own overworld chunk generation has settled (no pending chunk work).
   * Mirrors {@link ClientPlatform#isWorldGenSettled()} for the dedicated-server case: a server
   * script can wait on this before e.g. asserting worldgen-related state, and it is never "not
   * applicable" since a running server always has its world generated. Called on the server thread;
   * fresh poll each tick.
   */
  default boolean isWorldGenSettled() {
    return true;
  }

  // ---------------------------------------------------------- command, chat and log capture

  /**
   * Execute a command from the console or as a named player and return the result with captured
   * feedback lines. The default delegates to {@link #runCommand(String)} without capture.
   */
  default CommandResult runCommandCaptured(String command, String playerName) {
    return ReflectiveServer.runCommandCaptured(this, command, playerName);
  }

  /** Execute a command as a named player, returning the command result count. */
  default int runCommandAs(String playerName, String command) {
    return ReflectiveServer.runCommandAs(this, playerName, command);
  }

  // ---------------------------------------------------------- player inventory, state and actions

  /** Runtime state of an online player, keyed like {@link ClientPlatform#getPlayerState()}. */
  default java.util.Map<String, Object> getPlayerState(String name) {
    return ReflectiveServer.playerState(this, name);
  }

  /** An online player's inventory in the portable slot layout. */
  default java.util.List<SlotInfo> getPlayerInventory(String name) {
    return ReflectiveServer.playerInventory(this, name);
  }

  /** Set one portable inventory slot of an online player. */
  default boolean setPlayerInventorySlot(String name, int index, SlotInfo stack) {
    return ReflectiveServer.setPlayerInventorySlot(this, name, index, stack);
  }

  /** Select an online player's hotbar slot (0..8). */
  default boolean setPlayerSelectedSlot(String name, int index) {
    return ReflectiveServer.setPlayerSelectedSlot(this, name, index);
  }

  /** Give a stack to a player, optionally to a specific slot (-1 = any free slot). */
  default boolean givePlayer(String name, SlotInfo stack, int slot) {
    return ReflectiveServer.givePlayer(this, name, stack, slot);
  }

  /** Clear an online player's inventory. */
  default boolean clearPlayerInventory(String name) {
    return ReflectiveServer.clearPlayerInventory(this, name);
  }

  /** Kill an online player. */
  default boolean killPlayer(String name) {
    return ReflectiveServer.killPlayer(this, name);
  }

  /** Set an online player's game mode (survival/creative/adventure/spectator). */
  default boolean setPlayerGameMode(String name, String gamemode) {
    return ReflectiveServer.setPlayerGameMode(this, name, gamemode);
  }

  /** Set a player's permission level (op level 0..4). */
  default boolean setPlayerPermission(String name, int level) {
    return ReflectiveServer.setPlayerPermission(this, name, level);
  }

  /** Teleport a player or entity to a position, optionally in another dimension. */
  default boolean teleport(String target, double x, double y, double z, String dimension) {
    return ReflectiveServer.teleport(this, target, x, y, z, dimension);
  }

  /** Add a status effect to a player or entity. */
  default boolean addEffect(
      String target,
      String effect,
      int duration,
      int amplifier,
      boolean ambient,
      boolean showParticles) {
    return ReflectiveServer.addEffect(
        this, target, effect, duration, amplifier, ambient, showParticles);
  }

  /** Clear all status effects from a player or entity. */
  default boolean clearEffects(String target) {
    return ReflectiveServer.clearEffects(this, target);
  }

  // ---------------------------------------------------------- entity data and actions

  /**
   * Read an entity by network id, UUID, selector or scoreboard tag. Returns saved NBT plus runtime
   * fields (type, uuid, pos, health, effects, attributes, equipment, customName, owner/passengers,
   * and item stack for item entities), or {@code null} when no entity matches.
   */
  default java.util.Map<String, Object> getEntityData(String target) {
    return ReflectiveServer.entityData(this, target);
  }

  /** Merge/apply an SNBT compound onto an entity (may be a no-op on platforms that cannot). */
  default boolean setEntityNbt(String target, String snbt) {
    return ReflectiveServer.setEntityNbt(this, target, snbt);
  }

  /** Damage an entity with a damage source expression (e.g. {@code minecraft:generic}). */
  default boolean hurtEntity(String target, double amount, String damageSource) {
    return ReflectiveServer.hurtEntity(this, target, amount, damageSource);
  }

  /** Heal an entity by an amount. */
  default boolean healEntity(String target, double amount) {
    return ReflectiveServer.healEntity(this, target, amount);
  }

  /** Kill an entity outright. */
  default boolean killEntity(String target) {
    return ReflectiveServer.killEntity(this, target);
  }

  /** Remove an entity from the world without drops/death processing. */
  default boolean removeEntity(String target) {
    return ReflectiveServer.removeEntity(this, target);
  }

  /** Put an item stack into an entity equipment slot (mainhand/offhand/head/chest/legs/feet). */
  default boolean setEntityEquipment(String target, String slot, SlotInfo stack) {
    return ReflectiveServer.setEntityEquipment(this, target, slot, stack);
  }

  /** Set an entity attribute's base value. */
  default boolean setEntityAttribute(String target, String attribute, double value) {
    return ReflectiveServer.setEntityAttribute(this, target, attribute, value);
  }

  // ---------------------------------------------------------- block state and environment

  /** Full block state at a position in the named dimension (or overworld when {@code null}). */
  default BlockStateInfo getBlockState(BlockPosition pos, String dimension) {
    return ReflectiveServer.getBlockState(this, pos, dimension);
  }

  /** Set a block state with optional properties/fluid; default delegates to spawnBlock. */
  default boolean setBlockState(
      String id,
      int x,
      int y,
      int z,
      String nbt,
      boolean replace,
      java.util.Map<String, String> properties,
      String fluidId) {
    return ReflectiveServer.setBlockState(this, id, x, y, z, nbt, replace, properties, fluidId);
  }

  /** Biome registry id at a position, or {@code null} when unloaded/unavailable. */
  default String getBiome(BlockPosition pos, String dimension) {
    return ReflectiveServer.getBiome(this, pos, dimension);
  }

  /** The dimensions this server has loaded. */
  default java.util.List<String> listDimensions() {
    return ReflectiveServer.dimensions(this);
  }

  /** Metadata for one dimension id (name, type, seed, time, ...), or empty when unknown. */
  default java.util.Map<String, Object> getDimension(String id) {
    return ReflectiveServer.dimension(this, id);
  }

  /** Simulate a server-side block use for a named player (dedicated-server suites). */
  default boolean simulateUse(
      String player, BlockPosition pos, String face, String hand, boolean sneaking) {
    return ReflectiveServer.simulateUse(this, player, pos, face, hand, sneaking);
  }

  // ---------------------------------------------------------- registries, resources and reloads

  /** Entry ids in a registry (e.g. {@code minecraft:item}), or empty when unknown. */
  default java.util.List<String> listRegistry(String registryId) {
    return ReflectiveServer.listRegistry(this, registryId);
  }

  /** Metadata for one registry entry, or {@code null} when absent. */
  default java.util.Map<String, Object> getRegistryEntry(String registryId, String entryId) {
    return ReflectiveServer.registryEntry(this, registryId, entryId);
  }

  /** True when a resource (recipe/tag/loot table/asset, etc.) exists in loaded packs. */
  default boolean hasResource(String packType, String id) {
    return ReflectiveServer.hasResource(this, packType, id);
  }

  /** Raw text of a loaded resource, or {@code null} when absent. */
  default String readResource(String packType, String id) {
    return ReflectiveServer.readResource(this, packType, id);
  }

  /** Resource ids under a pack type, optionally filtered by prefix. */
  default java.util.List<String> listResources(String packType, String prefix) {
    return ReflectiveServer.listResources(this, packType, prefix);
  }

  /** Parsed/queried recipe by id, or {@code null} when absent. */
  default java.util.Map<String, Object> getRecipe(String id) {
    return ReflectiveServer.getRecipe(this, id);
  }

  /** Ids of all loaded recipes. */
  default java.util.List<String> listRecipes() {
    return ReflectiveServer.listRecipes(this);
  }

  /** Parsed loot table by id, or {@code null} when absent. */
  default java.util.Map<String, Object> getLootTable(String id) {
    return ReflectiveServer.getLootTable(this, id);
  }

  /** Tags for a registry/tag query: entries list plus tag metadata. */
  default java.util.Map<String, Object> getTags(String registryId, String tagId) {
    return ReflectiveServer.getTags(this, registryId, tagId);
  }

  /** True while a server resource/script reload is in flight. */
  default boolean isReloading() {
    return ReflectiveServer.isReloading(this);
  }

  /** Trigger a server resource reload (or {@code /reload} fallback). */
  default boolean startReload() {
    return ReflectiveServer.startReload(this);
  }
}
