package net.minecheck.platform.api;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Mapping-agnostic implementations for the extended {@link ServerPlatform} defaults. */
final class ReflectiveServer {

  private ReflectiveServer() {}

  // ------------------------------------------------------------------ commands

  static CommandResult runCommandCaptured(Object platform, String command, String playerName) {
    Object server = platform == null ? null : McAccess.rawServer(platform);
    if (server == null) {
      if (platform != null) {
        try {
          Object result = Reflect.call(platform, new String[] {"runCommand"}, command);
          if (result instanceof Number) {
            return new CommandResult(
                true, ((Number) result).intValue(), null, Collections.emptyList());
          }
        } catch (Throwable ignored) {
          // fall through to unavailable
        }
      }
      return new CommandResult(false, 0, "server unavailable", Collections.emptyList());
    }
    Object result =
        onServerThread(
            platform,
            server,
            () -> runCommandCapturedServer(platform, server, command, playerName));
    return result instanceof CommandResult
        ? (CommandResult) result
        : new CommandResult(false, 0, "command dispatch failed", Collections.emptyList());
  }

  static Object onServerThread(
      Object platform, Object server, java.util.function.Supplier<Object> action) {
    if (platform != null) {
      Object viaPlatform = Reflect.call(platform, new String[] {"onServerThread"}, action);
      if (viaPlatform != Reflect.MISSING) {
        return viaPlatform;
      }
    }
    return McAccess.onServerThread(server, action);
  }

  private static Object findDispatcher(Object server) {
    Object manager =
        Reflect.callOpt(
            server, new String[] {"getCommandManager", "getCommands", "getCommandHandler"});
    Object dispatcher =
        manager == null || manager == Reflect.MISSING
            ? null
            : Reflect.callOpt(manager, new String[] {"getDispatcher"});
    if (dispatcher == null || dispatcher == Reflect.MISSING) {
      dispatcher = Reflect.callOpt(server, new String[] {"getCommandDispatcher"});
    }
    return dispatcher == null || dispatcher == Reflect.MISSING ? null : dispatcher;
  }

  /** True when the server exposes a Brigadier command dispatcher (Minecraft 1.13+). */
  static boolean hasDispatcher(Object server) {
    return findDispatcher(server) != null;
  }

  static CommandResult runCommandCapturedServer(
      Object platform, Object server, String command, String playerName) {
    if (server == null) {
      return new CommandResult(false, 0, "server unavailable", Collections.emptyList());
    }
    String raw = command == null ? "" : command;
    // Before Brigadier (1.13) the vanilla command manager has no dispatcher and the older command
    // spellings/ids are handled by each platform's own translated runCommand implementation, so
    // execute through that rather than the raw dispatcher path.
    if (findDispatcher(server) == null && platform != null) {
      try {
        Object ran = Reflect.call(platform, new String[] {"runCommand"}, raw);
        if (ran instanceof Number) {
          return new CommandResult(true, ((Number) ran).intValue(), null, Collections.emptyList());
        }
      } catch (Throwable t) {
        return new CommandResult(false, 0, unwrapMessage(t), Collections.emptyList());
      }
    }
    String cmd = raw.startsWith("/") ? raw.substring(1) : raw;
    Object source = null;
    if (playerName != null && !playerName.isBlank()) {
      Object player = McAccess.playerByName(server, playerName);
      if (player == null) {
        return new CommandResult(
            false, 0, "player not online: " + playerName, Collections.emptyList());
      }
      source = commandSourceOf(player, true);
    } else {
      source = commandSourceOf(server, false);
    }
    if (source == null) {
      return new CommandResult(false, 0, "command source unavailable", Collections.emptyList());
    }
    if (playerName != null && !playerName.isBlank()) {
      Object withLevel =
          Reflect.callOpt(
              source, new String[] {"withLevel", "withPermissionLevel", "withPermission"}, 4);
      if (withLevel != null && withLevel != Reflect.MISSING) {
        source = withLevel;
      }
    }
    List<CommandLine> lines = new ArrayList<>();
    Object captured = installCapture(source, lines);
    if (captured != null) {
      source = captured;
    }
    try {
      Object execution = dispatchCommand(server, source, cmd);
      if (execution instanceof CommandResult) {
        return (CommandResult) execution;
      }
      if (execution instanceof Number) {
        return new CommandResult(true, ((Number) execution).intValue(), null, lines);
      }
      if (execution instanceof Boolean) {
        return new CommandResult(true, ((Boolean) execution) ? 1 : 0, null, lines);
      }
      return new CommandResult(true, 0, null, lines);
    } catch (Throwable t) {
      return new CommandResult(false, 0, unwrapMessage(t), lines);
    }
  }

  private static String unwrapMessage(Throwable t) {
    Throwable current = t;
    while (current.getCause() != null && current.getCause() != current) {
      if (current instanceof RuntimeException && current.getCause() instanceof Throwable) {
        current = current.getCause();
      } else {
        break;
      }
    }
    return current.getMessage() == null ? current.toString() : current.getMessage();
  }

  private static Object commandSourceOf(Object owner, boolean player) {
    Object source =
        Reflect.callQuiet(
            owner,
            new String[] {
              "getCommandSource",
              "createCommandSourceStack",
              "getCommandSourceStack",
              "getCommandSender"
            });
    if (source == null) {
      source =
          Reflect.field(
              owner,
              player
                  ? new String[] {"commandSource", "commandSourceStack"}
                  : new String[] {"commandSource", "commandSourceStack", "commandSourceEntity"});
    }
    if (source == null && !player) {
      // Some platforms expose a no-arg source factory with a different suffix.
      for (String name : new String[] {"getSource", "commandSource", "getCommandManager"}) {
        Object candidate = Reflect.callQuiet(owner, new String[] {name});
        if (candidate != null && hasCaptureTarget(candidate.getClass())) {
          return candidate;
        }
      }
    }
    return source;
  }

  private static boolean isFeedbackInterface(Class<?> type) {
    if (type == null || !type.isInterface()) return false;
    String simple = type.getSimpleName();
    if ("CommandSource".equals(simple) || "CommandOutput".equals(simple)) return true;
    boolean hasMessage = false;
    boolean hasFlag = false;
    try {
      for (Method method : type.getMethods()) {
        if (method.getParameterCount() > 0 && method.getReturnType() == void.class) {
          hasMessage = true;
        }
        Class<?> returnType = method.getReturnType();
        if (method.getParameterCount() == 0
            && (returnType == boolean.class || returnType == Boolean.class)) {
          hasFlag = true;
        }
      }
    } catch (Throwable ignored) {
      // fall through to the shape check only
    }
    return hasMessage && hasFlag;
  }

  private static Method captureSetter(Class<?> type) {
    Method fallback = null;
    try {
      for (Method method : type.getMethods()) {
        if (method.getParameterCount() != 1 || !isFeedbackInterface(method.getParameterTypes()[0]))
          continue;
        String name = method.getName();
        if ("withOutput".equals(name) || "withSource".equals(name)) return method;
        if (fallback == null) fallback = method;
      }
    } catch (Throwable ignored) {
      // fall through to the field lookup
    }
    return fallback;
  }

  private static Field captureField(Class<?> type) {
    Field fallback = null;
    Class<?> current = type;
    while (current != null) {
      try {
        for (Field field : current.getDeclaredFields()) {
          if (!isFeedbackInterface(field.getType())) continue;
          String name = field.getName();
          if ("source".equals(name) || "output".equals(name)) return field;
          if (fallback == null) fallback = field;
        }
      } catch (Throwable ignored) {
        // continue up the hierarchy
      }
      current = current.getSuperclass();
    }
    return fallback;
  }

  private static boolean hasCaptureTarget(Class<?> type) {
    return captureSetter(type) != null || captureField(type) != null;
  }

  /**
   * Installs a feedback proxy on the command source. Official names (withSource/withOutput) are
   * preferred; old Mojmap/Yarn and SRG/intermediary runtimes expose the source or output only as a
   * field, so replace that field's value in place when no factory method is available.
   */
  private static Object installCapture(Object source, List<CommandLine> lines) {
    if (source == null) return null;
    Method setter = captureSetter(source.getClass());
    if (setter != null) {
      Object proxy = captureProxy(setter.getParameterTypes()[0], lines);
      if (proxy != null) {
        try {
          setter.setAccessible(true);
          Object wrapped = setter.invoke(source, proxy);
          if (wrapped != null) return wrapped;
        } catch (Throwable ignored) {
          // fall through to replacing the stored feedback source directly
        }
      }
    }
    Field field = captureField(source.getClass());
    if (field != null) {
      Object proxy = captureProxy(field.getType(), lines);
      if (proxy != null) {
        try {
          field.setAccessible(true);
          field.set(source, proxy);
          return source;
        } catch (Throwable ignored) {
          // leave feedback uncaptured rather than breaking command execution
        }
      }
    }
    return null;
  }

  private static Object captureProxy(Class<?> iface, List<CommandLine> lines) {
    if (iface == null) return null;
    return Reflect.proxy(
        iface,
        (proxy, method, args) -> {
          try {
            String name = method.getName();
            Class<?> returnType = method.getReturnType();
            if (method.getParameterCount() == 0) {
              if ("toString".equals(name)) return "MinecheckCommandCapture";
              if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            }
            if ("equals".equals(name)
                && method.getParameterCount() == 1
                && args != null
                && args.length == 1) {
              return proxy == args[0];
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
              String lower = name.toLowerCase(Locale.ROOT);
              if (lower.contains("broadcast")
                  || lower.contains("informadmins")
                  || lower.contains("inform_admins")
                  || "m_6102_".equals(name)) {
                return false;
              }
              // acceptsSuccess/acceptsFailure/shouldReceiveFeedback/shouldTrackOutput and their
              // SRG/intermediary equivalents must report true or the command drops its feedback.
              return true;
            }
            if (args != null && args.length > 0) {
              String lower = name.toLowerCase(Locale.ROOT);
              boolean messageByName =
                  lower.contains("message")
                      || lower.contains("send")
                      || lower.contains("feedback")
                      || lower.contains("success")
                      || lower.contains("failure");
              boolean messageByShape =
                  returnType == void.class
                      && args[0] != null
                      && !(args[0] instanceof java.util.UUID)
                      && !(args[0] instanceof Boolean)
                      && !(args[0] instanceof Number);
              if (messageByName || messageByShape) {
                Object arg = args[0];
                if (arg instanceof java.util.function.Supplier<?>) {
                  try {
                    arg = ((java.util.function.Supplier<?>) arg).get();
                  } catch (Throwable ignored) {
                    // leave the supplier itself to text()
                  }
                }
                String text = Reflect.text(arg);
                if (text != null) {
                  lines.add(new CommandLine(text, "command"));
                }
              }
            }
          } catch (Throwable ignored) {
            // never let feedback capture break command execution
          }
          return defaultValue(method.getReturnType());
        });
  }

  private static Object defaultValue(Class<?> type) {
    if (type == boolean.class) return false;
    if (type == int.class) return 0;
    if (type == long.class) return 0L;
    if (type == double.class) return 0d;
    if (type == float.class) return 0f;
    if (type == short.class) return (short) 0;
    if (type == byte.class) return (byte) 0;
    if (type == char.class) return '\0';
    return null;
  }

  private static Object dispatchCommand(Object server, Object source, String cmd) {
    Object manager =
        Reflect.callOpt(
            server, new String[] {"getCommandManager", "getCommands", "getCommandHandler"});
    if (manager == Reflect.MISSING) manager = null;
    Object dispatcher = findDispatcher(server);
    if (dispatcher != null) {
      // Do not use callOpt here: a command syntax error must be reported as a failed command and
      // never re-run through a second dispatch attempt.
      Object result = Reflect.call(dispatcher, new String[] {"execute"}, cmd, source);
      if (result != Reflect.MISSING) return result;
      result = Reflect.call(dispatcher, new String[] {"execute"}, source, cmd);
      if (result != Reflect.MISSING) return result;
    }
    if (manager != null) {
      Object result =
          Reflect.call(
              manager, new String[] {"executeCommand", "execute", "performCommand"}, source, cmd);
      if (result != Reflect.MISSING) return result;
      result =
          Reflect.call(
              manager, new String[] {"executeCommand", "execute", "performCommand"}, cmd, source);
      if (result != Reflect.MISSING) return result;
    }
    // Some old servers execute commands directly on the server object.
    Object result =
        Reflect.call(server, new String[] {"executeCommand", "runCommand", "performCommand"}, cmd);
    if (result != Reflect.MISSING) return result;
    throw new IllegalStateException("command dispatcher unavailable");
  }

  static int runCommandAs(Object platform, String playerName, String command) {
    CommandResult result = runCommandCaptured(platform, command, playerName);
    return result.success() ? result.result() : 0;
  }

  // ------------------------------------------------------------------ players

  static Map<String, Object> playerState(Object platform, String name) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              return player == null
                  ? Collections.emptyMap()
                  : ReflectiveClient.playerStateOf(null, player);
            });
    @SuppressWarnings("unchecked")
    Map<String, Object> map = (Map<String, Object>) value;
    return map == null ? Collections.emptyMap() : map;
  }

  static List<SlotInfo> playerInventory(Object platform, String name) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null) return Collections.emptyList();
              return inventoryOf(player);
            });
    @SuppressWarnings("unchecked")
    List<SlotInfo> list = (List<SlotInfo>) value;
    return list == null ? Collections.emptyList() : list;
  }

  static List<SlotInfo> inventoryOf(Object player) {
    if (player == null) return Collections.emptyList();
    Object inv = inventory(player);
    if (inv == null) return Collections.emptyList();
    int size = Math.min(41, inventorySize(inv));
    List<SlotInfo> out = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      out.add(McAccess.stackInfo(inventoryStack(inv, i)));
    }
    while (out.size() < 41) {
      int i = out.size();
      Object stack = null;
      if (i == 40) {
        stack =
            Reflect.callQuiet(
                player, new String[] {"getOffHandStack", "getHeldItemOffhand", "getOffhandItem"});
        if (stack == null) stack = Reflect.field(player, "inventoryOffHand");
      } else if (i >= 36 && i <= 39) {
        Object armor = Reflect.field(inv, "armorInventory", "armor");
        if (armor != null && armor.getClass().isArray()) {
          int idx = 39 - i;
          if (idx < Array.getLength(armor)) stack = Array.get(armor, idx);
        }
      }
      out.add(McAccess.stackInfo(stack));
    }
    return out;
  }

  private static Object inventory(Object player) {
    Object inv = Reflect.callQuiet(player, new String[] {"getInventory", "getInventoryPlayer"});
    if (inv == null) inv = Reflect.field(player, "inventory", "inventoryPlayer");
    return inv;
  }

  private static int inventorySize(Object inv) {
    Object size =
        Reflect.callQuiet(
            inv, new String[] {"size", "getSizeInventory", "getSlotCount", "getSize"});
    if (size instanceof Number) {
      int n = ((Number) size).intValue();
      return n > 0 ? n : 41;
    }
    Object main = Reflect.field(inv, "mainInventory", "items");
    if (main != null && main.getClass().isArray()) {
      return Array.getLength(main) + 5;
    }
    return 41;
  }

  private static Object inventoryStack(Object inv, int index) {
    Object stack =
        Reflect.callQuiet(
            inv,
            new String[] {"getStack", "getItem", "getStackInSlot", "getInventoryStack"},
            index);
    if (stack == null) {
      Object main = Reflect.field(inv, "mainInventory", "items");
      if (main != null && main.getClass().isArray() && index < Array.getLength(main)) {
        stack = Array.get(main, index);
      }
    }
    if (stack == null && index >= 36 && index <= 39) {
      Object armor = Reflect.field(inv, "armorInventory", "armor");
      if (armor != null && armor.getClass().isArray()) {
        int idx = 39 - index;
        if (idx < Array.getLength(armor)) stack = Array.get(armor, idx);
      }
    }
    return stack;
  }

  private static Object emptyStack() {
    return McAccess.stackFromInfo(new SlotInfo(true, null, 0, null));
  }

  static boolean setPlayerInventorySlot(Object platform, String name, int index, SlotInfo stack) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null) return false;
              Object inv = inventory(player);
              if (inv == null || index < 0 || index >= 41) return false;
              Object itemStack = McAccess.stackFromInfo(stack);
              Object setResult =
                  Reflect.call(
                      inv,
                      new String[] {"setStack", "setItem", "setInventorySlotContents"},
                      index,
                      itemStack);
              if (setResult == Reflect.MISSING) {
                Object main = Reflect.field(inv, "mainInventory", "items");
                if (main != null
                    && main.getClass().isArray()
                    && index < Array.getLength(main)
                    && itemStack != null
                    && main.getClass().getComponentType().isInstance(itemStack)) {
                  Array.set(main, index, itemStack);
                  setResult = null;
                }
              }
              if (setResult == Reflect.MISSING) return false;
              notifyInventoryChanged(player);
              return true;
            });
    return Boolean.TRUE.equals(result);
  }

  private static void notifyInventoryChanged(Object player) {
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
    if (handler != null) {
      Reflect.callQuiet(
          handler, new String[] {"sendContentUpdates", "updateSlotStacks", "detectAndSendChanges"});
    }
    Reflect.callQuiet(player, new String[] {"sendContentUpdates", "markDirty"});
  }

  static boolean setPlayerSelectedSlot(Object platform, String name, int index) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null || index < 0 || index > 8) return false;
              Object inv = inventory(player);
              boolean ok = false;
              if (inv != null) {
                Object r =
                    Reflect.callOpt(
                        inv,
                        new String[] {"setSelectedSlot", "setSelected", "setCurrentItem"},
                        index);
                if (r != Reflect.MISSING) ok = true;
                ok |=
                    Reflect.setField(
                        inv,
                        new String[] {
                          "selectedSlot", "selected", "currentItem", "currentItemIndex"
                        },
                        index);
              }
              Object r = Reflect.callOpt(player, new String[] {"setSelectedSlot"}, index);
              if (r != Reflect.MISSING) ok = true;
              notifyInventoryChanged(player);
              return ok;
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean givePlayer(Object platform, String name, SlotInfo stack, int slot) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null) return false;
              Object itemStack = McAccess.stackFromInfo(stack);
              if (itemStack == null || McAccess.stackEmpty(itemStack)) return false;
              if (slot >= 0) {
                Object inv = inventory(player);
                if (inv == null || slot >= 41) return false;
                Object setResult =
                    Reflect.call(
                        inv,
                        new String[] {"setStack", "setItem", "setInventorySlotContents"},
                        slot,
                        itemStack);
                if (setResult == Reflect.MISSING) {
                  Object main = Reflect.field(inv, "mainInventory", "items");
                  if (main != null && main.getClass().isArray() && slot < Array.getLength(main)) {
                    Array.set(main, slot, itemStack);
                    setResult = null;
                  }
                }
                if (setResult == Reflect.MISSING) return false;
                notifyInventoryChanged(player);
                return true;
              }
              Object inv = inventory(player);
              Object added =
                  inv == null
                      ? Reflect.MISSING
                      : Reflect.callOpt(inv, new String[] {"addStack", "addItemStack"}, itemStack);
              if (added == Reflect.MISSING)
                added = Reflect.callOpt(inv, new String[] {"insertStack", "addItem"}, itemStack);
              if (added == Reflect.MISSING)
                added =
                    Reflect.callOpt(
                        player,
                        new String[] {"giveItemStack", "addItemStackToInventory"},
                        itemStack);
              if (added == Reflect.MISSING) {
                // Legacy inventory.addItemStackToInventory(ItemStack) /
                // player.inventory.addItemStackToInventory.
                added =
                    inv == null
                        ? Reflect.MISSING
                        : Reflect.callOpt(inv, new String[] {"addItemStackToInventory"}, itemStack);
              }
              if (added == Reflect.MISSING) {
                // Find a free slot manually.
                if (inv != null) {
                  for (int i = 0; i < Math.min(41, inventorySize(inv)); i++) {
                    if (McAccess.stackEmpty(inventoryStack(inv, i))) {
                      Object setResult =
                          Reflect.callOpt(
                              inv,
                              new String[] {"setStack", "setItem", "setInventorySlotContents"},
                              i,
                              itemStack);
                      if (setResult != Reflect.MISSING) {
                        added = Boolean.TRUE;
                        break;
                      }
                    }
                  }
                }
              }
              boolean ok = !(added instanceof Boolean) || (Boolean) added;
              if (!ok) {
                Object dropped =
                    Reflect.callOpt(
                        player,
                        new String[] {"dropItem", "dropItemStack", "dropItemWithOffset"},
                        itemStack,
                        false);
                if (dropped == Reflect.MISSING) {
                  dropped = Reflect.callOpt(player, new String[] {"dropItem"}, itemStack, false);
                }
                ok = dropped != Reflect.MISSING;
              }
              notifyInventoryChanged(player);
              return ok;
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean clearPlayerInventory(Object platform, String name) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null) return false;
              Object inv = inventory(player);
              if (inv == null) return false;
              Object cleared = Reflect.callOpt(inv, new String[] {"clear", "clearInventory"});
              if (cleared == Reflect.MISSING) {
                Object empty = emptyStack();
                for (int i = 0; i < Math.min(41, inventorySize(inv)); i++) {
                  Object setResult =
                      Reflect.callOpt(
                          inv,
                          new String[] {"setStack", "setItem", "setInventorySlotContents"},
                          i,
                          empty);
                  if (setResult == Reflect.MISSING) {
                    Object main = Reflect.field(inv, "mainInventory", "items");
                    if (main != null && main.getClass().isArray() && i < Array.getLength(main)) {
                      Array.set(main, i, empty);
                    }
                  }
                }
              }
              notifyInventoryChanged(player);
              return true;
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean killPlayer(Object platform, String name) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null) return false;
              return killEntityObject(server, player);
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean setPlayerGameMode(Object platform, String name, String mode) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null || mode == null) return false;
              Object gameMode = gameModeEnum(mode);
              if (gameMode == null) return false;
              Object im = Reflect.callOpt(player, new String[] {"getInteractionManager"});
              if (im == null) im = Reflect.field(player, "interactionManager", "gameMode");
              if (im != null) {
                Object r = Reflect.callOpt(im, new String[] {"setGameMode"}, gameMode, player);
                if (r != Reflect.MISSING) return true;
                r = Reflect.callOpt(im, new String[] {"setGameMode"}, gameMode);
                if (r != Reflect.MISSING) return true;
                r = Reflect.callOpt(im, new String[] {"setGameMode"}, player, gameMode);
                if (r != Reflect.MISSING) return true;
                if (Reflect.setField(im, new String[] {"gameMode", "gameModeId"}, gameMode))
                  return true;
              }
              Object r = Reflect.callOpt(player, new String[] {"setGameMode"}, gameMode);
              if (r != Reflect.MISSING) return true;
              if (Reflect.setField(player, new String[] {"gameMode"}, gameMode)) return true;
              // Fall back to the vanilla command on versions with unusual internals.
              CommandResult cmd = runCommandCaptured(server, "gamemode " + mode + " " + name, null);
              return cmd.success();
            });
    return Boolean.TRUE.equals(result);
  }

  private static Object gameModeEnum(String mode) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.world.GameMode",
            "net.minecraft.world.level.GameType",
            "net.minecraft.world.WorldSettings$GameType");
    if (cls == null) return null;
    String field;
    switch (mode.toLowerCase(Locale.ROOT)) {
      case "survival":
        field = "SURVIVAL";
        break;
      case "adventure":
        field = "ADVENTURE";
        break;
      case "spectator":
        field = "SPECTATOR";
        break;
      default:
        field = "CREATIVE";
    }
    Object value = Reflect.field(cls, field);
    if (value != null) return value;
    for (String candidate : new String[] {field, field.replace("_", "")}) {
      Object v =
          Reflect.callStaticQuiet(
              cls, new String[] {"byName", "valueOf", "getByID"}, mode.toLowerCase(Locale.ROOT));
      if (v != null) return v;
      v = Reflect.callStaticQuiet(cls, new String[] {"byName", "valueOf"}, candidate);
      if (v != null) return v;
    }
    return null;
  }

  static boolean setPlayerPermission(Object platform, String name, int level) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, name);
              if (player == null) return false;
              Object r = Reflect.callOpt(player, new String[] {"setPermissionLevel"}, level);
              if (r != Reflect.MISSING) return true;
              if (Reflect.setField(player, new String[] {"permissionLevel", "opLevel"}, level)) {
                // Also update Forge's cached level when present.
                Object manager = McAccess.playerManager(server);
                if (manager != null) {
                  Object ops =
                      Reflect.callQuiet(manager, new String[] {"getOps", "getOppedPlayers"});
                  if (ops != null) {
                    Reflect.callQuiet(ops, new String[] {"remove"}, player);
                    if (level > 0) {
                      Reflect.callQuiet(ops, new String[] {"add"}, player, level);
                    }
                  }
                }
                return true;
              }
              // 1.21.4 Yarn ServerPlayerEntity#setPermissionLevel exists; old MCP uses
              // setPlayerPermissionLevel?
              r = Reflect.callOpt(player, new String[] {"setPlayerPermissionLevel"}, level);
              if (r != Reflect.MISSING) return true;
              CommandResult cmd = runCommandCaptured(server, "op " + name, null);
              if (level <= 0) cmd = runCommandCaptured(server, "deop " + name, null);
              return cmd.success();
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean teleport(
      Object platform, String target, double x, double y, double z, String dimension) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object world = McAccess.serverWorld(server, dimension);
              if (world == null) return false;
              Object yaw = Reflect.callQuiet(entity, new String[] {"getYaw", "getYRot"});
              Object pitch = Reflect.callQuiet(entity, new String[] {"getPitch", "getXRot"});
              float yawF = Reflect.toFloat(yaw, 0);
              float pitchF = Reflect.toFloat(pitch, 0);
              Object emptySet = Collections.emptySet();
              try {
                Object r =
                    Reflect.call(
                        entity,
                        new String[] {"teleport", "teleportTo"},
                        world,
                        x,
                        y,
                        z,
                        emptySet,
                        yawF,
                        pitchF,
                        true);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
                r =
                    Reflect.call(
                        entity,
                        new String[] {"teleport", "teleportTo"},
                        world,
                        x,
                        y,
                        z,
                        yawF,
                        pitchF);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
                r =
                    Reflect.call(
                        entity, new String[] {"teleport", "teleportTo"}, world, x, y, z, true);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
                r =
                    Reflect.call(
                        entity,
                        new String[] {"teleport", "teleportTo", "teleportToDimension"},
                        world,
                        x,
                        y,
                        z);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
                r =
                    Reflect.call(
                        entity, new String[] {"setPos", "moveTo", "setPositionAndUpdate"}, x, y, z);
                if (r != Reflect.MISSING) {
                  Reflect.callOpt(entity, new String[] {"setYaw", "setYRot"}, yawF);
                  Reflect.callOpt(entity, new String[] {"setPitch", "setXRot"}, pitchF);
                  return true;
                }
                r =
                    Reflect.call(
                        entity, new String[] {"setLocationAndAngles"}, x, y, z, yawF, pitchF);
                if (r != Reflect.MISSING) return true;
              } catch (RuntimeException e) {
                String msg = e.getMessage();
                if (msg == null || !msg.contains("cannot teleport")) {
                  return false;
                }
              }
              // Cross-version fallback through the vanilla execute-in command.
              CommandResult cmd =
                  runCommandCaptured(server, "tp " + target + " " + x + " " + y + " " + z, null);
              return cmd.success();
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean addEffect(
      Object platform,
      String target,
      String effectId,
      int duration,
      int amplifier,
      boolean ambient,
      boolean showParticles) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object effect = McAccess.registryValue("status_effect", effectId);
              if (effect == null)
                effect =
                    McAccess.registryValue(
                        "status_effect",
                        effectId == null ? null : effectId.replace("mob_effect", "status_effect"));
              if (effect == null) return false;
              Object entry = null;
              Object registry = McAccess.registry("status_effect");
              if (registry != null) {
                entry =
                    Reflect.callQuiet(registry, new String[] {"getEntry", "wrapAsHolder"}, effect);
              }
              Object instance = null;
              Class<?> cls =
                  Reflect.findClass(
                      "net.minecraft.entity.effect.StatusEffectInstance",
                      "net.minecraft.world.effect.MobEffectInstance",
                      "net.minecraft.potion.PotionEffect");
              if (cls != null) {
                if (entry != null && entry != Reflect.MISSING) {
                  instance =
                      Reflect.construct(cls, entry, duration, amplifier, ambient, showParticles);
                }
                if (instance == null) {
                  instance =
                      Reflect.construct(
                          cls, effect, duration, amplifier, ambient, showParticles, false, null);
                }
                if (instance == null) {
                  instance =
                      Reflect.construct(cls, effect, duration, amplifier, ambient, showParticles);
                }
                if (instance == null) {
                  instance = Reflect.construct(cls, effect, duration, amplifier, ambient);
                }
                if (instance == null) {
                  instance = Reflect.construct(cls, effect, duration, amplifier);
                }
              }
              if (instance == null) return false;
              Object added =
                  Reflect.callOpt(
                      entity,
                      new String[] {"addStatusEffect", "addEffect", "addPotionEffect"},
                      instance);
              if (added != Reflect.MISSING) return !(added instanceof Boolean) || (Boolean) added;
              return false;
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean clearEffects(Object platform, String target) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object r =
                  Reflect.callOpt(
                      entity,
                      new String[] {
                        "clearStatusEffects", "removeAllEffects", "clearActivePotions"
                      });
              if (r != Reflect.MISSING) {
                if (r instanceof Boolean && !(Boolean) r) {
                  // Still try removing each active effect if the bulk clear reported nothing to
                  // clear.
                  Object effects =
                      Reflect.callQuiet(
                          entity, new String[] {"getStatusEffects", "getActivePotionEffects"});
                  for (Object effect : Reflect.iterable(effects)) {
                    Object type =
                        Reflect.callQuiet(
                            effect, new String[] {"getEffectType", "getPotion", "getStatusEffect"});
                    Object typeObj = type == null ? effect : Reflect.unwrapOptional(type);
                    Reflect.callQuiet(
                        entity, new String[] {"removeStatusEffect", "removeEffect"}, typeObj);
                  }
                  return true;
                }
                return true;
              }
              Object effects =
                  Reflect.callQuiet(
                      entity, new String[] {"getStatusEffects", "getActivePotionEffects"});
              boolean ok = false;
              for (Object effect : Reflect.iterable(effects)) {
                Object type =
                    Reflect.callOpt(
                        effect, new String[] {"getEffectType", "getPotion", "getStatusEffect"});
                Object typeObj = type == null ? effect : Reflect.unwrapOptional(type);
                Object removed =
                    Reflect.callOpt(
                        entity, new String[] {"removeStatusEffect", "removeEffect"}, typeObj);
                if (removed != Reflect.MISSING) ok = true;
              }
              return ok;
            });
    return Boolean.TRUE.equals(result);
  }

  // ------------------------------------------------------------------ entities

  static Map<String, Object> entityData(Object platform, String target) {
    Object server = McAccess.rawServer(platform);
    Object value = McAccess.onServerThread(server, () -> entityDataForServer(server, target));
    @SuppressWarnings("unchecked")
    Map<String, Object> map = (Map<String, Object>) value;
    return map;
  }

  private static Map<String, Object> entityDataForServer(Object server, String target) {
    Object entity = McAccess.resolveEntity(server, target);
    if (entity == null) return null;
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("id", McAccess.entityId(entity));
    out.put("networkId", McAccess.entityId(entity));
    out.put("uuid", McAccess.uuidString(entity));
    Object type = McAccess.entityType(entity);
    String typeId = McAccess.registryId("entity_type", type);
    out.put("type", typeId == null ? String.valueOf(type) : typeId);
    double x = McAccess.entityX(entity), y = McAccess.entityY(entity), z = McAccess.entityZ(entity);
    out.put("x", x);
    out.put("y", y);
    out.put("z", z);
    out.put("pos", posMap(x, y, z));
    out.put("dimension", McAccess.worldId(McAccess.entityWorld(entity)));
    out.put("tags", new ArrayList<>(McAccess.entityTags(entity)));
    Object customName = Reflect.callQuiet(entity, new String[] {"getCustomName", "getName"});
    out.put("customName", customName == null ? null : Reflect.text(customName));
    out.put(
        "alive",
        Reflect.toBool(Reflect.callQuiet(entity, new String[] {"isAlive", "isEntityAlive"}), true));
    out.put(
        "removed",
        Reflect.toBool(Reflect.callQuiet(entity, new String[] {"isRemoved", "isDead"}), false));
    out.put(
        "onGround",
        Reflect.toBool(Reflect.callQuiet(entity, new String[] {"isOnGround", "onGround"}), false));
    out.put(
        "sneaking", Reflect.toBool(Reflect.callQuiet(entity, new String[] {"isSneaking"}), false));
    Object health = Reflect.callQuiet(entity, new String[] {"getHealth", "getHealthPoints"});
    if (health != null) {
      out.put("health", health);
      putNumeric(
          out,
          "maxHealth",
          Reflect.callQuiet(entity, new String[] {"getMaxHealth", "getMaxHealthPoints"}));
      out.put("effects", ReflectiveClient.effectsOf(entity));
      out.put("attributes", ReflectiveClient.attributesOf(entity));
      Map<String, Object> equipment = new LinkedHashMap<>();
      for (String slot :
          new String[] {"mainhand", "offhand", "head", "chest", "legs", "feet", "body"}) {
        Object stack = equipmentStack(entity, slot);
        equipment.put(slot, slotMap(McAccess.stackInfo(stack)));
      }
      out.put("equipment", equipment);
    }
    // Item entity stack.
    Class<?> itemEntity =
        Reflect.findClass(
            "net.minecraft.entity.ItemEntity", "net.minecraft.world.entity.item.ItemEntity");
    if (itemEntity != null && itemEntity.isInstance(entity)) {
      Object stack = Reflect.callQuiet(entity, new String[] {"getStack", "getItemStack"});
      if (stack == null) stack = Reflect.field(entity, "stack", "item");
      if (stack != null) out.put("item", slotMap(McAccess.stackInfo(stack)));
    }
    Object aiDisabled =
        Reflect.callQuiet(entity, new String[] {"isAiDisabled", "isNoAi", "isNoAiDisabled"});
    if (aiDisabled instanceof Boolean) {
      out.put("aiDisabled", aiDisabled);
      out.put("noAi", aiDisabled);
    }
    Object vehicle =
        Reflect.callQuiet(entity, new String[] {"getVehicle", "getRidingEntity", "ridingEntity"});
    if (vehicle == null) vehicle = Reflect.field(entity, "vehicle", "ridingEntity");
    if (vehicle != null) out.put("vehicle", McAccess.uuidString(vehicle));
    List<String> passengers = new ArrayList<>();
    Object passengerList =
        Reflect.callQuiet(
            entity, new String[] {"getPassengerList", "getPassengers", "getRecursivePassengers"});
    if (passengerList == null) passengerList = Reflect.field(entity, "passengers");
    for (Object passenger : Reflect.iterable(passengerList)) {
      if (passenger != null) passengers.add(McAccess.uuidString(passenger));
    }
    out.put("passengers", passengers);
    Object nbt = entityNbt(entity);
    out.put("nbt", nbt == null ? null : McAccess.nbtToMap(nbt));
    return out;
  }

  private static void putNumeric(Map<String, Object> out, String key, Object value) {
    if (value != null && value != Reflect.MISSING) {
      out.put(key, value);
    }
  }

  private static Map<String, Object> posMap(double x, double y, double z) {
    Map<String, Object> pos = new LinkedHashMap<>();
    pos.put("x", x);
    pos.put("y", y);
    pos.put("z", z);
    return pos;
  }

  private static Map<String, Object> slotMap(SlotInfo info) {
    Map<String, Object> out = new LinkedHashMap<>();
    if (info == null || info.empty()) {
      out.put("empty", true);
      out.put("count", 0);
    } else {
      out.put("id", info.id());
      out.put("count", info.count());
      out.put("empty", false);
    }
    return out;
  }

  private static Object entityNbt(Object entity) {
    Object compound = McAccess.newTagCompound();
    Object written =
        Reflect.callQuiet(
            entity,
            new String[] {
              "writeNbt", "saveWithoutId", "writeToNBT", "writeToNBTOptional", "writeToNBTCompound"
            },
            compound);
    if (written instanceof Boolean) {
      // writeFunctions like writeToNBT return void or boolean; compound may now be populated.
      Object keys = Reflect.callOpt(compound, new String[] {"getKeys", "getAllKeys"});
      if (keys != null && !Reflect.iterable(keys).isEmpty()) return compound;
      written = null;
    }
    if (written != null && written != Reflect.MISSING && !(written instanceof Boolean)) {
      return written;
    }
    if (compound != null) {
      Object keys = Reflect.callOpt(compound, new String[] {"getKeys", "getAllKeys"});
      if (keys != null) return compound;
    }
    for (String method : new String[] {"saveWithoutId", "writeNbt", "writeToNBT"}) {
      Object result = Reflect.callOpt(entity, new String[] {method});
      if (result != null && result != Reflect.MISSING) return result;
    }
    return null;
  }

  static boolean setEntityNbt(Object platform, String target, String snbt) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object compound;
              try {
                compound = McAccess.parseSnbt(snbt);
              } catch (RuntimeException e) {
                throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
              }
              if (compound == null) throw new IllegalArgumentException("invalid NBT: " + snbt);
              Object r =
                  Reflect.callOpt(
                      entity,
                      new String[] {
                        "readNbt",
                        "load",
                        "readEntityFromNBT",
                        "readFromNBT",
                        "readAdditionalSaveData"
                      },
                      compound);
              if (r == Reflect.MISSING) {
                r = Reflect.callOpt(entity, new String[] {"load"}, compound, null);
              }
              if (r == Reflect.MISSING) return false;
              return true;
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean hurtEntity(Object platform, String target, double amount, String damageSource) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object world = McAccess.entityWorld(entity);
              if (world == null) world = McAccess.serverOverworld(server);
              Object source = damageSource(entity, world, damageSource);
              if (source == null) return false;
              try {
                Object r =
                    Reflect.call(
                        entity, new String[] {"damage", "hurt"}, world, source, (float) amount);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
                r = Reflect.call(entity, new String[] {"damage", "hurt"}, source, (float) amount);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
                r = Reflect.call(entity, new String[] {"attackEntityFrom"}, source, (float) amount);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
                r = Reflect.call(entity, new String[] {"damageEntity"}, source, (float) amount);
                if (r != Reflect.MISSING) return !(r instanceof Boolean) || (Boolean) r;
              } catch (RuntimeException e) {
                return false;
              }
              return false;
            });
    return Boolean.TRUE.equals(result);
  }

  private static Object damageSource(Object entity, Object world, String kindName) {
    String kind =
        kindName == null || kindName.isBlank() ? "generic" : kindName.toLowerCase(Locale.ROOT);
    String method;
    switch (kind) {
      case "in_fire":
      case "in-fire":
      case "fire":
        method = "inFire";
        break;
      case "out_of_world":
      case "out-of-world":
      case "void":
        method = "outOfWorld";
        break;
      case "magic":
        method = "magic";
        break;
      case "kill":
      case "generic_kill":
      case "generic-kill":
        method = "genericKill";
        break;
      default:
        method = "generic";
    }
    Object sources = Reflect.callOpt(entity, new String[] {"getDamageSources", "damageSources"});
    if (sources == null)
      sources = Reflect.callOpt(world, new String[] {"getDamageSources", "damageSources"});
    if (sources != null) {
      Object source = Reflect.callOpt(sources, new String[] {method});
      if (source != null && source != Reflect.MISSING) return source;
      source = Reflect.callOpt(sources, new String[] {"generic"});
      if (source != null && source != Reflect.MISSING) return source;
    }
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.entity.damage.DamageSource", "net.minecraft.util.DamageSource");
    if (cls != null) {
      String field =
          method.equals("inFire")
              ? "IN_FIRE"
              : method.equals("outOfWorld")
                  ? "OUT_OF_WORLD"
                  : method.equals("magic") ? "MAGIC" : "GENERIC";
      Object value = Reflect.field(cls, field, "GENERIC");
      if (value != null) return value;
      Object created = Reflect.callStaticQuiet(cls, new String[] {"generic", "source"});
      if (created != null) return created;
    }
    return null;
  }

  static boolean healEntity(Object platform, String target, double amount) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object r = Reflect.callOpt(entity, new String[] {"heal"}, (float) amount);
              if (r != Reflect.MISSING) return true;
              Object health =
                  Reflect.callQuiet(entity, new String[] {"getHealth", "getHealthPoints"});
              if (health instanceof Number) {
                Object max =
                    Reflect.callOpt(entity, new String[] {"getMaxHealth", "getMaxHealthPoints"});
                double next = ((Number) health).doubleValue() + amount;
                if (max instanceof Number) next = Math.min(next, ((Number) max).doubleValue());
                Object set =
                    Reflect.callOpt(entity, new String[] {"setHealth"}, (float) Math.max(0, next));
                if (set != Reflect.MISSING) return true;
                return Reflect.setField(entity, new String[] {"health"}, (float) next);
              }
              return false;
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean killEntity(Object platform, String target) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              return killEntityObject(server, entity);
            });
    return Boolean.TRUE.equals(result);
  }

  private static boolean killEntityObject(Object server, Object entity) {
    Object world = McAccess.entityWorld(entity);
    if (world == null) world = McAccess.serverOverworld(server);
    try {
      Object r = Reflect.call(entity, new String[] {"kill"}, world);
      if (r != Reflect.MISSING) return true;
      r = Reflect.call(entity, new String[] {"kill"});
      if (r != Reflect.MISSING) return true;
      r = Reflect.call(entity, new String[] {"remove"}, removalReasonKill());
      if (r != Reflect.MISSING) return true;
      r = Reflect.call(entity, new String[] {"discard"});
      if (r != Reflect.MISSING) return true;
      r = Reflect.call(entity, new String[] {"setHealth"}, 0f);
      if (r != Reflect.MISSING) return true;
    } catch (RuntimeException ignored) {
      // fall through
    }
    return false;
  }

  private static Object removalReasonKill() {
    Class<?> cls = Reflect.findClass("net.minecraft.entity.Entity$RemovalReason");
    if (cls != null) {
      Object value = Reflect.field(cls, "KILLED", "KILL");
      if (value != null) return value;
    }
    return null;
  }

  static boolean removeEntity(Object platform, String target) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              try {
                Object r = Reflect.call(entity, new String[] {"discard"});
                if (r != Reflect.MISSING) return true;
                Class<?> reasonCls = Reflect.findClass("net.minecraft.entity.Entity$RemovalReason");
                Object reason =
                    reasonCls == null ? null : Reflect.field(reasonCls, "DISCARDED", "DISCARD");
                r = Reflect.call(entity, new String[] {"remove"}, reason);
                if (r != Reflect.MISSING) return true;
                r = Reflect.call(entity, new String[] {"remove"});
                if (r != Reflect.MISSING) return true;
                r = Reflect.call(entity, new String[] {"setRemoved"}, reason);
                if (r != Reflect.MISSING) return true;
                r = Reflect.call(entity, new String[] {"setDead"});
                if (r != Reflect.MISSING) return true;
              } catch (RuntimeException ignored) {
                // fall through
              }
              return false;
            });
    return Boolean.TRUE.equals(result);
  }

  private static Object equipmentSlotEnum(String name) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.entity.EquipmentSlot", "net.minecraft.world.entity.EquipmentSlot");
    if (cls == null) return null;
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "mainhand":
      case "main":
      case "hand":
        return Reflect.field(cls, "MAINHAND", "MAIN_HAND");
      case "offhand":
      case "off":
        return Reflect.field(cls, "OFFHAND", "OFF_HAND");
      case "head":
      case "helmet":
        return Reflect.field(cls, "HEAD", "HELMET");
      case "chest":
      case "chestplate":
        return Reflect.field(cls, "CHEST", "CHESTPLATE");
      case "legs":
      case "leggings":
        return Reflect.field(cls, "LEGS", "LEGGINGS");
      case "feet":
      case "boots":
        return Reflect.field(cls, "FEET", "BOOTS");
      case "body":
        return Reflect.field(cls, "BODY");
      default:
        return null;
    }
  }

  private static Object equipmentStack(Object entity, String slot) {
    if ("mainhand".equals(slot)) {
      Object value =
          Reflect.callQuiet(
              entity, new String[] {"getMainHandStack", "getMainHandItem", "getHeldItemMainhand"});
      if (value != null) return value;
    } else if ("offhand".equals(slot)) {
      Object value =
          Reflect.callQuiet(
              entity, new String[] {"getOffHandStack", "getOffhandItem", "getHeldItemOffhand"});
      if (value != null) return value;
    }
    Object equipmentSlot = equipmentSlotEnum(slot);
    if (equipmentSlot != null) {
      Object value =
          Reflect.callQuiet(
              entity, new String[] {"getEquippedStack", "getItemBySlot"}, equipmentSlot);
      if (value != null) return value;
    }
    int legacy = -1;
    switch (slot) {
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
      return Reflect.callQuiet(entity, new String[] {"getEquipmentInSlot"}, legacy);
    }
    return null;
  }

  static boolean setEntityEquipment(Object platform, String target, String slot, SlotInfo stack) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object equipmentSlot = equipmentSlotEnum(slot);
              if (equipmentSlot == null) return false;
              Object itemStack = McAccess.stackFromInfo(stack);
              Object r =
                  Reflect.callOpt(
                      entity, new String[] {"equipStack", "setItemSlot"}, equipmentSlot, itemStack);
              if (r != Reflect.MISSING) return true;
              int legacy = -1;
              switch (slot.toLowerCase(Locale.ROOT)) {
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
                r =
                    Reflect.callOpt(
                        entity, new String[] {"setCurrentItemOrArmor"}, legacy, itemStack);
                if (r != Reflect.MISSING) return true;
              }
              return false;
            });
    return Boolean.TRUE.equals(result);
  }

  static boolean setEntityAttribute(
      Object platform, String target, String attributeId, double value) {
    Object server = McAccess.rawServer(platform);
    Object result =
        McAccess.onServerThread(
            server,
            () -> {
              Object entity = McAccess.resolveEntity(server, target);
              if (entity == null) return false;
              Object attribute = McAccess.registryValue("attribute", attributeId);
              if (attribute == null) return false;
              Object entry = null;
              Object registry = McAccess.registry("attribute");
              if (registry != null)
                entry =
                    Reflect.callOpt(registry, new String[] {"getEntry", "wrapAsHolder"}, attribute);
              Object instance = null;
              if (entry != null && entry != Reflect.MISSING) {
                instance =
                    Reflect.callQuiet(
                        entity, new String[] {"getAttributeInstance", "getAttribute"}, entry);
              }
              if (instance == null) {
                instance =
                    Reflect.callOpt(
                        entity, new String[] {"getAttributeInstance", "getAttribute"}, attribute);
              }
              if (instance == null) return false;
              Object r = Reflect.callOpt(instance, new String[] {"setBaseValue", "setBase"}, value);
              if (r == Reflect.MISSING) return false;
              return true;
            });
    return Boolean.TRUE.equals(result);
  }

  // ------------------------------------------------------------------ block state / environment

  static BlockStateInfo blockState(Object world, Object blockPos) {
    if (world == null || blockPos == null) return null;
    int x = McAccess.posX(blockPos), y = McAccess.posY(blockPos), z = McAccess.posZ(blockPos);
    if (!McAccess.chunkLoaded(world, x >> 4, z >> 4)) return null;
    Object state = McAccess.blockStateAt(world, blockPos);
    if (state == null) return null;
    Object block = Reflect.callQuiet(state, new String[] {"getBlock"});
    String id = McAccess.registryId("block", block);
    if (id == null) return null;
    Map<String, String> properties = McAccess.blockProperties(state);
    String fluidId = null;
    int fluidAmount = 0;
    Object fluidState = Reflect.callQuiet(state, new String[] {"getFluidState", "getFluid"});
    if (fluidState != null) {
      Object empty = Reflect.callQuiet(fluidState, new String[] {"isEmpty"});
      if (!Reflect.toBool(empty, false)) {
        Object fluid = Reflect.callQuiet(fluidState, new String[] {"getFluid", "getType"});
        if (fluid == null) fluid = fluidState;
        fluidId = McAccess.registryId("fluid", fluid);
        Object level = Reflect.callQuiet(fluidState, new String[] {"getLevel", "getAmount"});
        if (level instanceof Number) {
          int n = ((Number) level).intValue();
          if (Reflect.methodsNamed(fluidState.getClass(), "getLevel").size() > 0) {
            fluidAmount = Math.max(1, 8 - n);
          } else {
            fluidAmount = Math.max(1, n);
          }
        }
      }
    }
    int lightBlock = lightAt(world, "BLOCK", blockPos, x, y, z);
    int lightSky = lightAt(world, "SKY", blockPos, x, y, z);
    int power =
        Reflect.toInt(
            Reflect.callQuiet(
                world,
                new String[] {
                  "getReceivedRedstonePower",
                  "getBestNeighborSignal",
                  "getStrongPower",
                  "getRedstonePower"
                },
                blockPos),
            0);
    Object down = direction("down");
    int signal =
        Reflect.toInt(
            Reflect.callQuiet(
                world,
                new String[] {
                  "getEmittedRedstonePower", "getSignal", "getWeakPower", "getRedstonePower"
                },
                blockPos,
                down),
            0);
    Object be = Reflect.callQuiet(world, new String[] {"getBlockEntity"}, blockPos);
    Map<String, Object> nbt = be == null ? null : McAccess.nbtToMap(blockEntityNbt(be, world));
    return new BlockStateInfo(
        id, properties, fluidId, fluidAmount, lightBlock, lightSky, power, signal, nbt);
  }

  private static int lightAt(Object world, String kind, Object blockPos, int x, int y, int z) {
    Class<?> lightCls =
        Reflect.findClass("net.minecraft.world.LightType", "net.minecraft.world.level.LightLayer");
    if (lightCls != null) {
      Object type = Reflect.field(lightCls, kind);
      if (type != null) {
        Object value = Reflect.callQuiet(world, new String[] {"getLightLevel"}, type, blockPos);
        if (value instanceof Number) return ((Number) value).intValue();
      }
    }
    if (kind.equals("BLOCK")) {
      Object value =
          Reflect.callQuiet(world, new String[] {"getBlockLight", "getBlockLightValue"}, x, y, z);
      if (value instanceof Number) return ((Number) value).intValue();
    } else {
      Object value =
          Reflect.callQuiet(world, new String[] {"getSkyLight", "getLightFromNeighbors"}, x, y, z);
      if (value instanceof Number) return ((Number) value).intValue();
    }
    return 0;
  }

  private static Object blockEntityNbt(Object blockEntity, Object world) {
    Object registryManager =
        Reflect.callQuiet(
            world, new String[] {"getRegistryManager", "registryAccess", "getRegistryManager"});
    Object compound = McAccess.newTagCompound();
    Object[] candidates =
        registryManager == null
            ? new Object[] {new Object[0], new Object[] {compound}}
            : new Object[] {
              new Object[] {registryManager},
              new Object[0],
              new Object[] {compound},
              new Object[] {registryManager, compound}
            };
    String[] methods =
        new String[] {
          "createNbt", "saveWithFullMetadata", "saveWithId", "saveWithoutMetadata",
          "writeToNBT", "writeToNBTCompound", "writeToNBTWithId", "createComponentlessNbt"
        };
    for (String method : methods) {
      for (Object args : candidates) {
        try {
          Object result = Reflect.call(blockEntity, new String[] {method}, (Object[]) args);
          if (result != Reflect.MISSING) {
            if (result != null && result != Reflect.MISSING && !(result instanceof Boolean)) {
              return result;
            }
            Object keys = Reflect.callQuiet(compound, new String[] {"getKeys", "getAllKeys"});
            if (keys != null) return compound;
          }
        } catch (Throwable ignored) {
          // try next signature
        }
      }
    }
    return null;
  }

  static BlockInfo getBlock(Object platform, BlockPosition pos, String dimension) {
    Object server = McAccess.rawServer(platform);
    if (server == null && platform != null) {
      Object result = Reflect.callQuiet(platform, new String[] {"getBlock"}, pos);
      if (result instanceof BlockInfo) return (BlockInfo) result;
      return null;
    }
    return getBlockOnServer(server, pos, dimension);
  }

  static BlockInfo getBlockOnServer(Object server, BlockPosition pos, String dimension) {
    if (server == null) return null;
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object world = McAccess.serverWorld(server, dimension);
              if (world == null) return null;
              Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
              if (!McAccess.chunkLoaded(world, pos.x() >> 4, pos.z() >> 4)) return null;
              Object state = McAccess.blockStateAt(world, blockPos);
              if (state == null) return null;
              Object block = Reflect.callQuiet(state, new String[] {"getBlock"});
              String id = McAccess.registryId("block", block);
              if (id == null) return null;
              Object be = Reflect.callQuiet(world, new String[] {"getBlockEntity"}, blockPos);
              Map<String, Object> nbt = null;
              if (be != null) {
                Object compound = blockEntityNbt(be, world);
                nbt = compound == null ? null : McAccess.nbtToMap(compound);
              }
              return new BlockInfo(id, nbt);
            });
    return (BlockInfo) value;
  }

  static BlockStateInfo getBlockState(Object platform, BlockPosition pos, String dimension) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object world = McAccess.serverWorld(server, dimension);
              if (world == null) return null;
              return blockState(world, McAccess.blockPos(pos.x(), pos.y(), pos.z()));
            });
    return (BlockStateInfo) value;
  }

  static boolean setBlockState(
      Object platform,
      String id,
      int x,
      int y,
      int z,
      String nbt,
      boolean replace,
      Map<String, String> properties,
      String fluidId) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object block = McAccess.registryValue("block", id);
              if (block == null) {
                throw new IllegalArgumentException("unknown block: " + id);
              }
              Object world = McAccess.serverOverworld(server);
              if (world == null) return false;
              Object blockPos = McAccess.blockPos(x, y, z);
              Object existing = McAccess.blockStateAt(world, blockPos);
              if (!replace
                  && existing != null
                  && !Reflect.toBool(Reflect.callQuiet(existing, new String[] {"isAir"}), false)
                  && !McAccess.isAirBlock(Reflect.callQuiet(existing, new String[] {"getBlock"}))) {
                return false;
              }
              Object state =
                  Reflect.callQuiet(block, new String[] {"getDefaultState", "defaultBlockState"});
              if (state == null) return false;
              if (properties != null) {
                for (Map.Entry<String, String> entry : properties.entrySet()) {
                  state = applyBlockProperty(state, entry.getKey(), entry.getValue());
                }
              }
              if (fluidId != null
                  && !fluidId.isBlank()
                  && McAccess.registryValue("fluid", fluidId) != null) {
                for (Object prop : stateProperties(state)) {
                  if ("waterlogged".equals(McAccess.propertyName(prop))) {
                    state = setPropertyValue(state, prop, Boolean.TRUE);
                  }
                }
              }
              Object set =
                  Reflect.callOpt(
                      world, new String[] {"setBlockState", "setBlock"}, blockPos, state, 3);
              if (set == Reflect.MISSING)
                set =
                    Reflect.callOpt(
                        world, new String[] {"setBlockState", "setBlock"}, blockPos, state, 3, 512);
              if (set == Reflect.MISSING)
                set =
                    Reflect.callOpt(
                        world, new String[] {"setBlockState", "setBlock"}, blockPos, state);
              if (set instanceof Boolean && !(Boolean) set) return false;
              if (set == Reflect.MISSING) return false;
              Object compound = nbt == null || nbt.isEmpty() ? null : McAccess.parseSnbt(nbt);
              if (compound != null) {
                Object keys = Reflect.callQuiet(compound, new String[] {"getKeys", "getAllKeys"});
                if (keys == null || !Reflect.iterable(keys).isEmpty()) {
                  Object be = Reflect.callOpt(world, new String[] {"getBlockEntity"}, blockPos);
                  if (be != null) {
                    Object registries =
                        Reflect.callOpt(
                            world, new String[] {"getRegistryManager", "registryAccess"});
                    Object read =
                        Reflect.callOpt(
                            be,
                            new String[] {
                              "readComponentlessNbt",
                              "loadWithComponents",
                              "load",
                              "readFromNBT",
                              "read"
                            },
                            compound,
                            registries);
                    if (read == Reflect.MISSING) {
                      read =
                          Reflect.callOpt(
                              be,
                              new String[] {"loadWithComponents", "load", "readFromNBT", "read"},
                              compound);
                    }
                    if (read == Reflect.MISSING) {
                      read =
                          Reflect.callQuiet(
                              be, new String[] {"readComponentlessNbt"}, compound, registries);
                    }
                    Reflect.callQuiet(
                        be, new String[] {"markDirty", "markUpdated", "setChanged", "markDirty"});
                  }
                }
              }
              return true;
            });
    return Boolean.TRUE.equals(value);
  }

  private static List<Object> stateProperties(Object state) {
    Object props = Reflect.callQuiet(state, new String[] {"getProperties", "getPropertyKeys"});
    List<Object> out = new ArrayList<>();
    for (Object p : Reflect.iterable(props)) {
      if (p != null) out.add(p);
    }
    return out;
  }

  private static Object applyBlockProperty(Object state, String name, String value) {
    for (Object prop : stateProperties(state)) {
      if (!name.equals(McAccess.propertyName(prop))) continue;
      Object allowed = Reflect.callQuiet(prop, new String[] {"getValues", "getPossibleValues"});
      Object chosen = null;
      for (Object candidate : Reflect.iterable(allowed)) {
        if (candidate != null
            && (String.valueOf(candidate).equalsIgnoreCase(value)
                || McAccess.propertyValue(candidate).equalsIgnoreCase(value))) {
          chosen = candidate;
          break;
        }
      }
      if (chosen == null) {
        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.equals("true")
            || lower.equals("false")
            || lower.equals("1")
            || lower.equals("0")) {
          chosen = lower.equals("true") || lower.equals("1");
        }
      }
      if (chosen == null) {
        try {
          int n = Integer.parseInt(value);
          for (Object candidate : Reflect.iterable(allowed)) {
            if (candidate instanceof Number && ((Number) candidate).intValue() == n) {
              chosen = candidate;
              break;
            }
          }
          if (chosen == null) chosen = n;
        } catch (NumberFormatException ignored) {
          // leave unchanged
        }
      }
      if (chosen != null) {
        Object next = setPropertyValue(state, prop, chosen);
        if (next != null && next != Reflect.MISSING) state = next;
      }
      break;
    }
    return state;
  }

  private static Object setPropertyValue(Object state, Object prop, Object value) {
    Object next =
        Reflect.callOpt(state, new String[] {"with", "setValue", "withProperty"}, prop, value);
    if (next == Reflect.MISSING) next = Reflect.callOpt(state, new String[] {"with"}, prop, value);
    return next;
  }

  static String biomeAt(Object world, Object blockPos) {
    if (world == null || blockPos == null) return null;
    Object result =
        Reflect.callOpt(
            world,
            new String[] {"getBiome", "getBiomeGenForCoords", "getBiomeGenForCoordsBody"},
            blockPos);
    if (result == null || result == Reflect.MISSING) return null;
    Object value = result;
    Object unwrapped = Reflect.callOpt(value, new String[] {"value", "get", "getKey"});
    if (unwrapped != null && unwrapped != value && unwrapped != Reflect.MISSING) {
      value = Reflect.unwrapOptional(unwrapped);
    }
    String id = McAccess.registryId("biome", value);
    if (id != null) return id;
    Object text = Reflect.callQuiet(result, new String[] {"getIdAsString", "getId", "getKey"});
    if (text != null) return String.valueOf(Reflect.unwrapOptional(text));
    return null;
  }

  static String getBiome(Object platform, BlockPosition pos, String dimension) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object world = McAccess.serverWorld(server, dimension);
              if (world == null) return null;
              Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
              if (!McAccess.chunkLoaded(world, pos.x() >> 4, pos.z() >> 4)) return null;
              return biomeAt(world, blockPos);
            });
    return (String) value;
  }

  static List<String> dimensions(Object platform) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              List<String> out = new ArrayList<>();
              for (Object world : McAccess.worlds(server)) {
                String id = McAccess.worldId(world);
                if (id != null && !out.contains(id)) out.add(id);
              }
              return out;
            });
    @SuppressWarnings("unchecked")
    List<String> list = (List<String>) value;
    return list == null ? Collections.emptyList() : list;
  }

  static Map<String, Object> dimension(Object platform, String id) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object world = McAccess.serverWorld(server, id);
              if (world == null) return Collections.emptyMap();
              Map<String, Object> out = new LinkedHashMap<>();
              String worldId = McAccess.worldId(world);
              out.put("id", worldId);
              out.put("name", worldId);
              Object time = Reflect.callQuiet(world, new String[] {"getTimeOfDay", "getDayTime"});
              if (time == null) time = Reflect.field(world, "timeOfDay", "dayTime");
              out.put("time", time);
              out.put("dayTime", time);
              Object gameTime = Reflect.callQuiet(world, new String[] {"getTime", "getGameTime"});
              if (gameTime == null) gameTime = Reflect.field(world, "worldInfo", "levelData");
              if (!(gameTime instanceof Number) && gameTime != null) {
                Object total =
                    Reflect.callQuiet(gameTime, new String[] {"getWorldTotalTime", "getGameTime"});
                gameTime = total;
              }
              out.put("gameTime", gameTime);
              out.put(
                  "raining",
                  Reflect.toBool(Reflect.callQuiet(world, new String[] {"isRaining"}), false));
              out.put(
                  "thundering",
                  Reflect.toBool(
                      Reflect.callQuiet(world, new String[] {"isThundering", "isThunder"}), false));
              Object difficulty =
                  Reflect.callQuiet(
                      world, new String[] {"getDifficulty", "getDifficultyForLocation"});
              if (difficulty == null)
                difficulty =
                    Reflect.callQuiet(world, new String[] {"getWorldInfo", "getLevelData"});
              if (difficulty != null) {
                Object name =
                    Reflect.callQuiet(
                        difficulty, new String[] {"getName", "name", "getDifficulty"});
                if (name != null) difficulty = name;
              }
              out.put(
                  "difficulty",
                  difficulty == null ? null : String.valueOf(difficulty).toLowerCase(Locale.ROOT));
              Object minY =
                  Reflect.callQuiet(
                      world, new String[] {"getBottomY", "getMinBuildHeight", "getActualHeight"});
              if (minY == null) minY = Reflect.field(world, "bottomY");
              out.put("minY", minY);
              Object maxY =
                  Reflect.callQuiet(
                      world, new String[] {"getHeight", "getMaxBuildHeight", "getLogicalHeight"});
              out.put("maxY", maxY);
              Object players =
                  Reflect.callQuiet(world, new String[] {"getPlayers", "getPlayerEntities"});
              List<Object> playerList = Reflect.iterable(players);
              out.put("players", playerList.size());
              Object seed = Reflect.callQuiet(world, new String[] {"getSeed"});
              if (seed == null) seed = Reflect.callQuiet(server, new String[] {"getSeed"});
              if (seed == null) {
                Object data =
                    Reflect.callQuiet(
                        world, new String[] {"getWorldInfo", "getLevelData", "getServer"});
                if (data != null) seed = Reflect.callQuiet(data, new String[] {"getSeed"});
              }
              out.put("seed", seed);
              return out;
            });
    @SuppressWarnings("unchecked")
    Map<String, Object> map = (Map<String, Object>) value;
    return map == null ? Collections.emptyMap() : map;
  }

  static boolean simulateUse(
      Object platform,
      String playerName,
      BlockPosition pos,
      String face,
      String handName,
      boolean sneaking) {
    Object server = McAccess.rawServer(platform);
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object player = McAccess.playerByName(server, playerName);
              if (player == null) return false;
              Object world = McAccess.entityWorld(player);
              if (world == null) return false;
              Object im = Reflect.callQuiet(player, new String[] {"getInteractionManager"});
              if (im == null) im = Reflect.field(player, "interactionManager", "gameMode");
              if (im == null) return false;
              Object blockPos = McAccess.blockPos(pos.x(), pos.y(), pos.z());
              Object direction = direction(face);
              Object hit = hitResult(blockPos, direction);
              Object h = hand(handName);
              boolean offhand =
                  "off".equalsIgnoreCase(handName) || "offhand".equalsIgnoreCase(handName);
              Object stack =
                  offhand
                      ? Reflect.callQuiet(
                          player,
                          new String[] {"getOffHandStack", "getOffhandItem", "getHeldItemOffhand"})
                      : Reflect.callOpt(
                          player,
                          new String[] {
                            "getMainHandStack", "getMainHandItem", "getHeldItemMainhand"
                          });
              boolean wasSneaking =
                  Reflect.toBool(Reflect.callOpt(player, new String[] {"isSneaking"}), false);
              Reflect.callOpt(player, new String[] {"setSneaking"}, sneaking);
              try {
                Object r =
                    Reflect.callOpt(
                        im,
                        new String[] {"interactBlock", "useItemOn"},
                        player,
                        world,
                        stack,
                        h,
                        hit);
                if (r == Reflect.MISSING) {
                  r =
                      Reflect.callOpt(
                          im, new String[] {"interactBlock", "useItemOn"}, player, h, hit);
                }
                if (r == Reflect.MISSING) {
                  r = Reflect.callOpt(im, new String[] {"useItemOn"}, player, world, stack, h, hit);
                }
                boolean accepted = r != null && r != Reflect.MISSING && acceptedResult(r);
                if (accepted) return true;
                Object itemResult =
                    Reflect.callOpt(
                        im, new String[] {"interactItem", "useItem"}, player, world, stack, h);
                if (itemResult == Reflect.MISSING) return accepted;
                return accepted || acceptedResult(itemResult);
              } finally {
                Reflect.callQuiet(player, new String[] {"setSneaking"}, wasSneaking);
              }
            });
    return Boolean.TRUE.equals(value);
  }

  private static boolean acceptedResult(Object result) {
    if (result == null || result == Reflect.MISSING) return false;
    if (result instanceof Boolean) return (Boolean) result;
    Object accepted =
        Reflect.callQuiet(result, new String[] {"isAccepted", "consumesAction", "isSuccess"});
    if (accepted instanceof Boolean) return (Boolean) accepted;
    String text = String.valueOf(result).toUpperCase(Locale.ROOT);
    return !text.contains("FAIL") && !text.equals("FALSE");
  }

  private static Object direction(String face) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.math.Direction",
            "net.minecraft.core.Direction",
            "net.minecraft.util.EnumFacing");
    if (cls == null) return null;
    String name = face == null ? "north" : face.toLowerCase(Locale.ROOT);
    Object byName = Reflect.callStaticQuiet(cls, new String[] {"byName", "fromName"}, name);
    if (byName != null) return byName;
    Object value = Reflect.field(cls, name.toUpperCase(Locale.ROOT));
    if (value != null) return value;
    return Reflect.callStaticQuiet(cls, new String[] {"valueOf"}, name.toUpperCase(Locale.ROOT));
  }

  private static Object hand(String name) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.Hand",
            "net.minecraft.world.InteractionHand",
            "net.minecraft.util.EnumHand");
    if (cls == null) return null;
    boolean off = "off".equalsIgnoreCase(name) || "offhand".equalsIgnoreCase(name);
    return Reflect.field(
        cls, off ? new String[] {"OFF_HAND", "OFFHAND"} : new String[] {"MAIN_HAND", "MAINHAND"});
  }

  private static Object hitResult(Object blockPos, Object direction) {
    double dx =
        Reflect.toDouble(Reflect.callQuiet(direction, new String[] {"getOffsetX", "getStepX"}), 0);
    double dy =
        Reflect.toDouble(Reflect.callQuiet(direction, new String[] {"getOffsetY", "getStepY"}), 0);
    double dz =
        Reflect.toDouble(Reflect.callQuiet(direction, new String[] {"getOffsetZ", "getStepZ"}), 0);
    double x = McAccess.posX(blockPos) + 0.5 + dx * 0.5;
    double y = McAccess.posY(blockPos) + 0.5 + dy * 0.5;
    double z = McAccess.posZ(blockPos) + 0.5 + dz * 0.5;
    Object vec =
        Reflect.construct(
            new String[] {"net.minecraft.util.math.Vec3d", "net.minecraft.world.phys.Vec3"},
            x,
            y,
            z);
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.hit.BlockHitResult", "net.minecraft.world.phys.BlockHitResult");
    if (cls == null) return null;
    Object hit = Reflect.construct(cls, vec, direction, blockPos, false);
    if (hit == null) hit = Reflect.construct(cls, vec, direction, blockPos);
    if (hit == null) hit = Reflect.construct(cls, x, y, z, false, direction, blockPos);
    return hit;
  }

  // ------------------------------------------------------------------ registries / resources /
  // reloads

  static List<String> listRegistry(Object platform, String registryId) {
    return McAccess.registryIds(registryId);
  }

  static Map<String, Object> registryEntry(Object platform, String registryId, String entryId) {
    Object registry = McAccess.registry(registryId);
    if (registry == null) return null;
    String normalized = entryId;
    Object value = McAccess.registryValue(registryId, entryId);
    if (value == null) return null;
    Object id = McAccess.identifier(entryId);
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("id", id == null ? entryId : id.toString());
    out.put("registry", registryId);
    Object raw = Reflect.callQuiet(registry, new String[] {"getRawId", "getRawID"}, value);
    if (raw == null) raw = Reflect.callQuiet(registry, new String[] {"getId"}, value);
    if (raw instanceof Number) out.put("rawId", ((Number) raw).intValue());
    out.put("type", value.getClass().getSimpleName());
    out.put("tags", McAccess.registryTags(registryId, value));
    return out;
  }

  private static Object resourceManager(Object server) {
    if (server == null) return null;
    Object manager =
        Reflect.callQuiet(
            server, new String[] {"getResourceManager", "getServerResources", "getResources"});
    if (manager == null) manager = Reflect.field(server, "resourceManager", "resources");
    return manager;
  }

  private static Object resourceId(String packType, String id) {
    if (id == null) return null;
    String path = id;
    String base =
        packType == null || packType.isBlank() ? "data" : packType.toLowerCase(Locale.ROOT);
    if (base.equals("assets")
        || base.equals("client")
        || base.equals("client_resources")
        || base.equals("resource")
        || base.equals("resources")) {
      base = "assets";
    } else {
      base = "data";
    }
    if (path.startsWith(base + "/")) path = path.substring(base.length() + 1);
    return McAccess.identifier(path);
  }

  private static Object readResourceObject(Object resource) {
    if (resource == null) return null;
    resource = Reflect.unwrapOptional(resource);
    if (resource == null) return null;
    Object reader = Reflect.callQuiet(resource, new String[] {"getReader"});
    if (reader instanceof BufferedReader) {
      return readReader((BufferedReader) reader);
    }
    Object stream = Reflect.callQuiet(resource, new String[] {"getInputStream"});
    if (stream instanceof InputStream) {
      try {
        return readReader(
            new BufferedReader(
                new InputStreamReader((InputStream) stream, StandardCharsets.UTF_8)));
      } catch (RuntimeException e) {
        return null;
      }
    }
    if (resource instanceof InputStream) {
      try {
        return readReader(
            new BufferedReader(
                new InputStreamReader((InputStream) resource, StandardCharsets.UTF_8)));
      } catch (RuntimeException e) {
        return null;
      }
    }
    return null;
  }

  private static String readReader(BufferedReader reader) {
    try {
      BufferedReader br = reader;
      StringBuilder sb = new StringBuilder();
      String line;
      while ((line = br.readLine()) != null) {
        sb.append(line).append('\n');
      }
      return sb.toString();
    } catch (Throwable e) {
      return null;
    } finally {
      try {
        if (reader != null) reader.close();
      } catch (Throwable ignored) {
        // ignore
      }
    }
  }

  static boolean hasResource(Object platform, String packType, String id) {
    Object server = McAccess.rawServer(platform);
    Object manager = resourceManager(server);
    if (manager == null) return false;
    Object rid = resourceId(packType, id);
    if (rid == null) return false;
    Object result =
        Reflect.callOpt(manager, new String[] {"getResource", "getResourceOrThrow"}, rid);
    if (result == Reflect.MISSING) return false;
    return Reflect.unwrapOptional(result) != null;
  }

  static String readResource(Object platform, String packType, String id) {
    Object server = McAccess.rawServer(platform);
    Object manager = resourceManager(server);
    if (manager == null) return null;
    Object rid = resourceId(packType, id);
    if (rid == null) return null;
    Object resource =
        Reflect.callQuiet(manager, new String[] {"getResource", "getResourceOrThrow"}, rid);
    Object text = readResourceObject(resource);
    return text == null ? null : text.toString();
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  static List<String> listResources(Object platform, String packType, String prefix) {
    Object server = McAccess.rawServer(platform);
    Object manager = resourceManager(server);
    if (manager == null) return Collections.emptyList();
    List<String> namespaces = new ArrayList<>();
    Object nsValue =
        Reflect.callQuiet(manager, new String[] {"getAllNamespaces", "listNamespaces"});
    for (Object ns : Reflect.iterable(nsValue)) {
      if (ns != null) namespaces.add(String.valueOf(ns));
    }
    if (namespaces.isEmpty()) namespaces.add("minecraft");
    List<String> out = new ArrayList<>();
    for (String namespace : namespaces) {
      Map<?, ?> found = null;
      for (String method : new String[] {"findResources", "listResources", "listResourceStacks"}) {
        List<Method> methods = Reflect.methodsNamed(manager.getClass(), method);
        for (Method m : methods) {
          if (m.getParameterCount() != 2) continue;
          Class<?>[] params = m.getParameterTypes();
          if (!params[0].isAssignableFrom(String.class)) continue;
          Object predicate = null;
          if (params[1].isInterface()) {
            Object proxy =
                Reflect.proxy(
                    params[1], (p, pm, pa) -> pm.getReturnType() == boolean.class ? true : null);
            predicate = proxy;
          }
          if (predicate == null) continue;
          try {
            m.setAccessible(true);
            Object result = m.invoke(manager, namespace, predicate);
            Object unwrapped = Reflect.unwrapOptional(result);
            if (unwrapped instanceof Map<?, ?>) {
              found = (Map<?, ?>) unwrapped;
              break;
            }
            if (unwrapped instanceof Collection<?>) {
              Map<Object, Object> map = new LinkedHashMap<>();
              for (Object o : (Collection<?>) unwrapped) map.put(o, o);
              found = map;
              break;
            }
          } catch (Throwable ignored) {
            // try next overload
          }
        }
        if (found != null) break;
      }
      if (found == null) continue;
      for (Object key : found.keySet()) {
        String full = String.valueOf(key);
        if (prefix == null || prefix.isBlank() || full.contains(prefix)) {
          out.add(full);
        }
      }
    }
    Collections.sort(out);
    return out;
  }

  // ------------------------------------------------------------------ recipes / loot / tags

  private static Object recipeManager(Object server) {
    Object manager =
        Reflect.callQuiet(server, new String[] {"getRecipeManager", "getRecipeManager"});
    if (manager == null) manager = Reflect.field(server, "recipeManager");
    return manager;
  }

  private static List<Object> recipeEntries(Object server) {
    Object manager = recipeManager(server);
    if (manager == null) return Collections.emptyList();
    Object values =
        Reflect.callQuiet(manager, new String[] {"values", "getAll", "getRecipes", "recipes"});
    if (values == null) values = Reflect.field(manager, "recipes", "byKey");
    return Reflect.iterable(values);
  }

  private static String recipeEntryId(Object entry) {
    if (entry == null) return null;
    Object id = Reflect.callOpt(entry, new String[] {"id", "getId"});
    if (id == Reflect.MISSING || id == null) id = Reflect.field(entry, "id", "key");
    if (id == null) return null;
    Object value = Reflect.callQuiet(id, new String[] {"getValue", "location", "getName"});
    return String.valueOf(value == null ? id : value);
  }

  private static Object recipeValue(Object entry) {
    if (entry == null) return null;
    Object value = Reflect.callOpt(entry, new String[] {"value", "getValue"});
    if (value == Reflect.MISSING || value == null) return entry;
    return value;
  }

  static Map<String, Object> getRecipe(Object platform, String id) {
    Object server = McAccess.rawServer(platform);
    if (server == null || id == null) return null;
    Object normalizedId = id;
    for (Object entry : recipeEntries(server)) {
      String entryId = recipeEntryId(entry);
      if (entryId == null || !entryId.equals(id)) continue;
      Object recipe = recipeValue(entry);
      if (recipe == null) continue;
      Map<String, Object> out = new LinkedHashMap<>();
      out.put("id", id);
      Object type = Reflect.callQuiet(recipe, new String[] {"getType"});
      String typeId = McAccess.registryId("recipe_type", type);
      out.put("type", typeId != null ? typeId : type == null ? null : String.valueOf(type));
      Object serializer = Reflect.callQuiet(recipe, new String[] {"getSerializer"});
      out.put("serializer", serializer == null ? null : String.valueOf(serializer));
      out.put("class", recipe.getClass().getSimpleName());
      return out;
    }
    return null;
  }

  static List<String> listRecipes(Object platform) {
    Object server = McAccess.rawServer(platform);
    if (server == null) return Collections.emptyList();
    List<String> out = new ArrayList<>();
    for (Object entry : recipeEntries(server)) {
      String id = recipeEntryId(entry);
      if (id != null) out.add(id);
    }
    Collections.sort(out);
    return out;
  }

  static Map<String, Object> getLootTable(Object platform, String id) {
    Object server = McAccess.rawServer(platform);
    if (server == null || id == null) return null;
    Object identifier = McAccess.identifier(id);
    if (identifier == null) return null;
    // Direct modern loot table registry lookup.
    Class<?> keyClass =
        Reflect.findClass(
            "net.minecraft.registry.RegistryKey", "net.minecraft.resources.ResourceKey");
    Class<?> keysClass =
        Reflect.findClass(
            "net.minecraft.registry.RegistryKeys", "net.minecraft.core.registries.Registries");
    Object lootKeyField = keysClass == null ? null : Reflect.field(keysClass, "LOOT_TABLE");
    if (keyClass != null && lootKeyField != null) {
      Object key =
          Reflect.callStaticQuiet(
              keyClass, new String[] {"of", "create"}, lootKeyField, identifier);
      if (key != null) {
        Object reloadable =
            Reflect.callOpt(
                server,
                new String[] {
                  "getReloadableRegistries", "getLootData", "getLootManager", "reloadableRegistries"
                });
        Object table =
            reloadable == null
                ? null
                : Reflect.callOpt(reloadable, new String[] {"getLootTable", "get"}, key);
        if (table == null)
          table = Reflect.callOpt(server, new String[] {"getLootTable", "getLootTableManager"});
        if (table != null && table != Reflect.MISSING) {
          boolean empty = false;
          for (String clsName :
              new String[] {
                "net.minecraft.loot.LootTable", "net.minecraft.world.level.storage.loot.LootTable"
              }) {
            Class<?> tableCls = Reflect.findClass(clsName);
            Object emptyTable = tableCls == null ? null : Reflect.field(tableCls, "EMPTY");
            if (emptyTable != null && emptyTable == table) empty = true;
          }
          if (!empty) {
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("id", id);
            Object type = Reflect.callQuiet(table, new String[] {"getType"});
            out.put("type", type == null ? "loot_table" : String.valueOf(type));
            return out;
          }
        }
      }
    }
    // Check the resource file as a version-independent existence check.
    if (hasLootResource(platform, id)) {
      Map<String, Object> out = new LinkedHashMap<>();
      out.put("id", id);
      out.put("type", "loot_table");
      return out;
    }
    return null;
  }

  private static boolean hasLootResource(Object platform, String id) {
    String path = id.contains(":") ? id : "minecraft:" + id;
    int colon = path.indexOf(':');
    String ns = path.substring(0, colon), p = path.substring(colon + 1);
    return hasResource(platform, "data", ns + ":loot_tables/" + p + ".json")
        || hasResource(platform, "data", ns + ":loot_table/" + p + ".json");
  }

  static Map<String, Object> getTags(Object platform, String registryId, String tagId) {
    Object registry = McAccess.registry(registryId);
    if (registry == null) return Collections.emptyMap();
    Map<String, Object> out = new LinkedHashMap<>();
    Object namedTags =
        Reflect.callQuiet(registry, new String[] {"streamTags", "getTags", "tagMap", "getTagMap"});
    if (namedTags == null) namedTags = Reflect.field(registry, "tags", "tagMap");
    if (namedTags instanceof Map<?, ?>) {
      for (Map.Entry<?, ?> e : ((Map<?, ?>) namedTags).entrySet()) {
        String id = String.valueOf(e.getKey());
        if (id.contains("#")) id = id.substring(id.indexOf('#') + 1);
        if (!id.contains(":")) id = "minecraft:" + id;
        if (tagId != null && !id.equals(tagId)) continue;
        Object named = e.getValue();
        out.put(id, tagEntries(registry, named));
      }
      return out;
    }
    for (Object named : Reflect.iterable(namedTags)) {
      String id = McAccess.tagId(named);
      if (id == null) continue;
      if (tagId != null && !id.equals(tagId)) continue;
      out.put(id, tagEntries(registry, named));
    }
    return out;
  }

  private static List<String> tagEntries(Object registry, Object named) {
    List<String> entries = new ArrayList<>();
    Object values =
        Reflect.callOpt(named, new String[] {"stream", "getEntries", "values", "iterator"});
    if (values == Reflect.MISSING || values == null) values = named;
    for (Object entry : Reflect.iterable(values)) {
      if (entry == null) continue;
      Object value = Reflect.callOpt(entry, new String[] {"value", "get", "unwrap"});
      if (value == Reflect.MISSING || value == null) value = entry;
      value = Reflect.unwrapOptional(value);
      if (value == null) continue;
      String id = McAccess.registryId(null, value);
      if (id == null) {
        // Direct holder/value lookup for registries accessed through the registry itself.
        id = holderId(registry, entry);
      }
      if (id == null) {
        Object namedKey = Reflect.callQuiet(entry, new String[] {"getId", "getKey", "location"});
        if (namedKey != null) id = String.valueOf(Reflect.unwrapOptional(namedKey));
      }
      if (id != null) entries.add(id);
    }
    return entries;
  }

  private static String holderId(Object registry, Object holder) {
    if (registry == null || holder == null) return null;
    Object value = Reflect.callOpt(holder, new String[] {"value", "get"});
    if (value != null && value != Reflect.MISSING) {
      value = Reflect.unwrapOptional(value);
      Object id = Reflect.callOpt(registry, new String[] {"getId", "getKey"}, value);
      if (id != null && id != Reflect.MISSING) return String.valueOf(Reflect.unwrapOptional(id));
    }
    // Last resort: holder itself may expose an id.
    Object id = Reflect.callOpt(holder, new String[] {"getKey", "getId"});
    if (id != null && id != Reflect.MISSING) {
      Object text = Reflect.callQuiet(id, new String[] {"getValue", "location"});
      return String.valueOf(text == null ? id : text);
    }
    return null;
  }

  // ------------------------------------------------------------------ chunk state / reload

  static boolean isChunkLoaded(Object platform, int chunkX, int chunkZ, String dimension) {
    Object server = McAccess.rawServer(platform);
    if (server == null) return false;
    Object value =
        McAccess.onServerThread(
            server,
            () -> {
              Object world = McAccess.serverWorld(server, dimension);
              return world != null && McAccess.chunkLoaded(world, chunkX, chunkZ);
            });
    return Boolean.TRUE.equals(value);
  }

  private static volatile boolean reloading;

  static boolean isReloading(Object platform) {
    return reloading;
  }

  static boolean startReload(Object platform) {
    Object server = McAccess.rawServer(platform);
    if (server == null || reloading) return false;
    reloading = true;
    try {
      Object result =
          Reflect.callQuiet(
              server, new String[] {"reloadResources", "reloadResourcePacks", "reload"});
      if (result instanceof java.util.concurrent.CompletableFuture<?>) {
        ((java.util.concurrent.CompletableFuture<?>) result)
            .whenComplete((v, t) -> reloading = false);
        return true;
      }
      if (result instanceof java.util.concurrent.Future<?>) {
        java.util.concurrent.Future<?> future = (java.util.concurrent.Future<?>) result;
        try {
          future.get();
        } catch (Throwable ignored) {
          // completed exceptionally or interrupted
        }
        reloading = false;
        return true;
      }
      if (result == Reflect.MISSING || result == null) {
        // Try the resource-pack collection overload.
        Object packs =
            Reflect.callQuiet(server, new String[] {"getDataPackManager", "getPackRepository"});
        Object selected =
            packs == null
                ? null
                : Reflect.callOpt(
                    packs, new String[] {"getEnabledIds", "getSelectedIds", "getSelectedPacks"});
        if (selected != null) {
          result =
              Reflect.callOpt(
                  server, new String[] {"reloadResources", "reloadResourcePacks"}, selected);
        }
      }
      if (result != Reflect.MISSING) {
        if (result instanceof java.util.concurrent.CompletableFuture<?>) {
          ((java.util.concurrent.CompletableFuture<?>) result)
              .whenComplete((v, t) -> reloading = false);
        } else {
          if (result instanceof java.util.concurrent.Future<?>) {
            try {
              ((java.util.concurrent.Future<?>) result).get();
            } catch (Throwable ignored) {
              // completed exceptionally
            }
          }
          reloading = false;
        }
        return true;
      }
      // Fall back to the vanilla reload command when direct reload is unavailable.
      CommandResult cmd = runCommandCaptured(server, "reload", null);
      reloading = false;
      return cmd.success();
    } catch (RuntimeException e) {
      reloading = false;
      return false;
    }
  }
}
