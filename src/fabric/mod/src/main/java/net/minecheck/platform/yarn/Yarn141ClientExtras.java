//? if 1.21.4 {
package net.minecheck.platform.yarn;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecheck.platform.api.BlockPosition;
import net.minecheck.platform.api.BlockStateInfo;
import net.minecheck.platform.api.CommandLine;
import net.minecheck.platform.api.ParticleInfo;
import net.minecheck.platform.api.ScreenInfo;
import net.minecheck.platform.api.SlotInfo;
import net.minecheck.platform.api.SoundInfo;
import net.minecheck.platform.api.TitleInfo;
import net.minecheck.platform.api.ToastInfo;
import net.minecheck.platform.api.WidgetInfo;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.toast.Toast;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Concrete 1.21.4 Fabric client behavior for the extended Minecheck APIs. */
final class Yarn141ClientExtras {

  private Yarn141ClientExtras() {}

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  private static Object field(Object target, String name) {
    if (target == null) {
      return null;
    }
    Class<?> type = target.getClass();
    while (type != null) {
      try {
        Field f = type.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
      } catch (NoSuchFieldException e) {
        type = type.getSuperclass();
      } catch (ReflectiveOperationException | RuntimeException e) {
        return null;
      }
    }
    return null;
  }

  private static List<Field> allFields(Class<?> type) {
    List<Field> fields = new ArrayList<>();
    while (type != null && type != Object.class) {
      for (Field field : type.getDeclaredFields()) {
        fields.add(field);
      }
      type = type.getSuperclass();
    }
    return fields;
  }

  // ------------------------------------------------------------------ chat

  static List<CommandLine> getChat(int maxLines) {
    MinecraftClient mc = mc();
    if (mc.inGameHud == null) {
      return List.of();
    }
    net.minecraft.client.gui.hud.ChatHud hud = mc.inGameHud.getChatHud();
    Object messages = field(hud, "messages");
    List<String> lines = new ArrayList<>();
    if (messages instanceof List<?> list) {
      for (Object entry : list) {
        Object content = entry;
        if (entry != null && !(entry instanceof Text)) {
          Object c = field(entry, "content");
          if (c != null) {
            content = c;
          }
        }
        if (content instanceof Text text) {
          String line = text.getString();
          // Split multi-line chat components into individual lines.
          for (String part : line.split("\\R")) {
            if (!part.isEmpty()) {
              lines.add(part);
            }
          }
        }
      }
    }
    if (lines.isEmpty()) {
      for (String line : hud.getMessageHistory()) {
        if (!line.isEmpty()) {
          lines.add(line);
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

  static boolean sendChatMessage(String text) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.player.networkHandler == null) {
      return false;
    }
    if (text.startsWith("/")) {
      mc.player.networkHandler.sendChatCommand(text.substring(1));
    } else {
      mc.player.networkHandler.sendChatMessage(text);
    }
    return true;
  }

  static void clearChat() {
    MinecraftClient mc = mc();
    if (mc.inGameHud != null) {
      mc.inGameHud.getChatHud().clear(false);
    }
  }

  // ------------------------------------------------------------------ player

  static List<SlotInfo> inventory(ClientPlayerEntity player) {
    List<SlotInfo> out = new ArrayList<>();
    net.minecraft.entity.player.PlayerInventory inv = player.getInventory();
    for (int i = 0; i < inv.size(); i++) {
      out.add(Yarn141ServerExtras.stackInfo(inv.getStack(i)));
    }
    return out;
  }

  static SlotInfo inventorySlot(ClientPlayerEntity player, int index) {
    if (player == null) {
      return new SlotInfo(true, null, 0, null);
    }
    net.minecraft.entity.player.PlayerInventory inv = player.getInventory();
    if (index < 0 || index >= inv.size()) {
      return new SlotInfo(true, null, 0, null);
    }
    return Yarn141ServerExtras.stackInfo(inv.getStack(index));
  }

  static boolean setInventorySlot(ClientPlayerEntity player, int index, SlotInfo stack) {
    if (player == null) {
      return false;
    }
    net.minecraft.entity.player.PlayerInventory inv = player.getInventory();
    if (index < 0 || index >= inv.size()) {
      return false;
    }
    inv.setStack(index, Yarn141ServerExtras.stackFromInfo(stack));
    player.currentScreenHandler.sendContentUpdates();
    return true;
  }

  static boolean setSelectedSlot(ClientPlayerEntity player, int index) {
    if (player == null || index < 0 || index > 8) {
      return false;
    }
    player.getInventory().setSelectedSlot(index);
    return true;
  }

  static Map<String, SlotInfo> equipment(ClientPlayerEntity player, boolean armorOnly) {
    Map<String, SlotInfo> out = new LinkedHashMap<>();
    if (player == null) {
      return out;
    }
    if (!armorOnly) {
      out.put("mainhand", Yarn141ServerExtras.stackInfo(player.getMainHandStack()));
      out.put("offhand", Yarn141ServerExtras.stackInfo(player.getOffHandStack()));
    }
    out.put("head", Yarn141ServerExtras.stackInfo(player.getEquippedStack(EquipmentSlot.HEAD)));
    out.put("chest", Yarn141ServerExtras.stackInfo(player.getEquippedStack(EquipmentSlot.CHEST)));
    out.put("legs", Yarn141ServerExtras.stackInfo(player.getEquippedStack(EquipmentSlot.LEGS)));
    out.put("feet", Yarn141ServerExtras.stackInfo(player.getEquippedStack(EquipmentSlot.FEET)));
    out.put("body", Yarn141ServerExtras.stackInfo(player.getEquippedStack(EquipmentSlot.BODY)));
    return out;
  }

  static Map<String, Object> playerState(ClientPlayerEntity p) {
    if (p == null) {
      return Map.of();
    }
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("name", p.getName().getString());
    out.put("uuid", p.getUuidAsString());
    out.put("x", p.getX());
    out.put("y", p.getY());
    out.put("z", p.getZ());
    out.put("pos", Map.of("x", p.getX(), "y", p.getY(), "z", p.getZ()));
    if (p.getWorld() != null) {
      if (p.getWorld() instanceof net.minecraft.client.world.ClientWorld cw) {
        out.put("dimension", cw.getRegistryKey().getValue().toString());
      }
    }
    out.put("health", p.getHealth());
    out.put("maxHealth", p.getMaxHealth());
    out.put("alive", p.isAlive());
    out.put("food", p.getHungerManager().getFoodLevel());
    out.put("saturation", p.getHungerManager().getSaturationLevel());
    out.put("xp", p.totalExperience);
    out.put("level", p.experienceLevel);
    out.put("xpProgress", p.experienceProgress);
    out.put(
        "gameMode",
        mc().interactionManager == null
            ? "unknown"
            : mc().interactionManager.getCurrentGameMode().getName());
    out.put("selectedSlot", p.getInventory().selectedSlot);
    out.put("permissionLevel", p.getPermissionLevel());
    out.put("op", p.getPermissionLevel() > 0);
    out.put("creative", p.isCreative());
    out.put("spectator", p.isSpectator());
    out.put("sneaking", p.isSneaking());
    out.put("sprinting", p.isSprinting());
    out.put("onGround", p.isOnGround());
    List<Map<String, Object>> effects = new ArrayList<>();
    for (StatusEffectInstance effect : p.getStatusEffects()) {
      Identifier id = Registries.STATUS_EFFECT.getId(effect.getEffectType().value());
      Map<String, Object> e = new LinkedHashMap<>();
      e.put("id", id == null ? effect.getEffectType().getIdAsString() : id.toString());
      e.put("amplifier", effect.getAmplifier());
      e.put("duration", effect.getDuration());
      e.put("ambient", effect.isAmbient());
      e.put("particles", effect.shouldShowParticles());
      effects.add(e);
    }
    out.put("effects", effects);
    Map<String, Object> attributes = new LinkedHashMap<>();
    for (var instance : p.getAttributes().getTracked()) {
      Identifier id = Registries.ATTRIBUTE.getId(instance.getAttribute().value());
      if (id != null) {
        attributes.put(id.toString(), instance.getValue());
      }
    }
    out.put("attributes", attributes);
    return out;
  }

  static boolean respawn(ClientPlayerEntity player) {
    if (player == null) {
      return false;
    }
    player.requestRespawn();
    return true;
  }

  // ------------------------------------------------------------------ block state / environment

  private static BlockStateInfo blockState(net.minecraft.client.world.ClientWorld world, BlockPos pos) {
    if (world == null) {
      return null;
    }
    if (!world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) {
      return null;
    }
    BlockState state = world.getBlockState(pos);
    Map<String, String> properties = new LinkedHashMap<>();
    state
        .getEntries()
        .forEach((property, value) -> properties.put(property.getName(), value.toString()));
    FluidState fluid = state.getFluidState();
    String fluidId = null;
    int fluidAmount = 0;
    if (!fluid.isEmpty()) {
      Identifier id = Registries.FLUID.getId(fluid.getFluid());
      fluidId = id == null ? null : id.toString();
      fluidAmount = Math.max(1, 8 - fluid.getLevel());
    }
    int lightBlock = world.getLightLevel(net.minecraft.world.LightType.BLOCK, pos);
    int lightSky = world.getLightLevel(net.minecraft.world.LightType.SKY, pos);
    int power = world.getReceivedRedstonePower(pos);
    int signal = world.getEmittedRedstonePower(pos, Direction.DOWN);
    BlockEntity blockEntity = world.getBlockEntity(pos);
    Map<String, Object> nbt =
        blockEntity == null ? null : nbtMap(blockEntity.createNbt(world.getRegistryManager()));
    return new BlockStateInfo(
        Registries.BLOCK.getId(state.getBlock()).toString(),
        properties,
        fluidId,
        fluidAmount,
        lightBlock,
        lightSky,
        power,
        signal,
        nbt);
  }

  static BlockStateInfo getBlockState(BlockPosition pos, String dimension) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      return null;
    }
    return blockState(mc.world, new BlockPos(pos.x(), pos.y(), pos.z()));
  }

  static String getBiome(BlockPosition pos, String dimension) {
    MinecraftClient mc = mc();
    if (mc.world == null) {
      return null;
    }
    BlockPos p = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!mc.world.getChunkManager().isChunkLoaded(p.getX() >> 4, p.getZ() >> 4)) {
      return null;
    }
    var entry = mc.world.getBiome(p);
    Identifier id =
        mc.world
            .getRegistryManager()
            .getOrThrow(RegistryKeys.BIOME)
            .getId(entry.value());
    return id == null ? entry.getIdAsString() : id.toString();
  }

  static List<String> listDimensions() {
    List<String> out = new ArrayList<>();
    MinecraftClient mc = mc();
    if (mc.world != null) {
      out.add(mc.world.getRegistryKey().getValue().toString());
      try {
        mc.world
            .getRegistryManager()
            .getOrThrow(RegistryKeys.DIMENSION)
            .getIds()
            .forEach(id -> {
              String s = id.toString();
              if (!out.contains(s)) {
                out.add(s);
              }
            });
      } catch (RuntimeException ignored) {
        // client may not expose the dimension registry
      }
    }
    return out;
  }

  // ------------------------------------------------------------------ interaction

  private static Direction direction(String face) {
    if (face == null) {
      return Direction.NORTH;
    }
    Direction d = Direction.byName(face.toLowerCase(java.util.Locale.ROOT));
    return d == null ? Direction.NORTH : d;
  }

  private static Hand hand(String name) {
    return "off".equalsIgnoreCase(name) || "offhand".equalsIgnoreCase(name)
        ? Hand.OFF_HAND
        : Hand.MAIN_HAND;
  }

  private static BlockHitResult hit(BlockPos pos, Direction direction, boolean inside) {
    Vec3d center =
        new Vec3d(
            pos.getX() + 0.5 + direction.getOffsetX() * 0.5,
            pos.getY() + 0.5 + direction.getOffsetY() * 0.5,
            pos.getZ() + 0.5 + direction.getOffsetZ() * 0.5);
    return new BlockHitResult(center, direction, pos, inside);
  }

  static boolean useOnBlock(
      BlockPosition pos, String face, String hand, boolean sneaking, int slot) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.world == null || mc.interactionManager == null) {
      return false;
    }
    ClientPlayerEntity player = mc.player;
    int previousSlot = player.getInventory().selectedSlot;
    boolean previousSneak = player.isSneaking();
    if (slot >= 0 && slot <= 8) {
      player.getInventory().setSelectedSlot(slot);
    }
    player.setSneaking(sneaking);
    try {
      BlockHitResult hit =
          hit(
              new BlockPos(pos.x(), pos.y(), pos.z()),
              direction(face),
              false);
      return mc.interactionManager.interactBlock(player, hand(hand), hit).isAccepted();
    } finally {
      player.setSneaking(previousSneak);
      player.getInventory().setSelectedSlot(previousSlot);
    }
  }

  static boolean useItem(String hand, boolean sneaking, int slot) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null) {
      return false;
    }
    ClientPlayerEntity player = mc.player;
    int previousSlot = player.getInventory().selectedSlot;
    boolean previousSneak = player.isSneaking();
    if (slot >= 0 && slot <= 8) {
      player.getInventory().setSelectedSlot(slot);
    }
    player.setSneaking(sneaking);
    try {
      return mc.interactionManager.interactItem(player, hand(hand)).isAccepted();
    } finally {
      player.setSneaking(previousSneak);
      player.getInventory().setSelectedSlot(previousSlot);
    }
  }

  static boolean attackBlock(
      BlockPosition pos, String face, String hand, boolean sneaking, int slot) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.world == null || mc.interactionManager == null) {
      return false;
    }
    ClientPlayerEntity player = mc.player;
    int previousSlot = player.getInventory().selectedSlot;
    boolean previousSneak = player.isSneaking();
    if (slot >= 0 && slot <= 8) {
      player.getInventory().setSelectedSlot(slot);
    }
    player.setSneaking(sneaking);
    try {
      return mc.interactionManager.attackBlock(
          new BlockPos(pos.x(), pos.y(), pos.z()), direction(face));
    } finally {
      player.setSneaking(previousSneak);
      player.getInventory().setSelectedSlot(previousSlot);
    }
  }

  static boolean breakBlock(BlockPosition pos, boolean instant, int ticks) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.world == null || mc.interactionManager == null) {
      return false;
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (instant || ticks <= 0) {
      mc.interactionManager.cancelBlockBreaking();
      return mc.interactionManager.breakBlock(blockPos);
    }
    mc.interactionManager.attackBlock(blockPos, Direction.DOWN);
    for (int i = 0; i < ticks; i++) {
      mc.interactionManager.updateBlockBreakingProgress(blockPos, Direction.DOWN);
    }
    boolean broken = mc.world.getBlockState(blockPos).isAir();
    mc.interactionManager.cancelBlockBreaking();
    return broken;
  }

  static ScreenHandler currentHandler() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return null;
    }
    if (mc.currentScreen instanceof HandledScreen<?> handled) {
      return handled.getScreenHandler();
    }
    return mc.player.currentScreenHandler;
  }

  static boolean clickSlot(
      int slot, int button, String actionType, Map<String, Object> options) {
    MinecraftClient mc = mc();
    if (mc.player == null || mc.interactionManager == null) {
      return false;
    }
    ScreenHandler handler = currentHandler();
    if (handler == null) {
      return false;
    }
    String action = actionType == null ? "pickup" : actionType;
    if (options != null) {
      if (Boolean.TRUE.equals(options.get("shift"))) {
        action = "quick_move";
      }
      if (Boolean.TRUE.equals(options.get("double"))) {
        action = "pickup_all";
      }
      if (Boolean.TRUE.equals(options.get("drag")) || Boolean.TRUE.equals(options.get("split"))) {
        action = "quick_craft";
      }
      if (Boolean.TRUE.equals(options.get("swap"))) {
        action = "swap";
      }
      if (Boolean.TRUE.equals(options.get("throw")) || Boolean.TRUE.equals(options.get("drop"))) {
        action = "throw";
      }
      if (options.get("action") != null) {
        action = String.valueOf(options.get("action"));
      }
    }
    SlotActionType type =
        switch (action.toLowerCase(java.util.Locale.ROOT)) {
          case "quick_move", "shift", "shift_click", "quickmove" -> SlotActionType.QUICK_MOVE;
          case "swap", "hotbar" -> SlotActionType.SWAP;
          case "clone" -> SlotActionType.CLONE;
          case "throw", "drop" -> SlotActionType.THROW;
          case "quick_craft", "drag", "split" -> SlotActionType.QUICK_CRAFT;
          case "pickup_all", "double", "double_click" -> SlotActionType.PICKUP_ALL;
          default -> SlotActionType.PICKUP;
        };
    try {
      mc.interactionManager.clickSlot(handler.syncId, slot, button, type, mc.player);
      return true;
    } catch (RuntimeException e) {
      return false;
    }
  }

  static boolean closeScreen() {
    MinecraftClient mc = mc();
    if (mc.player == null) {
      return false;
    }
    if (mc.currentScreen != null) {
      mc.currentScreen.close();
      return true;
    }
    mc.player.closeHandledScreen();
    return true;
  }

  static boolean openMenu(String menuId, BlockPosition pos, Integer entityId) {
    MinecraftClient mc = mc();
    if (mc.player == null || menuId == null) {
      return false;
    }
    if (menuId.equalsIgnoreCase("inventory")
        || menuId.equalsIgnoreCase("minecraft:inventory")
        || menuId.equalsIgnoreCase("minecraft:generic_9x3")) {
      mc.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(mc.player));
      return mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen;
    }
    Identifier id = Identifier.tryParse(menuId);
    if (id != null) {
      net.minecraft.screen.ScreenHandlerType<?> type = Registries.SCREEN_HANDLER.get(id);
      if (type != null && Registries.SCREEN_HANDLER.getId(type).toString().equals("minecraft:generic_9x3")) {
        mc.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(mc.player));
        return mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen;
      }
    }
    return false;
  }

  // ------------------------------------------------------------------ screen / widgets / tooltip

  private static String screenId(Screen screen) {
    if (screen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen) {
      return "inventory";
    }
    if (screen instanceof net.minecraft.client.gui.screen.ChatScreen) {
      return "chat";
    }
    if (screen instanceof net.minecraft.client.gui.screen.ingame.BeaconScreen) {
      return "beacon";
    }
    if (screen instanceof net.minecraft.client.gui.screen.ingame.SignEditScreen) {
      return "sign";
    }
    if (screen instanceof net.minecraft.client.gui.screen.ingame.GenericContainerScreen) {
      return "chest";
    }
    if (screen instanceof net.minecraft.client.gui.screen.ingame.CraftingScreen) {
      return "crafting";
    }
    if (screen instanceof net.minecraft.client.gui.screen.ingame.FurnaceScreen) {
      return "furnace";
    }
    if (screen instanceof HandledScreen<?> handled) {
      Identifier id = Registries.SCREEN_HANDLER.getId(handled.getScreenHandler().getType());
      if (id != null) {
        return id.toString();
      }
    }
    return screen.getClass().getSimpleName();
  }

  private static List<WidgetInfo> widgets(Screen screen) {
    List<WidgetInfo> out = new ArrayList<>();
    if (screen == null) {
      return out;
    }
    int index = 0;
    for (Element element : screen.children()) {
      index++;
      if (!(element instanceof ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage() == null ? null : widget.getMessage().getString();
      String type = widget.getClass().getSimpleName();
      String value = widget instanceof TextFieldWidget field ? field.getText() : null;
      String id = label != null && !label.isBlank() ? label : type + "#" + index;
      out.add(
          new WidgetInfo(
              id,
              type,
              label,
              value,
              widget.getX(),
              widget.getY(),
              widget.getWidth(),
              widget.getHeight(),
              widget.visible,
              widget.active,
              -1));
    }
    return out;
  }

  static ScreenInfo getScreenInfo() {
    MinecraftClient mc = mc();
    Screen screen = mc.currentScreen;
    if (screen == null) {
      return null;
    }
    String menuId = null;
    int slotCount = 0;
    if (screen instanceof HandledScreen<?> handled) {
      ScreenHandler handler = handled.getScreenHandler();
      Identifier id = Registries.SCREEN_HANDLER.getId(handler.getType());
      menuId = id == null ? null : id.toString();
      slotCount = handler.slots.size();
    }
    String title = screen.getTitle() == null ? null : screen.getTitle().getString();
    return new ScreenInfo(
        screenId(screen),
        menuId,
        screen.getClass().getSimpleName(),
        title,
        widgets(screen),
        slotCount);
  }

  static List<WidgetInfo> getWidgets() {
    MinecraftClient mc = mc();
    return widgets(mc.currentScreen);
  }

  private static ClickableWidget findWidget(String id) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return null;
    }
    int index = 0;
    for (Element element : screen.children()) {
      index++;
      if (!(element instanceof ClickableWidget widget)) {
        continue;
      }
      String label = widget.getMessage() == null ? null : widget.getMessage().getString();
      String generated = widget.getClass().getSimpleName() + "#" + index;
      if ((label != null && label.equalsIgnoreCase(id))
          || generated.equalsIgnoreCase(id)
          || widget.getClass().getSimpleName().equalsIgnoreCase(id)
          || (widget instanceof TextFieldWidget field && field.getText().equalsIgnoreCase(id))) {
        return widget;
      }
    }
    return null;
  }

  static boolean clickWidget(String widgetId, int button) {
    ClickableWidget widget = findWidget(widgetId);
    if (widget == null || !widget.visible || !widget.active) {
      return false;
    }
    double x = widget.getX() + widget.getWidth() / 2.0;
    double y = widget.getY() + widget.getHeight() / 2.0;
    return widget.mouseClicked(x, y, button);
  }

  static boolean setWidgetText(String widgetId, String text) {
    ClickableWidget widget = findWidget(widgetId);
    if (widget instanceof TextFieldWidget field) {
      field.setText(text);
      return true;
    }
    return false;
  }

  private static ItemStack stackFromRequest(Map<String, Object> request) {
    MinecraftClient mc = mc();
    if (request == null) {
      return ItemStack.EMPTY;
    }
    Object slotValue = request.get("slot");
    if (slotValue instanceof Number n) {
      ScreenHandler handler = currentHandler();
      if (handler != null && n.intValue() >= 0 && n.intValue() < handler.slots.size()) {
        return handler.getSlot(n.intValue()).getStack();
      }
    }
    Object posValue = request.get("pos");
    if (posValue instanceof Map<?, ?> posMap && mc.world != null) {
      int x = posMap.get("x") instanceof Number n ? n.intValue() : 0;
      int y = posMap.get("y") instanceof Number n ? n.intValue() : 0;
      int z = posMap.get("z") instanceof Number n ? n.intValue() : 0;
      return mc.world.getBlockState(new BlockPos(x, y, z)).getPickStack(mc.world, new BlockPos(x, y, z), true);
    }
    Object itemValue = request.get("item");
    if (itemValue instanceof String id) {
      return Yarn141ServerExtras.stackFromInfo(new SlotInfo(false, id, 1, null));
    }
    if (request.get("id") instanceof String id) {
      return Yarn141ServerExtras.stackFromInfo(new SlotInfo(false, id, 1, null));
    }
    return ItemStack.EMPTY;
  }

  static List<CommandLine> getTooltip(Map<String, Object> request) {
    ItemStack stack = stackFromRequest(request);
    if (stack.isEmpty()) {
      return List.of();
    }
    List<CommandLine> out = new ArrayList<>();
    for (Text line : Screen.getTooltipFromItem(mc(), stack)) {
      out.add(new CommandLine(line.getString(), "tooltip"));
    }
    return out;
  }

  // ------------------------------------------------------------------ client feedback

  static List<ToastInfo> getToasts() {
    MinecraftClient mc = mc();
    List<ToastInfo> out = new ArrayList<>();
    if (mc.getToastManager() == null) {
      return out;
    }
    Object manager = mc.getToastManager();
    Object entries = field(manager, "visibleEntries");
    if (entries instanceof Collection<?> collection) {
      for (Object entry : collection) {
        Object toast = field(entry, "instance");
        if (toast == null) {
          toast = entry;
        }
        if (toast instanceof Toast t) {
          out.add(toastInfo(t));
        }
      }
    }
    return out;
  }

  private static ToastInfo toastInfo(Toast toast) {
    String title = null;
    String text = null;
    String id = null;
    Object typeObj = toast.getType();
    String type = typeObj == null ? toast.getClass().getSimpleName() : typeObj.toString();
    if (typeObj instanceof net.minecraft.client.toast.SystemToast.Type) {
      id = "system";
    }
    for (Field field : allFields(toast.getClass())) {
      try {
        field.setAccessible(true);
        Object value = field.get(toast);
        if (value instanceof Text txt && field.getName().equals("title")) {
          title = txt.getString();
        } else if (value instanceof List<?> list && field.getName().equals("lines")) {
          StringBuilder sb = new StringBuilder();
          for (Object o : list) {
            if (o instanceof Text txt) {
              sb.append(txt.getString());
            } else if (o instanceof OrderedText ordered) {
              sb.append(orderedText(ordered));
            }
          }
          text = sb.toString();
        } else if (value instanceof Text txt && title == null) {
          title = txt.getString();
        } else if (value instanceof Text txt) {
          text = txt.getString();
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
        // best effort
      }
    }
    return new ToastInfo(id, type, title, text);
  }

  private static String orderedText(OrderedText text) {
    StringBuilder sb = new StringBuilder();
    text.accept(
        (index, style, codePoint) -> {
          sb.appendCodePoint(codePoint);
          return true;
        });
    return sb.toString();
  }

  static String getActionBar() {
    MinecraftClient mc = mc();
    if (mc.inGameHud == null) {
      return null;
    }
    Object value = field(mc.inGameHud, "overlayMessage");
    return value instanceof Text text ? text.getString() : null;
  }

  static TitleInfo getTitle() {
    MinecraftClient mc = mc();
    if (mc.inGameHud == null) {
      return null;
    }
    Object title = field(mc.inGameHud, "title");
    Object subtitle = field(mc.inGameHud, "subtitle");
    if (!(title instanceof Text) && !(subtitle instanceof Text)) {
      return null;
    }
    int fadeIn = intField(mc.inGameHud, "titleFadeInTicks", 10);
    int stay = intField(mc.inGameHud, "titleStayTicks", 70);
    int fadeOut = intField(mc.inGameHud, "titleFadeOutTicks", 20);
    return new TitleInfo(
        title instanceof Text t ? t.getString() : null,
        subtitle instanceof Text s ? s.getString() : null,
        fadeIn,
        stay,
        fadeOut);
  }

  private static int intField(Object target, String name, int def) {
    Object value = field(target, name);
    return value instanceof Number n ? n.intValue() : def;
  }

  static List<String> getDebugInfo() {
    MinecraftClient mc = mc();
    if (mc.getDebugHud() == null) {
      return List.of();
    }
    List<String> lines = new ArrayList<>();
    try {
      for (String methodName : new String[] {"getLeftText", "getRightText"}) {
        Method m = mc.getDebugHud().getClass().getDeclaredMethod(methodName);
        m.setAccessible(true);
        Object result = m.invoke(mc.getDebugHud());
        if (result instanceof List<?> list) {
          for (Object o : list) {
            lines.add(String.valueOf(o));
          }
        }
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      return List.of();
    }
    return lines;
  }

  static String getActivePostShader() {
    MinecraftClient mc = mc();
    if (mc.gameRenderer == null) {
      return null;
    }
    Identifier id = mc.gameRenderer.getPostProcessorId();
    return id == null ? null : id.toString();
  }

  static List<SoundInfo> getPlayingSounds() {
    MinecraftClient mc = mc();
    if (mc.getSoundManager() == null) {
      return List.of();
    }
    Object system = field(mc.getSoundManager(), "soundSystem");
    Object sources = field(system, "sources");
    List<SoundInfo> out = new ArrayList<>();
    if (sources instanceof Map<?, ?> map) {
      for (Object key : map.keySet()) {
        if (key instanceof SoundInstance sound) {
          out.add(
              new SoundInfo(
                  sound.getId().toString(),
                  sound.getX(),
                  sound.getY(),
                  sound.getZ(),
                  sound.getVolume(),
                  sound.getPitch(),
                  sound.getCategory().getName(),
                  sound.isRepeatable()));
        }
      }
    }
    return out;
  }

  static List<String> getSoundEvents() {
    List<String> out = new ArrayList<>();
    for (Identifier id : Registries.SOUND_EVENT.getIds()) {
      out.add(id.toString());
    }
    java.util.Collections.sort(out);
    return out;
  }

  static boolean playSound(
      String id, double x, double y, double z, double volume, double pitch) {
    MinecraftClient mc = mc();
    if (mc.getSoundManager() == null) {
      return false;
    }
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      return false;
    }
    SoundEvent event = Registries.SOUND_EVENT.get(identifier);
    if (event == null) {
      event = SoundEvent.of(identifier);
    }
    try {
      SoundInstance instance =
          new PositionedSoundInstance(
              event,
              SoundCategory.MASTER,
              (float) volume,
              (float) pitch,
              net.minecraft.util.math.random.Random.create(),
              x,
              y,
              z);
      mc.getSoundManager().play(instance);
      return true;
    } catch (RuntimeException e) {
      return false;
    }
  }

  static List<ParticleInfo> getParticles() {
    MinecraftClient mc = mc();
    if (mc.particleManager == null) {
      return List.of();
    }
    Object particlesObj = field(mc.particleManager, "particles");
    List<ParticleInfo> out = new ArrayList<>();
    if (particlesObj instanceof Map<?, ?> map) {
      for (Object value : map.values()) {
        if (value instanceof Collection<?> collection) {
          for (Object particle : collection) {
            if (particle instanceof net.minecraft.client.particle.Particle p) {
              var box = p.getBoundingBox();
              double x = box == null ? 0 : (box.minX + box.maxX) / 2.0;
              double y = box == null ? 0 : (box.minY + box.maxY) / 2.0;
              double z = box == null ? 0 : (box.minZ + box.maxZ) / 2.0;
              String type = p.getClass().getSimpleName();
              if (type.endsWith("Particle")) {
                type = type.substring(0, type.length() - "Particle".length());
              }
              type = type.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT);
              out.add(new ParticleInfo("minecraft:" + type, x, y, z));
            }
          }
        }
      }
    }
    return out;
  }

  static List<String> getAtlasSprites() {
    MinecraftClient mc = mc();
    List<String> out = new ArrayList<>();
    SpriteAtlasTexture atlas =
        mc.getBakedModelManager().getAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
    Object sprites = field(atlas, "sprites");
    if (sprites instanceof Map<?, ?> map) {
      for (Object key : map.keySet()) {
        out.add(String.valueOf(key));
      }
    }
    java.util.Collections.sort(out);
    return out;
  }

  static boolean hasAtlasSprite(String id) {
    MinecraftClient mc = mc();
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      return false;
    }
    SpriteAtlasTexture atlas =
        mc.getBakedModelManager().getAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
    Object sprites = field(atlas, "sprites");
    if (sprites instanceof Map<?, ?> map) {
      return map.containsKey(identifier);
    }
    return atlas.getSprite(identifier) != null;
  }

  // ------------------------------------------------------------------ nbt helper

  private static Map<String, Object> nbtMap(net.minecraft.nbt.NbtCompound compound) {
    Map<String, Object> out = new LinkedHashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(net.minecraft.nbt.NbtElement el) {
    if (el == null) {
      return null;
    }
    if (el instanceof net.minecraft.nbt.NbtString s) {
      return s.asString();
    }
    if (el instanceof net.minecraft.nbt.AbstractNbtNumber n) {
      if (el instanceof net.minecraft.nbt.NbtLong l) {
        return l.longValue();
      }
      if (el instanceof net.minecraft.nbt.NbtInt i) {
        return i.intValue();
      }
      if (el instanceof net.minecraft.nbt.NbtByte b) {
        return b.byteValue();
      }
      if (el instanceof net.minecraft.nbt.NbtShort sh) {
        return sh.shortValue();
      }
      return n.doubleValue();
    }
    if (el instanceof net.minecraft.nbt.NbtCompound c) {
      return nbtMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      List<Object> out = new ArrayList<>();
      for (net.minecraft.nbt.NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    return null;
  }
}
//?}
