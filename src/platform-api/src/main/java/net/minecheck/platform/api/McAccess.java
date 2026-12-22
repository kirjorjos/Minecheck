package net.minecheck.platform.api;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Shared mapping-agnostic access to Minecraft runtime objects. */
final class McAccess {

  private McAccess() {}

  // ------------------------------------------------------------------ platform roots

  static Object rawClient(Object platform) {
    Object value = Reflect.ownQuiet(platform, "mc", "getClient", "minecraft", "client");
    if (value instanceof Optional<?>) {
      value = Reflect.unwrapOptional(value);
    }
    if (value != null) {
      return value;
    }
    value = Reflect.ownField(platform, "client", "mc", "minecraft");
    if (value != null) {
      return value;
    }
    Class<?> yarn = Reflect.findClass("net.minecraft.client.MinecraftClient");
    if (yarn != null) {
      value = Reflect.callStaticQuiet(yarn, new String[] {"getInstance"});
      if (value != null) {
        return value;
      }
    }
    Class<?> mojmap = Reflect.findClass("net.minecraft.client.Minecraft");
    if (mojmap != null) {
      value = Reflect.callStaticQuiet(mojmap, new String[] {"getInstance", "getMinecraft"});
      if (value != null) {
        return value;
      }
    }
    return null;
  }

  static Object rawServer(Object platform) {
    Object value =
        Reflect.callQuiet(
            platform, new String[] {"requireServer", "server", "getServer", "getMinecraftServer"});
    if (value instanceof Optional<?>) {
      value = Reflect.unwrapOptional(value);
    }
    if (value != null) {
      return value;
    }
    value = Reflect.ownField(platform, "server", "mcServer", "minecraftServer");
    if (value != null) {
      return value;
    }
    Class<?> hooks =
        Reflect.findClass(
            "net.minecraftforge.server.ServerLifecycleHooks",
            "net.neoforged.neoforge.server.ServerLifecycleHooks");
    if (hooks != null) {
      value = Reflect.callStaticQuiet(hooks, new String[] {"getCurrentServer"});
      if (value != null) {
        return value;
      }
    }
    return null;
  }

  static Object onServerThread(Object server, java.util.function.Supplier<Object> action) {
    if (server == null) {
      return action.get();
    }
    Object onThread =
        Reflect.callOpt(
            server,
            new String[] {"isOnThread", "isSameThread", "isServerThread", "isOnServerThread"});
    if (onThread != Reflect.MISSING && onThread != null) {
      if (Reflect.toBool(onThread, false)) {
        return action.get();
      }
    } else if (Thread.currentThread()
        .getName()
        .toLowerCase(java.util.Locale.ROOT)
        .contains("server")) {
      // No thread predicate available on this version; avoid queueing onto ourselves.
      return action.get();
    }
    try {
      Object result =
          Reflect.callOpt(
              server, new String[] {"submit"}, (java.util.concurrent.Callable<Object>) action::get);
      if (result instanceof java.util.concurrent.Future<?>) {
        return ((java.util.concurrent.Future<?>) result).get();
      }
    } catch (Throwable ignored) {
      // try execute(Runnable) below
    }
    try {
      Object[] value = new Object[1];
      Throwable[] failure = new Throwable[1];
      java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
      Runnable task =
          () -> {
            try {
              value[0] = action.get();
            } catch (Throwable t) {
              failure[0] = t;
            } finally {
              done.countDown();
            }
          };
      Object result = Reflect.callOpt(server, new String[] {"execute"}, task);
      if (result != Reflect.MISSING) {
        if (!done.await(30, java.util.concurrent.TimeUnit.SECONDS)) {
          throw new IllegalStateException("the server did not reach the action in time");
        }
        if (failure[0] != null) {
          if (failure[0] instanceof RuntimeException) {
            throw (RuntimeException) failure[0];
          }
          if (failure[0] instanceof Error) {
            throw (Error) failure[0];
          }
          throw new IllegalStateException(failure[0]);
        }
        return value[0];
      }
    } catch (RuntimeException e) {
      throw e;
    } catch (Throwable ignored) {
      // fall through and execute directly
    }
    return action.get();
  }

  // ------------------------------------------------------------------ client fields

  static Object clientPlayer(Object mc) {
    return Reflect.field(mc, "player", "thePlayer");
  }

  static Object clientWorld(Object mc) {
    return Reflect.field(mc, "world", "level", "theWorld");
  }

  static Object interactionManager(Object mc) {
    return Reflect.field(mc, "interactionManager", "gameMode");
  }

  static Object currentScreen(Object mc) {
    return Reflect.field(mc, "currentScreen", "screen");
  }

  static Object inGameHud(Object mc) {
    Object hud = Reflect.field(mc, "inGameHud", "gui", "ingameGUI");
    if (hud != null) {
      return hud;
    }
    return Reflect.callEither(
        mc, new String[] {"getInGameHud", "getGui", "getIngameGUI"}, new String[0]);
  }

  static Object networkHandler(Object mc) {
    Object player = clientPlayer(mc);
    if (player != null) {
      Object handler =
          Reflect.field(
              player, "networkHandler", "connection", "sendQueue", "playerNetServerHandler");
      if (handler != null) {
        return handler;
      }
    }
    Object handler = Reflect.field(mc, "networkHandler", "connection");
    if (handler == null) {
      handler =
          Reflect.callEither(
              mc, new String[] {"getNetworkHandler", "getConnection"}, new String[0]);
    }
    return handler;
  }

  // ------------------------------------------------------------------ worlds

  static List<Object> worlds(Object server) {
    List<Object> out = new ArrayList<>();
    if (server == null) {
      return out;
    }
    Object value =
        Reflect.callQuiet(
            server, new String[] {"getWorlds", "getAllLevels", "getLevels", "getWorldArray"});
    if (value == null) {
      value = Reflect.field(server, "worldServers", "worlds", "levels");
    }
    if (value != null && value != Reflect.MISSING) {
      for (Object world : Reflect.iterable(value)) {
        if (world != null && !out.contains(world)) {
          out.add(world);
        }
      }
    }
    if (out.isEmpty()) {
      Object overworld = serverOverworld(server);
      if (overworld != null) {
        out.add(overworld);
      }
    }
    return out;
  }

  static Object serverOverworld(Object server) {
    if (server == null) {
      return null;
    }
    Object world =
        Reflect.callQuiet(
            server, new String[] {"getOverworld", "overworld", "getWorld", "getLevel"});
    if (world == null) {
      world = Reflect.field(server, "overworld", "world");
    }
    if (world == null) {
      world = serverWorld(server, "minecraft:overworld");
      if (world == null) {
        List<Object> all = worldsNoOverworld(server);
        if (!all.isEmpty()) {
          world = all.get(0);
        }
      }
    }
    return world;
  }

  private static List<Object> worldsNoOverworld(Object server) {
    List<Object> out = new ArrayList<>();
    Object value =
        Reflect.callQuiet(server, new String[] {"getWorlds", "getAllLevels", "getLevels"});
    if (value == null) {
      value = Reflect.field(server, "worldServers", "worlds", "levels");
    }
    for (Object w : Reflect.iterable(value)) {
      if (w != null) {
        out.add(w);
      }
    }
    return out;
  }

  static String worldId(Object world) {
    if (world == null) {
      return null;
    }
    Object key =
        Reflect.callQuiet(world, new String[] {"getRegistryKey", "dimension", "getDimensionKey"});
    if (key == null) {
      key = Reflect.field(world, "dimension", "dimensionKey");
    }
    String id = idFromKey(key);
    if (id != null) {
      return id;
    }
    Object provider = Reflect.callQuiet(world, new String[] {"getProvider", "provider"});
    if (provider != null) {
      id =
          idFromKey(
              Reflect.callQuiet(provider, new String[] {"getDimensionType", "getDimensionKey"}));
      if (id != null) {
        return id;
      }
      Object dim = Reflect.callQuiet(provider, new String[] {"getDimension", "getId"});
      if (dim instanceof Number) {
        return dimensionNameFromInt(((Number) dim).intValue());
      }
    }
    Object dim = Reflect.callQuiet(world, new String[] {"getDimension", "getId"});
    if (dim instanceof Number) {
      return dimensionNameFromInt(((Number) dim).intValue());
    }
    Object worldInfo = Reflect.callQuiet(world, new String[] {"getWorldInfo", "getLevelData"});
    if (worldInfo != null) {
      Object name = Reflect.callQuiet(worldInfo, new String[] {"getWorldName", "getLevelName"});
      if (name instanceof String) {
        return dimensionNameFromLegacy((String) name);
      }
    }
    return null;
  }

  static String idFromKey(Object key) {
    if (key == null) {
      return null;
    }
    if (key instanceof String) {
      return (String) key;
    }
    Object value =
        Reflect.callQuiet(key, new String[] {"getValue", "location", "getLocation", "getName"});
    if (value != null && value != key) {
      return String.valueOf(value);
    }
    return String.valueOf(key);
  }

  private static String dimensionNameFromInt(int id) {
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 0:
        return "minecraft:overworld";
      case 1:
        return "minecraft:the_end";
      default:
        return "minecraft:dimension_" + id;
    }
  }

  private static String dimensionNameFromLegacy(String name) {
    if (name == null) {
      return null;
    }
    String lower = name.toLowerCase(Locale.ROOT);
    if (lower.contains("nether")) {
      return "minecraft:the_nether";
    }
    if (lower.contains("end")) {
      return "minecraft:the_end";
    }
    if (lower.contains("overworld")) {
      return "minecraft:overworld";
    }
    return name.contains(":") ? name : "minecraft:" + lower;
  }

  static Object serverWorld(Object server, String dimension) {
    if (server == null) {
      return null;
    }
    String wanted = dimension == null || dimension.isBlank() ? "minecraft:overworld" : dimension;
    for (Object world : worldsNoOverworld(server)) {
      if (wanted.equals(worldId(world))) {
        return world;
      }
    }
    Object overworld = null;
    try {
      overworld = Reflect.callQuiet(server, new String[] {"getOverworld", "overworld"});
    } catch (Throwable ignored) {
      // ignore
    }
    if (wanted.equals("minecraft:overworld") && overworld != null) {
      return overworld;
    }
    Object id = identifier(wanted);
    if (id == null) {
      return null;
    }
    // Try direct keyed lookup via getWorld(RegistryKey) / getLevel(ResourceKey).
    Class<?> keyClass =
        Reflect.findClass(
            "net.minecraft.registry.RegistryKey", "net.minecraft.resources.ResourceKey");
    Class<?> keysClass =
        Reflect.findClass(
            "net.minecraft.registry.RegistryKeys", "net.minecraft.core.registries.Registries");
    Object worldRegistryKey =
        keysClass == null ? null : Reflect.field(keysClass, "WORLD", "DIMENSION");
    if (keyClass != null && worldRegistryKey != null) {
      Object key =
          Reflect.callStaticQuiet(keyClass, new String[] {"of", "create"}, worldRegistryKey, id);
      if (key != null) {
        for (String name : new String[] {"getWorld", "getLevel"}) {
          Object world = Reflect.callQuiet(server, new String[] {name}, key);
          if (world != null) {
            return world;
          }
        }
      }
    }
    return null;
  }

  static Object clientWorldForDimension(Object mc, String dimension) {
    Object world = clientWorld(mc);
    if (world == null) {
      return null;
    }
    if (dimension == null || dimension.isBlank()) {
      return world;
    }
    return dimension.equals(worldId(world)) ? world : null;
  }

  // ------------------------------------------------------------------ identifiers and positions

  static Object identifier(String text) {
    if (text == null) {
      return null;
    }
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.Identifier", "net.minecraft.resources.ResourceLocation");
    if (cls == null) {
      return null;
    }
    Object parsed = Reflect.callStaticQuiet(cls, new String[] {"tryParse", "parse", "of"}, text);
    if (parsed == null && !text.contains(":")) {
      parsed =
          Reflect.callStaticQuiet(cls, new String[] {"tryParse", "parse", "of"}, "minecraft", text);
    }
    if (parsed == null) {
      parsed = Reflect.construct(cls, text);
    }
    if (parsed == null && text.contains(":")) {
      int colon = text.indexOf(':');
      parsed = Reflect.construct(cls, text.substring(0, colon), text.substring(colon + 1));
    }
    if (parsed == null) {
      parsed = Reflect.construct(cls, "minecraft", text);
    }
    return parsed;
  }

  static Object blockPos(int x, int y, int z) {
    return Reflect.construct(
        new String[] {"net.minecraft.util.math.BlockPos", "net.minecraft.core.BlockPos"}, x, y, z);
  }

  static int posX(Object pos) {
    return Reflect.toInt(Reflect.callQuiet(pos, new String[] {"getX", "x"}), 0);
  }

  static int posY(Object pos) {
    return Reflect.toInt(Reflect.callQuiet(pos, new String[] {"getY", "y"}), 0);
  }

  static int posZ(Object pos) {
    return Reflect.toInt(Reflect.callQuiet(pos, new String[] {"getZ", "z"}), 0);
  }

  // ------------------------------------------------------------------ registries

  private static String registryKey(String registryId) {
    if (registryId == null) {
      return "";
    }
    String key = registryId.toLowerCase(Locale.ROOT);
    int colon = key.indexOf(':');
    if (colon >= 0) {
      key = key.substring(colon + 1);
    }
    return key;
  }

  private static String[] registryFields(String key) {
    switch (key) {
      case "item":
        return new String[] {"ITEM", "ITEMS"};
      case "block":
        return new String[] {"BLOCK", "BLOCKS"};
      case "fluid":
        return new String[] {"FLUID", "FLUIDS"};
      case "entity_type":
        return new String[] {"ENTITY_TYPE", "ENTITY_TYPES", "ENTITY"};
      case "status_effect":
      case "mob_effect":
        return new String[] {"STATUS_EFFECT", "MOB_EFFECT", "STATUS_EFFECTS", "POTION", "POTIONS"};
      case "sound_event":
        return new String[] {"SOUND_EVENT", "SOUND_EVENTS", "SOUNDS"};
      case "particle_type":
        return new String[] {"PARTICLE_TYPE", "PARTICLE_TYPES", "PARTICLES"};
      case "potion":
        return new String[] {"POTION", "POTIONS"};
      case "villager_profession":
        return new String[] {"VILLAGER_PROFESSION", "VILLAGER_PROFESSIONS", "PROFESSION"};
      case "villager_type":
        return new String[] {"VILLAGER_TYPE", "VILLAGER_TYPES"};
      case "point_of_interest_type":
        return new String[] {"POINT_OF_INTEREST_TYPE", "POI_TYPE"};
      case "recipe_type":
        return new String[] {"RECIPE_TYPE", "RECIPE_TYPES"};
      case "recipe_serializer":
        return new String[] {"RECIPE_SERIALIZER", "RECIPE_SERIALIZERS"};
      case "attribute":
        return new String[] {"ATTRIBUTE", "ATTRIBUTES"};
      case "block_entity_type":
        return new String[] {"BLOCK_ENTITY_TYPE", "BLOCK_ENTITY_TYPES"};
      case "screen_handler":
        return new String[] {"SCREEN_HANDLER", "MENU", "MENUS"};
      case "biome":
        return new String[] {"BIOME", "BIOMES"};
      case "dimension":
      case "dimension_type":
        return new String[] {"DIMENSION_TYPE", "DIMENSION", "DIMENSIONS"};
      case "enchantment":
        return new String[] {"ENCHANTMENT", "ENCHANTMENTS"};
      case "damage_type":
        return new String[] {"DAMAGE_TYPE", "DAMAGE_TYPES"};
      case "trim_material":
        return new String[] {"TRIM_MATERIAL", "TRIM_MATERIALS"};
      case "trim_pattern":
        return new String[] {"TRIM_PATTERN", "TRIM_PATTERNS"};
      case "command_argument_type":
        return new String[] {"COMMAND_ARGUMENT_TYPE", "COMMAND_ARGUMENT_TYPES"};
      default:
        return new String[] {key.toUpperCase(Locale.ROOT)};
    }
  }

  static Object registry(String registryId) {
    String key = registryKey(registryId);
    if (key.isEmpty()) {
      return null;
    }
    String[] fields = registryFields(key);
    Class<?>[] holders =
        new Class<?>[] {
          Reflect.findClass("net.minecraft.registry.Registries"),
          Reflect.findClass("net.minecraft.core.registries.BuiltInRegistries"),
          Reflect.findClass("net.minecraft.core.Registry"),
          Reflect.findClass("net.minecraft.util.registry.Registry"),
          Reflect.findClass("net.minecraftforge.registries.ForgeRegistries"),
          Reflect.findClass("net.minecraftforge.fml.common.registry.ForgeRegistries"),
          Reflect.findClass("net.fabricmc.fabric.api.registry.FabricRegistryBuilder")
        };
    for (Class<?> holder : holders) {
      if (holder == null) {
        continue;
      }
      Object value = Reflect.field(holder, fields);
      if (value != null) {
        return value;
      }
    }
    // Legacy MCP 1.4.7 - 1.12 item/block registries live on the Item/Block classes.
    if (key.equals("item")) {
      for (String cls : new String[] {"net.minecraft.item.Item", "net.minecraft.world.item.Item"}) {
        Class<?> c = Reflect.findClass(cls);
        Object value = c == null ? null : Reflect.field(c, "REGISTRY", "itemRegistry", "ITEM");
        if (value != null) return value;
      }
    }
    if (key.equals("block")) {
      for (String cls :
          new String[] {"net.minecraft.block.Block", "net.minecraft.world.level.block.Block"}) {
        Class<?> c = Reflect.findClass(cls);
        Object value = c == null ? null : Reflect.field(c, "REGISTRY", "blockRegistry", "BLOCK");
        if (value != null) return value;
      }
    }
    // Some older versions expose Registry.ITEM / Registry.BLOCK constants.
    Class<?> vanillaRegistry = Reflect.findClass("net.minecraft.core.Registry");
    if (vanillaRegistry != null) {
      Object value = Reflect.field(vanillaRegistry, fields);
      if (value != null) return value;
    }
    return null;
  }

  private static Object registryIdOf(Object registry, Object value) {
    if (registry == null || value == null) {
      return null;
    }
    // Some mappings (notably Mojmap on newer versions) spell getId as the integer raw id while
    // getKey returns the resource location. Prefer the key and never accept a numeric id here.
    Object result = Reflect.callQuiet(registry, new String[] {"getKey", "getId"}, value);
    if (result != null) {
      result = Reflect.unwrapOptional(result);
      if (result instanceof Number) {
        result = null;
      }
      if (result != null) {
        return result;
      }
    }
    result =
        Reflect.callQuiet(
            registry, new String[] {"getNameForObject", "getName", "getKeyAsString"}, value);
    if (result instanceof Number) {
      return null;
    }
    return result;
  }

  static String registryId(String registryId, Object value) {
    if (value == null) {
      return null;
    }
    Object registry = registry(registryId);
    Object id = registryIdOf(registry, value);
    if (id == null) {
      // Try value's own key/location helper (e.g. fluid.getKey()).
      id = Reflect.callQuiet(value, new String[] {"getKey", "getRegistryKey", "getId"});
      id = Reflect.unwrapOptional(id);
      if (id instanceof Number) {
        id = null;
      }
    }
    if (id == null) {
      // Registry entries can carry a holder with a key.
      Object holder =
          Reflect.callQuiet(value, new String[] {"getEntry", "getHolder", "getReference"});
      if (holder != null) {
        Object key = Reflect.callQuiet(holder, new String[] {"getKey", "getRegistryKey"});
        id = Reflect.unwrapOptional(key);
      }
    }
    if (id == null) {
      return null;
    }
    if (id instanceof CharSequence) {
      String s = id.toString();
      return s.contains(":") ? s : "minecraft:" + s;
    }
    return String.valueOf(id);
  }

  static Object registryValue(String registryId, String idText) {
    Object registry = registry(registryId);
    if (registry == null || idText == null) {
      return null;
    }
    Object id = identifier(idText);
    if (id == null) {
      return null;
    }
    Object value =
        Reflect.callQuiet(registry, new String[] {"get", "getValue", "getOrDefault"}, id);
    if (value == null) {
      value = Reflect.callQuiet(registry, new String[] {"get", "getValue"}, id);
    }
    if (value == null) {
      // 1.21.2+ registry objects may return Optional.
      value = Reflect.callQuiet(registry, new String[] {"getOptional", "getOrThrow"}, id);
    }
    return Reflect.unwrapOptional(value);
  }

  static boolean registryContains(String registryId, String idText) {
    Object registry = registry(registryId);
    if (registry == null || idText == null) {
      return false;
    }
    Object id = identifier(idText);
    if (id == null) {
      return false;
    }
    Object value =
        Reflect.callQuiet(registry, new String[] {"containsId", "containsKey", "contains"}, id);
    if (value instanceof Boolean) {
      return ((Boolean) value);
    }
    return registryValue(registryId, idText) != null;
  }

  static List<String> registryIds(String registryId) {
    Object registry = registry(registryId);
    if (registry == null) {
      return Collections.emptyList();
    }
    Object ids =
        Reflect.callQuiet(registry, new String[] {"getIds", "keySet", "getKeys", "entrySet"});
    if (ids == null && registry instanceof Iterable<?>) {
      ids = registry;
    }
    List<String> out = new ArrayList<>();
    for (Object id : Reflect.iterable(ids)) {
      if (id == null) {
        continue;
      }
      String text;
      if (id instanceof Map.Entry<?, ?>) {
        text = String.valueOf(((Map.Entry<?, ?>) id).getKey());
      } else if (id instanceof String) {
        text = (String) id;
      } else {
        text = String.valueOf(id);
      }
      if (!text.isEmpty()) {
        out.add(text.contains(":") ? text : "minecraft:" + text);
      }
    }
    Collections.sort(out);
    return out;
  }

  static int registryRawId(String registryId, Object value) {
    Object registry = registry(registryId);
    if (registry == null || value == null) {
      return -1;
    }
    Object raw = Reflect.callQuiet(registry, new String[] {"getRawId", "getRawID", "getId"});
    if (raw == Reflect.MISSING) {
      raw = Reflect.callQuiet(registry, new String[] {"getRawId", "getRawID", "getId"}, value);
    }
    if (raw instanceof Number) {
      return ((Number) raw).intValue();
    }
    return -1;
  }

  static List<String> registryTags(String registryId, Object value) {
    List<String> out = new ArrayList<>();
    Object registry = registry(registryId);
    if (registry == null || value == null) {
      return out;
    }
    Object entry =
        Reflect.callQuiet(registry, new String[] {"getEntry", "getHolder", "wrapAsHolder"}, value);
    if (entry == null) {
      entry = value;
    }
    Object tags = Reflect.callQuiet(entry, new String[] {"streamTags", "tags", "getTags"});
    for (Object named : Reflect.iterable(tags)) {
      String tagId = tagId(named);
      if (tagId != null && !out.contains(tagId)) {
        out.add(tagId);
      }
    }
    return out;
  }

  static String tagId(Object tagOrTagged) {
    if (tagOrTagged == null) {
      return null;
    }
    Object tag = Reflect.callQuiet(tagOrTagged, new String[] {"getTag", "tag"});
    if (tag == null) {
      tag = tagOrTagged;
    }
    Object id = Reflect.callQuiet(tag, new String[] {"id", "getId", "getKey", "getLocation"});
    id = Reflect.unwrapOptional(id);
    if (id == null) {
      id = Reflect.callQuiet(tagOrTagged, new String[] {"id", "getId", "getKey", "getLocation"});
    }
    id = Reflect.unwrapOptional(id);
    if (id == null) {
      return null;
    }
    String s = String.valueOf(id);
    return s.contains(":") ? s : "minecraft:" + s;
  }

  static boolean isAirBlock(Object block) {
    if (block == null) {
      return false;
    }
    Object air = registryValue("block", "minecraft:air");
    if (air != null && air == block) {
      return true;
    }
    Object id = registryId("block", block);
    return "minecraft:air".equals(id)
        || "minecraft:cave_air".equals(id)
        || "minecraft:void_air".equals(id);
  }

  // ------------------------------------------------------------------ stacks / NBT

  static boolean stackEmpty(Object stack) {
    if (stack == null) {
      return true;
    }
    Object empty = Reflect.callQuiet(stack, new String[] {"isEmpty"});
    if (empty instanceof Boolean) {
      return (Boolean) empty;
    }
    int count = stackCount(stack);
    return count <= 0;
  }

  static int stackCount(Object stack) {
    if (stack == null) {
      return 0;
    }
    Object value = Reflect.callQuiet(stack, new String[] {"getCount", "getQuantity", "stackSize"});
    if (value == Reflect.MISSING) {
      value = Reflect.field(stack, "stackSize", "count");
    }
    return Reflect.toInt(value, 0);
  }

  static SlotInfo stackInfo(Object stack) {
    if (stackEmpty(stack)) {
      return new SlotInfo(true, null, 0, null);
    }
    Object item = Reflect.callQuiet(stack, new String[] {"getItem", "getItemStack"});
    if (item == null) {
      item = Reflect.field(stack, "item");
    }
    String id = registryId("item", item);
    if (id == null || "minecraft:air".equals(id)) {
      return new SlotInfo(true, null, 0, null);
    }
    Object nbt = customNbt(stack);
    Map<String, Object> map = nbt == null ? null : nbtToMap(nbt);
    if (map != null && map.isEmpty()) {
      map = null;
    }
    return new SlotInfo(false, id, Math.max(1, stackCount(stack)), map);
  }

  private static Object customNbt(Object stack) {
    Object nbt = Reflect.callQuiet(stack, new String[] {"getNbt", "getTag", "getOrCreateTag"});
    if (nbt != null) {
      return nbt;
    }
    // 1.20.5+ data components: stack.get(DataComponentTypes.CUSTOM_DATA).copyNbt()
    Class<?> types =
        Reflect.findClass(
            "net.minecraft.component.DataComponentTypes",
            "net.minecraft.core.component.DataComponentTypes");
    if (types != null) {
      Object customData = Reflect.field(types, "CUSTOM_DATA");
      if (customData == null && types.getName().contains("net.minecraft.core")) {
        // Mojmap 1.21 uses DataComponents.CUSTOM_DATA
        Class<?> mojmapTypes = Reflect.findClass("net.minecraft.core.component.DataComponents");
        customData = mojmapTypes == null ? null : Reflect.field(mojmapTypes, "CUSTOM_DATA");
      }
      if (customData != null) {
        Object component = Reflect.callQuiet(stack, new String[] {"get"}, customData);
        if (component == null) {
          component = Reflect.callQuiet(stack, new String[] {"getOrDefault"}, customData, null);
        }
        if (component != null) {
          Object copied =
              Reflect.callQuiet(
                  component, new String[] {"copyNbt", "getNbt", "copyTag", "getUnsafe"});
          if (copied == Reflect.MISSING) {
            copied = Reflect.field(component, "nbt", "tag");
          }
          if (copied != null) {
            return copied;
          }
        }
      }
    }
    // Legacy: stack tag field.
    return Reflect.field(stack, "tag", "nbt");
  }

  static Object stackFromInfo(SlotInfo info) {
    Class<?> stackClass =
        Reflect.findClass("net.minecraft.item.ItemStack", "net.minecraft.world.item.ItemStack");
    if (info == null || info.empty() || info.id() == null || stackClass == null) {
      Object empty = stackEmptyInstance(stackClass);
      return empty;
    }
    Object item = registryValue("item", info.id());
    if (item == null || "minecraft:air".equals(registryId("item", item))) {
      throw new IllegalArgumentException("unknown item: " + info.id());
    }
    int count = Math.max(1, info.count());
    Object stack = Reflect.construct(stackClass, item, count);
    if (stack == null) {
      stack = Reflect.construct(stackClass, item);
      if (stack != null) {
        Reflect.callQuiet(stack, new String[] {"setCount", "setQuantity"}, count);
        if (stackCount(stack) == 0) {
          Reflect.setField(stack, new String[] {"stackSize", "count"}, count);
        }
      }
    }
    if (stack == null) {
      return stackEmptyInstance(stackClass);
    }
    if (info.nbt() != null && !info.nbt().isEmpty()) {
      Object compound = mapToNbt(info.nbt());
      if (compound != null) {
        if (!applyCustomNbt(stack, compound)) {
          // Legacy fallback: setTag/setNbt.
          Reflect.callQuiet(stack, new String[] {"setTag", "setNbt"}, compound);
        }
      }
    }
    return stack;
  }

  private static Object stackEmptyInstance(Class<?> stackClass) {
    if (stackClass == null) {
      return null;
    }
    Object empty = Reflect.staticField(stackClass, "EMPTY");
    if (empty == null) {
      empty = Reflect.callStaticQuiet(stackClass, new String[] {"empty"});
    }
    return empty;
  }

  private static boolean applyCustomNbt(Object stack, Object compound) {
    Class<?> types =
        Reflect.findClass(
            "net.minecraft.component.DataComponentTypes",
            "net.minecraft.core.component.DataComponents");
    if (types == null) {
      return false;
    }
    Object customData = Reflect.field(types, "CUSTOM_DATA");
    if (customData == null) {
      return false;
    }
    Object component = null;
    for (String cls :
        new String[] {
          "net.minecraft.component.type.NbtComponent",
          "net.minecraft.world.item.component.CustomData"
        }) {
      Class<?> c = Reflect.findClass(cls);
      if (c == null) {
        continue;
      }
      component = Reflect.callStaticQuiet(c, new String[] {"of", "create"}, compound);
      if (component != null) {
        break;
      }
    }
    if (component == null) {
      return false;
    }
    Object result = Reflect.callQuiet(stack, new String[] {"set"}, customData, component);
    return result != Reflect.MISSING;
  }

  static Map<String, Object> nbtToMap(Object compound) {
    if (compound == null) {
      return null;
    }
    if (compound instanceof Map<?, ?>) {
      Map<String, Object> out = new LinkedHashMap<>();
      for (Map.Entry<?, ?> e : ((Map<?, ?>) compound).entrySet()) {
        out.put(String.valueOf(e.getKey()), nbtValue(e.getValue()));
      }
      return out;
    }
    Object keys = Reflect.callQuiet(compound, new String[] {"getKeys", "getAllKeys", "keySet"});
    if (keys == null && compound instanceof Iterable<?>) {
      // already iterable list
      List<Object> list = new ArrayList<>();
      for (Object o : (Iterable<?>) compound) {
        list.add(nbtValue(o));
      }
      Map<String, Object> out = new LinkedHashMap<>();
      out.put("list", list);
      return out;
    }
    Map<String, Object> out = new LinkedHashMap<>();
    for (Object key : Reflect.iterable(keys)) {
      String k = String.valueOf(key);
      Object value = Reflect.callQuiet(compound, new String[] {"get", "getTag"}, k);
      if (value == null) {
        value = Reflect.callQuiet(compound, new String[] {"getString", "getInt", "getBoolean"});
      }
      out.put(k, nbtValue(value));
    }
    return out;
  }

  static Object nbtValue(Object el) {
    if (el == null || el == Reflect.MISSING) {
      return null;
    }
    if (el instanceof String || el instanceof Number || el instanceof Boolean) {
      return el;
    }
    if (el instanceof Character) {
      return el;
    }
    String cls = el.getClass().getSimpleName();
    String lower = cls.toLowerCase(Locale.ROOT);
    // Arrays.
    if (el.getClass().isArray()) {
      int length = Array.getLength(el);
      List<Object> out = new ArrayList<>();
      for (int i = 0; i < length; i++) {
        out.add(nbtValue(Array.get(el, i)));
      }
      return out;
    }
    if (cls.contains("ByteArray") || cls.contains("IntArray") || cls.contains("LongArray")) {
      Object array =
          Reflect.callQuiet(
              el,
              new String[] {
                "getByteArray",
                "getIntArray",
                "getLongArray",
                "getAsByteArray",
                "getAsIntArray",
                "getAsLongArray"
              });
      if (array != null && array.getClass().isArray()) {
        List<Object> out = new ArrayList<>();
        for (int i = 0; i < Array.getLength(array); i++) {
          out.add(Array.get(array, i));
        }
        return out;
      }
    }
    // Compounds and lists are identifiable by their API or class name.
    if (cls.contains("Compound")) {
      return nbtToMap(el);
    }
    if (cls.contains("List") && !cls.contains("Compound")) {
      List<Object> out = new ArrayList<>();
      Object size = Reflect.callQuiet(el, new String[] {"size"});
      if (size instanceof Number) {
        int n = ((Number) size).intValue();
        for (int i = 0; i < n; i++) {
          Object item = Reflect.callQuiet(el, new String[] {"get"}, i);
          out.add(nbtValue(item));
        }
        return out;
      }
      for (Object item : Reflect.iterable(el)) {
        out.add(nbtValue(item));
      }
      return out;
    }
    if (cls.contains("String")) {
      Object s =
          Reflect.callQuiet(el, new String[] {"asString", "getAsString", "getString", "getValue"});
      if (s instanceof Optional<?>) {
        s = Reflect.unwrapOptional(s);
      }
      return s == null ? String.valueOf(el) : String.valueOf(s);
    }
    if (cls.contains("Byte")
        || cls.contains("Short")
        || cls.contains("Int")
        || cls.contains("Long")
        || cls.contains("Float")
        || cls.contains("Double")
        || el instanceof Number) {
      if (cls.contains("Byte")) {
        Object v =
            Reflect.callQuiet(el, new String[] {"byteValue", "getAsByte", "getByte", "getValue"});
        if (v instanceof Number) return ((Number) v).byteValue();
        if (v != null) return Reflect.toInt(v, 0);
      }
      if (cls.contains("Short")) {
        Object v =
            Reflect.callQuiet(
                el, new String[] {"shortValue", "getAsShort", "getShort", "getValue"});
        if (v instanceof Number) return ((Number) v).shortValue();
        if (v != null) return Reflect.toInt(v, 0);
      }
      if (cls.contains("Long")) {
        Object v =
            Reflect.callQuiet(el, new String[] {"longValue", "getAsLong", "getLong", "getValue"});
        if (v instanceof Number) return ((Number) v).longValue();
        if (v != null) return Reflect.toLong(v, 0);
      }
      if (cls.contains("Float")) {
        Object v =
            Reflect.callQuiet(
                el, new String[] {"floatValue", "getAsFloat", "getFloat", "getValue"});
        if (v instanceof Number) return ((Number) v).floatValue();
        if (v != null) return Reflect.toFloat(v, 0);
      }
      if (cls.contains("Double")) {
        Object v =
            Reflect.callQuiet(
                el, new String[] {"doubleValue", "getAsDouble", "getDouble", "getValue"});
        if (v instanceof Number) return ((Number) v).doubleValue();
        if (v != null) return Reflect.toDouble(v, 0);
      }
      if (cls.contains("Int")) {
        Object v =
            Reflect.callQuiet(el, new String[] {"intValue", "getAsInt", "getInt", "getValue"});
        if (v instanceof Number) return ((Number) v).intValue();
        if (v != null) return Reflect.toInt(v, 0);
      }
      Object v = Reflect.callQuiet(el, new String[] {"doubleValue", "getAsDouble", "doubleValue"});
      return v instanceof Number ? v : null;
    }
    // Fallback: try generic conversions.
    Object s = Reflect.callQuiet(el, new String[] {"asString", "getAsString"});
    if (s != null) {
      if (s instanceof Optional<?>) s = Reflect.unwrapOptional(s);
      if (s != null) return String.valueOf(s);
    }
    Object keys = Reflect.callQuiet(el, new String[] {"getKeys", "getAllKeys"});
    if (keys != null) {
      return nbtToMap(el);
    }
    return null;
  }

  static Object parseSnbt(String snbt) {
    if (snbt == null || snbt.isEmpty()) {
      return Reflect.construct(
          new String[] {
            "net.minecraft.nbt.NbtCompound",
            "net.minecraft.nbt.CompoundTag",
            "net.minecraft.nbt.NBTTagCompound"
          });
    }
    // Modern Yarn NbtHelper.fromNbtProviderString / fromString; Mojmap TagParser.parseTag; old
    // JsonToNBT.
    Class<?> helper = Reflect.findClass("net.minecraft.nbt.NbtHelper");
    if (helper != null) {
      Object result =
          Reflect.callStaticQuiet(
              helper, new String[] {"fromNbtProviderString", "fromString"}, snbt);
      if (result != null) return result;
    }
    Class<?> tagParser = Reflect.findClass("net.minecraft.nbt.TagParser");
    if (tagParser != null) {
      Object result =
          Reflect.callStaticQuiet(tagParser, new String[] {"parseTag", "parseCompound"}, snbt);
      if (result != null) return result;
    }
    Class<?> snbtReader = Reflect.findClass("net.minecraft.nbt.StringNbtReader");
    if (snbtReader != null) {
      Object result = Reflect.callStaticQuiet(snbtReader, new String[] {"parse", "parseTag"}, snbt);
      if (result != null) return result;
    }
    Class<?> jsonToNbt = Reflect.findClass("net.minecraft.nbt.JsonToNBT");
    if (jsonToNbt != null) {
      Object result =
          Reflect.callStaticQuiet(jsonToNbt, new String[] {"getTagFromJson", "parse"}, snbt);
      if (result != null) return result;
    }
    for (String cls :
        new String[] {
          "net.minecraft.nbt.NbtCompound",
          "net.minecraft.nbt.CompoundTag",
          "net.minecraft.nbt.NBTTagCompound"
        }) {
      Class<?> c = Reflect.findClass(cls);
      if (c != null) {
        Object result =
            Reflect.callStaticQuiet(c, new String[] {"fromString", "parse", "parseTag"}, snbt);
        if (result != null) return result;
      }
    }
    return null;
  }

  static Object mapToNbt(Map<String, Object> map) {
    if (map == null) {
      return null;
    }
    Object compound = newTagCompound();
    if (compound == null) {
      return null;
    }
    for (Map.Entry<String, Object> e : map.entrySet()) {
      Object tag = toNbtElement(e.getValue());
      if (tag == null) {
        continue;
      }
      if (putNbt(compound, e.getKey(), tag)) {
        continue;
      }
    }
    return compound;
  }

  static Object newTagCompound() {
    return Reflect.construct(
        new String[] {
          "net.minecraft.nbt.NbtCompound",
          "net.minecraft.nbt.CompoundTag",
          "net.minecraft.nbt.NBTTagCompound"
        });
  }

  private static boolean putNbt(Object compound, String key, Object tag) {
    Object result = Reflect.callQuiet(compound, new String[] {"put"}, key, tag);
    if (result != Reflect.MISSING) {
      return true;
    }
    result = Reflect.callQuiet(compound, new String[] {"putIfAbsent"}, key, tag);
    return result != Reflect.MISSING;
  }

  private static Object toNbtElement(Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof Boolean) {
      return nbtScalar("BYTE", (byte) (((Boolean) value) ? 1 : 0));
    }
    if (value instanceof String) {
      return nbtScalar("STRING", value);
    }
    if (value instanceof Integer) {
      return nbtScalar("INT", value);
    }
    if (value instanceof Long) {
      return nbtScalar("LONG", value);
    }
    if (value instanceof Float) {
      return nbtScalar("FLOAT", value);
    }
    if (value instanceof Double) {
      return nbtScalar("DOUBLE", value);
    }
    if (value instanceof Short) {
      return nbtScalar("SHORT", value);
    }
    if (value instanceof Byte) {
      return nbtScalar("BYTE", value);
    }
    if (value instanceof Number) {
      return nbtScalar("DOUBLE", ((Number) value).doubleValue());
    }
    if (value instanceof Map<?, ?>) {
      Map<String, Object> child = new LinkedHashMap<>();
      for (Map.Entry<?, ?> e : ((Map<?, ?>) value).entrySet()) {
        child.put(String.valueOf(e.getKey()), e.getValue());
      }
      return mapToNbt(child);
    }
    if (value instanceof Iterable<?> || value.getClass().isArray()) {
      Object list =
          Reflect.construct(
              new String[] {
                "net.minecraft.nbt.NbtList",
                "net.minecraft.nbt.ListTag",
                "net.minecraft.nbt.NBTTagList"
              });
      if (list == null) {
        return null;
      }
      List<Object> items = new ArrayList<>();
      if (value instanceof Iterable<?>) {
        for (Object o : (Iterable<?>) value) items.add(o);
      } else {
        for (int i = 0; i < Array.getLength(value); i++) items.add(Array.get(value, i));
      }
      for (Object o : items) {
        Object child = toNbtElement(o);
        if (child == null) continue;
        Object res = Reflect.callQuiet(list, new String[] {"add"}, child);
        if (res == Reflect.MISSING) {
          Reflect.callQuiet(list, new String[] {"appendTag", "addTag"}, child);
        }
      }
      return list;
    }
    return nbtScalar("STRING", String.valueOf(value));
  }

  private static Object nbtScalar(String kind, Object value) {
    List<String> classNames = new ArrayList<>();
    String[][] options = {
      {"STRING", "NbtString", "StringTag", "NBTTagString"},
      {"INT", "NbtInt", "IntTag", "NBTTagInt"},
      {"LONG", "NbtLong", "LongTag", "NBTTagLong"},
      {"FLOAT", "NbtFloat", "FloatTag", "NBTTagFloat"},
      {"DOUBLE", "NbtDouble", "DoubleTag", "NBTTagDouble"},
      {"SHORT", "NbtShort", "ShortTag", "NBTTagShort"},
      {"BYTE", "NbtByte", "ByteTag", "NBTTagByte"}
    };
    for (String[] option : options) {
      if (option[0].equals(kind)) {
        for (int i = 1; i < option.length; i++) {
          Class<?> c = Reflect.findClass("net.minecraft.nbt." + option[i]);
          if (c != null) {
            return buildScalarTag(c, value, kind);
          }
        }
      }
    }
    return null;
  }

  private static Object buildScalarTag(Class<?> cls, Object value, String kind) {
    Object[] attempts = new Object[] {value, convertPrimitive(value, kind)};
    for (Object arg : attempts) {
      if (arg == null) continue;
      Object tag = Reflect.callStaticQuiet(cls, new String[] {"of", "valueOf"}, arg);
      if (tag != null) return tag;
      tag = Reflect.construct(cls, arg);
      if (tag != null) return tag;
    }
    return null;
  }

  private static Object convertPrimitive(Object value, String kind) {
    if (kind.equals("STRING")) {
      return String.valueOf(value);
    }
    Number n = value instanceof Number ? (Number) value : null;
    if (n == null) {
      return null;
    }
    switch (kind) {
      case "BYTE":
        return n.byteValue();
      case "SHORT":
        return n.shortValue();
      case "INT":
        return n.intValue();
      case "LONG":
        return n.longValue();
      case "FLOAT":
        return n.floatValue();
      case "DOUBLE":
        return n.doubleValue();
      default:
        return value;
    }
  }

  // ------------------------------------------------------------------ entities / players

  static Object playerManager(Object server) {
    Object manager =
        Reflect.callQuiet(
            server, new String[] {"getPlayerManager", "getPlayerList", "getConfigurationManager"});
    if (manager == null) {
      manager = Reflect.field(server, "playerManager", "playerList", "configurationManager");
    }
    return manager;
  }

  static List<Object> players(Object server) {
    Object manager = playerManager(server);
    if (manager == null) {
      return Collections.emptyList();
    }
    Object list =
        Reflect.callQuiet(
            manager, new String[] {"getPlayerList", "getPlayers", "playerEntities", "players"});
    if (list == null) {
      list = Reflect.field(manager, "players", "playerEntities");
    }
    return Reflect.iterable(list);
  }

  static String playerName(Object player) {
    if (player == null) {
      return null;
    }
    Object name =
        Reflect.callQuiet(
            player,
            new String[] {"getName", "getEntityName", "getDisplayName", "getScoreboardName"});
    String text = Reflect.text(name);
    if (text != null && !text.isEmpty()) {
      return text;
    }
    Object profile = Reflect.callQuiet(player, new String[] {"getGameProfile", "getGameprofile"});
    if (profile == null) {
      profile = Reflect.field(player, "gameProfile");
    }
    if (profile != null) {
      Object profileName = Reflect.callQuiet(profile, new String[] {"getName", "name"});
      if (profileName instanceof String) {
        return (String) profileName;
      }
      if (profileName != null) {
        return String.valueOf(profileName);
      }
    }
    Object username = Reflect.field(player, "username", "name");
    return username == null ? null : String.valueOf(username);
  }

  static String uuidString(Object entity) {
    if (entity == null) {
      return null;
    }
    Object uuid =
        Reflect.callQuiet(
            entity,
            new String[] {
              "getUuidAsString", "getUUIDAsString", "getUuid", "getUUID", "getUniqueID"
            });
    if (uuid == null) {
      uuid = Reflect.field(entity, "uuid", "uniqueID");
    }
    return uuid == null ? null : String.valueOf(uuid);
  }

  static int entityId(Object entity) {
    if (entity == null) {
      return -1;
    }
    Object id = Reflect.callQuiet(entity, new String[] {"getId", "getEntityId", "getEntityID"});
    if (id == null) {
      id = Reflect.field(entity, "entityId", "id");
    }
    return Reflect.toInt(id, -1);
  }

  static Object playerByName(Object server, String name) {
    if (server == null || name == null) {
      return null;
    }
    Object manager = playerManager(server);
    if (manager != null) {
      Object p =
          Reflect.callQuiet(
              manager,
              new String[] {
                "getPlayer",
                "getPlayerByName",
                "getPlayerByUsername",
                "getPlayerForUsername",
                "func_152612_a"
              },
              name);
      if (p != null) {
        return p;
      }
    }
    for (Object player : players(server)) {
      if (name.equalsIgnoreCase(playerName(player)) || name.equalsIgnoreCase(uuidString(player))) {
        return player;
      }
    }
    Object direct =
        Reflect.callQuiet(
            server,
            new String[] {
              "getPlayer", "getPlayerByName", "getPlayerByUsername", "getPlayerForUsername"
            },
            name);
    return direct;
  }

  static List<Object> worldEntities(Object world) {
    if (world == null) {
      return Collections.emptyList();
    }
    Object value =
        Reflect.callQuiet(
            world,
            new String[] {"iterateEntities", "getAllEntities", "getEntities", "getLoadedEntities"});
    if (value == null) {
      value = Reflect.field(world, "loadedEntityList", "entities", "entityList");
    }
    List<Object> out = new ArrayList<>();
    for (Object e : Reflect.iterable(value)) {
      if (e != null) out.add(e);
    }
    // getEntities() in Mojmap 1.17-1.20 returns EntityGetter.View which has getAll().
    if (out.isEmpty() && value != null) {
      Object all = Reflect.callQuiet(value, new String[] {"getAll"});
      for (Object e : Reflect.iterable(all)) {
        if (e != null) out.add(e);
      }
    }
    return out;
  }

  static Object resolveEntity(Object server, String target) {
    if (server == null || target == null || target.isBlank()) {
      return null;
    }
    String trimmed = target.trim();
    Object online = playerByName(server, trimmed);
    if (online != null) {
      return online;
    }
    String wantedTag = null;
    String wantedType = null;
    if (trimmed.startsWith("@")) {
      String selector = trimmed;
      int eq = selector.indexOf("tag=");
      if (eq >= 0) {
        int end = selector.indexOf(',', eq);
        if (end < 0) end = selector.indexOf(']', eq);
        wantedTag = selector.substring(eq + 4, end < 0 ? selector.length() : end);
      }
      int typeEq = selector.indexOf("type=");
      if (typeEq >= 0) {
        int end = selector.indexOf(',', typeEq);
        if (end < 0) end = selector.indexOf(']', typeEq);
        wantedType = selector.substring(typeEq + 5, end < 0 ? selector.length() : end);
      }
    }
    UUID uuid = null;
    try {
      uuid = UUID.fromString(trimmed);
    } catch (IllegalArgumentException ignored) {
      // not a uuid
    }
    Integer numeric = null;
    try {
      numeric = Integer.parseInt(trimmed);
    } catch (NumberFormatException ignored) {
      // not a numeric id
    }
    for (Object world : worlds(server)) {
      for (Object entity : worldEntities(world)) {
        if (wantedTag != null && !entityTags(entity).contains(wantedTag)) continue;
        if (wantedType != null && !wantedType.equals(registryId("entity_type", entityType(entity))))
          continue;
        if (uuid != null && uuid.toString().equalsIgnoreCase(uuidString(entity))) return entity;
        if (numeric != null && entityId(entity) == numeric) return entity;
        if (trimmed.startsWith("@")) return entity;
        if (uuid == null && numeric == null && entityTags(entity).contains(trimmed)) return entity;
      }
    }
    return null;
  }

  static Object entityType(Object entity) {
    Object type = Reflect.callQuiet(entity, new String[] {"getType", "getEntityType"});
    if (type == null) {
      type = Reflect.field(entity, "type");
    }
    return type;
  }

  static List<String> entityTags(Object entity) {
    List<String> out = new ArrayList<>();
    Object tags =
        Reflect.callQuiet(entity, new String[] {"getCommandTags", "getTags", "getScoreboardTags"});
    if (tags == null) {
      tags = Reflect.field(entity, "tags");
    }
    for (Object tag : Reflect.iterable(tags)) {
      if (tag != null) out.add(String.valueOf(tag));
    }
    return out;
  }

  static Object entityWorld(Object entity) {
    Object world =
        Reflect.callQuiet(entity, new String[] {"getWorld", "getLevel", "world", "level"});
    if (world == null) {
      world = Reflect.field(entity, "world", "level");
    }
    return world;
  }

  static double entityX(Object entity) {
    return Reflect.toDouble(Reflect.callQuiet(entity, new String[] {"getX", "posX"}), 0);
  }

  static double entityY(Object entity) {
    return Reflect.toDouble(Reflect.callQuiet(entity, new String[] {"getY", "posY"}), 0);
  }

  static double entityZ(Object entity) {
    return Reflect.toDouble(Reflect.callQuiet(entity, new String[] {"getZ", "posZ"}), 0);
  }

  // ------------------------------------------------------------------ chunk / block state helpers

  static boolean chunkLoaded(Object world, int chunkX, int chunkZ) {
    if (world == null) {
      return false;
    }
    Object direct = Reflect.callQuiet(world, new String[] {"isChunkLoaded"}, chunkX, chunkZ);
    if (direct instanceof Boolean) {
      return (Boolean) direct;
    }
    Object chunkManager =
        Reflect.callQuiet(
            world, new String[] {"getChunkManager", "getChunkSource", "getChunkProvider"});
    if (chunkManager == null) {
      chunkManager = Reflect.field(world, "chunkManager", "chunkSource", "chunkProvider");
    }
    if (chunkManager != null) {
      for (String method :
          new String[] {"isChunkLoaded", "hasChunk", "chunkExists", "isChunkLoaded"}) {
        Object value = Reflect.callQuiet(chunkManager, new String[] {method}, chunkX, chunkZ);
        if (value instanceof Boolean) {
          return (Boolean) value;
        }
      }
      Object chunk =
          Reflect.callQuiet(
              chunkManager, new String[] {"getChunk", "getChunkNow"}, chunkX, chunkZ, false);
      if (chunk == null) {
        chunk =
            Reflect.callQuiet(
                chunkManager, new String[] {"getChunk", "getChunkNow"}, chunkX, chunkZ);
      }
      if (chunk != null) {
        Object empty = Reflect.callQuiet(chunk, new String[] {"isEmpty"});
        return empty == null || !Reflect.toBool(empty, false);
      }
    }
    return true;
  }

  static Object blockStateAt(Object world, Object pos) {
    if (world == null || pos == null) {
      return null;
    }
    return Reflect.callQuiet(world, new String[] {"getBlockState", "getBlock"}, pos);
  }

  static Map<String, String> blockProperties(Object state) {
    Map<String, String> out = new LinkedHashMap<>();
    if (state == null) {
      return out;
    }
    Object entries = Reflect.callQuiet(state, new String[] {"getEntries", "getValues"});
    if (entries instanceof Map<?, ?>) {
      for (Map.Entry<?, ?> e : ((Map<?, ?>) entries).entrySet()) {
        String name = propertyName(e.getKey());
        if (name != null && e.getValue() != null) {
          out.put(name, propertyValue(e.getValue()));
        }
      }
      return out;
    }
    Object props = Reflect.callQuiet(state, new String[] {"getProperties", "getPropertyKeys"});
    for (Object prop : Reflect.iterable(props)) {
      String name = propertyName(prop);
      Object value =
          Reflect.callQuiet(state, new String[] {"get", "getValue", "getProperty"}, prop);
      if (value == Reflect.MISSING) {
        value = Reflect.callQuiet(state, new String[] {"get"}, prop);
      }
      if (name != null && value != Reflect.MISSING && value != null) {
        out.put(name, propertyValue(value));
      }
    }
    return out;
  }

  static String propertyName(Object prop) {
    if (prop == null) return null;
    Object value = Reflect.callQuiet(prop, new String[] {"getName", "name", "getKey"});
    return value == null ? String.valueOf(prop) : String.valueOf(value);
  }

  static String propertyValue(Object value) {
    if (value == null) return null;
    Object name =
        Reflect.callQuiet(value, new String[] {"getName", "name", "getSerializedName", "getKey"});
    if (name instanceof String) return (String) name;
    return String.valueOf(value);
  }

  // ------------------------------------------------------------------ resource identifiers

  static String resourcePath(String packType, String id) {
    String path = id;
    if (path == null) return null;
    String base =
        packType == null || packType.isBlank() ? "data" : packType.toLowerCase(Locale.ROOT);
    if (base.equals("assets")
        || base.equals("client")
        || base.equals("client_resources")
        || base.equals("resource")
        || base.equals("resources")) {
      base = "assets";
    } else if (base.equals("data") || base.equals("server") || base.equals("server_data")) {
      base = "data";
    } else {
      base = "data";
    }
    if (path.startsWith(base + "/")) {
      path = path.substring(base.length() + 1);
    }
    int slash = path.indexOf('/');
    if (slash >= 0 && path.substring(0, slash).matches("[a-z0-9_.-]+")) {
      String namespace = path.substring(0, slash);
      String rest = path.substring(slash + 1);
      if (!rest.isEmpty() && (path.contains(":"))) {
        return id;
      }
      return namespace + ":" + rest;
    }
    return id.contains(":") ? id : "minecraft:" + id;
  }
}
