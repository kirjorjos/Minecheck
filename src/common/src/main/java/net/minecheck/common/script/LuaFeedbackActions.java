package net.minecheck.common.script;

import java.util.List;
import net.minecheck.platform.api.ParticleInfo;
import net.minecheck.platform.api.SoundInfo;
import net.minecheck.platform.api.TitleInfo;
import net.minecheck.platform.api.ToastInfo;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Client feedback, sounds, particles and atlas inspection (#537). */
final class LuaFeedbackActions {

  private LuaFeedbackActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    clientSide.set("getToasts", new GetToasts(api));
    clientSide.set("waitForToast", new WaitForToast(api));
    clientSide.set("getActionBar", new GetActionBar(api));
    clientSide.set("getTitle", new GetTitle(api));
    clientSide.set("getDebugInfo", new GetDebugInfo(api));
    clientSide.set("getActivePostShader", new GetActivePostShader(api));
    clientSide.set("getPlayingSounds", new GetPlayingSounds(api));
    clientSide.set("getSoundEvents", new GetSoundEvents(api));
    clientSide.set("playSound", new PlaySound(api));
    clientSide.set("getParticles", new GetParticles(api));
    clientSide.set("countParticles", new CountParticles(api));
    clientSide.set("getAtlasSprites", new GetAtlasSprites(api));
    clientSide.set("hasAtlasSprite", new HasAtlasSprite(api));
  }

  static final class GetToasts extends VarArgFunction {
    private final LuaApiContext api;

    GetToasts(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        List<ToastInfo> toasts = api.callOnClientThread(api.client::getToasts);
        LuaTable out = new LuaTable();
        int i = 1;
        for (ToastInfo toast : toasts) {
          out.set(i++, LuaApiContext.toastToLua(toast));
        }
        return out;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getToasts", e);
      }
    }
  }

  static boolean toastMatches(LuaValue matcher, ToastInfo toast) {
    LuaTable table = LuaApiContext.toastToLua(toast);
    if (matcher.isfunction()) {
      return matcher.checkfunction().call(table).arg1().toboolean();
    }
    String wanted = matcher.checkjstring().toLowerCase();
    return (toast.id() != null && toast.id().toLowerCase().contains(wanted))
        || (toast.type() != null && toast.type().toLowerCase().contains(wanted))
        || (toast.title() != null && toast.title().toLowerCase().contains(wanted))
        || (toast.text() != null && toast.text().toLowerCase().contains(wanted));
  }

  static final class WaitForToast extends VarArgFunction {
    private final LuaApiContext api;

    WaitForToast(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      LuaValue matcher = args.arg1();
      long deadline = api.deadline(args, 2);
      while (true) {
        List<ToastInfo> toasts = api.callOnClientThread(api.client::getToasts);
        for (ToastInfo toast : toasts) {
          if (matcher.isnil() || toastMatches(matcher, toast)) {
            return LuaApiContext.toastToLua(toast);
          }
        }
        if (api.clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        api.globals.yield(LuaValue.NIL);
      }
    }
  }

  static final class GetActionBar extends VarArgFunction {
    private final LuaApiContext api;

    GetActionBar(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String text = api.callOnClientThread(api.client::getActionBar);
      return text == null ? LuaValue.NIL : LuaValue.valueOf(text);
    }
  }

  static final class GetTitle extends VarArgFunction {
    private final LuaApiContext api;

    GetTitle(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      TitleInfo title = api.callOnClientThread(api.client::getTitle);
      LuaTable t = LuaApiContext.titleToLua(title);
      return t == null ? LuaValue.NIL : t;
    }
  }

  static final class GetDebugInfo extends VarArgFunction {
    private final LuaApiContext api;

    GetDebugInfo(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      return LuaApiContext.stringsToLua(api.callOnClientThread(api.client::getDebugInfo));
    }
  }

  static final class GetActivePostShader extends VarArgFunction {
    private final LuaApiContext api;

    GetActivePostShader(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String shader = api.callOnClientThread(api.client::getActivePostShader);
      return shader == null ? LuaValue.NIL : LuaValue.valueOf(shader);
    }
  }

  static final class GetPlayingSounds extends VarArgFunction {
    private final LuaApiContext api;

    GetPlayingSounds(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      List<SoundInfo> sounds = api.callOnClientThread(api.client::getPlayingSounds);
      LuaTable out = new LuaTable();
      int i = 1;
      for (SoundInfo sound : sounds) {
        out.set(i++, LuaApiContext.soundToLua(sound));
      }
      return out;
    }
  }

  static final class GetSoundEvents extends VarArgFunction {
    private final LuaApiContext api;

    GetSoundEvents(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      return LuaApiContext.stringsToLua(api.callOnClientThread(api.client::getSoundEvents));
    }
  }

  static final class PlaySound extends VarArgFunction {
    private final LuaApiContext api;

    PlaySound(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String id = args.arg1().checkjstring();
      double x;
      double y;
      double z;
      if (args.arg(2).istable()) {
        double[] pos = LuaApiContext.parsePos(args.arg(2));
        x = pos[0];
        y = pos[1];
        z = pos[2];
      } else {
        x = args.arg(2).optdouble(0);
        y = args.arg(3).optdouble(0);
        z = args.arg(4).optdouble(0);
      }
      double volume = args.arg(5).optdouble(1.0);
      double pitch = args.arg(6).optdouble(1.0);
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(() -> api.client.playSound(id, x, y, z, volume, pitch)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("playSound", e);
      }
    }
  }

  static final class GetParticles extends VarArgFunction {
    private final LuaApiContext api;

    GetParticles(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String filter = args.arg1().isnil() ? null : args.arg(1).optjstring(null);
      List<ParticleInfo> particles = api.callOnClientThread(api.client::getParticles);
      LuaTable out = new LuaTable();
      int i = 1;
      for (ParticleInfo particle : particles) {
        if (filter == null || filter.equals(particle.id())) {
          out.set(i++, LuaApiContext.particleToLua(particle));
        }
      }
      return out;
    }
  }

  static final class CountParticles extends VarArgFunction {
    private final LuaApiContext api;

    CountParticles(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String filter = args.arg1().isstring() ? args.arg1().checkjstring() : null;
      double[] center = args.arg(2).istable() ? LuaApiContext.parsePos(args.arg(2)) : null;
      double radius = args.arg(3).optdouble(8.0);
      List<ParticleInfo> particles = api.callOnClientThread(api.client::getParticles);
      int count = 0;
      for (ParticleInfo particle : particles) {
        if (filter != null && !filter.equals(particle.id())) {
          continue;
        }
        if (center != null) {
          double dx = particle.x() - center[0];
          double dy = particle.y() - center[1];
          double dz = particle.z() - center[2];
          if (dx * dx + dy * dy + dz * dz > radius * radius) {
            continue;
          }
        }
        count++;
      }
      return LuaValue.valueOf(count);
    }
  }

  static final class GetAtlasSprites extends VarArgFunction {
    private final LuaApiContext api;

    GetAtlasSprites(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      return LuaApiContext.stringsToLua(api.callOnClientThread(api.client::getAtlasSprites));
    }
  }

  static final class HasAtlasSprite extends VarArgFunction {
    private final LuaApiContext api;

    HasAtlasSprite(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String id = args.arg1().checkjstring();
      return LuaValue.valueOf(api.callOnClientThread(() -> api.client.hasAtlasSprite(id)));
    }
  }
}
