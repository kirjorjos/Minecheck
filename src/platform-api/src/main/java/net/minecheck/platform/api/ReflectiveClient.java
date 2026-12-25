package net.minecheck.platform.api;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Mapping-agnostic implementations for the extended {@link ClientPlatform} defaults. */
final class ReflectiveClient {

  private ReflectiveClient() {}

  // ------------------------------------------------------------------ chat / commands

  static CommandResult runCommandCaptured(Object platform, String command) {
    String cmd = command == null ? "" : command.startsWith("/") ? command.substring(1) : command;
    Object mc = McAccess.rawClient(platform);
    if (mc == null) {
      return new CommandResult(false, 0, "client unavailable", Collections.emptyList());
    }
    Object localPlayer = McAccess.clientPlayer(mc);
    String playerName = McAccess.playerName(localPlayer);
    Object server = integratedServer(mc);
    if (server != null) {
      if (!ReflectiveServer.hasDispatcher(server)) {
        // Before Brigadier (1.13) there is no dispatcher to capture feedback from, and the legacy
        // platform's runCommand has to run on the client thread: invoking the client platform's
        // runCommand from the integrated server thread schedules back onto the client thread,
        // which is waiting for this call, and deadlocks until the server-thread timeout.
        try {
          Object ran =
              platform == null
                  ? Reflect.MISSING
                  : Reflect.call(platform, new String[] {"runCommand"}, cmd);
          if (ran instanceof Number) {
            return new CommandResult(
                true, ((Number) ran).intValue(), null, Collections.emptyList());
          }
          if (ran == Reflect.MISSING) {
            sendChat(mc, "/" + cmd);
          }
          return new CommandResult(true, 0, null, Collections.emptyList());
        } catch (RuntimeException e) {
          return new CommandResult(false, 0, e.getMessage(), Collections.emptyList());
        }
      }
      Object result =
          ReflectiveServer.onServerThread(
              platform,
              server,
              () -> ReflectiveServer.runCommandCapturedServer(platform, server, cmd, playerName));
      if (result instanceof CommandResult) {
        return (CommandResult) result;
      }
      return new CommandResult(false, 0, "command dispatch failed", Collections.emptyList());
    }
    try {
      sendChat(mc, "/" + cmd);
      return new CommandResult(true, 0, null, Collections.emptyList());
    } catch (RuntimeException e) {
      return new CommandResult(false, 0, e.getMessage(), Collections.emptyList());
    }
  }

  private static Object integratedServer(Object mc) {
    Object server =
        Reflect.callQuiet(
            mc, new String[] {"getSingleplayerServer", "getServer", "getIntegratedServer"});
    if (server == null) {
      server = Reflect.field(mc, "server", "integratedServer");
    }
    return server;
  }

  static List<CommandLine> getChat(Object platform, int maxLines) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return Collections.emptyList();
    Object hud = McAccess.inGameHud(mc);
    if (hud == null) return Collections.emptyList();
    Object chatHud = Reflect.callQuiet(hud, new String[] {"getChatHud", "getChatGUI", "getChat"});
    if (chatHud == null) chatHud = Reflect.field(hud, "chatHud", "persistantChatGUI", "chatGUI");
    List<String> lines = new ArrayList<>();
    if (chatHud != null) {
      Object messages =
          Reflect.field(
              chatHud, "messages", "allMessages", "chatLines", "drawnChatLines", "trimmedMessages");
      if (messages == null) {
        messages =
            Reflect.callQuiet(
                chatHud, new String[] {"getMessages", "getChatLines", "getVisibleMessages"});
      }
      for (Object entry : Reflect.iterable(messages)) {
        Object content = entry;
        if (entry != null && !(entry instanceof String)) {
          Object c =
              Reflect.field(entry, "content", "chatComponent", "message", "text", "component");
          if (c == null) {
            c =
                Reflect.callQuiet(
                    entry, new String[] {"content", "getContent", "getMessage", "getText"});
          }
          if (c != null) {
            content = c;
          }
        }
        String text = Reflect.text(content);
        if (text == null) {
          // Newer versions may store MessageSignature/PlayerChatMessage entries; try formatted
          // lines.
          Object formatted =
              Reflect.callQuiet(entry, new String[] {"getContent", "getText", "getMessage"});
          text = Reflect.text(formatted);
        }
        if (text != null) {
          for (String part : text.split("\\R")) {
            if (!part.isEmpty()) {
              lines.add(part);
            }
          }
        }
      }
      if (lines.isEmpty()) {
        for (String name :
            new String[] {"getMessageHistory", "getSentMessages", "getRecentMessages"}) {
          Object value = Reflect.callQuiet(chatHud, new String[] {name});
          if (value != null) {
            for (String line : Reflect.stringSet(value)) {
              if (!line.isEmpty()) lines.add(line);
            }
            if (!lines.isEmpty()) break;
          }
        }
      }
    }
    int from = maxLines > 0 ? Math.max(0, lines.size() - maxLines) : 0;
    List<CommandLine> out = new ArrayList<>();
    for (String line : lines.subList(from, lines.size())) {
      out.add(new CommandLine(line, "chat"));
    }
    return out;
  }

  static boolean sendChatMessage(Object platform, String text) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null || text == null) return false;
    try {
      sendChat(mc, text);
      return true;
    } catch (RuntimeException e) {
      return false;
    }
  }

  private static void sendChat(Object mc, String text) {
    Object handler = McAccess.networkHandler(mc);
    boolean slash = text.startsWith("/");
    String payload = slash ? text.substring(1) : text;
    if (handler != null) {
      Object result =
          slash
              ? Reflect.call(
                  handler,
                  new String[] {"sendChatCommand", "sendCommand", "sendChatCommandPacket"},
                  payload)
              : Reflect.call(
                  handler,
                  new String[] {"sendChatMessage", "sendChat", "sendChatMessagePacket"},
                  payload);
      if (result != Reflect.MISSING) {
        return;
      }
    }
    Object player = McAccess.clientPlayer(mc);
    if (player != null) {
      Object result =
          slash
              ? Reflect.call(
                  player, new String[] {"sendChatMessage", "chat", "sendChatMessageToServer"}, text)
              : Reflect.call(player, new String[] {"sendChatMessage", "chat"}, text);
      if (result != Reflect.MISSING) {
        return;
      }
    }
    throw new IllegalStateException("no client network handler");
  }

  static void clearChat(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return;
    Object hud = McAccess.inGameHud(mc);
    if (hud == null) return;
    Object chatHud = Reflect.callOpt(hud, new String[] {"getChatHud", "getChatGUI", "getChat"});
    if (chatHud == null) return;
    Object result = Reflect.callOpt(chatHud, new String[] {"clear"}, false);
    if (result == Reflect.MISSING) {
      Reflect.callOpt(chatHud, new String[] {"clear"}, true);
    }
    if (result == Reflect.MISSING) {
      Reflect.callQuiet(chatHud, new String[] {"clearChatMessages", "clearMessages"});
    }
  }

  // ------------------------------------------------------------------ inventory / equipment /
  // state

  private static Object playerInventory(Object player) {
    if (player == null) return null;
    Object inv = Reflect.callQuiet(player, new String[] {"getInventory", "getInventoryPlayer"});
    if (inv == null) inv = Reflect.field(player, "inventory", "inventoryPlayer");
    return inv;
  }

  private static Object stackAt(Object inventory, int index) {
    if (inventory == null) return null;
    Object stack =
        Reflect.callQuiet(
            inventory,
            new String[] {"getStack", "getItem", "getStackInSlot", "getInventoryStack"},
            index);
    if (stack == null) {
      Object array = Reflect.field(inventory, "mainInventory", "items", "armorInventory");
      if (array != null
          && array.getClass().isArray()
          && index < java.lang.reflect.Array.getLength(array)) {
        stack = java.lang.reflect.Array.get(array, index);
      }
    }
    return stack;
  }

  private static int inventorySize(Object inventory, Object player) {
    if (inventory == null) return 0;
    Object size =
        Reflect.callQuiet(
            inventory, new String[] {"size", "getSizeInventory", "getSlotCount", "getSize"});
    if (size instanceof Number) {
      int n = ((Number) size).intValue();
      return n > 0 ? n : 41;
    }
    Object slots = Reflect.field(inventory, "mainInventory", "items");
    if (slots != null && slots.getClass().isArray()) {
      return java.lang.reflect.Array.getLength(slots) + 5;
    }
    return 41;
  }

  static List<SlotInfo> inventory(Object platform) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    if (player == null) return Collections.emptyList();
    Object inv = playerInventory(player);
    if (inv == null) return Collections.emptyList();
    int size = Math.min(41, inventorySize(inv, player));
    List<SlotInfo> out = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      out.add(McAccess.stackInfo(stackAt(inv, i)));
    }
    if (out.size() < 41) {
      // Older versions keep offhand/armor outside the main array; fill remaining portable slots.
      Object playerArmor = Reflect.field(player, "inventory");
      for (int i = out.size(); i < 41; i++) {
        Object stack = null;
        if (i == 40) {
          stack =
              Reflect.callQuiet(
                  player, new String[] {"getOffHandStack", "getHeldItemOffhand", "getOffhandItem"});
          if (stack == null) stack = Reflect.field(player, "inventoryOffHand");
        } else if (i >= 36 && i <= 39) {
          int armorIndex = 39 - i;
          Object armor =
              playerArmor == null ? null : Reflect.field(playerArmor, "armorInventory", "armor");
          if (armor != null && armor.getClass().isArray()) {
            int len = java.lang.reflect.Array.getLength(armor);
            if (armorIndex < len) stack = java.lang.reflect.Array.get(armor, armorIndex);
          }
        }
        out.add(McAccess.stackInfo(stack));
      }
    }
    return out;
  }

  static SlotInfo inventorySlot(Object platform, int index) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    Object inv = playerInventory(player);
    if (inv == null || index < 0 || index >= 41) {
      return new SlotInfo(true, null, 0, null);
    }
    Object stack = stackAt(inv, index);
    if (stack == null && index == 40) {
      stack =
          Reflect.callQuiet(
              player, new String[] {"getOffHandStack", "getHeldItemOffhand", "getOffhandItem"});
    }
    return McAccess.stackInfo(stack);
  }

  static int selectedSlot(Object player) {
    Object inv = playerInventory(player);
    Object value =
        Reflect.callQuiet(player, new String[] {"getSelectedSlot", "getInventorySelectedSlot"});
    if (value == null && inv != null) {
      value = Reflect.callQuiet(inv, new String[] {"getSelectedSlot", "getCurrentItemIndex"});
    }
    if (value == null) {
      value =
          Reflect.field(
              inv == null ? player : inv,
              "selectedSlot",
              "selected",
              "currentItem",
              "currentItemIndex");
    }
    return Reflect.toInt(value, 0);
  }

  static InventorySnapshot inventorySnapshot(Object platform) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    if (player == null) {
      return new InventorySnapshot(Collections.emptyList(), 0);
    }
    return new InventorySnapshot(inventory(platform), selectedSlot(player));
  }

  static boolean setInventorySlot(Object platform, int index, SlotInfo info) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    if (player == null) return false;
    Object inv = playerInventory(player);
    if (inv == null || index < 0 || index >= 41) return false;
    Object stack = McAccess.stackFromInfo(info);
    Object result =
        Reflect.callOpt(
            inv, new String[] {"setStack", "setItem", "setInventorySlotContents"}, index, stack);
    if (result == Reflect.MISSING) {
      Object array = Reflect.field(inv, "mainInventory", "items");
      if (array != null
          && array.getClass().isArray()
          && index < java.lang.reflect.Array.getLength(array)) {
        if (stack != null && array.getClass().getComponentType().isInstance(stack)) {
          java.lang.reflect.Array.set(array, index, stack);
          result = null;
        }
      }
    }
    if (result == Reflect.MISSING) {
      // Try direct field update on a PlayerInventory backing list.
      Object list = Reflect.field(inv, "main", "items");
      if (list instanceof List<?>) {
        try {
          @SuppressWarnings("unchecked")
          List<Object> mutable = (List<Object>) list;
          if (index >= 0 && index < mutable.size()) {
            mutable.set(index, stack);
            result = null;
          }
        } catch (RuntimeException ignored) {
          // continue
        }
      }
    }
    Reflect.callOpt(player, new String[] {"currentScreenHandler", "playerScreenHandler"});
    Object handler =
        Reflect.field(player, "currentScreenHandler", "containerMenu", "openContainer");
    if (handler != null) {
      Reflect.callOpt(
          handler, new String[] {"sendContentUpdates", "updateSlotStacks", "detectAndSendChanges"});
    }
    return result != Reflect.MISSING;
  }

  static SlotInfo heldItem(Object platform) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    if (player == null) return new SlotInfo(true, null, 0, null);
    Object stack =
        Reflect.callQuiet(
            player, new String[] {"getMainHandStack", "getMainHandItem", "getHeldItem"});
    if (stack == null)
      stack =
          Reflect.callQuiet(
              player, new String[] {"getMainHandStack", "getMainHandItem", "getHeldItem"});
    if (stack == null) {
      Object inv = playerInventory(player);
      if (inv != null) {
        stack = Reflect.callQuiet(inv, new String[] {"getMainHandStack", "getCurrentItem"});
        if (stack == null) stack = stackAt(inv, selectedSlot(player));
      }
    }
    return McAccess.stackInfo(stack);
  }

  static boolean setSelectedSlot(Object platform, int index) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    if (player == null || index < 0 || index > 8) return false;
    Object inv = playerInventory(player);
    boolean ok = false;
    if (inv != null) {
      Object result =
          Reflect.callOpt(
              inv, new String[] {"setSelectedSlot", "setSelected", "setCurrentItem"}, index);
      if (result != Reflect.MISSING) ok = true;
      ok |=
          Reflect.setField(
              inv,
              new String[] {"selectedSlot", "selected", "currentItem", "currentItemIndex"},
              index);
    }
    Object result = Reflect.callOpt(player, new String[] {"setSelectedSlot"}, index);
    if (result != Reflect.MISSING) ok = true;
    return ok;
  }

  private static Object equipmentSlotEnum(String name) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.entity.EquipmentSlot", "net.minecraft.world.entity.EquipmentSlot");
    if (cls == null) return null;
    String[] fields;
    switch (name) {
      case "mainhand":
        fields = new String[] {"MAINHAND", "MAIN_HAND"};
        break;
      case "offhand":
        fields = new String[] {"OFFHAND", "OFF_HAND"};
        break;
      case "head":
        fields = new String[] {"HEAD", "HELMET"};
        break;
      case "chest":
        fields = new String[] {"CHEST", "CHESTPLATE"};
        break;
      case "legs":
        fields = new String[] {"LEGS", "LEGGINGS"};
        break;
      case "feet":
        fields = new String[] {"FEET", "BOOTS"};
        break;
      case "body":
        fields = new String[] {"BODY"};
        break;
      default:
        return null;
    }
    Object value = Reflect.field(cls, fields);
    if (value != null) return value;
    try {
      return Reflect.callStaticQuiet(
          cls, new String[] {"valueOf"}, fields[0].toUpperCase(Locale.ROOT));
    } catch (Throwable ignored) {
      return null;
    }
  }

  private static Object equippedStack(Object player, String name) {
    switch (name) {
      case "mainhand":
        {
          Object value =
              Reflect.callQuiet(
                  player,
                  new String[] {"getMainHandStack", "getMainHandItem", "getHeldItemMainhand"});
          if (value != null) return value;
          break;
        }
      case "offhand":
        {
          Object value =
              Reflect.callQuiet(
                  player, new String[] {"getOffHandStack", "getOffhandItem", "getHeldItemOffhand"});
          if (value != null) return value;
          break;
        }
      default:
        break;
    }
    Object slot = equipmentSlotEnum(name);
    if (slot != null) {
      Object value =
          Reflect.callQuiet(player, new String[] {"getEquippedStack", "getItemBySlot"}, slot);
      if (value != null) return value;
    }
    // Legacy equipment slots: 0 mainhand, 1 feet, 2 legs, 3 chest, 4 head, 5 offhand.
    int legacy = -1;
    switch (name) {
      case "mainhand":
        legacy = 0;
        break;
      case "feet":
        legacy = 1;
        break;
      case "legs":
        legacy = 2;
        break;
      case "chest":
        legacy = 3;
        break;
      case "head":
        legacy = 4;
        break;
      default:
        break;
    }
    if (legacy >= 0) {
      Object value = Reflect.callQuiet(player, new String[] {"getEquipmentInSlot"}, legacy);
      if (value != null) return value;
    }
    Object inv = playerInventory(player);
    Object armor = inv == null ? null : Reflect.field(inv, "armorInventory", "armor");
    if (armor != null && armor.getClass().isArray()) {
      int idx = -1;
      switch (name) {
        case "feet":
          idx = 0;
          break;
        case "legs":
          idx = 1;
          break;
        case "chest":
          idx = 2;
          break;
        case "head":
          idx = 3;
          break;
        default:
          break;
      }
      if (idx >= 0 && idx < java.lang.reflect.Array.getLength(armor)) {
        return java.lang.reflect.Array.get(armor, idx);
      }
    }
    return null;
  }

  static Map<String, SlotInfo> equipment(Object platform, boolean armorOnly) {
    Map<String, SlotInfo> out = new LinkedHashMap<>();
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    if (player == null) return out;
    if (!armorOnly) {
      out.put("mainhand", McAccess.stackInfo(equippedStack(player, "mainhand")));
      out.put("offhand", McAccess.stackInfo(equippedStack(player, "offhand")));
    }
    out.put("head", McAccess.stackInfo(equippedStack(player, "head")));
    out.put("chest", McAccess.stackInfo(equippedStack(player, "chest")));
    out.put("legs", McAccess.stackInfo(equippedStack(player, "legs")));
    out.put("feet", McAccess.stackInfo(equippedStack(player, "feet")));
    Object body = equippedStack(player, "body");
    if (body != null || !armorOnly) {
      out.put("body", McAccess.stackInfo(body));
    }
    return out;
  }

  static Map<String, Object> playerState(Object platform) {
    Object mc = McAccess.rawClient(platform);
    Object p = mc == null ? null : McAccess.clientPlayer(mc);
    if (p == null) return Collections.emptyMap();
    return playerStateOf(mc, p);
  }

  static Map<String, Object> playerStateOf(Object mc, Object p) {
    if (p == null) return Collections.emptyMap();
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("name", McAccess.playerName(p));
    out.put("uuid", McAccess.uuidString(p));
    double x = McAccess.entityX(p), y = McAccess.entityY(p), z = McAccess.entityZ(p);
    out.put("x", x);
    out.put("y", y);
    out.put("z", z);
    out.put("pos", mapPos(x, y, z));
    Object world = McAccess.entityWorld(p);
    out.put("dimension", McAccess.worldId(world));
    putNumber(out, "health", Reflect.callQuiet(p, new String[] {"getHealth", "getHealthPoints"}));
    putNumber(
        out,
        "maxHealth",
        Reflect.callQuiet(p, new String[] {"getMaxHealth", "getMaxHealthPoints"}));
    Object alive = Reflect.callQuiet(p, new String[] {"isAlive", "isEntityAlive"});
    out.put("alive", Reflect.toBool(alive, true));
    Object hunger =
        Reflect.callQuiet(p, new String[] {"getHungerManager", "getFoodStats", "getFoodData"});
    if (hunger == null) hunger = Reflect.field(p, "hungerManager", "foodStats", "foodData");
    if (hunger != null) {
      putNumber(out, "food", Reflect.callQuiet(hunger, new String[] {"getFoodLevel"}));
      putNumber(out, "saturation", Reflect.callQuiet(hunger, new String[] {"getSaturationLevel"}));
    } else {
      putNumber(out, "food", Reflect.callQuiet(p, new String[] {"getFoodLevel"}));
      putNumber(out, "saturation", Reflect.callQuiet(p, new String[] {"getSaturationLevel"}));
    }
    putNumber(
        out,
        "xp",
        Reflect.callQuiet(p, new String[] {"getTotalExperience"}),
        Reflect.field(p, "totalExperience"));
    putNumber(
        out,
        "level",
        Reflect.callQuiet(p, new String[] {"getExperienceLevel"}),
        Reflect.field(p, "experienceLevel"));
    putNumber(
        out,
        "xpProgress",
        Reflect.callQuiet(p, new String[] {"getExperienceProgress"}),
        Reflect.field(p, "experienceProgress"));
    String gameMode = null;
    Object im = mc == null ? null : Reflect.field(mc, "interactionManager", "gameMode");
    if (im == null) {
      im = Reflect.callQuiet(p, new String[] {"getInteractionManager"});
      if (im == null) im = Reflect.field(p, "interactionManager", "gameMode");
    }
    if (im != null) {
      Object gm = Reflect.callQuiet(im, new String[] {"getCurrentGameMode", "getGameMode"});
      if (gm == null) gm = Reflect.field(im, "currentGameMode", "gameMode");
      if (gm != null) {
        Object name = Reflect.callQuiet(gm, new String[] {"getName", "name"});
        gameMode =
            name == null ? String.valueOf(gm).toLowerCase(Locale.ROOT) : String.valueOf(name);
      }
    }
    if (gameMode == null) {
      Object gm = Reflect.callQuiet(p, new String[] {"getGameMode"});
      if (gm != null) gameMode = String.valueOf(gm).toLowerCase(Locale.ROOT);
    }
    out.put("gameMode", gameMode == null ? "unknown" : gameMode);
    out.put("selectedSlot", selectedSlot(p));
    Object permission = Reflect.callQuiet(p, new String[] {"getPermissionLevel"});
    if (permission == null) permission = Reflect.field(p, "permissionLevel");
    int perm = Reflect.toInt(permission, 0);
    out.put("permissionLevel", perm);
    out.put("op", perm > 0);
    out.put("creative", Reflect.toBool(Reflect.callQuiet(p, new String[] {"isCreative"}), false));
    out.put("spectator", Reflect.toBool(Reflect.callQuiet(p, new String[] {"isSpectator"}), false));
    out.put(
        "sneaking",
        Reflect.toBool(Reflect.callQuiet(p, new String[] {"isSneaking", "isSneaking"}), false));
    out.put("sprinting", Reflect.toBool(Reflect.callQuiet(p, new String[] {"isSprinting"}), false));
    out.put(
        "onGround",
        Reflect.toBool(Reflect.callQuiet(p, new String[] {"isOnGround", "onGround"}), false));
    out.put("effects", effectsOf(p));
    out.put("attributes", attributesOf(p));
    Object abilities = Reflect.callQuiet(p, new String[] {"getAbilities"});
    if (abilities == null) abilities = Reflect.field(p, "abilities", "capabilities");
    if (abilities != null) {
      Map<String, Object> ab = new LinkedHashMap<>();
      Boolean flying =
          compactBool(Reflect.callQuiet(abilities, new String[] {"isFlying", "flying"}));
      if (flying == null) flying = compactBool(Reflect.field(abilities, "flying"));
      ab.put("flying", flying != null && flying);
      Boolean allowFlying =
          compactBool(Reflect.callQuiet(abilities, new String[] {"isAllowedToFly", "allowFlying"}));
      if (allowFlying == null)
        allowFlying = compactBool(Reflect.field(abilities, "allowFlying", "mayfly"));
      ab.put("allowFlying", allowFlying != null && allowFlying);
      ab.put(
          "invulnerable",
          compactBool(Reflect.field(abilities, "invulnerable")) != null
              && compactBool(Reflect.field(abilities, "invulnerable")));
      out.put("abilities", ab);
    }
    return out;
  }

  private static Map<String, Object> mapPos(double x, double y, double z) {
    Map<String, Object> pos = new LinkedHashMap<>();
    pos.put("x", x);
    pos.put("y", y);
    pos.put("z", z);
    return pos;
  }

  private static void putNumber(Map<String, Object> out, String key, Object value) {
    putNumber(out, key, value, null);
  }

  private static void putNumber(Map<String, Object> out, String key, Object first, Object second) {
    Object value = first == Reflect.MISSING || first == null ? second : first;
    if (value instanceof Number) {
      out.put(
          key,
          ((Number) value).doubleValue() == ((Number) value).longValue()
                  && !(value instanceof Float)
                  && !(value instanceof Double)
              ? (Object) ((Number) value).longValue()
              : ((Number) value).doubleValue());
    } else if (value != null) {
      out.put(key, value);
    }
  }

  private static Boolean compactBool(Object value) {
    if (value == null || value == Reflect.MISSING) return null;
    if (value instanceof Boolean) return (Boolean) value;
    return Boolean.parseBoolean(String.valueOf(value));
  }

  static List<Map<String, Object>> effectsOf(Object entity) {
    List<Map<String, Object>> out = new ArrayList<>();
    Object effects =
        Reflect.callQuiet(
            entity,
            new String[] {"getStatusEffects", "getActivePotionEffects", "getActiveEffects"});
    if (effects == null) effects = Reflect.field(entity, "effects", "potionEffects");
    for (Object effect : Reflect.iterable(effects)) {
      if (effect == null) continue;
      Map<String, Object> e = new LinkedHashMap<>();
      Object type =
          Reflect.callOpt(
              effect, new String[] {"getEffectType", "getPotion", "getStatusEffect", "getEffect"});
      if (type == Reflect.MISSING) type = effect;
      String id = McAccess.registryId("status_effect", Reflect.unwrapOptional(type));
      if (id == null) {
        Object idObj = Reflect.callQuiet(type, new String[] {"getIdAsString", "getRegistryEntry"});
        if (idObj != null) id = String.valueOf(Reflect.unwrapOptional(idObj));
      }
      e.put("id", id);
      e.put(
          "amplifier",
          Reflect.toInt(
              Reflect.callQuiet(effect, new String[] {"getAmplifier", "getAmplifier"}), 0));
      e.put("duration", Reflect.toInt(Reflect.callQuiet(effect, new String[] {"getDuration"}), 0));
      e.put(
          "ambient", Reflect.toBool(Reflect.callQuiet(effect, new String[] {"isAmbient"}), false));
      e.put(
          "particles",
          Reflect.toBool(
              Reflect.callQuiet(
                  effect,
                  new String[] {"shouldShowParticles", "isShowParticles", "doesShowParticles"}),
              true));
      out.add(e);
    }
    return out;
  }

  static Map<String, Object> attributesOf(Object living) {
    Map<String, Object> out = new LinkedHashMap<>();
    Object attributes =
        Reflect.callQuiet(living, new String[] {"getAttributes", "getAttributeMap"});
    if (attributes == null) attributes = Reflect.field(living, "attributes");
    if (attributes == null) return out;
    Object tracked =
        Reflect.callQuiet(attributes, new String[] {"getTracked", "getAll", "getAllAttributes"});
    if (tracked == null)
      tracked = Reflect.field(attributes, "attributeMap", "attributes", "tracked");
    for (Object instance : Reflect.iterable(tracked)) {
      if (instance == null) continue;
      Object attribute =
          Reflect.callQuiet(instance, new String[] {"getAttribute", "getAttributeInstance"});
      if (attribute == null) attribute = instance;
      Object value = Reflect.callQuiet(instance, new String[] {"getValue", "getBaseValue"});
      String id = McAccess.registryId("attribute", attribute);
      if (id != null && value instanceof Number) {
        out.put(id, ((Number) value).doubleValue());
      }
    }
    return out;
  }

  static boolean respawn(Object platform) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    if (player == null) return false;
    Object result =
        Reflect.callOpt(player, new String[] {"requestRespawn", "respawn", "respawnPlayer"});
    if (result == Reflect.MISSING) {
      Reflect.setField(player, new String[] {"dead"}, true);
      return true;
    }
    return true;
  }

  // ------------------------------------------------------------------ block state / environment

  static BlockStateInfo blockState(Object platform, BlockPosition pos, String dimension) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return null;
    Object world = McAccess.clientWorldForDimension(mc, dimension);
    if (world == null) return null;
    Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
    if (!McAccess.chunkLoaded(world, pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    return ReflectiveServer.blockState(world, blockPos);
  }

  static String biome(Object platform, BlockPosition pos, String dimension) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return null;
    Object world = McAccess.clientWorldForDimension(mc, dimension);
    if (world == null) return null;
    Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
    if (!McAccess.chunkLoaded(world, pos.x() >> 4, pos.z() >> 4)) return null;
    return ReflectiveServer.biomeAt(world, blockPos);
  }

  static List<String> dimensions(Object platform) {
    List<String> out = new ArrayList<>();
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return out;
    Object world = McAccess.clientWorld(mc);
    if (world != null) {
      String id = McAccess.worldId(world);
      if (id != null) out.add(id);
    }
    for (String id : McAccess.registryIds("dimension")) {
      if (!out.contains(id)) out.add(id);
    }
    return out;
  }

  // ------------------------------------------------------------------ interaction

  private static Object direction(String face) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.math.Direction",
            "net.minecraft.core.Direction",
            "net.minecraft.util.EnumFacing");
    if (cls == null) return null;
    String name = face == null ? "north" : face.toLowerCase(Locale.ROOT);
    if (name.equals("up")) name = "up";
    if (name.equals("down")) name = "down";
    Object byName =
        Reflect.callStaticQuiet(cls, new String[] {"byName", "fromName", "byName"}, name);
    if (byName != null) return byName;
    Object byString =
        Reflect.callStaticQuiet(cls, new String[] {"valueOf"}, name.toUpperCase(Locale.ROOT));
    if (byString != null) return byString;
    Object field = Reflect.field(cls, name.toUpperCase(Locale.ROOT));
    if (field != null) return field;
    // legacy axis/direction names
    for (String candidate : new String[] {"NORTH", "SOUTH", "EAST", "WEST", "UP", "DOWN"}) {
      Object value = Reflect.field(cls, candidate);
      if (value != null) return value;
    }
    return null;
  }

  private static Object hand(String name) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.Hand",
            "net.minecraft.world.InteractionHand",
            "net.minecraft.util.EnumHand");
    if (cls == null) return null;
    boolean off =
        "off".equalsIgnoreCase(name)
            || "offhand".equalsIgnoreCase(name)
            || "OFF_HAND".equalsIgnoreCase(name);
    Object value =
        Reflect.field(
            cls,
            off ? new String[] {"OFF_HAND", "OFFHAND"} : new String[] {"MAIN_HAND", "MAINHAND"});
    return value;
  }

  private static Object vec3(double x, double y, double z) {
    return Reflect.construct(
        new String[] {"net.minecraft.util.math.Vec3d", "net.minecraft.world.phys.Vec3"}, x, y, z);
  }

  private static Object hitResult(Object blockPos, Object direction) {
    Object dirVec = Reflect.callQuiet(direction, new String[] {"getOffsetX", "getStepX"});
    double dx =
        Reflect.toDouble(Reflect.callQuiet(direction, new String[] {"getOffsetX", "getStepX"}), 0);
    double dy =
        Reflect.toDouble(Reflect.callQuiet(direction, new String[] {"getOffsetY", "getStepY"}), 0);
    double dz =
        Reflect.toDouble(Reflect.callQuiet(direction, new String[] {"getOffsetZ", "getStepZ"}), 0);
    double x = McAccess.posX(blockPos) + 0.5 + dx * 0.5;
    double y = McAccess.posY(blockPos) + 0.5 + dy * 0.5;
    double z = McAccess.posZ(blockPos) + 0.5 + dz * 0.5;
    Object vec = vec3(x, y, z);
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.hit.BlockHitResult", "net.minecraft.world.phys.BlockHitResult");
    if (cls == null) return null;
    Object hit = Reflect.construct(cls, vec, direction, blockPos, false);
    if (hit == null) hit = Reflect.construct(cls, vec, direction, blockPos);
    if (hit == null) hit = Reflect.construct(cls, x, y, z, false, direction, blockPos);
    if (hit == null) hit = Reflect.construct(cls, vec, direction, blockPos, false);
    return hit;
  }

  private static boolean accepted(Object result) {
    if (result == null || result == Reflect.MISSING) return false;
    if (result instanceof Boolean) return (Boolean) result;
    Object accepted =
        Reflect.callQuiet(
            result, new String[] {"isAccepted", "consumesAction", "shouldSwingHand", "isSuccess"});
    if (accepted instanceof Boolean) return (Boolean) accepted;
    String text = String.valueOf(result).toUpperCase(Locale.ROOT);
    if (text.contains("FAIL") || text.equals("FALSE")) return false;
    return true;
  }

  static boolean useOnBlock(
      Object platform,
      BlockPosition pos,
      String face,
      String handName,
      boolean sneaking,
      int slot) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object player = McAccess.clientPlayer(mc);
    Object world = McAccess.clientWorld(mc);
    Object im = McAccess.interactionManager(mc);
    if (player == null || im == null) return false;
    int previousSlot = selectedSlot(player);
    boolean previousSneak =
        Reflect.toBool(Reflect.callQuiet(player, new String[] {"isSneaking"}), false);
    if (slot >= 0 && slot <= 8) setSelectedSlot(platform, slot);
    Reflect.callQuiet(player, new String[] {"setSneaking"}, sneaking);
    try {
      Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
      Object dir = direction(face);
      Object hit = hitResult(blockPos, dir);
      Object h = hand(handName);
      Object result =
          Reflect.callOpt(im, new String[] {"interactBlock", "useOn", "useItemOn"}, player, h, hit);
      if (result == Reflect.MISSING || result == null) {
        result =
            Reflect.callQuiet(
                im, new String[] {"interactBlock", "useOn", "useItemOn"}, player, world, h, hit);
      }
      return accepted(result);
    } finally {
      Reflect.callQuiet(player, new String[] {"setSneaking"}, previousSneak);
      if (slot >= 0 && slot <= 8) setSelectedSlot(platform, previousSlot);
    }
  }

  static boolean useItem(Object platform, String handName, boolean sneaking, int slot) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object player = McAccess.clientPlayer(mc);
    Object world = McAccess.clientWorld(mc);
    Object im = McAccess.interactionManager(mc);
    if (player == null || im == null) return false;
    int previousSlot = selectedSlot(player);
    boolean previousSneak =
        Reflect.toBool(Reflect.callQuiet(player, new String[] {"isSneaking"}), false);
    if (slot >= 0 && slot <= 8) setSelectedSlot(platform, slot);
    Reflect.callOpt(player, new String[] {"setSneaking"}, sneaking);
    try {
      Object h = hand(handName);
      Object result = Reflect.callOpt(im, new String[] {"interactItem", "useItem"}, player, h);
      if (result == Reflect.MISSING || result == null) {
        result = Reflect.callQuiet(im, new String[] {"interactItem", "useItem"}, player, world, h);
      }
      return accepted(result);
    } finally {
      Reflect.callQuiet(player, new String[] {"setSneaking"}, previousSneak);
      if (slot >= 0 && slot <= 8) setSelectedSlot(platform, previousSlot);
    }
  }

  static boolean attackBlock(
      Object platform,
      BlockPosition pos,
      String face,
      String handName,
      boolean sneaking,
      int slot) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object player = McAccess.clientPlayer(mc);
    Object im = McAccess.interactionManager(mc);
    if (player == null || im == null) return false;
    int previousSlot = selectedSlot(player);
    boolean previousSneak =
        Reflect.toBool(Reflect.callQuiet(player, new String[] {"isSneaking"}), false);
    if (slot >= 0 && slot <= 8) setSelectedSlot(platform, slot);
    Reflect.callQuiet(player, new String[] {"setSneaking"}, sneaking);
    try {
      Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
      Object dir = direction(face);
      Object result =
          Reflect.callQuiet(im, new String[] {"attackBlock", "startDestroyBlock"}, blockPos, dir);
      return accepted(result) || result instanceof Boolean && (Boolean) result;
    } finally {
      Reflect.callQuiet(player, new String[] {"setSneaking"}, previousSneak);
      if (slot >= 0 && slot <= 8) setSelectedSlot(platform, previousSlot);
    }
  }

  static boolean breakBlock(Object platform, BlockPosition pos, boolean instant, int ticks) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object player = McAccess.clientPlayer(mc);
    Object world = McAccess.clientWorld(mc);
    Object im = McAccess.interactionManager(mc);
    if (player == null || world == null || im == null) return false;
    Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
    if (instant || ticks <= 0) {
      Reflect.callQuiet(im, new String[] {"cancelBlockBreaking", "stopDestroyBlock"});
      Object result =
          Reflect.callQuiet(im, new String[] {"breakBlock", "continueDestroyBlock"}, blockPos);
      return result instanceof Boolean ? (Boolean) result : accepted(result);
    }
    Object dir = direction("down");
    Reflect.callQuiet(im, new String[] {"attackBlock", "startDestroyBlock"}, blockPos, dir);
    for (int i = 0; i < ticks; i++) {
      Reflect.callQuiet(
          im, new String[] {"updateBlockBreakingProgress", "continueDestroyBlock"}, blockPos, dir);
    }
    Object state = McAccess.blockStateAt(world, blockPos);
    boolean air =
        state != null && Reflect.toBool(Reflect.callQuiet(state, new String[] {"isAir"}), false);
    Reflect.callQuiet(im, new String[] {"cancelBlockBreaking", "stopDestroyBlock"});
    return air;
  }

  private static Object currentHandler(Object mc) {
    Object player = McAccess.clientPlayer(mc);
    Object screen = McAccess.currentScreen(mc);
    if (screen != null) {
      Object handler = Reflect.callQuiet(screen, new String[] {"getScreenHandler", "getMenu"});
      if (handler == null)
        handler = Reflect.field(screen, "handler", "menu", "container", "inventorySlots");
      if (handler != null) return handler;
    }
    if (player != null) {
      Object handler =
          Reflect.callQuiet(player, new String[] {"getCurrentScreenHandler", "getContainer"});
      if (handler == null)
        handler =
            Reflect.field(
                player,
                "currentScreenHandler",
                "containerMenu",
                "openContainer",
                "inventoryContainer");
      return handler;
    }
    return null;
  }

  private static Object slotActionType(String action) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.screen.slot.SlotActionType",
            "net.minecraft.world.inventory.ContainerInput",
            "net.minecraft.world.inventory.ClickType");
    if (cls == null) return null;
    String field;
    switch (action.toLowerCase(Locale.ROOT)) {
      case "quick_move":
      case "shift":
      case "shift_click":
      case "quickmove":
        field = "QUICK_MOVE";
        break;
      case "swap":
      case "hotbar":
        field = "SWAP";
        break;
      case "clone":
        field = "CLONE";
        break;
      case "throw":
      case "drop":
        field = "THROW";
        break;
      case "quick_craft":
      case "drag":
      case "split":
        field = "QUICK_CRAFT";
        break;
      case "pickup_all":
      case "double":
      case "double_click":
        field = "PICKUP_ALL";
        break;
      default:
        field = "PICKUP";
    }
    for (String candidate :
        new String[] {field, field.equals("QUICK_MOVE") ? "QUICKMOVE" : field}) {
      Object value = Reflect.field(cls, candidate);
      if (value != null) return value;
    }
    return Reflect.callStaticQuiet(cls, new String[] {"valueOf"}, field);
  }

  static boolean clickSlot(
      Object platform, int slot, int button, String actionType, Map<String, Object> options) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object player = McAccess.clientPlayer(mc);
    Object im = McAccess.interactionManager(mc);
    if (player == null || im == null) return false;
    Object handler = currentHandler(mc);
    if (handler == null) return false;
    String action = actionType == null ? "pickup" : actionType;
    if (options != null) {
      if (Boolean.TRUE.equals(options.get("shift"))) action = "quick_move";
      if (Boolean.TRUE.equals(options.get("double"))) action = "pickup_all";
      if (Boolean.TRUE.equals(options.get("drag")) || Boolean.TRUE.equals(options.get("split")))
        action = "quick_craft";
      if (Boolean.TRUE.equals(options.get("swap"))) action = "swap";
      if (Boolean.TRUE.equals(options.get("throw")) || Boolean.TRUE.equals(options.get("drop")))
        action = "throw";
      if (options.get("action") != null) action = String.valueOf(options.get("action"));
    }
    Object syncId = Reflect.callQuiet(handler, new String[] {"getSyncId", "getContainerId"});
    if (syncId == null) syncId = Reflect.field(handler, "syncId", "containerId", "windowId");
    if (!(syncId instanceof Number)) syncId = 0;
    Object clickType = slotActionType(action);
    if (clickType == null) return false;
    try {
      Object result =
          Reflect.call(
              im,
              new String[] {"clickSlot", "handleContainerInput", "handleInventoryMouseClick"},
              syncId,
              slot,
              button,
              clickType,
              player);
      return result != Reflect.MISSING;
    } catch (RuntimeException e) {
      return false;
    }
  }

  static boolean closeScreen(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object screen = McAccess.currentScreen(mc);
    Object player = McAccess.clientPlayer(mc);
    if (player == null) return false;
    if (screen != null) {
      Object result = Reflect.callOpt(screen, new String[] {"close", "onClose", "m_7379_"});
      if (result == Reflect.MISSING) {
        Reflect.callOpt(
            mc, new String[] {"setScreen", "openScreen", "m_91152_"}, new Object[] {null});
      }
      return true;
    }
    Object result =
        Reflect.callOpt(
            player, new String[] {"closeHandledScreen", "closeScreen", "closeContainer"});
    return result != Reflect.MISSING;
  }

  static boolean openMenu(Object platform, String menuId, BlockPosition pos, Integer entityId) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null || menuId == null) return false;
    Object player = McAccess.clientPlayer(mc);
    if (player == null) return false;
    String normalized = menuId.toLowerCase(Locale.ROOT);
    if (normalized.equals("inventory")
        || normalized.equals("minecraft:inventory")
        || normalized.equals("minecraft:generic_9x3")
        || normalized.equals("generic_9x3")
        || normalized.equals("chest")) {
      Object screen =
          Reflect.construct(
              new String[] {
                "net.minecraft.client.gui.screen.ingame.InventoryScreen",
                "net.minecraft.client.gui.screens.inventory.InventoryScreen"
              },
              player);
      if (screen == null) {
        // Legacy 1.12 GuiInventory(Minecraft, EntityPlayer) or GuiInventory(EntityPlayer).
        screen =
            Reflect.construct(
                new String[] {"net.minecraft.client.gui.inventory.GuiInventory"}, mc, player);
        if (screen == null) {
          screen =
              Reflect.construct(
                  new String[] {"net.minecraft.client.gui.inventory.GuiInventory"}, player);
        }
        if (screen == null) {
          screen =
              Reflect.construct(
                  new String[] {"net.minecraft.client.gui.inventory.GuiInventory"}, player, mc);
        }
      }
      if (screen != null) {
        Object result = Reflect.callOpt(mc, new String[] {"setScreen", "displayGuiScreen"}, screen);
        if (result == Reflect.MISSING) {
          Reflect.setField(mc, new String[] {"currentScreen", "screen"}, screen);
        }
        return true;
      }
    }
    return false;
  }

  // ------------------------------------------------------------------ screen / widgets / tooltip

  private static String screenKind(Object screen, Object handler) {
    String name = screen.getClass().getSimpleName();
    String lower = name.toLowerCase(Locale.ROOT);
    if (lower.contains("inventory")) return "inventory";
    if (lower.contains("chat")) return "chat";
    if (lower.contains("beacon")) return "beacon";
    if (lower.contains("sign")) return "sign";
    if (lower.contains("crafting") || lower.contains("workbench")) return "crafting";
    if (lower.contains("furnace")) return "furnace";
    if (lower.contains("chest")
        || lower.contains("genericcontainer")
        || lower.contains("container")) return "chest";
    if (handler != null) {
      Object type = Reflect.callQuiet(handler, new String[] {"getType", "getSlotType"});
      String id = McAccess.registryId("screen_handler", type);
      if (id != null) return id;
    }
    return name;
  }

  private static List<Object> screenWidgetsRaw(Object screen) {
    List<Object> out = new ArrayList<>();
    if (screen == null) return out;
    Object children =
        Reflect.callQuiet(screen, new String[] {"children", "getChildren", "widgets"});
    if (children == null)
      children = Reflect.field(screen, "children", "buttons", "buttonList", "widgets");
    if (children != null) {
      for (Object child : Reflect.iterable(children)) {
        if (child != null && isWidget(child)) out.add(child);
      }
    } else {
      // Some old screen implementations store a buttonList field on the class.
      for (String field : new String[] {"buttonList", "buttons", "children"}) {
        Object value = Reflect.field(screen, field);
        for (Object child : Reflect.iterable(value)) {
          if (child != null && isWidget(child)) out.add(child);
        }
      }
    }
    return out;
  }

  private static boolean isWidget(Object element) {
    Class<?> cls = element.getClass();
    if (Reflect.methodsNamed(cls, "mouseClicked").size() > 0) return true;
    if (Reflect.methodsNamed(cls, "mousePressed").size() > 0) return true;
    if (Reflect.methodsNamed(cls, "getMessage").size() > 0) return true;
    if (Reflect.methodsNamed(cls, "getText").size() > 0
        && Reflect.field(cls, "x", "y", "width", "height") != null) return true;
    Object x = Reflect.field(element, "x", "X");
    Object w = Reflect.field(element, "width", "Width");
    return x != null && w != null && Reflect.methodsNamed(cls, "getX").size() > 0;
  }

  private static double widgetX(Object w) {
    Object v = Reflect.callQuiet(w, new String[] {"getX"});
    if (v == null) v = Reflect.field(w, "x", "X");
    return Reflect.toDouble(v, 0);
  }

  private static double widgetY(Object w) {
    Object v = Reflect.callQuiet(w, new String[] {"getY"});
    if (v == null) v = Reflect.field(w, "y", "Y");
    return Reflect.toDouble(v, 0);
  }

  private static double widgetWidth(Object w) {
    Object v = Reflect.callQuiet(w, new String[] {"getWidth"});
    if (v == null) v = Reflect.field(w, "width", "Width");
    if (v == null) {
      v = Reflect.toDouble(Reflect.callQuiet(w, new String[] {"getWidth"}), 0);
    }
    return Reflect.toDouble(v, 0);
  }

  private static double widgetHeight(Object w) {
    Object v = Reflect.callQuiet(w, new String[] {"getHeight"});
    if (v == null) v = Reflect.field(w, "height", "Height");
    if (v == null) {
      v = Reflect.toDouble(Reflect.callQuiet(w, new String[] {"getHeight"}), 0);
    }
    return Reflect.toDouble(v, 0);
  }

  private static String widgetLabel(Object w) {
    Object msg = Reflect.callQuiet(w, new String[] {"getMessage"});
    if (msg == null) msg = Reflect.field(w, "message", "displayString", "text");
    String text = Reflect.text(msg);
    if (text == null || text.isEmpty()) {
      Object textValue = Reflect.callQuiet(w, new String[] {"getText", "getValue"});
      if (textValue instanceof String && !((String) textValue).isEmpty()) {
        String cls = w.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        if (!cls.contains("textfield") && !cls.contains("editbox") && !cls.contains("textbox")) {
          text = (String) textValue;
        }
      }
    }
    return text;
  }

  private static String widgetValue(Object w) {
    String cls = w.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    Object value = Reflect.callOpt(w, new String[] {"getText", "getValue"});
    if (value == Reflect.MISSING) value = Reflect.field(w, "text", "value", "textField");
    if (value != null && !(value instanceof String)) {
      Object textValue = Reflect.callQuiet(value, new String[] {"getText", "getValue"});
      if (textValue != null) value = textValue;
    }
    if (value instanceof String) {
      if (cls.contains("textfield")
          || cls.contains("editbox")
          || cls.contains("textbox")
          || cls.contains("slider")
          || cls.contains("value")
          || cls.contains("search")) {
        return (String) value;
      }
    }
    return null;
  }

  private static List<WidgetInfo> widgetInfos(Object screen) {
    List<WidgetInfo> out = new ArrayList<>();
    if (screen == null) return out;
    int index = 0;
    for (Object w : screenWidgetsRaw(screen)) {
      index++;
      String label = widgetLabel(w);
      String type = w.getClass().getSimpleName();
      String value = widgetValue(w);
      String id = label != null && !label.isBlank() ? label : type + "#" + index;
      boolean visible = Reflect.toBool(Reflect.callQuiet(w, new String[] {"isVisible"}), true);
      Object visField = Reflect.field(w, "visible", "visible");
      if (visField instanceof Boolean) visible = (Boolean) visField;
      boolean active =
          Reflect.toBool(Reflect.callQuiet(w, new String[] {"isActive", "isEnabled"}), true);
      Object activeField = Reflect.field(w, "active", "enabled");
      if (activeField instanceof Boolean) active = (Boolean) activeField;
      out.add(
          new WidgetInfo(
              id,
              type,
              label == null || label.isEmpty() ? null : label,
              value,
              widgetX(w),
              widgetY(w),
              widgetWidth(w),
              widgetHeight(w),
              visible,
              active,
              -1));
    }
    return out;
  }

  static ScreenInfo screenInfo(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return null;
    Object screen = McAccess.currentScreen(mc);
    if (screen == null) return null;
    Object handler = currentHandler(mc);
    String menuId = null;
    int slotCount = 0;
    if (handler != null) {
      Object type = Reflect.callQuiet(handler, new String[] {"getType", "getSlotType"});
      menuId = McAccess.registryId("screen_handler", type);
      Object slots = Reflect.field(handler, "slots", "inventorySlots", "items");
      if (slots instanceof Collection<?>) {
        slotCount = ((Collection<?>) slots).size();
      } else {
        Object n =
            Reflect.callQuiet(handler, new String[] {"getSlotCount", "size", "getContainerSize"});
        slotCount = Reflect.toInt(n, 0);
      }
    }
    Object title = Reflect.callQuiet(screen, new String[] {"getTitle", "getText"});
    if (title == null) title = Reflect.field(screen, "title");
    return new ScreenInfo(
        screenKind(screen, handler),
        menuId,
        screen.getClass().getSimpleName(),
        Reflect.text(title),
        widgetInfos(screen),
        slotCount);
  }

  static List<WidgetInfo> widgets(Object platform) {
    ScreenInfo info = screenInfo(platform);
    return info == null ? Collections.emptyList() : info.widgets();
  }

  private static Object findWidget(Object screen, String id) {
    if (screen == null || id == null) return null;
    List<Object> widgets = screenWidgetsRaw(screen);
    int index = 0;
    for (Object w : widgets) {
      index++;
      String label = widgetLabel(w);
      String type = w.getClass().getSimpleName();
      String generated = type + "#" + index;
      String value = widgetValue(w);
      if ((label != null && label.equalsIgnoreCase(id))
          || generated.equalsIgnoreCase(id)
          || type.equalsIgnoreCase(id)
          || (value != null && value.equalsIgnoreCase(id))) {
        return w;
      }
    }
    return null;
  }

  private static Object mouseButtonEvent(double x, double y, int button) {
    Object info =
        Reflect.construct(new String[] {"net.minecraft.client.input.MouseButtonInfo"}, button, 0);
    if (info == null) return null;
    return Reflect.construct(
        new String[] {"net.minecraft.client.input.MouseButtonEvent"}, x, y, info);
  }

  static boolean clickWidget(Object platform, String widgetId, int button) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object screen = McAccess.currentScreen(mc);
    Object widget = findWidget(screen, widgetId);
    if (widget == null) return false;
    boolean visible = Reflect.toBool(Reflect.callQuiet(widget, new String[] {"isVisible"}), true);
    Object visField = Reflect.field(widget, "visible");
    if (visField instanceof Boolean) visible = (Boolean) visField;
    boolean active =
        Reflect.toBool(Reflect.callQuiet(widget, new String[] {"isActive", "isEnabled"}), true);
    Object activeField = Reflect.field(widget, "active", "enabled");
    if (activeField instanceof Boolean) active = (Boolean) activeField;
    if (!visible || !active) return false;
    double x = widgetX(widget) + widgetWidth(widget) / 2.0;
    double y = widgetY(widget) + widgetHeight(widget) / 2.0;
    Object result =
        Reflect.callOpt(widget, new String[] {"mouseClicked", "mousePressed"}, x, y, button);
    if (result == Reflect.MISSING) {
      result = Reflect.callOpt(widget, new String[] {"mouseClicked"}, (int) x, (int) y, button);
    }
    if (result == Reflect.MISSING) {
      // 26.1+ widgets take a MouseButtonEvent and a double-click flag.
      Object event = mouseButtonEvent(x, y, button);
      if (event != null) {
        result = Reflect.callOpt(widget, new String[] {"mouseClicked"}, event, false);
      }
    }
    if (result == Reflect.MISSING) {
      // Legacy GuiButton.mousePressed(Minecraft, int x, int y).
      result =
          Reflect.callOpt(
              widget, new String[] {"mousePressed", "func_146284_a"}, mc, (int) x, (int) y);
    }
    if (result == Reflect.MISSING) return false;
    return result == null || !(result instanceof Boolean) || (Boolean) result;
  }

  static boolean setWidgetText(Object platform, String widgetId, String text) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object widget = findWidget(McAccess.currentScreen(mc), widgetId);
    if (widget == null) return false;
    Object value = Reflect.callOpt(widget, new String[] {"setText", "setValue"}, text);
    if (value != Reflect.MISSING) return true;
    // 26.x/older components expose a setMessage(String/Text) overload.
    value = Reflect.callOpt(widget, new String[] {"setMessage"}, text);
    if (value != Reflect.MISSING) return true;
    // Try direct assignment to text/value fields.
    return Reflect.setField(widget, new String[] {"text", "value", "textField"}, text);
  }

  private static Object stackFromRequest(Object platform, Map<String, Object> request) {
    if (request == null) return null;
    Object mc = McAccess.rawClient(platform);
    Object slotValue = request.get("slot");
    if (slotValue instanceof Number && mc != null) {
      Object handler = currentHandler(mc);
      if (handler != null) {
        Object slots = Reflect.field(handler, "slots", "inventorySlots", "items");
        int i = ((Number) slotValue).intValue();
        Object slot = null;
        if (slots instanceof List<?> && i >= 0 && i < ((List<?>) slots).size()) {
          slot = ((List<?>) slots).get(i);
        } else {
          slot = Reflect.callQuiet(handler, new String[] {"getSlot"}, i);
        }
        if (slot != null) {
          Object stack =
              Reflect.callQuiet(slot, new String[] {"getStack", "getItem", "getItemStack"});
          if (stack != null) return stack;
        }
      }
      return McAccess.stackFromInfo(inventorySlot(platform, ((Number) slotValue).intValue()));
    }
    Object posValue = request.get("pos");
    if (posValue instanceof Map<?, ?> && mc != null) {
      Map<?, ?> posMap = (Map<?, ?>) posValue;
      int x = posMap.get("x") instanceof Number ? ((Number) posMap.get("x")).intValue() : 0;
      int y = posMap.get("y") instanceof Number ? ((Number) posMap.get("y")).intValue() : 0;
      int z = posMap.get("z") instanceof Number ? ((Number) posMap.get("z")).intValue() : 0;
      Object world = McAccess.clientWorld(mc);
      if (world != null) {
        Object blockPos = McAccess.blockPos(x, y, z);
        Object state = McAccess.blockStateAt(world, blockPos);
        if (state != null) {
          Object stack =
              Reflect.callQuiet(
                  state, new String[] {"getPickStack", "getCloneItemStack"}, world, blockPos, true);
          if (stack == null) {
            stack = Reflect.callQuiet(world, new String[] {"getPickStack", "getBlock"}, blockPos);
          }
          if (stack != null) return stack;
        }
      }
    } else if (posValue instanceof BlockPosition) {
      BlockPosition bp = (BlockPosition) posValue;
      // LuaApiContext normally converts pos to a map; support direct object too.
      Map<String, Object> req = new LinkedHashMap<>(request);
      Map<String, Object> pm = new LinkedHashMap<>();
      pm.put("x", bp.x());
      pm.put("y", bp.y());
      pm.put("z", bp.z());
      req.put("pos", pm);
      return stackFromRequest(platform, req);
    }
    Object item = request.get("item");
    if (item == null) item = request.get("id");
    if (item instanceof String) {
      return McAccess.stackFromInfo(new SlotInfo(false, (String) item, 1, null));
    }
    return null;
  }

  static List<CommandLine> tooltip(Object platform, Map<String, Object> request) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return Collections.emptyList();
    Object stack = stackFromRequest(platform, request);
    if (stack == null || McAccess.stackEmpty(stack)) return Collections.emptyList();
    List<CommandLine> out = new ArrayList<>();
    Object lines = null;
    Class<?> screenClass =
        Reflect.findClass(
            "net.minecraft.client.gui.screen.Screen", "net.minecraft.client.gui.screens.Screen");
    if (screenClass != null) {
      lines =
          Reflect.callStaticQuiet(
              screenClass, new String[] {"getTooltipFromItem", "getTooltip"}, mc, stack);
    }
    if (lines == null) {
      Object player = McAccess.clientPlayer(mc);
      lines = Reflect.callQuiet(stack, new String[] {"getTooltip"}, player, false);
    }
    if (lines == null) {
      lines = Reflect.callQuiet(stack, new String[] {"getTooltip"});
    }
    for (Object line : Reflect.iterable(lines)) {
      String text = Reflect.text(line);
      if (text != null && !text.isEmpty()) {
        out.add(new CommandLine(text, "tooltip"));
      }
    }
    return out;
  }

  // ------------------------------------------------------------------ feedback / visuals

  static List<ToastInfo> toasts(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return Collections.emptyList();
    Object manager = Reflect.callQuiet(mc, new String[] {"getToastManager"});
    if (manager == null) manager = Reflect.field(mc, "toastManager", "toasts", "toastComponent");
    if (manager == null) return Collections.emptyList();
    List<Object> entriesRaw = new ArrayList<>();
    for (String field : new String[] {"visibleEntries", "visible", "toasts", "queue", "queued"}) {
      Object value = Reflect.field(manager, field);
      if (value != null) {
        entriesRaw.addAll(Reflect.iterable(value));
      }
    }
    List<ToastInfo> out = new ArrayList<>();
    for (Object entry : entriesRaw) {
      Object toast = entry;
      if (entry != null) {
        Object instance = Reflect.field(entry, "instance", "toast");
        if (instance != null) toast = instance;
      }
      if (toast == null) continue;
      out.add(toastInfo(toast));
    }
    return out;
  }

  private static ToastInfo toastInfo(Object toast) {
    String title = null;
    String text = null;
    String id = null;
    Object typeObj = Reflect.callQuiet(toast, new String[] {"getType"});
    if (typeObj == null) typeObj = Reflect.field(toast, "type");
    String type = typeObj == null ? toast.getClass().getSimpleName() : String.valueOf(typeObj);
    String typeName = toast.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    if (typeName.contains("system")) id = "system";
    if (typeName.contains("recipe")) id = "recipe";
    if (typeName.contains("advancement")) id = "advancement";
    if (id == null) id = typeName.replace("toast", "");
    for (Field field : allFields(toast.getClass())) {
      try {
        field.setAccessible(true);
        Object value = field.get(toast);
        String name = field.getName().toLowerCase(Locale.ROOT);
        if (value == null) continue;
        if (name.contains("title") && title == null) {
          title = Reflect.text(value);
        } else if ((name.contains("line")
                || name.contains("description")
                || name.contains("text")
                || name.contains("message"))
            && text == null) {
          if (value instanceof Iterable<?>) {
            StringBuilder sb = new StringBuilder();
            for (Object o : (Iterable<?>) value) {
              String s = Reflect.text(o);
              if (s != null) sb.append(s);
            }
            text = sb.toString();
          } else {
            text = Reflect.text(value);
          }
        } else if (name.contains("icon") || name.contains("item")) {
          if (id == null || id.isEmpty()) {
            Object stack = value;
            String stackId = McAccess.stackInfo(stack).id();
            if (stackId != null) id = stackId;
          }
        }
      } catch (Throwable ignored) {
        // best effort
      }
    }
    if (id == null || id.isEmpty()) {
      id = type == null ? null : type.toLowerCase(Locale.ROOT);
    }
    return new ToastInfo(id, type, title, text);
  }

  private static List<Field> allFields(Class<?> type) {
    List<Field> fields = new ArrayList<>();
    while (type != null && type != Object.class) {
      for (Field f : type.getDeclaredFields()) {
        fields.add(f);
      }
      type = type.getSuperclass();
    }
    return fields;
  }

  static String actionBar(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return null;
    Object hud = McAccess.inGameHud(mc);
    if (hud == null) return null;
    Object value = Reflect.callQuiet(hud, new String[] {"getOverlayMessage", "getActionBar"});
    if (value == null) {
      value =
          Reflect.field(
              hud, "overlayMessage", "overlayMessageString", "actionBar", "actionBarText");
    }
    return value == null ? null : Reflect.text(value);
  }

  static TitleInfo title(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return null;
    Object hud = McAccess.inGameHud(mc);
    if (hud == null) return null;
    Object title = Reflect.field(hud, "title", "titleText", "displayedTitle");
    Object subtitle = Reflect.field(hud, "subtitle", "subtitleText", "displayedSubtitle");
    Object titleObj = Reflect.callQuiet(hud, new String[] {"getTitle", "getTitleDisplay"});
    if (title == null && titleObj != null) {
      title = Reflect.callQuiet(titleObj, new String[] {"getTitle", "title"});
      if (title == null) title = Reflect.field(titleObj, "title");
    }
    if (subtitle == null && titleObj != null) {
      subtitle = Reflect.callQuiet(titleObj, new String[] {"getSubtitle", "subtitle"});
      if (subtitle == null) subtitle = Reflect.field(titleObj, "subtitle");
    }
    String titleText = Reflect.text(title);
    String subtitleText = Reflect.text(subtitle);
    if (titleText == null && subtitleText == null) return null;
    int fadeIn =
        Reflect.toInt(Reflect.field(hud, "titleFadeInTicks", "titleFadeInTime", "titleFadeIn"), 10);
    int stay =
        Reflect.toInt(Reflect.field(hud, "titleStayTicks", "titleStayTime", "titleStay"), 70);
    int fadeOut =
        Reflect.toInt(
            Reflect.field(hud, "titleFadeOutTicks", "titleFadeOutTime", "titleFadeOut"), 20);
    return new TitleInfo(titleText, subtitleText, fadeIn, stay, fadeOut);
  }

  static List<String> debugInfo(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return Collections.emptyList();
    Object debug = Reflect.callQuiet(mc, new String[] {"getDebugHud", "getDebugHud"});
    if (debug == null) debug = Reflect.field(mc, "debugHud", "debugHud");
    if (debug == null) return Collections.emptyList();
    List<String> out = new ArrayList<>();
    for (String method :
        new String[] {"getLeftText", "getRightText", "getDebugInfoLeft", "getDebugInfoRight"}) {
      Object result = Reflect.callQuiet(debug, new String[] {method});
      if (result != null) {
        for (Object item : Reflect.iterable(result)) {
          if (item != null) out.add(String.valueOf(item));
        }
      }
    }
    if (out.isEmpty()) {
      for (String field : new String[] {"left", "right", "leftText", "rightText"}) {
        Object result = Reflect.field(debug, field);
        for (Object item : Reflect.iterable(result)) {
          if (item != null) out.add(String.valueOf(item));
        }
      }
    }
    return out;
  }

  static String activePostShader(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return null;
    Object renderer = Reflect.callQuiet(mc, new String[] {"getGameRenderer"});
    if (renderer == null) renderer = Reflect.field(mc, "gameRenderer");
    if (renderer == null) return null;
    Object id =
        Reflect.callQuiet(
            renderer,
            new String[] {"getPostProcessorId", "getPostEffectId", "getCurrentPostEffectId"});
    if (id == null) {
      id =
          Reflect.field(
              renderer,
              "postProcessorId",
              "postEffectId",
              "currentPostEffectId",
              "activePostEffect");
    }
    id = Reflect.unwrapOptional(id);
    if (id == null) return null;
    Object value = Reflect.callQuiet(id, new String[] {"getValue", "location", "getName"});
    return value == null ? String.valueOf(id) : String.valueOf(value);
  }

  static List<SoundInfo> playingSounds(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return Collections.emptyList();
    Object manager = Reflect.callQuiet(mc, new String[] {"getSoundManager"});
    if (manager == null) manager = Reflect.field(mc, "soundManager");
    if (manager == null) return Collections.emptyList();
    Object soundSystem = Reflect.field(manager, "soundSystem", "soundEngine");
    if (soundSystem == null)
      soundSystem = Reflect.callQuiet(manager, new String[] {"getSoundSystem"});
    if (soundSystem == null) return Collections.emptyList();
    Object sources = Reflect.field(soundSystem, "sources", "playing", "sounds");
    List<SoundInfo> out = new ArrayList<>();
    Iterable<?> keys = null;
    if (sources instanceof Map<?, ?>) {
      keys = ((Map<?, ?>) sources).keySet();
    } else if (sources instanceof Iterable<?>) {
      keys = (Iterable<?>) sources;
    }
    if (keys == null) return out;
    for (Object sound : keys) {
      if (sound == null) continue;
      Object id = Reflect.callQuiet(sound, new String[] {"getId", "getLocation", "getSound"});
      if (id == null) id = Reflect.field(sound, "id", "location", "sound");
      if (id instanceof Optional<?>) id = Reflect.unwrapOptional(id);
      String idText;
      if (id == null) idText = "";
      else {
        Object value = Reflect.callQuiet(id, new String[] {"getValue", "location", "getName"});
        idText = String.valueOf(value == null ? id : value);
      }
      Object category = Reflect.callQuiet(sound, new String[] {"getCategory", "getSource"});
      if (category == null) category = Reflect.field(sound, "category", "source");
      Object categoryName =
          category == null ? null : Reflect.callQuiet(category, new String[] {"getName", "name"});
      if (categoryName == null && category != null) categoryName = category;
      boolean looping =
          Reflect.toBool(
              Reflect.callQuiet(sound, new String[] {"isRepeatable", "isLooping", "isLoop"}),
              false);
      out.add(
          new SoundInfo(
              idText,
              Reflect.toDouble(Reflect.callQuiet(sound, new String[] {"getX"}), 0),
              Reflect.toDouble(Reflect.callQuiet(sound, new String[] {"getY"}), 0),
              Reflect.toDouble(Reflect.callQuiet(sound, new String[] {"getZ"}), 0),
              Reflect.toDouble(Reflect.callQuiet(sound, new String[] {"getVolume"}), 1),
              Reflect.toDouble(Reflect.callQuiet(sound, new String[] {"getPitch"}), 1),
              categoryName == null ? null : String.valueOf(categoryName).toLowerCase(Locale.ROOT),
              looping));
    }
    return out;
  }

  static List<String> soundEvents(Object platform) {
    List<String> ids = McAccess.registryIds("sound_event");
    if (!ids.isEmpty()) return ids;
    Object registry = McAccess.registry("sound_event");
    if (registry == null) return Collections.emptyList();
    Object idsObj = Reflect.callQuiet(registry, new String[] {"getIds", "keySet", "getKeys"});
    List<String> out = new ArrayList<>();
    for (Object id : Reflect.iterable(idsObj)) {
      if (id != null) out.add(String.valueOf(id));
    }
    Collections.sort(out);
    return out;
  }

  static boolean playSound(
      Object platform, String id, double x, double y, double z, double volume, double pitch) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null || id == null) return false;
    Object manager = Reflect.callQuiet(mc, new String[] {"getSoundManager"});
    if (manager == null) manager = Reflect.field(mc, "soundManager");
    if (manager == null) return false;
    Object identifier = McAccess.identifier(id);
    if (identifier == null) return false;
    Object event = McAccess.registryValue("sound_event", id);
    if (event == null) {
      Class<?> evtCls =
          Reflect.findClass("net.minecraft.sound.SoundEvent", "net.minecraft.sounds.SoundEvent");
      if (evtCls != null) {
        event =
            Reflect.callStaticQuiet(
                evtCls, new String[] {"of", "createVariableRangeEvent"}, identifier);
        if (event == null) event = Reflect.construct(evtCls, identifier);
      }
    }
    if (event == null) return false;
    Object category = null;
    Class<?> catCls =
        Reflect.findClass("net.minecraft.sound.SoundCategory", "net.minecraft.sounds.SoundSource");
    if (catCls != null) {
      category = Reflect.field(catCls, "MASTER", "MASTER");
      if (category == null && catCls.isEnum()) category = catCls.getEnumConstants()[0];
    }
    Object random = null;
    Class<?> randomCls =
        Reflect.findClass(
            "net.minecraft.util.math.random.Random", "net.minecraft.util.RandomSource");
    if (randomCls != null) {
      random = Reflect.callStaticQuiet(randomCls, new String[] {"create"});
    }
    Object instance = null;
    Class<?> positioned =
        Reflect.findClass(
            "net.minecraft.client.sound.PositionedSoundInstance",
            "net.minecraft.client.resources.sounds.SimpleSoundInstance",
            "net.minecraft.client.audio.PositionedSoundRecord");
    if (positioned != null) {
      if (random != null) {
        instance =
            Reflect.construct(
                positioned, event, category, (float) volume, (float) pitch, random, x, y, z);
      }
      if (instance == null) {
        instance =
            Reflect.construct(
                positioned, event, category, (float) volume, (float) pitch, random, x, y, z);
      }
      if (instance == null) {
        instance =
            Reflect.construct(
                positioned, identifier, category, (float) volume, (float) pitch, random, x, y, z);
      }
      if (instance == null) {
        instance = Reflect.construct(positioned, event, (float) pitch, (float) volume);
      }
      if (instance == null) {
        instance =
            Reflect.callStaticQuiet(
                positioned,
                new String[] {"master", "forUI", "forMusic"},
                event,
                (float) volume,
                (float) pitch);
      }
    }
    if (instance != null) {
      Object played = Reflect.callOpt(manager, new String[] {"play"}, instance);
      if (played != Reflect.MISSING) return true;
    }
    // Fallback to the client world's local play method.
    Object world = McAccess.clientWorld(mc);
    if (world != null) {
      Object played =
          Reflect.callOpt(
              world,
              new String[] {"playSound", "playLocalSound"},
              x,
              y,
              z,
              event,
              category,
              (float) volume,
              (float) pitch,
              false);
      if (played == Reflect.MISSING) {
        played =
            Reflect.callOpt(
                world,
                new String[] {"playSound"},
                x,
                y,
                z,
                identifier,
                category,
                (float) volume,
                (float) pitch,
                false);
      }
      if (played != Reflect.MISSING) return true;
    }
    return false;
  }

  static List<ParticleInfo> particles(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return Collections.emptyList();
    Object manager = Reflect.field(mc, "particleManager", "particles", "particleEngine");
    if (manager == null) manager = Reflect.callQuiet(mc, new String[] {"getParticleManager"});
    if (manager == null) return Collections.emptyList();
    Object map = Reflect.field(manager, "particles", "particleGroups");
    List<ParticleInfo> out = new ArrayList<>();
    for (Object value : Reflect.iterable(map)) {
      for (Object particle : Reflect.iterable(value)) {
        if (particle == null) continue;
        Object box = Reflect.callQuiet(particle, new String[] {"getBoundingBox"});
        if (box == null) box = Reflect.field(particle, "boundingBox");
        double x = 0, y = 0, z = 0;
        if (box != null) {
          double minX =
              Reflect.toDouble(
                  Reflect.callQuiet(box, new String[] {"getMinX", "minX"}),
                  Reflect.toDouble(Reflect.field(box, "minX"), 0));
          double maxX =
              Reflect.toDouble(
                  Reflect.callQuiet(box, new String[] {"getMaxX", "maxX"}),
                  Reflect.toDouble(Reflect.field(box, "maxX"), 0));
          double minY =
              Reflect.toDouble(
                  Reflect.callQuiet(box, new String[] {"getMinY", "minY"}),
                  Reflect.toDouble(Reflect.field(box, "minY"), 0));
          double maxY =
              Reflect.toDouble(
                  Reflect.callQuiet(box, new String[] {"getMaxY", "maxY"}),
                  Reflect.toDouble(Reflect.field(box, "maxY"), 0));
          double minZ =
              Reflect.toDouble(
                  Reflect.callQuiet(box, new String[] {"getMinZ", "minZ"}),
                  Reflect.toDouble(Reflect.field(box, "minZ"), 0));
          double maxZ =
              Reflect.toDouble(
                  Reflect.callQuiet(box, new String[] {"getMaxZ", "maxZ"}),
                  Reflect.toDouble(Reflect.field(box, "maxZ"), 0));
          x = (minX + maxX) / 2.0;
          y = (minY + maxY) / 2.0;
          z = (minZ + maxZ) / 2.0;
        }
        String type = particle.getClass().getSimpleName();
        if (type.endsWith("Particle"))
          type = type.substring(0, type.length() - "Particle".length());
        type = type.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
        out.add(new ParticleInfo("minecraft:" + type, x, y, z));
      }
    }
    return out;
  }

  static List<String> atlasSprites(Object platform) {
    Object atlas = atlas(platform);
    List<String> out = new ArrayList<>();
    if (atlas == null) return out;
    Object sprites = Reflect.field(atlas, "sprites", "spriteMap", "regionMap");
    if (sprites instanceof Map<?, ?>) {
      for (Object key : ((Map<?, ?>) sprites).keySet()) {
        out.add(String.valueOf(key));
      }
    } else {
      Object ids =
          Reflect.callQuiet(atlas, new String[] {"getSpriteIds", "getSprites", "getRegions"});
      for (Object id : Reflect.iterable(ids)) {
        out.add(String.valueOf(id));
      }
    }
    Collections.sort(out);
    return out;
  }

  static boolean hasAtlasSprite(Object platform, String id) {
    Object atlas = atlas(platform);
    if (atlas == null || id == null) return false;
    Object identifier = McAccess.identifier(id);
    if (identifier == null) return false;
    Object sprites = Reflect.field(atlas, "sprites", "spriteMap", "regionMap");
    if (sprites instanceof Map<?, ?>) {
      if (((Map<?, ?>) sprites).containsKey(identifier)) return true;
      for (Object key : ((Map<?, ?>) sprites).keySet()) {
        if (String.valueOf(key).equals(id)) return true;
      }
    }
    Object sprite =
        Reflect.callQuiet(atlas, new String[] {"getSprite", "getSpriteOrMissing"}, identifier);
    if (sprite != null) return true;
    sprite = Reflect.callQuiet(atlas, new String[] {"getSprite"}, id);
    return sprite != null;
  }

  private static Object atlas(Object platform) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return null;
    Object models = Reflect.callQuiet(mc, new String[] {"getBakedModelManager", "getModelManager"});
    if (models == null) models = Reflect.field(mc, "bakedModelManager", "modelManager");
    if (models == null) return null;
    Object atlasId = null;
    Class<?> atlasCls =
        Reflect.findClass(
            "net.minecraft.client.texture.SpriteAtlasTexture",
            "net.minecraft.client.renderer.texture.TextureAtlas");
    if (atlasCls != null) {
      atlasId = Reflect.field(atlasCls, "BLOCK_ATLAS_TEXTURE", "LOCATION_BLOCKS", "BLOCK_ATLAS");
    }
    if (atlasId == null) atlasId = "minecraft:textures/atlas/blocks.png";
    Object atlas =
        atlasId == null ? null : Reflect.callQuiet(models, new String[] {"getAtlas"}, atlasId);
    if (atlas == null) {
      atlas =
          Reflect.callQuiet(
              models, new String[] {"getAtlas"}, McAccess.identifier(String.valueOf(atlasId)));
    }
    return atlas;
  }

  // ------------------------------------------------------------------ chunk state / integrated
  // server reads

  static boolean isChunkLoaded(Object platform, int chunkX, int chunkZ, String dimension) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) return false;
    Object world = McAccess.clientWorld(mc);
    String current = McAccess.worldId(world);
    if (dimension == null
        || dimension.isBlank()
        || dimension.equals(current)
        || (current != null
            && normalizedDimension(dimension).equals(normalizedDimension(current)))) {
      if (world == null) return false;
      return McAccess.chunkLoaded(world, chunkX, chunkZ);
    }
    Object server = integratedServer(mc);
    if (server == null) return false;
    Object targetWorld = McAccess.serverWorld(server, dimension);
    if (targetWorld == null) return false;
    Object value =
        McAccess.onServerThread(server, () -> McAccess.chunkLoaded(targetWorld, chunkX, chunkZ));
    return Boolean.TRUE.equals(value);
  }

  static BlockInfo serverBlock(Object platform, BlockPosition pos, String dimension) {
    Object mc = McAccess.rawClient(platform);
    if (mc == null) {
      if (platform != null) {
        Object result = Reflect.callQuiet(platform, new String[] {"getServerBlock"}, pos);
        if (result instanceof BlockInfo) return (BlockInfo) result;
      }
      return null;
    }
    Object server = integratedServer(mc);
    if (server == null) return null;
    return ReflectiveServer.getBlockOnServer(server, pos, dimension);
  }

  static String serverPlayerName(Object platform) {
    Object mc = McAccess.rawClient(platform);
    Object player = mc == null ? null : McAccess.clientPlayer(mc);
    return McAccess.playerName(player);
  }

  private static String normalizedDimension(String dimension) {
    if (dimension == null) return "";
    String trimmed = dimension.trim().toLowerCase(Locale.ROOT);
    if (trimmed.startsWith("minecraft:")) return trimmed.substring("minecraft:".length());
    return trimmed;
  }
}
