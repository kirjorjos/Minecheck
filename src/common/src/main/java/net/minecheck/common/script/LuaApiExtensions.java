package net.minecheck.common.script;

import org.luaj.vm2.LuaTable;

/** Registers the extended Lua action groups added for the harness API issues. */
final class LuaApiExtensions {

  private LuaApiExtensions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    LuaCaptureActions.register(api, minecheck, clientSide, serverSide);
    LuaPlayerActions.register(api, minecheck, clientSide, serverSide);
    LuaEntityActions.register(api, minecheck, clientSide, serverSide);
    LuaBlockActions.register(api, minecheck, clientSide, serverSide);
    LuaInteractionActions.register(api, minecheck, clientSide, serverSide);
    LuaFeedbackActions.register(api, minecheck, clientSide, serverSide);
    LuaViewerActions.register(api, minecheck, clientSide, serverSide);
    LuaChannelActions.register(api, minecheck, clientSide, serverSide);
    LuaServerQueryActions.register(api, minecheck, clientSide, serverSide);
    LuaClockActions.register(api, minecheck, clientSide, serverSide);
  }
}
