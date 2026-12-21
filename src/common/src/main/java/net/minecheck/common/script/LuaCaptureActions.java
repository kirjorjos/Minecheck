package net.minecheck.common.script;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecheck.platform.api.CommandLine;
import net.minecheck.platform.api.CommandResult;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Command output, chat and log capture actions (#531). */
final class LuaCaptureActions {

  private LuaCaptureActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    minecheck.set("lastCommandOutput", new GetLastCommandOutput(api));
    LuaTable chat = new LuaTable();
    chat.set("waitFor", new ChatWaitFor(api));
    chat.set("get", new ChatGet(api));
    chat.set("send", new ChatSend(api));
    chat.set("clear", new ClearChat(api));
    minecheck.set("chat", chat);
    LuaTable logs = new LuaTable();
    logs.set("tail", new LogsTail(api));
    logs.set("find", new LogsFind(api));
    logs.set("waitFor", new LogsWaitFor(api));
    logs.set("clear", new LogsClear(api));
    minecheck.set("logs", logs);
    clientSide.set("getChat", new ChatGet(api));
    clientSide.set("clearChat", new ClearChat(api));
    clientSide.set("chat", new ClientChatSend(api));
    serverSide.set("runCommandAs", new RunCommandAs(api));
  }

  static final class GetLastCommandOutput extends VarArgFunction {
    private final LuaApiContext api;

    GetLastCommandOutput(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      CommandResult result = api.lastCommandOutput;
      if (result == null) {
        return LuaValue.NIL;
      }
      LuaTable t = LuaApiContext.commandResultToLua(result);
      LuaTable lines = LuaApiContext.linesToLua(result.output());
      for (int i = 1; i <= lines.length(); i++) {
        t.set(i, lines.get(i));
      }
      return t;
    }
  }

  static final class RunCommandAs extends VarArgFunction {
    private final LuaApiContext api;

    RunCommandAs(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String player = args.arg1().checkjstring();
      String command = args.arg(2).checkjstring();
      boolean capture =
          args.arg(3).istable()
              ? args.arg(3).checktable().get("capture").optboolean(true)
              : args.arg(3).optboolean(false);
      try {
        CommandResult result = api.server.runCommandCaptured(command, player);
        api.lastCommandOutput = result;
        if (!capture) {
          return LuaValue.valueOf(result.result());
        }
        return LuaApiContext.commandResultToLua(result);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("runCommandAs", e);
      }
    }
  }

  private static int maxLines(Varargs args, int defaultMax) {
    LuaValue arg = args.arg1();
    if (arg.istable()) {
      LuaTable t = arg.checktable();
      LuaValue v = t.get("limit");
      if (v.isnil()) {
        v = t.get("max");
      }
      return v.optint(defaultMax);
    }
    return arg.optint(defaultMax);
  }

  static final class ChatGet extends VarArgFunction {
    private final LuaApiContext api;

    ChatGet(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      int max = maxLines(args, 1000);
      try {
        List<CommandLine> lines =
            api.callOnClientThread(() -> api.client.getChat(max <= 0 ? 1000 : max));
        LuaTable out = LuaApiContext.linesToLua(lines);
        if (args.arg1().istable() && args.arg1().checktable().get("plain").optboolean(false)) {
          LuaTable plain = new LuaTable();
          int i = 1;
          for (CommandLine line : lines) {
            plain.set(i++, LuaValue.valueOf(line.text()));
          }
          return plain;
        }
        return out;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getChat", e);
      }
    }
  }

  static final class ClearChat extends VarArgFunction {
    private final LuaApiContext api;

    ClearChat(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        api.onClientThread(api.client::clearChat);
        return LuaValue.TRUE;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("clearChat", e);
      }
    }
  }

  static final class ClientChatSend extends VarArgFunction {
    private final LuaApiContext api;

    ClientChatSend(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String text = args.arg1().checkjstring();
      try {
        return LuaValue.valueOf(api.callOnClientThread(() -> api.client.sendChatMessage(text)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("chat", e);
      }
    }
  }

  static final class ChatSend extends VarArgFunction {
    private final LuaApiContext api;

    ChatSend(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String text = args.arg1().checkjstring();
      if (api.client != null) {
        return new ClientChatSend(api).invoke(args);
      }
      api.requireServer();
      api.server.runCommand("say " + text);
      return LuaValue.TRUE;
    }
  }

  static boolean matchesText(String pattern, String text) {
    if (text == null) {
      return false;
    }
    if (pattern.startsWith("/") && pattern.length() > 1 && pattern.endsWith("/")) {
      try {
        return java.util.regex.Pattern.compile(pattern.substring(1, pattern.length() - 1))
            .matcher(text)
            .find();
      } catch (RuntimeException e) {
        return text.contains(pattern);
      }
    }
    return text.contains(pattern);
  }

  static final class ChatWaitFor extends VarArgFunction {
    private final LuaApiContext api;

    ChatWaitFor(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      LuaValue matcher = args.arg1();
      long deadline = api.deadline(args, 2);
      while (true) {
        List<CommandLine> lines = api.callOnClientThread(() -> api.client.getChat(2000));
        for (CommandLine line : lines) {
          if (matches(matcher, line)) {
            return LuaApiContext.lineToLua(line);
          }
        }
        if (api.clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        api.globals.yield(LuaValue.NIL);
      }
    }

    private static boolean matches(LuaValue matcher, CommandLine line) {
      if (matcher.isfunction()) {
        LuaFunction fn = matcher.checkfunction();
        LuaTable table = LuaApiContext.lineToLua(line);
        return fn.call(table).arg1().toboolean();
      }
      return matchesText(matcher.checkjstring(), line.text());
    }
  }

  private static Path logFile(LuaApiContext api, String kind) {
    net.minecheck.platform.api.ConfigDirProvider config = api.services.configDir();
    Path dir = config == null ? null : config.getConfigDirectory();
    Path gameDir = dir == null ? null : dir.toAbsolutePath().normalize().getParent();
    if (gameDir == null) {
      throw new LuaError("logs: this side has no game directory");
    }
    Path logs = gameDir.resolve("logs");
    String k = kind == null || kind.isBlank() ? "client" : kind.trim();
    String lower = k.toLowerCase(Locale.ROOT);
    List<Path> candidates = new ArrayList<>();
    if (lower.endsWith(".log")) {
      candidates.add(logs.resolve(k));
    } else {
      candidates.add(logs.resolve(lower + ".log"));
      candidates.add(logs.resolve(lower + "-client.log"));
      candidates.add(logs.resolve(lower + "-server.log"));
      if (lower.equals("startup")) {
        candidates.add(logs.resolve("latest.log"));
      }
      candidates.add(logs.resolve("latest.log"));
    }
    for (Path candidate : candidates) {
      if (Files.isRegularFile(candidate)) {
        return candidate;
      }
    }
    // Fall back to the most recently modified log under logs/.
    if (Files.isDirectory(logs)) {
      Path newest = null;
      long newestTime = Long.MIN_VALUE;
      try (java.util.stream.Stream<Path> stream = Files.list(logs)) {
        for (Iterator<Path> it = stream.iterator(); it.hasNext(); ) {
          Path candidate = it.next();
          if (!Files.isRegularFile(candidate)
              || !candidate.getFileName().toString().endsWith(".log")) {
            continue;
          }
          long modified = Files.getLastModifiedTime(candidate).toMillis();
          if (modified > newestTime) {
            newest = candidate;
            newestTime = modified;
          }
        }
      } catch (IOException e) {
        return candidates.get(0);
      }
      if (newest != null) {
        return newest;
      }
    }
    return candidates.get(0);
  }

  static List<String> readLogLines(LuaApiContext api, String kind) {
    Path file = logFile(api, kind);
    if (!Files.isRegularFile(file)) {
      return Collections.emptyList();
    }
    try {
      return Files.readAllLines(file, StandardCharsets.UTF_8);
    } catch (IOException e) {
      return Collections.emptyList();
    }
  }

  static final class LogsTail extends VarArgFunction {
    private final LuaApiContext api;

    LogsTail(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String kind = args.arg1().isnil() ? "client" : args.arg1().checkjstring();
      int n = args.arg(2).optint(50);
      if (n < 0) {
        n = 0;
      }
      List<String> lines = readLogLines(api, kind);
      int from = Math.max(0, lines.size() - n);
      LuaTable out = new LuaTable();
      int i = 1;
      for (String line : lines.subList(from, lines.size())) {
        out.set(i++, LuaValue.valueOf(line));
      }
      return out;
    }
  }

  static final class LogsFind extends VarArgFunction {
    private final LuaApiContext api;

    LogsFind(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String kind = args.arg1().isnil() ? "client" : args.arg1().checkjstring();
      LuaValue matcher = args.arg(2);
      List<String> lines = readLogLines(api, kind);
      LuaTable out = new LuaTable();
      int i = 1;
      for (String line : lines) {
        if (lineMatches(matcher, line)) {
          out.set(i++, LuaValue.valueOf(line));
        }
      }
      return out;
    }
  }

  static boolean lineMatches(LuaValue matcher, String line) {
    if (matcher.isfunction()) {
      return matcher.checkfunction().call(LuaValue.valueOf(line)).arg1().toboolean();
    }
    return matchesText(matcher.checkjstring(), line);
  }

  static final class LogsWaitFor extends VarArgFunction {
    private final LuaApiContext api;

    LogsWaitFor(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String kind = args.arg1().isnil() ? "client" : args.arg1().checkjstring();
      LuaValue matcher = args.arg(2);
      long deadline = api.deadline(args, 3);
      String key = kind.toLowerCase(Locale.ROOT);
      while (true) {
        List<String> lines = readLogLines(api, kind);
        int offset = api.logOffsets.getOrDefault(key, 0);
        if (offset > lines.size()) {
          offset = 0;
        }
        for (int i = offset; i < lines.size(); i++) {
          if (lineMatches(matcher, lines.get(i))) {
            api.logOffsets.put(key, i + 1);
            return LuaValue.valueOf(lines.get(i));
          }
        }
        if (api.clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        api.globals.yield(LuaValue.NIL);
      }
    }
  }

  static final class LogsClear extends VarArgFunction {
    private final LuaApiContext api;

    LogsClear(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String kind = args.arg1().isnil() ? "client" : args.arg1().checkjstring();
      String key = kind.toLowerCase(Locale.ROOT);
      api.logOffsets.put(key, readLogLines(api, kind).size());
      return LuaValue.TRUE;
    }
  }
}
