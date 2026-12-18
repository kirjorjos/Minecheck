//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 || 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.gl;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecheck.platform.api.ProgressSnapshot;
import net.minecheck.platform.api.ProgressState;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/**
 * Draws the logical frame into the physical window backbuffer and paints the view-only progress
 * overlay on top of it.
 *
 * <p>This is intentionally raw OpenGL: the present happens after Minecraft has finished its own
 * render pass, and the overlay must never touch the logical framebuffer that captures read.
 */
public final class GameWindowGl {

  private static final int GL_FRAMEBUFFER = 0x8D40;
  private static final int GL_FRAMEBUFFER_BINDING = 0x8CA6;
  private static final int GL_CURRENT_PROGRAM = 0x8B8D;
  private static final int GL_VERTEX_ARRAY_BINDING = 0x85B5;
  private static final int GL_ARRAY_BUFFER_BINDING = 0x8894;
  private static final int GL_ACTIVE_TEXTURE = 0x84E0;
  private static final int GL_TEXTURE_BINDING_2D = 0x8069;
  private static final int GL_DEPTH_TEST = 0x0B71;
  private static final int GL_BLEND = 0x0BE2;
  private static final int GL_SCISSOR_TEST = 0x0C11;
  private static final int GL_CULL_FACE = 0x0B44;
  private static final int GL_COLOR_WRITEMASK = 0x0C23;
  private static final int GL_DEPTH_WRITEMASK = 0x0B72;
  private static final int GL_BLEND_SRC_RGB = 0x80C9;
  private static final int GL_BLEND_DST_RGB = 0x80C8;
  private static final int GL_BLEND_SRC_ALPHA = 0x80CB;
  private static final int GL_BLEND_DST_ALPHA = 0x80CA;
  private static final int GL_COLOR_BUFFER_BIT = 0x4000;
  private static final int GL_TEXTURE0 = 0x84C0;
  private static final int GL_TEXTURE_2D = 0x0DE1;
  private static final int GL_ARRAY_BUFFER = 0x8892;
  private static final int GL_DYNAMIC_DRAW = 0x88E8;
  private static final int GL_FLOAT = 0x1406;
  private static final int GL_TRIANGLES = 0x0004;
  private static final int GL_VERTEX_SHADER = 0x8B31;
  private static final int GL_FRAGMENT_SHADER = 0x8B30;
  private static final int GL_COMPILE_STATUS = 0x8B81;
  private static final int GL_LINK_STATUS = 0x8B82;
  private static final int GL_LINEAR = 0x2601;
  private static final int GL_CLAMP_TO_EDGE = 0x812F;
  private static final int GL_TEXTURE_MIN_FILTER = 0x2801;
  private static final int GL_TEXTURE_MAG_FILTER = 0x2800;
  private static final int GL_TEXTURE_WRAP_S = 0x2802;
  private static final int GL_TEXTURE_WRAP_T = 0x2803;
  private static final int GL_CONTEXT_PROFILE_MASK = 0x9126;
  private static final int GL_CONTEXT_CORE_PROFILE_BIT = 1;

  private static final int FLOAT_BYTES = 4;
  private static final int FLOATS_PER_VERTEX = 8;
  private static final int FLOATS_PER_QUAD = FLOATS_PER_VERTEX * 6;

  private static int program;
  private static int vao;
  private static int vbo;
  private static int viewportUniform = -1;
  private static int useTextureUniform = -1;
  private static FloatBuffer vertexBuffer;
  private static boolean shaderFailed;
  private static int contextProfile;
  private static boolean framebufferChecked;
  private static boolean framebufferBindable;
  private static boolean framebufferExtBinding;

  private GameWindowGl() {}

  /**
   * Presents {@code textureId} into the window backbuffer, aspect-fitted and letterboxed, then
   * paints the progress overlay when {@code overlay} is on.
   *
   * @return whether the frame was presented; {@code false} lets the caller keep its own blit
   */
  public static boolean present(
      int textureId,
      int sourceWidth,
      int sourceHeight,
      int windowWidth,
      int windowHeight,
      boolean overlay) {
    if (textureId == 0 || sourceWidth <= 0 || sourceHeight <= 0) {
      return false;
    }
    if (windowWidth <= 0 || windowHeight <= 0) {
      windowWidth = Math.max(1, sourceWidth);
      windowHeight = Math.max(1, sourceHeight);
    }
    if (shaderFailed) {
      return false;
    }
    boolean legacy = legacyContext();

    int[] viewport = new int[4];
    int[] previousInt = new int[1];
    getIntegerv(GL11.GL_VIEWPORT, viewport);
    int previousFramebuffer = 0;
    if (framebufferBindable()) {
      getIntegerv(GL_FRAMEBUFFER_BINDING, previousInt);
      previousFramebuffer = previousInt[0];
    }
    getIntegerv(GL_CURRENT_PROGRAM, previousInt);
    int previousProgram = previousInt[0];
    int previousVao = 0;
    if (!legacy) {
      getIntegerv(GL_VERTEX_ARRAY_BINDING, previousInt);
      previousVao = previousInt[0];
    }
    getIntegerv(GL_ARRAY_BUFFER_BINDING, previousInt);
    int previousArrayBuffer = previousInt[0];
    getIntegerv(GL_ACTIVE_TEXTURE, previousInt);
    int previousActiveTexture = previousInt[0];

    boolean depthTest = GL11.glIsEnabled(GL_DEPTH_TEST);
    boolean blend = GL11.glIsEnabled(GL_BLEND);
    boolean scissor = GL11.glIsEnabled(GL_SCISSOR_TEST);
    boolean cull = GL11.glIsEnabled(GL_CULL_FACE);

    int[] previousBlend = new int[4];
    getIntegerv(GL_BLEND_SRC_RGB, previousInt);
    previousBlend[0] = previousInt[0];
    getIntegerv(GL_BLEND_DST_RGB, previousInt);
    previousBlend[1] = previousInt[0];
    getIntegerv(GL_BLEND_SRC_ALPHA, previousInt);
    previousBlend[2] = previousInt[0];
    getIntegerv(GL_BLEND_DST_ALPHA, previousInt);
    previousBlend[3] = previousInt[0];

    ByteBuffer previousColorMask = BufferUtils.createByteBuffer(4);
    getBooleanv(GL_COLOR_WRITEMASK, previousColorMask);
    ByteBuffer previousDepthMask = BufferUtils.createByteBuffer(1);
    getBooleanv(GL_DEPTH_WRITEMASK, previousDepthMask);

    float[] previousClear = new float[4];
    getFloatv(GL11.GL_COLOR_CLEAR_VALUE, previousClear);

    GL13.glActiveTexture(GL_TEXTURE0);
    getIntegerv(GL_TEXTURE_BINDING_2D, previousInt);
    int previousTexture = previousInt[0];
    int[] previousMinFilter = new int[1];
    int[] previousMagFilter = new int[1];
    int[] previousWrapS = new int[1];
    int[] previousWrapT = new int[1];
    boolean textureParamsSaved = false;
    boolean attribsEnabled = false;

    try {
      if (!ensureResources(legacy)) {
        return false;
      }

      bindFramebuffer(GL_FRAMEBUFFER, 0);
      GL11.glViewport(0, 0, windowWidth, windowHeight);
      GL11.glDisable(GL_DEPTH_TEST);
      GL11.glDisable(GL_SCISSOR_TEST);
      GL11.glDisable(GL_CULL_FACE);
      GL11.glDisable(GL_BLEND);
      GL11.glColorMask(true, true, true, true);
      GL11.glDepthMask(true);
      GL11.glClearColor(0f, 0f, 0f, 1f);
      GL11.glClear(GL_COLOR_BUFFER_BIT);

      GL20.glUseProgram(program);
      GL20.glUniform2f(viewportUniform, (float) windowWidth, (float) windowHeight);

      float fitScale = Math.min(windowWidth / (float) sourceWidth,
          windowHeight / (float) sourceHeight);
      int fitWidth = Math.max(1, Math.round(sourceWidth * fitScale));
      int fitHeight = Math.max(1, Math.round(sourceHeight * fitScale));
      int fitX = (windowWidth - fitWidth) / 2;
      int fitY = (windowHeight - fitHeight) / 2;

      GL13.glActiveTexture(GL_TEXTURE0);
      GL11.glBindTexture(GL_TEXTURE_2D, textureId);
      getTexParameteriv(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, previousMinFilter);
      getTexParameteriv(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, previousMagFilter);
      getTexParameteriv(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, previousWrapS);
      getTexParameteriv(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, previousWrapT);
      textureParamsSaved = true;
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
      GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);

      if (!legacy) {
        GL30.glBindVertexArray(vao);
      }
      GL15.glBindBuffer(GL_ARRAY_BUFFER, vbo);
      if (legacy) {
        int stride = FLOATS_PER_VERTEX * FLOAT_BYTES;
        GL20.glEnableVertexAttribArray(0);
        GL20.glEnableVertexAttribArray(1);
        GL20.glEnableVertexAttribArray(2);
        attribsEnabled = true;
        GL20.glVertexAttribPointer(0, 2, GL_FLOAT, false, stride, 0L);
        GL20.glVertexAttribPointer(1, 2, GL_FLOAT, false, stride, 2L * FLOAT_BYTES);
        GL20.glVertexAttribPointer(2, 4, GL_FLOAT, false, stride, 4L * FLOAT_BYTES);
      }

      GL20.glUniform1i(useTextureUniform, 1);
      FloatBuffer quad = ensureBuffer(FLOATS_PER_QUAD);
      putVertex(quad, fitX, fitY, 0f, 1f, 1f, 1f, 1f, 1f);
      putVertex(quad, fitX + fitWidth, fitY, 1f, 1f, 1f, 1f, 1f, 1f);
      putVertex(quad, fitX + fitWidth, fitY + fitHeight, 1f, 0f, 1f, 1f, 1f, 1f);
      putVertex(quad, fitX, fitY, 0f, 1f, 1f, 1f, 1f, 1f);
      putVertex(quad, fitX + fitWidth, fitY + fitHeight, 1f, 0f, 1f, 1f, 1f, 1f);
      putVertex(quad, fitX, fitY + fitHeight, 0f, 0f, 1f, 1f, 1f, 1f);
      quad.flip();
      GL15.glBufferData(GL_ARRAY_BUFFER, quad, GL_DYNAMIC_DRAW);
      GL11.glDrawArrays(GL_TRIANGLES, 0, 6);

      ProgressSnapshot snapshot = overlay ? ProgressState.current() : null;
      if (snapshot != null && snapshot.kind() != ProgressSnapshot.Kind.IDLE) {
        List<float[]> vertices = new ArrayList<float[]>();
        paintProgress(vertices, snapshot, fitX, fitY, fitWidth, fitHeight);
        if (!vertices.isEmpty()) {
          FloatBuffer buffer = ensureBuffer(vertices.size() * FLOATS_PER_VERTEX);
          for (int i = 0; i < vertices.size(); i++) {
            float[] v = vertices.get(i);
            buffer.put(v);
          }
          buffer.flip();
          GL11.glEnable(GL_BLEND);
          GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
          GL20.glUniform1i(useTextureUniform, 0);
          GL15.glBufferData(GL_ARRAY_BUFFER, buffer, GL_DYNAMIC_DRAW);
          GL11.glDrawArrays(GL_TRIANGLES, 0, vertices.size());
          GL11.glDisable(GL_BLEND);
        }
      }
      return true;
    } finally {
      if (attribsEnabled) {
        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);
        GL20.glDisableVertexAttribArray(2);
      }
      GL20.glUseProgram(previousProgram);
      if (!legacy) {
        GL30.glBindVertexArray(previousVao);
      }
      GL15.glBindBuffer(GL_ARRAY_BUFFER, previousArrayBuffer);
      if (textureParamsSaved) {
        GL11.glBindTexture(GL_TEXTURE_2D, textureId);
        GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, previousMinFilter[0]);
        GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, previousMagFilter[0]);
        GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, previousWrapS[0]);
        GL11.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, previousWrapT[0]);
      }
      GL11.glBindTexture(GL_TEXTURE_2D, previousTexture);
      GL13.glActiveTexture(previousActiveTexture);
      bindFramebuffer(GL_FRAMEBUFFER, previousFramebuffer);
      GL11.glViewport(viewport[0], viewport[1], viewport[2], viewport[3]);
      if (depthTest) {
        GL11.glEnable(GL_DEPTH_TEST);
      } else {
        GL11.glDisable(GL_DEPTH_TEST);
      }
      if (blend) {
        GL11.glEnable(GL_BLEND);
      } else {
        GL11.glDisable(GL_BLEND);
      }
      GL14.glBlendFuncSeparate(
          previousBlend[0], previousBlend[1], previousBlend[2], previousBlend[3]);
      if (scissor) {
        GL11.glEnable(GL_SCISSOR_TEST);
      } else {
        GL11.glDisable(GL_SCISSOR_TEST);
      }
      if (cull) {
        GL11.glEnable(GL_CULL_FACE);
      } else {
        GL11.glDisable(GL_CULL_FACE);
      }
      GL11.glColorMask(
          previousColorMask.get(0) != 0,
          previousColorMask.get(1) != 0,
          previousColorMask.get(2) != 0,
          previousColorMask.get(3) != 0);
      GL11.glDepthMask(previousDepthMask.get(0) != 0);
      GL11.glClearColor(previousClear[0], previousClear[1], previousClear[2], previousClear[3]);
    }
  }

  private static boolean supportsCoreFramebuffer() {
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
    org.lwjgl.opengl.ContextCapabilities capabilities = org.lwjgl.opengl.GLContext.getCapabilities();
//?} else {
    org.lwjgl.opengl.GLCapabilities capabilities = org.lwjgl.opengl.GL.getCapabilities();
//?}
    return capabilities.OpenGL30 || capabilities.GL_ARB_framebuffer_object;
  }

  private static boolean supportsExtFramebuffer() {
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
    return org.lwjgl.opengl.GLContext.getCapabilities().GL_EXT_framebuffer_object;
//?} else {
    return org.lwjgl.opengl.GL.getCapabilities().GL_EXT_framebuffer_object;
//?}
  }

  private static void getIntegerv(int pname, int[] values) {
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
    java.nio.IntBuffer buffer = BufferUtils.createIntBuffer(Math.max(16, values.length));
    GL11.glGetInteger(pname, buffer);
    for (int i = 0; i < values.length; i++) {
      values[i] = buffer.get(i);
    }
//?} else {
    GL11.glGetIntegerv(pname, values);
//?}
  }

  private static void getBooleanv(int pname, ByteBuffer values) {
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
    int length = values.capacity();
    ByteBuffer buffer = BufferUtils.createByteBuffer(Math.max(16, length));
    GL11.glGetBoolean(pname, buffer);
    for (int i = 0; i < length; i++) {
      values.put(i, buffer.get(i));
    }
//?} else {
    GL11.glGetBooleanv(pname, values);
//?}
  }

  private static void getFloatv(int pname, float[] values) {
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
    FloatBuffer buffer = BufferUtils.createFloatBuffer(Math.max(16, values.length));
    GL11.glGetFloat(pname, buffer);
    for (int i = 0; i < values.length; i++) {
      values[i] = buffer.get(i);
    }
//?} else {
    GL11.glGetFloatv(pname, values);
//?}
  }

  private static void getTexParameteriv(int target, int pname, int[] values) {
//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
    java.nio.IntBuffer buffer = BufferUtils.createIntBuffer(Math.max(16, values.length));
    GL11.glGetTexParameter(target, pname, buffer);
    for (int i = 0; i < values.length; i++) {
      values[i] = buffer.get(i);
    }
//?} else {
    GL11.glGetTexParameteriv(target, pname, values);
//?}
  }

  /**
   * Whether the context exposes a framebuffer-bind entry point. OpenGL 2.1 contexts on macOS and
   * older Windows drivers have only the EXT variant or none at all; binding through GL 3.0 there is
   * a no-op that raises GL_INVALID_OPERATION.
   */
  private static boolean framebufferBindable() {
    if (!framebufferChecked) {
      framebufferChecked = true;
      if (supportsCoreFramebuffer()) {
        framebufferBindable = true;
      } else if (supportsExtFramebuffer()) {
        framebufferBindable = true;
        framebufferExtBinding = true;
      }
    }
    return framebufferBindable;
  }

  private static void bindFramebuffer(int target, int framebuffer) {
    if (!framebufferBindable()) {
      return;
    }
    if (framebufferExtBinding) {
      EXTFramebufferObject.glBindFramebufferEXT(target, framebuffer);
    } else {
      GL30.glBindFramebuffer(target, framebuffer);
    }
  }

  private static boolean legacyContext() {
    if (contextProfile != 0) {
      return contextProfile == 1;
    }
    String version = GL11.glGetString(GL11.GL_VERSION);
    boolean core = false;
    if (version != null) {
      String[] parts = version.trim().split("[.\\s-]", 3);
      try {
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        if (major > 3 || (major == 3 && minor >= 2)) {
          core = GL11.glGetInteger(GL_CONTEXT_PROFILE_MASK) == GL_CONTEXT_CORE_PROFILE_BIT;
        }
      } catch (NumberFormatException ignored) {
        core = false;
      }
    }
    contextProfile = core ? 2 : 1;
    return !core;
  }

  private static boolean ensureResources(boolean legacy) {
    if (program != 0) {
      return true;
    }
    if (shaderFailed) {
      return false;
    }
    String vertexSource =
        (legacy ? "#version 110\n" : "#version 150 core\n")
            + (legacy ? "attribute vec2 aPos;\n" : "in vec2 aPos;\n")
            + (legacy ? "attribute vec2 aUV;\n" : "in vec2 aUV;\n")
            + (legacy ? "attribute vec4 aColor;\n" : "in vec4 aColor;\n")
            + "uniform vec2 uViewport;\n"
            + (legacy ? "varying vec2 vUV;\n" : "out vec2 vUV;\n")
            + (legacy ? "varying vec4 vColor;\n" : "out vec4 vColor;\n")
            + "void main() {\n"
            + "  vec2 ndc = vec2(aPos.x / uViewport.x * 2.0 - 1.0,"
            + " 1.0 - aPos.y / uViewport.y * 2.0);\n"
            + "  gl_Position = vec4(ndc, 0.0, 1.0);\n"
            + "  vUV = aUV;\n"
            + "  vColor = aColor;\n"
            + "}\n";
    String fragmentSource =
        (legacy ? "#version 110\n" : "#version 150 core\n")
            + "uniform sampler2D uTex;\n"
            + "uniform int uUseTexture;\n"
            + (legacy ? "varying vec2 vUV;\n" : "in vec2 vUV;\n")
            + (legacy ? "varying vec4 vColor;\n" : "in vec4 vColor;\n")
            + (legacy ? "" : "out vec4 fragColor;\n")
            + "void main() {\n"
            + "  if (uUseTexture == 1) {\n"
            + (legacy
                ? "    gl_FragColor = texture2D(uTex, vUV);\n"
                : "    fragColor = texture(uTex, vUV);\n")
            + "  } else {\n"
            + (legacy ? "    gl_FragColor = vColor;\n" : "    fragColor = vColor;\n")
            + "  }\n"
            + "}\n";
    int vertexShader = GL20.glCreateShader(GL_VERTEX_SHADER);
    int fragmentShader = GL20.glCreateShader(GL_FRAGMENT_SHADER);
    if (vertexShader == 0 || fragmentShader == 0) {
      shaderFailed = true;
      return false;
    }
    GL20.glShaderSource(vertexShader, vertexSource);
    GL20.glShaderSource(fragmentShader, fragmentSource);
    GL20.glCompileShader(vertexShader);
    GL20.glCompileShader(fragmentShader);
    if (GL20.glGetShaderi(vertexShader, GL_COMPILE_STATUS) == 0
        || GL20.glGetShaderi(fragmentShader, GL_COMPILE_STATUS) == 0) {
      GL20.glDeleteShader(vertexShader);
      GL20.glDeleteShader(fragmentShader);
      shaderFailed = true;
      return false;
    }
    int newProgram = GL20.glCreateProgram();
    if (newProgram == 0) {
      GL20.glDeleteShader(vertexShader);
      GL20.glDeleteShader(fragmentShader);
      shaderFailed = true;
      return false;
    }
    GL20.glAttachShader(newProgram, vertexShader);
    GL20.glAttachShader(newProgram, fragmentShader);
    GL20.glBindAttribLocation(newProgram, 0, "aPos");
    GL20.glBindAttribLocation(newProgram, 1, "aUV");
    GL20.glBindAttribLocation(newProgram, 2, "aColor");
    GL20.glLinkProgram(newProgram);
    GL20.glDeleteShader(vertexShader);
    GL20.glDeleteShader(fragmentShader);
    if (GL20.glGetProgrami(newProgram, GL_LINK_STATUS) == 0) {
      GL20.glDeleteProgram(newProgram);
      shaderFailed = true;
      return false;
    }
    program = newProgram;
    viewportUniform = GL20.glGetUniformLocation(program, "uViewport");
    useTextureUniform = GL20.glGetUniformLocation(program, "uUseTexture");
    GL20.glUseProgram(program);
    int textureUniform = GL20.glGetUniformLocation(program, "uTex");
    if (textureUniform >= 0) {
      GL20.glUniform1i(textureUniform, 0);
    }

    vbo = GL15.glGenBuffers();
    if (!legacy) {
      vao = GL30.glGenVertexArrays();
      GL30.glBindVertexArray(vao);
      GL15.glBindBuffer(GL_ARRAY_BUFFER, vbo);
      int stride = FLOATS_PER_VERTEX * FLOAT_BYTES;
      GL20.glEnableVertexAttribArray(0);
      GL20.glVertexAttribPointer(0, 2, GL_FLOAT, false, stride, 0L);
      GL20.glEnableVertexAttribArray(1);
      GL20.glVertexAttribPointer(1, 2, GL_FLOAT, false, stride, 2L * FLOAT_BYTES);
      GL20.glEnableVertexAttribArray(2);
      GL20.glVertexAttribPointer(2, 4, GL_FLOAT, false, stride, 4L * FLOAT_BYTES);
    }
    return true;
  }

  private static FloatBuffer ensureBuffer(int floats) {
    if (vertexBuffer == null || vertexBuffer.capacity() < floats) {
      vertexBuffer = BufferUtils.createFloatBuffer(Math.max(floats, 1024));
    }
    vertexBuffer.clear();
    return vertexBuffer;
  }

  private static void putVertex(
      FloatBuffer buffer,
      float x,
      float y,
      float u,
      float v,
      float r,
      float g,
      float b,
      float a) {
    buffer.put(x);
    buffer.put(y);
    buffer.put(u);
    buffer.put(v);
    buffer.put(r);
    buffer.put(g);
    buffer.put(b);
    buffer.put(a);
  }

  private static void addQuad(
      List<float[]> vertices,
      float x,
      float y,
      float width,
      float height,
      float r,
      float g,
      float b,
      float a) {
    if (width <= 0 || height <= 0) {
      return;
    }
    float x2 = x + width;
    float y2 = y + height;
    addVertex(vertices, x, y, r, g, b, a);
    addVertex(vertices, x2, y, r, g, b, a);
    addVertex(vertices, x2, y2, r, g, b, a);
    addVertex(vertices, x, y, r, g, b, a);
    addVertex(vertices, x2, y2, r, g, b, a);
    addVertex(vertices, x, y2, r, g, b, a);
  }

  private static void addVertex(
      List<float[]> vertices,
      float x,
      float y,
      float r,
      float g,
      float b,
      float a) {
    vertices.add(new float[] {x, y, 0f, 0f, r, g, b, a});
  }

  private static void paintProgress(
      List<float[]> vertices,
      ProgressSnapshot snapshot,
      int x,
      int y,
      int width,
      int height) {
    if (height < 80 || width <= 0) {
      return;
    }
    int pad = Math.max(6, height / 80);
    int headingSize = Math.max(12, height / 28);
    int labelSize = Math.max(10, height / 38);
    int barHeight = Math.max(7, height / 55);
    int headingScale = Math.max(1, Math.round(headingSize / 7f));
    int labelScale = Math.max(1, Math.round(labelSize / 7f));

    String heading = snapshot.setup() ? "Setup: " + snapshot.testName() : heading(snapshot);
    String label = label(snapshot);
    int plateHeight =
        pad * 2 + 9 * headingScale + 9 * labelScale + barHeight + pad;
    int plateWidth = Math.max(120, width - pad * 2);
    int plateX = x + pad;
    int plateY = y + pad;

    addQuad(vertices, plateX, plateY, plateWidth, plateHeight, 12 / 255f, 12 / 255f,
        12 / 255f, 205 / 255f);

    int textX = plateX + pad;
    int textWidth = plateWidth - pad * 2;
    int cursorY = plateY + pad;
    String clippedHeading = ellipsize(heading, Math.max(1, textWidth / (6 * headingScale)));
    drawShadowedText(vertices, clippedHeading, textX, cursorY, headingScale);
    cursorY += 9 * headingScale;
    String clippedLabel = ellipsize(label, Math.max(1, textWidth / (6 * labelScale)));
    drawShadowedText(vertices, clippedLabel, textX, cursorY, labelScale);
    cursorY += 9 * labelScale + pad / 2;

    int barY = cursorY;
    int barWidth = textWidth;
    addQuad(vertices, textX, barY, barWidth, barHeight, 28 / 255f, 28 / 255f, 28 / 255f, 1f);
    addQuad(vertices, textX, barY, barWidth, 1f, 0f, 0f, 0f, 1f);
    addQuad(vertices, textX, barY + barHeight - 1f, barWidth, 1f, 0f, 0f, 0f, 1f);
    addQuad(vertices, textX, barY, 1f, barHeight, 0f, 0f, 0f, 1f);
    addQuad(vertices, textX + barWidth - 1f, barY, 1f, barHeight, 0f, 0f, 0f, 1f);

    double fraction = snapshot.fraction(System.currentTimeMillis());
    int filled = (int) Math.round(barWidth * fraction);
    if (filled > 0) {
      boolean failed = snapshot.kind() == ProgressSnapshot.Kind.FAILED;
      float r = failed ? 1f : 0f;
      float g = failed ? 0f : 200 / 255f;
      addQuad(vertices, textX + 1f, barY + 1f, Math.max(0, filled - 2f),
          Math.max(0, barHeight - 2f), r, g, 0f, 1f);
    }
    for (int notch = 1; notch < 20; notch++) {
      int notchX = textX + Math.round(barWidth * (notch / 20f));
      addQuad(vertices, notchX, barY + 1f, 1f, Math.max(0, barHeight - 2f), 0f, 0f, 0f, 1f);
    }
  }

  private static void drawShadowedText(
      List<float[]> vertices, String text, int x, int y, int scale) {
    drawText(vertices, text, x + 1, y + 1, scale, 0f, 0f, 0f, 220 / 255f);
    drawText(vertices, text, x, y, scale, 1f, 1f, 1f, 1f);
  }

  private static void drawText(
      List<float[]> vertices,
      String text,
      int x,
      int y,
      int scale,
      float r,
      float g,
      float b,
      float a) {
    int cursorX = x;
    for (int i = 0; i < text.length(); i++) {
      int[] rows = glyph(text.charAt(i));
      for (int row = 0; row < 7; row++) {
        int bits = rows[row];
        int col = 0;
        while (col < 5) {
          while (col < 5 && (bits & (1 << (4 - col))) == 0) {
            col++;
          }
          int start = col;
          while (col < 5 && (bits & (1 << (4 - col))) != 0) {
            col++;
          }
          if (col > start) {
            addQuad(vertices, cursorX + start * scale, y + row * scale,
                (col - start) * scale, scale, r, g, b, a);
          }
        }
      }
      cursorX += 6 * scale;
    }
  }

  private static String heading(ProgressSnapshot snapshot) {
    if (snapshot.testName() == null) {
      return "Minecheck";
    }
    if (snapshot.testTotal() > 0 && snapshot.testIndex() > 0) {
      return "Test " + snapshot.testIndex() + " of " + snapshot.testTotal() + ": "
          + snapshot.testName();
    }
    return "Test: " + snapshot.testName();
  }

  private static String label(ProgressSnapshot snapshot) {
    if (snapshot.kind() == ProgressSnapshot.Kind.FAILED) {
      return "FAILED: " + (snapshot.phaseName() == null ? snapshot.testName() : snapshot.phaseName());
    }
    if (snapshot.phaseName() == null) {
      return snapshot.kind() == ProgressSnapshot.Kind.DONE ? "done" : "starting";
    }
    if (snapshot.phaseTotal() > 0) {
      return "Phase " + snapshot.phaseIndex() + " of " + snapshot.phaseTotal() + ": "
          + snapshot.phaseName();
    }
    return "Phase: " + snapshot.phaseName();
  }

  private static String ellipsize(String text, int maxChars) {
    if (text == null) {
      return "";
    }
    if (text.length() <= maxChars) {
      return text;
    }
    if (maxChars <= 1) {
      return "...";
    }
    return text.substring(0, maxChars - 1) + ".";
  }

  private static int[] glyph(char c) {
    if (c >= 'a' && c <= 'z') {
      c = (char) (c - 'a' + 'A');
    }
    switch (c) {
      case 'A': return new int[] {14, 17, 17, 31, 17, 17, 17};
      case 'B': return new int[] {30, 17, 17, 30, 17, 17, 30};
      case 'C': return new int[] {14, 17, 16, 16, 16, 17, 14};
      case 'D': return new int[] {30, 17, 17, 17, 17, 17, 30};
      case 'E': return new int[] {31, 16, 16, 30, 16, 16, 31};
      case 'F': return new int[] {31, 16, 16, 30, 16, 16, 16};
      case 'G': return new int[] {14, 17, 16, 23, 17, 17, 15};
      case 'H': return new int[] {17, 17, 17, 31, 17, 17, 17};
      case 'I': return new int[] {14, 4, 4, 4, 4, 4, 14};
      case 'J': return new int[] {7, 2, 2, 2, 2, 18, 12};
      case 'K': return new int[] {17, 18, 20, 24, 20, 18, 17};
      case 'L': return new int[] {16, 16, 16, 16, 16, 16, 31};
      case 'M': return new int[] {17, 27, 21, 21, 17, 17, 17};
      case 'N': return new int[] {17, 25, 21, 19, 17, 17, 17};
      case 'O': return new int[] {14, 17, 17, 17, 17, 17, 14};
      case 'P': return new int[] {30, 17, 17, 30, 16, 16, 16};
      case 'Q': return new int[] {14, 17, 17, 17, 21, 18, 13};
      case 'R': return new int[] {30, 17, 17, 30, 20, 18, 17};
      case 'S': return new int[] {15, 16, 16, 14, 1, 1, 30};
      case 'T': return new int[] {31, 4, 4, 4, 4, 4, 4};
      case 'U': return new int[] {17, 17, 17, 17, 17, 17, 14};
      case 'V': return new int[] {17, 17, 17, 17, 17, 10, 4};
      case 'W': return new int[] {17, 17, 17, 21, 21, 27, 17};
      case 'X': return new int[] {17, 17, 10, 4, 10, 17, 17};
      case 'Y': return new int[] {17, 17, 10, 4, 4, 4, 4};
      case 'Z': return new int[] {31, 1, 2, 4, 8, 16, 31};
      case '0': return new int[] {14, 17, 19, 21, 25, 17, 14};
      case '1': return new int[] {4, 12, 4, 4, 4, 4, 14};
      case '2': return new int[] {14, 17, 1, 2, 4, 8, 31};
      case '3': return new int[] {30, 1, 1, 14, 1, 1, 30};
      case '4': return new int[] {2, 6, 10, 18, 31, 2, 2};
      case '5': return new int[] {31, 16, 16, 30, 1, 1, 30};
      case '6': return new int[] {14, 16, 16, 30, 17, 17, 14};
      case '7': return new int[] {31, 1, 2, 4, 8, 8, 8};
      case '8': return new int[] {14, 17, 17, 14, 17, 17, 14};
      case '9': return new int[] {14, 17, 17, 15, 1, 1, 14};
      case ':': return new int[] {0, 4, 4, 0, 4, 4, 0};
      case '.': return new int[] {0, 0, 0, 0, 0, 6, 6};
      case ',': return new int[] {0, 0, 0, 0, 6, 6, 4};
      case ';': return new int[] {0, 4, 0, 0, 4, 4, 2};
      case '-': return new int[] {0, 0, 0, 31, 0, 0, 0};
      case '_': return new int[] {0, 0, 0, 0, 0, 0, 31};
      case '/': return new int[] {1, 2, 2, 4, 8, 8, 16};
      case '\\': return new int[] {16, 8, 8, 4, 2, 2, 1};
      case '(': return new int[] {2, 4, 8, 8, 8, 4, 2};
      case ')': return new int[] {8, 4, 2, 2, 2, 4, 8};
      case '[': return new int[] {14, 8, 8, 8, 8, 8, 14};
      case ']': return new int[] {14, 2, 2, 2, 2, 2, 14};
      case '+': return new int[] {0, 4, 4, 31, 4, 4, 0};
      case '=': return new int[] {0, 0, 31, 0, 31, 0, 0};
      case '!': return new int[] {4, 4, 4, 4, 4, 0, 4};
      case '?': return new int[] {14, 17, 1, 2, 4, 0, 4};
      case '%': return new int[] {24, 25, 2, 4, 8, 19, 3};
      case '\'': return new int[] {4, 4, 2, 0, 0, 0, 0};
      case '"': return new int[] {10, 10, 5, 0, 0, 0, 0};
      case '#': return new int[] {10, 31, 10, 10, 31, 10, 0};
      case ' ': return new int[] {0, 0, 0, 0, 0, 0, 0};
      default: return new int[] {14, 17, 1, 2, 4, 0, 4};
    }
  }
}
//?}
