//? if 1.21.4 {
package net.minecheck.platform.yarn;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecheck.platform.api.BlockPosition;
import net.minecheck.platform.api.BlockStateInfo;
import net.minecheck.platform.api.CommandLine;
import net.minecheck.platform.api.CommandResult;
import net.minecheck.platform.api.SlotInfo;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandOutput;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

/** Concrete 1.21.4 Fabric server behavior for the extended Minecheck APIs. */
final class Yarn141ServerExtras {

  private Yarn141ServerExtras() {}

  private static <T> T onThread(MinecraftServer s, java.util.function.Supplier<T> action) {
    if (s.isOnThread()) {
      return action.get();
    }
    return s.submit(action).join();
  }

  private static ServerWorld world(MinecraftServer s, String dimension) {
    if (dimension == null || dimension.isBlank()) {
      return s.getOverworld();
    }
    Identifier id = Identifier.tryParse(dimension);
    if (id == null) {
      throw new IllegalArgumentException("unknown dimension: " + dimension);
    }
    return s.getWorld(RegistryKey.of(RegistryKeys.WORLD, id));
  }

  private static String stripSlash(String command) {
    return command.startsWith("/") ? command.substring(1) : command;
  }

  private static ServerPlayerEntity player(MinecraftServer s, String name) {
    ServerPlayerEntity player = s.getPlayerManager().getPlayer(name);
    if (player == null) {
      for (ServerPlayerEntity p : s.getPlayerManager().getPlayerList()) {
        if (p.getUuidAsString().equalsIgnoreCase(name)) {
          return p;
        }
      }
    }
    return player;
  }

  private record Capture(List<CommandLine> lines) implements CommandOutput {
    @Override
    public void sendMessage(Text message) {
      if (message != null) {
        lines.add(new CommandLine(message.getString(), "command"));
      }
    }

    @Override
    public boolean shouldReceiveFeedback() {
      return true;
    }

    @Override
    public boolean shouldTrackOutput() {
      return true;
    }

    @Override
    public boolean shouldBroadcastConsoleToOps() {
      return false;
    }
  }

  static CommandResult runCommandCaptured(MinecraftServer s, String command, String playerName) {
    return onThread(
        s,
        () -> {
          String cmd = stripSlash(command);
          List<CommandLine> lines = new ArrayList<>();
          Capture capture = new Capture(lines);
          ServerCommandSource source = s.getCommandSource().withOutput(capture);
          if (playerName != null && !playerName.isBlank()) {
            ServerPlayerEntity p = player(s, playerName);
            if (p == null) {
              return new CommandResult(
                  false, 0, "player not online: " + playerName, List.of());
            }
            source = p.getCommandSource().withOutput(capture).withLevel(4);
          }
          try {
            int result =
                s.getCommandManager().getDispatcher().execute(cmd, source);
            return new CommandResult(true, result, null, List.copyOf(lines));
          } catch (CommandSyntaxException e) {
            return new CommandResult(false, 0, e.getMessage(), List.copyOf(lines));
          } catch (RuntimeException e) {
            return new CommandResult(
                false, 0, e.getMessage() == null ? e.toString() : e.getMessage(), List.copyOf(lines));
          }
        });
  }

  // ------------------------------------------------------------------ player

  private static Map<String, Object> slotMap(SlotInfo info) {
    // SlotInfo is converted to Lua directly; this helper is only for nested state maps.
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

  static SlotInfo stackInfo(ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return new SlotInfo(true, null, 0, null);
    }
    Identifier id = Registries.ITEM.getId(stack.getItem());
    NbtCompound custom = stack.getOrDefault(
        net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
        net.minecraft.component.type.NbtComponent.DEFAULT).copyNbt();
    Map<String, Object> nbt = custom.isEmpty() ? null : nbtToMap(custom);
    return new SlotInfo(false, id.toString(), stack.getCount(), nbt);
  }

  static ItemStack stackFromInfo(SlotInfo info) {
    if (info == null || info.empty() || info.id() == null) {
      return ItemStack.EMPTY;
    }
    Identifier id = Identifier.tryParse(info.id());
    if (id == null) {
      throw new IllegalArgumentException("invalid item id: " + info.id());
    }
    Item item = Registries.ITEM.get(id);
    if (item == null || item == net.minecraft.block.Blocks.AIR.asItem()) {
      throw new IllegalArgumentException("unknown item: " + info.id());
    }
    ItemStack stack = new ItemStack(item, Math.max(1, info.count()));
    if (info.nbt() != null && !info.nbt().isEmpty()) {
      NbtCompound compound = new NbtCompound();
      for (Map.Entry<String, Object> e : info.nbt().entrySet()) {
        NbtElement el = toNbt(e.getValue());
        if (el != null) {
          compound.put(e.getKey(), el);
        }
      }
      stack.set(
          net.minecraft.component.DataComponentTypes.CUSTOM_DATA,
          net.minecraft.component.type.NbtComponent.of(compound));
    }
    return stack;
  }

  private static NbtElement toNbt(Object value) {
    if (value == null) {
      return null;
    }
    if (value instanceof Boolean b) {
      return net.minecraft.nbt.NbtByte.of((byte) (b ? 1 : 0));
    }
    if (value instanceof String s) {
      return net.minecraft.nbt.NbtString.of(s);
    }
    if (value instanceof Integer i) {
      return net.minecraft.nbt.NbtInt.of(i);
    }
    if (value instanceof Long l) {
      return net.minecraft.nbt.NbtLong.of(l);
    }
    if (value instanceof Float f) {
      return net.minecraft.nbt.NbtFloat.of(f);
    }
    if (value instanceof Double d) {
      return net.minecraft.nbt.NbtDouble.of(d);
    }
    if (value instanceof Number n) {
      return net.minecraft.nbt.NbtDouble.of(n.doubleValue());
    }
    if (value instanceof Map<?, ?> m) {
      NbtCompound compound = new NbtCompound();
      for (Map.Entry<?, ?> e : m.entrySet()) {
        NbtElement child = toNbt(e.getValue());
        if (child != null) {
          compound.put(String.valueOf(e.getKey()), child);
        }
      }
      return compound;
    }
    if (value instanceof List<?> l) {
      net.minecraft.nbt.NbtList list = new net.minecraft.nbt.NbtList();
      for (Object o : l) {
        NbtElement child = toNbt(o);
        if (child != null) {
          list.add(child);
        }
      }
      return list;
    }
    return net.minecraft.nbt.NbtString.of(String.valueOf(value));
  }

  static Map<String, Object> playerState(ServerPlayerEntity p) {
    ServerWorld world = p.getServerWorld();
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("name", p.getName().getString());
    out.put("uuid", p.getUuidAsString());
    out.put("x", p.getX());
    out.put("y", p.getY());
    out.put("z", p.getZ());
    out.put("pos", Map.of("x", p.getX(), "y", p.getY(), "z", p.getZ()));
    out.put("dimension", world.getRegistryKey().getValue().toString());
    out.put("health", p.getHealth());
    out.put("maxHealth", p.getMaxHealth());
    out.put("alive", p.isAlive());
    out.put("food", p.getHungerManager().getFoodLevel());
    out.put("saturation", p.getHungerManager().getSaturationLevel());
    out.put("xp", p.totalExperience);
    out.put("level", p.experienceLevel);
    out.put("xpProgress", p.experienceProgress);
    out.put("gameMode", p.interactionManager.getGameMode().getName());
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
    for (EntityAttributeInstance instance : p.getAttributes().getTracked()) {
      Identifier id = Registries.ATTRIBUTE.getId(instance.getAttribute().value());
      if (id != null) {
        attributes.put(id.toString(), instance.getValue());
      }
    }
    out.put("attributes", attributes);
    return out;
  }

  static List<SlotInfo> playerInventory(ServerPlayerEntity p) {
    List<SlotInfo> out = new ArrayList<>();
    net.minecraft.entity.player.PlayerInventory inv = p.getInventory();
    for (int i = 0; i < inv.size(); i++) {
      out.add(stackInfo(inv.getStack(i)));
    }
    return out;
  }

  static boolean setPlayerInventorySlot(ServerPlayerEntity p, int index, SlotInfo stack) {
    net.minecraft.entity.player.PlayerInventory inv = p.getInventory();
    if (index < 0 || index >= inv.size()) {
      return false;
    }
    inv.setStack(index, stackFromInfo(stack));
    p.currentScreenHandler.sendContentUpdates();
    return true;
  }

  static boolean setPlayerSelectedSlot(ServerPlayerEntity p, int index) {
    if (index < 0 || index > 8) {
      return false;
    }
    p.getInventory().setSelectedSlot(index);
    p.currentScreenHandler.sendContentUpdates();
    return true;
  }

  static boolean givePlayer(MinecraftServer s, ServerPlayerEntity p, SlotInfo stack, int slot) {
    ItemStack item = stackFromInfo(stack);
    if (item.isEmpty()) {
      return false;
    }
    if (slot >= 0) {
      return setPlayerInventorySlot(p, slot, stack);
    }
    if (!p.giveItemStack(item)) {
      p.dropItem(item, false);
    }
    p.currentScreenHandler.sendContentUpdates();
    return true;
  }

  static boolean teleport(
      MinecraftServer s, String target, double x, double y, double z, String dimension) {
    Entity entity = resolveEntity(s, target);
    if (entity == null) {
      return false;
    }
    ServerWorld world = world(s, dimension);
    if (world == null) {
      return false;
    }
    return entity.teleport(
        world,
        x,
        y,
        z,
        java.util.Set.of(),
        entity.getYaw(),
        entity.getPitch(),
        true);
  }

  static boolean addEffect(
      MinecraftServer s,
      String target,
      String effectId,
      int duration,
      int amplifier,
      boolean ambient,
      boolean particles) {
    Entity entity = resolveEntity(s, target);
    if (!(entity instanceof LivingEntity living)) {
      return false;
    }
    Identifier id = Identifier.tryParse(effectId);
    if (id == null) {
      return false;
    }
    net.minecraft.entity.effect.StatusEffect effect = Registries.STATUS_EFFECT.get(id);
    if (effect == null) {
      return false;
    }
    StatusEffectInstance instance =
        new StatusEffectInstance(
            Registries.STATUS_EFFECT.getEntry(effect),
            duration,
            amplifier,
            ambient,
            particles);
    return living.addStatusEffect(instance);
  }

  static boolean clearEffects(MinecraftServer s, String target) {
    Entity entity = resolveEntity(s, target);
    return entity instanceof LivingEntity living && living.clearStatusEffects();
  }

  // ------------------------------------------------------------------ entities

  static Entity resolveEntity(MinecraftServer s, String target) {
    if (target == null || target.isBlank()) {
      return null;
    }
    String trimmed = target.trim();
    ServerPlayerEntity online = player(s, trimmed);
    if (online != null) {
      return online;
    }
    if (trimmed.startsWith("@")) {
      String selector = trimmed;
      String tag = null;
      int eq = selector.indexOf("tag=");
      if (eq >= 0) {
        int end = selector.indexOf(']', eq);
        tag = selector.substring(eq + 4, end < 0 ? selector.length() : end);
      }
      String wantedType = null;
      int typeEq = selector.indexOf("type=");
      if (typeEq >= 0) {
        int end = selector.indexOf(',', typeEq);
        if (end < 0) {
          end = selector.indexOf(']', typeEq);
        }
        wantedType = selector.substring(typeEq + 5, end < 0 ? selector.length() : end);
      }
      for (ServerWorld w : s.getWorlds()) {
        for (Entity e : w.iterateEntities()) {
          if (tag != null && !e.getCommandTags().contains(tag)) {
            continue;
          }
          if (wantedType != null) {
            Identifier id = Registries.ENTITY_TYPE.getId(e.getType());
            if (id == null || !id.toString().equals(wantedType)) {
              continue;
            }
          }
          return e;
        }
      }
      return null;
    }
    UUID uuid;
    try {
      uuid = UUID.fromString(trimmed);
    } catch (IllegalArgumentException e) {
      uuid = null;
    }
    Integer numeric = null;
    try {
      numeric = Integer.parseInt(trimmed);
    } catch (NumberFormatException ignored) {
      // not a network id
    }
    for (ServerWorld w : s.getWorlds()) {
      for (Entity e : w.iterateEntities()) {
        if (uuid != null && e.getUuid().equals(uuid)) {
          return e;
        }
        if (numeric != null && e.getId() == numeric) {
          return e;
        }
        if (uuid == null && numeric == null && e.getCommandTags().contains(trimmed)) {
          return e;
        }
      }
    }
    return null;
  }

  static Map<String, Object> entityData(MinecraftServer s, String target) {
    Entity entity = resolveEntity(s, target);
    if (entity == null) {
      return null;
    }
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("id", entity.getId());
    out.put("networkId", entity.getId());
    out.put("uuid", entity.getUuidAsString());
    Identifier type = Registries.ENTITY_TYPE.getId(entity.getType());
    out.put("type", type == null ? entity.getType().toString() : type.toString());
    out.put("x", entity.getX());
    out.put("y", entity.getY());
    out.put("z", entity.getZ());
    out.put("pos", Map.of("x", entity.getX(), "y", entity.getY(), "z", entity.getZ()));
    out.put(
        "dimension",
        entity.getWorld() instanceof ServerWorld sw
            ? sw.getRegistryKey().getValue().toString()
            : null);
    out.put("tags", new ArrayList<>(entity.getCommandTags()));
    out.put("customName", entity.getCustomName() == null ? null : entity.getCustomName().getString());
    out.put("alive", entity.isAlive());
    out.put("removed", entity.isRemoved());
    out.put("onGround", entity.isOnGround());
    out.put("sneaking", entity.isSneaking());
    if (entity instanceof LivingEntity living) {
      out.put("health", living.getHealth());
      out.put("maxHealth", living.getMaxHealth());
      List<Map<String, Object>> effects = new ArrayList<>();
      for (StatusEffectInstance effect : living.getStatusEffects()) {
        Map<String, Object> e = new LinkedHashMap<>();
        Identifier id = Registries.STATUS_EFFECT.getId(effect.getEffectType().value());
        e.put("id", id == null ? effect.getEffectType().getIdAsString() : id.toString());
        e.put("amplifier", effect.getAmplifier());
        e.put("duration", effect.getDuration());
        effects.add(e);
      }
      out.put("effects", effects);
      Map<String, Object> attributes = new LinkedHashMap<>();
      for (EntityAttributeInstance instance : living.getAttributes().getTracked()) {
        Identifier id = Registries.ATTRIBUTE.getId(instance.getAttribute().value());
        if (id != null) {
          attributes.put(id.toString(), instance.getValue());
        }
      }
      out.put("attributes", attributes);
      Map<String, Object> equipment = new LinkedHashMap<>();
      for (EquipmentSlot slot : EquipmentSlot.values()) {
        equipment.put(slot.getName(), slotMap(stackInfo(living.getEquippedStack(slot))));
      }
      out.put("equipment", equipment);
    }
    if (entity instanceof net.minecraft.entity.ItemEntity itemEntity) {
      out.put("item", slotMap(stackInfo(itemEntity.getStack())));
    }
    if (entity instanceof net.minecraft.entity.mob.MobEntity mob) {
      out.put("aiDisabled", mob.isAiDisabled());
      out.put("noAi", mob.isAiDisabled());
    }
    if (entity.getVehicle() != null) {
      out.put("vehicle", entity.getVehicle().getUuidAsString());
    }
    List<String> passengers = new ArrayList<>();
    for (Entity passenger : entity.getPassengerList()) {
      passengers.add(passenger.getUuidAsString());
    }
    out.put("passengers", passengers);
    NbtCompound nbt = entity.writeNbt(new NbtCompound());
    out.put("nbt", nbtToMap(nbt));
    return out;
  }

  static boolean setEntityNbt(MinecraftServer s, String target, String snbt) {
    Entity entity = resolveEntity(s, target);
    if (entity == null) {
      return false;
    }
    try {
      entity.readNbt(NbtHelper.fromNbtProviderString(snbt));
      return true;
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  static boolean hurtEntity(MinecraftServer s, String target, double amount, String source) {
    Entity entity = resolveEntity(s, target);
    if (entity == null) {
      return false;
    }
    ServerWorld world = s.getOverworld();
    if (entity.getWorld() instanceof ServerWorld sw) {
      world = sw;
    }
    DamageSource damage = damageSource(entity, source);
    return entity.damage(world, damage, (float) amount);
  }

  private static DamageSource damageSource(Entity entity, String source) {
    String kind = source == null || source.isBlank() ? "generic" : source;
    return switch (kind.toLowerCase(java.util.Locale.ROOT)) {
      case "in_fire", "in-fire", "fire" -> entity.getDamageSources().inFire();
      case "out_of_world", "out-of-world", "void" -> entity.getDamageSources().outOfWorld();
      case "magic" -> entity.getDamageSources().magic();
      case "player_attack", "player" -> entity.getDamageSources().generic();
      case "kill", "generic_kill" -> entity.getDamageSources().genericKill();
      default -> entity.getDamageSources().generic();
    };
  }

  static boolean healEntity(MinecraftServer s, String target, double amount) {
    Entity entity = resolveEntity(s, target);
    if (!(entity instanceof LivingEntity living)) {
      return false;
    }
    living.heal((float) amount);
    return true;
  }

  static boolean killEntity(MinecraftServer s, String target) {
    Entity entity = resolveEntity(s, target);
    if (entity == null) {
      return false;
    }
    if (!(entity.getWorld() instanceof ServerWorld sw)) {
      return false;
    }
    entity.kill(sw);
    return true;
  }

  static boolean removeEntity(MinecraftServer s, String target) {
    Entity entity = resolveEntity(s, target);
    if (entity == null) {
      return false;
    }
    entity.discard();
    return true;
  }

  static boolean setEntityEquipment(MinecraftServer s, String target, String slot, SlotInfo stack) {
    Entity entity = resolveEntity(s, target);
    if (!(entity instanceof LivingEntity living)) {
      return false;
    }
    EquipmentSlot equipmentSlot =
        switch (slot.toLowerCase(java.util.Locale.ROOT)) {
          case "mainhand", "main", "hand" -> EquipmentSlot.MAINHAND;
          case "offhand", "off" -> EquipmentSlot.OFFHAND;
          case "head", "helmet" -> EquipmentSlot.HEAD;
          case "chest", "chestplate" -> EquipmentSlot.CHEST;
          case "legs", "leggings" -> EquipmentSlot.LEGS;
          case "feet", "boots" -> EquipmentSlot.FEET;
          case "body" -> EquipmentSlot.BODY;
          default -> null;
        };
    if (equipmentSlot == null) {
      return false;
    }
    living.equipStack(equipmentSlot, stackFromInfo(stack));
    return true;
  }

  static boolean setEntityAttribute(
      MinecraftServer s, String target, String attributeId, double value) {
    Entity entity = resolveEntity(s, target);
    if (!(entity instanceof LivingEntity living)) {
      return false;
    }
    Identifier id = Identifier.tryParse(attributeId);
    if (id == null) {
      return false;
    }
    net.minecraft.entity.attribute.EntityAttribute attribute = Registries.ATTRIBUTE.get(id);
    if (attribute == null) {
      return false;
    }
    EntityAttributeInstance instance =
        living.getAttributeInstance(Registries.ATTRIBUTE.getEntry(attribute));
    if (instance == null) {
      return false;
    }
    instance.setBaseValue(value);
    return true;
  }

  // ------------------------------------------------------------------ block state and world

  private static BlockStateInfo blockState(ServerWorld w, BlockPos pos) {
    if (!w.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) {
      return null;
    }
    BlockState state = w.getBlockState(pos);
    Map<String, String> properties = new LinkedHashMap<>();
    state
        .getEntries()
        .forEach((property, value) -> properties.put(property.getName(), value.toString()));
    net.minecraft.fluid.FluidState fluid = state.getFluidState();
    String fluidId = null;
    int fluidAmount = 0;
    if (!fluid.isEmpty()) {
      Identifier fluidKey = Registries.FLUID.getId(fluid.getFluid());
      fluidId = fluidKey == null ? null : fluidKey.toString();
      fluidAmount = Math.max(1, 8 - fluid.getLevel());
    }
    int lightBlock = w.getLightLevel(net.minecraft.world.LightType.BLOCK, pos);
    int lightSky = w.getLightLevel(net.minecraft.world.LightType.SKY, pos);
    int power = w.getReceivedRedstonePower(pos);
    int signal = w.getEmittedRedstonePower(pos, net.minecraft.util.math.Direction.DOWN);
    BlockEntity blockEntity = w.getBlockEntity(pos);
    Map<String, Object> nbt =
        blockEntity == null ? null : nbtToMap(blockEntity.createNbt(w.getRegistryManager()));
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

  static BlockStateInfo getBlockState(MinecraftServer s, BlockPosition pos, String dimension) {
    return onThread(
        s,
        () -> {
          ServerWorld w = world(s, dimension);
          if (w == null) {
            return null;
          }
          return blockState(w, new BlockPos(pos.x(), pos.y(), pos.z()));
        });
  }

  static String getBiome(MinecraftServer s, BlockPosition pos, String dimension) {
    return onThread(
        s,
        () -> {
          ServerWorld w = world(s, dimension);
          if (w == null) {
            return null;
          }
          BlockPos p = new BlockPos(pos.x(), pos.y(), pos.z());
          if (!w.getChunkManager().isChunkLoaded(p.getX() >> 4, p.getZ() >> 4)) {
            return null;
          }
          var entry = w.getBiome(p);
          Identifier id =
              w.getRegistryManager()
                  .getOrThrow(RegistryKeys.BIOME)
                  .getId(entry.value());
          return id == null ? entry.getIdAsString() : id.toString();
        });
  }

  static List<String> listDimensions(MinecraftServer s) {
    return onThread(
        s,
        () -> {
          List<String> out = new ArrayList<>();
          for (ServerWorld w : s.getWorlds()) {
            out.add(w.getRegistryKey().getValue().toString());
          }
          return out;
        });
  }

  static Map<String, Object> getDimension(MinecraftServer s, String id) {
    return onThread(
        s,
        () -> {
          ServerWorld w;
          if (id == null || id.isBlank()) {
            w = s.getOverworld();
          } else {
            Identifier identifier = Identifier.tryParse(id);
            if (identifier == null) {
              return Map.of();
            }
            w = s.getWorld(RegistryKey.of(RegistryKeys.WORLD, identifier));
            if (w == null) {
              return Map.of();
            }
          }
          Map<String, Object> out = new LinkedHashMap<>();
          out.put("id", w.getRegistryKey().getValue().toString());
          out.put("name", w.getRegistryKey().getValue().toString());
          out.put("time", w.getTimeOfDay());
          out.put("dayTime", w.getTimeOfDay());
          out.put("gameTime", w.getTime());
          out.put("raining", w.isRaining());
          out.put("thundering", w.isThundering());
          out.put("difficulty", w.getDifficulty().getName());
          out.put("minY", w.getBottomY());
          out.put("maxY", w.getHeight());
          out.put("players", w.getPlayers().size());
          out.put("seed", w.getSeed());
          return out;
        });
  }

  static boolean setBlockState(
      MinecraftServer s,
      String id,
      int x,
      int y,
      int z,
      String nbt,
      boolean replace,
      Map<String, String> properties,
      String fluidId) {
    return onThread(
        s,
        () -> {
          Identifier identifier = Identifier.tryParse(id);
          if (identifier == null) {
            throw new IllegalArgumentException("invalid block id: " + id);
          }
          net.minecraft.block.Block block = Registries.BLOCK.get(identifier);
          if (block == null) {
            throw new IllegalArgumentException("unknown block: " + id);
          }
          ServerWorld w = s.getOverworld();
          BlockPos pos = new BlockPos(x, y, z);
          if (!replace && !w.getBlockState(pos).isAir()) {
            return false;
          }
          BlockState state = block.getDefaultState();
          if (properties != null) {
            for (Map.Entry<String, String> e : properties.entrySet()) {
              state = applyProperty(state, e.getKey(), e.getValue());
            }
          }
          if (fluidId != null && !fluidId.isBlank()) {
            Identifier fluidKey = Identifier.tryParse(fluidId);
            if (fluidKey != null) {
              net.minecraft.fluid.Fluid fluid = Registries.FLUID.get(fluidKey);
              if (fluid != null) {
                for (var prop : state.getProperties()) {
                  if (prop.getName().equals("waterlogged") && prop.getType() == Boolean.class) {
                    @SuppressWarnings("unchecked")
                    net.minecraft.state.property.Property<Boolean> waterlogged =
                        (net.minecraft.state.property.Property<Boolean>) prop;
                    state = state.with(waterlogged, true);
                  }
                }
              }
            }
          }
          if (!w.setBlockState(pos, state, 3)) {
            return false;
          }
          NbtCompound compound = parseNbt(nbt);
          if (!compound.isEmpty()) {
            BlockEntity be = w.getBlockEntity(pos);
            if (be != null) {
              be.readComponentlessNbt(compound, w.getRegistryManager());
              be.markDirty();
            }
          }
          return true;
        });
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static BlockState applyProperty(BlockState state, String name, String value) {
    for (var property : state.getProperties()) {
      if (!property.getName().equals(name)) {
        continue;
      }
      if (property instanceof net.minecraft.state.property.EnumProperty enumProperty) {
        for (Object allowed : enumProperty.getValues()) {
          if (allowed.toString().equalsIgnoreCase(value)) {
            return (BlockState)
                ((net.minecraft.state.State) state)
                    .with(enumProperty, (Comparable) allowed);
          }
        }
      } else if (property instanceof net.minecraft.state.property.BooleanProperty booleanProperty) {
        return state.with(booleanProperty, Boolean.parseBoolean(value) || value.equals("1"));
      } else if (property instanceof net.minecraft.state.property.IntProperty intProperty) {
        try {
          int n = Integer.parseInt(value);
          if (intProperty.getValues().contains(n)) {
            return state.with(intProperty, n);
          }
        } catch (NumberFormatException ignored) {
          // fall through to no change
        }
      }
    }
    return state;
  }

  static boolean simulateUse(
      MinecraftServer s, String playerName, BlockPosition pos, String face, String hand, boolean sneaking) {
    return onThread(
        s,
        () -> {
          ServerPlayerEntity p = player(s, playerName);
          if (p == null) {
            return false;
          }
          ServerWorld w = p.getServerWorld();
          BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
          net.minecraft.util.math.Direction direction =
              net.minecraft.util.math.Direction.byName(face.toLowerCase(java.util.Locale.ROOT));
          if (direction == null) {
            direction = net.minecraft.util.math.Direction.NORTH;
          }
          boolean wasSneaking = p.isSneaking();
          p.setSneaking(sneaking);
          net.minecraft.util.Hand useHand =
              "off".equalsIgnoreCase(hand) || "offhand".equalsIgnoreCase(hand)
                  ? net.minecraft.util.Hand.OFF_HAND
                  : net.minecraft.util.Hand.MAIN_HAND;
          net.minecraft.util.hit.BlockHitResult hit =
              new net.minecraft.util.hit.BlockHitResult(
                  new net.minecraft.util.math.Vec3d(
                      blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5),
                  direction,
                  blockPos,
                  false);
          try {
            if ("off".equalsIgnoreCase(hand) || "offhand".equalsIgnoreCase(hand)) {
              return p.interactionManager.interactBlock(p, w, p.getOffHandStack(), useHand, hit)
                      .isAccepted()
                  || p.interactionManager.interactItem(p, w, p.getOffHandStack(), useHand).isAccepted();
            }
            return p.interactionManager.interactBlock(p, w, p.getMainHandStack(), useHand, hit)
                    .isAccepted()
                || p.interactionManager.interactItem(p, w, p.getMainHandStack(), useHand).isAccepted();
          } finally {
            p.setSneaking(wasSneaking);
          }
        });
  }

  // ------------------------------------------------------------------ registries, resources, reload

  @SuppressWarnings("unchecked")
  private static Registry<Object> registry(String registryId) {
    Identifier id = Identifier.tryParse(registryId);
    if (id == null) {
      return null;
    }
    return switch (id.toString()) {
      case "minecraft:item" -> (Registry<Object>) (Registry<?>) Registries.ITEM;
      case "minecraft:block" -> (Registry<Object>) (Registry<?>) Registries.BLOCK;
      case "minecraft:fluid" -> (Registry<Object>) (Registry<?>) Registries.FLUID;
      case "minecraft:entity_type" -> (Registry<Object>) (Registry<?>) Registries.ENTITY_TYPE;
      case "minecraft:status_effect", "minecraft:mob_effect" ->
          (Registry<Object>) (Registry<?>) Registries.STATUS_EFFECT;
      case "minecraft:sound_event" -> (Registry<Object>) (Registry<?>) Registries.SOUND_EVENT;
      case "minecraft:particle_type" -> (Registry<Object>) (Registry<?>) Registries.PARTICLE_TYPE;
      case "minecraft:potion" -> (Registry<Object>) (Registry<?>) Registries.POTION;
      case "minecraft:villager_profession" ->
          (Registry<Object>) (Registry<?>) Registries.VILLAGER_PROFESSION;
      case "minecraft:villager_type" -> (Registry<Object>) (Registry<?>) Registries.VILLAGER_TYPE;
      case "minecraft:point_of_interest_type" ->
          (Registry<Object>) (Registry<?>) Registries.POINT_OF_INTEREST_TYPE;
      case "minecraft:recipe_type" -> (Registry<Object>) (Registry<?>) Registries.RECIPE_TYPE;
      case "minecraft:recipe_serializer" ->
          (Registry<Object>) (Registry<?>) Registries.RECIPE_SERIALIZER;
      case "minecraft:attribute" -> (Registry<Object>) (Registry<?>) Registries.ATTRIBUTE;
      case "minecraft:block_entity_type" ->
          (Registry<Object>) (Registry<?>) Registries.BLOCK_ENTITY_TYPE;
      case "minecraft:screen_handler" -> (Registry<Object>) (Registry<?>) Registries.SCREEN_HANDLER;
      default -> null;
    };
  }

  static List<String> listRegistry(String registryId) {
    Registry<Object> registry = registry(registryId);
    if (registry == null) {
      return List.of();
    }
    List<String> out = new ArrayList<>();
    for (Identifier id : registry.getIds()) {
      out.add(id.toString());
    }
    java.util.Collections.sort(out);
    return out;
  }

  static Map<String, Object> getRegistryEntry(String registryId, String entryId) {
    Registry<Object> registry = registry(registryId);
    if (registry == null) {
      return null;
    }
    Identifier id = Identifier.tryParse(entryId);
    if (id == null || !registry.containsId(id)) {
      return null;
    }
    Object value = registry.get(id);
    if (value == null) {
      return null;
    }
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("id", id.toString());
    out.put("registry", registryId);
    out.put("rawId", registry.getRawId(value));
    out.put("type", value.getClass().getSimpleName());
    List<String> tags = new ArrayList<>();
    registry
        .getEntry(value)
        .streamTags()
        .forEach(tag -> tags.add(tag.id().toString()));
    out.put("tags", tags);
    return out;
  }

  private static net.minecraft.resource.ResourceType resourceType(String packType) {
    if (packType == null) {
      return net.minecraft.resource.ResourceType.SERVER_DATA;
    }
    String lower = packType.toLowerCase(java.util.Locale.ROOT);
    if (lower.equals("assets") || lower.equals("client") || lower.equals("client_resources")) {
      return net.minecraft.resource.ResourceType.CLIENT_RESOURCES;
    }
    return net.minecraft.resource.ResourceType.SERVER_DATA;
  }

  private static Identifier resourceId(String packType, String id) {
    Identifier parsed = Identifier.tryParse(id);
    if (parsed != null) {
      return parsed;
    }
    String directory = resourceType(packType).getDirectory();
    String path = id;
    if (path.startsWith(directory + "/")) {
      path = path.substring(directory.length() + 1);
    }
    int slash = path.indexOf('/');
    return slash < 0 ? null : Identifier.tryParse(path);
  }

  static boolean hasResource(MinecraftServer s, String packType, String id) {
    ResourceManager manager = s.getResourceManager();
    Identifier identifier = resourceId(packType, id);
    return identifier != null && manager.getResource(identifier).isPresent();
  }

  static String readResource(MinecraftServer s, String packType, String id) {
    ResourceManager manager = s.getResourceManager();
    Identifier identifier = resourceId(packType, id);
    if (identifier == null) {
      return null;
    }
    java.util.Optional<Resource> resource = manager.getResource(identifier);
    if (resource.isEmpty()) {
      return null;
    }
    try (BufferedReader reader = resource.get().getReader()) {
      StringBuilder sb = new StringBuilder();
      String line;
      while ((line = reader.readLine()) != null) {
        sb.append(line).append('\n');
      }
      return sb.toString();
    } catch (java.io.IOException e) {
      return null;
    }
  }

  static List<String> listResources(MinecraftServer s, String packType, String prefix) {
    ResourceManager manager = s.getResourceManager();
    List<String> out = new ArrayList<>();
    for (String namespace : manager.getAllNamespaces()) {
      String start = prefix == null || prefix.isBlank() ? "" : prefix;
      for (Identifier id : manager.findResources(namespace, path -> true).keySet()) {
        String full = id.toString();
        if (start.isEmpty() || full.contains(start)) {
          out.add(full);
        }
      }
    }
    java.util.Collections.sort(out);
    return out;
  }

  static Map<String, Object> getRecipe(MinecraftServer s, String recipeId) {
    Identifier id = Identifier.tryParse(recipeId);
    if (id == null) {
      return null;
    }
    RegistryKey<net.minecraft.recipe.Recipe<?>> key =
        RegistryKey.of(RegistryKeys.RECIPE, id);
    java.util.Optional<net.minecraft.recipe.RecipeEntry<?>> entry =
        s.getRecipeManager().get(key);
    if (entry.isEmpty()) {
      return null;
    }
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("id", recipeId);
    net.minecraft.recipe.Recipe<?> recipe = entry.get().value();
    Identifier type = Registries.RECIPE_TYPE.getId(recipe.getType());
    out.put("type", type == null ? recipe.getType().toString() : type.toString());
    out.put("serializer", recipe.getSerializer().toString());
    out.put("class", recipe.getClass().getSimpleName());
    return out;
  }

  static List<String> listRecipes(MinecraftServer s) {
    List<String> out = new ArrayList<>();
    for (net.minecraft.recipe.RecipeEntry<?> entry : s.getRecipeManager().values()) {
      out.add(entry.id().getValue().toString());
    }
    java.util.Collections.sort(out);
    return out;
  }

  static Map<String, Object> getLootTable(MinecraftServer s, String id) {
    Identifier identifier = Identifier.tryParse(id);
    if (identifier == null) {
      return null;
    }
    var table =
        s.getReloadableRegistries()
            .getLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, identifier));
    if (table == null || table == net.minecraft.loot.LootTable.EMPTY) {
      return null;
    }
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("id", id);
    out.put("type", table.getType().toString());
    return out;
  }

  static Map<String, Object> getTags(MinecraftServer s, String registryId, String tagId) {
    Registry<Object> registry = registry(registryId);
    if (registry == null) {
      return Map.of();
    }
    Map<String, Object> out = new LinkedHashMap<>();
    registry
        .streamTags()
        .forEach(
            (RegistryEntryList.Named<Object> named) -> {
              Identifier id = named.getTag().id();
              if (tagId != null && !id.toString().equals(tagId)) {
                return;
              }
              List<String> entries = new ArrayList<>();
              named
                  .stream()
                  .forEach(
                      entry -> {
                        Identifier entryId = registry.getId(entry.value());
                        if (entryId != null) {
                          entries.add(entryId.toString());
                        }
                      });
              out.put(id.toString(), entries);
            });
    return out;
  }

  private static volatile boolean reloading;

  static boolean isReloading(MinecraftServer s) {
    return reloading;
  }

  static boolean startReload(MinecraftServer s) {
    if (reloading) {
      return false;
    }
    reloading = true;
    try {
      s.reloadResources(s.getDataPackManager().getEnabledIds())
          .whenComplete((v, t) -> reloading = false);
      return true;
    } catch (RuntimeException e) {
      reloading = false;
      return false;
    }
  }

  private static NbtCompound parseNbt(String nbt) {
    if (nbt == null || nbt.isEmpty()) {
      return new NbtCompound();
    }
    try {
      return NbtHelper.fromNbtProviderString(nbt);
    } catch (CommandSyntaxException e) {
      throw new IllegalArgumentException("invalid NBT: " + e.getMessage(), e);
    }
  }

  private static Map<String, Object> nbtToMap(NbtCompound compound) {
    Map<String, Object> out = new LinkedHashMap<>();
    for (String key : compound.getKeys()) {
      out.put(key, nbtValue(compound.get(key)));
    }
    return out;
  }

  private static Object nbtValue(NbtElement el) {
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
    if (el instanceof NbtCompound c) {
      return nbtToMap(c);
    }
    if (el instanceof net.minecraft.nbt.NbtList l) {
      List<Object> out = new ArrayList<>();
      for (NbtElement e : l) {
        out.add(nbtValue(e));
      }
      return out;
    }
    return null;
  }
}
//?}
