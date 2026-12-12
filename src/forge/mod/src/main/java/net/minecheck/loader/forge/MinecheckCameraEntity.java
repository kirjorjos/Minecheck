package net.minecheck.loader.forge;
//? if 1.4.7 {
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
//?}
//? if 1.7.10 {
import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
//?}
//? if 1.12 || 1.12.2 {
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 {
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 {
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
//? if 26.2 || 26.3 {
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
/**
 * The client-only entity the camera looks through, on the Forge 1.4.7 side.
 *
 * <p>Its tick does nothing, on purpose: the platform moves it from the client tick hook, and no
 * vanilla system — gravity, fluid, collision, block effects — may alter where the camera is. {@code
 * noClip} is set instead of a no-gravity flag, which this line does not have in the form the newer
 * lines use.
 *
 * <p>It is a player entity because that is what this line's renderer looks through. The client
 * holds its view entity in a field declared as a living entity, and the world renderer casts that
 * field to a player for the field of view, so anything else fails the first time a frame is drawn
 * with the camera attached. 1.4.7 identifies a player by a plain username, so that is what it
 * carries.
 *
 * <p>Nothing about it is a player in any other sense: it is invisible, never ticked, never sent to
 * a server, and everything the renderer reads is written by {@link ForgeCameraPlatform}.
 */
  // ------------------------------------------------------------------ command source
    // Nothing is listening to the camera: it is a viewpoint, not a speaker.
//? if 1.4.7 {
final class MinecheckCameraEntity extends EntityPlayer {

  MinecheckCameraEntity(World world) {
    super(world);
    this.username = "MinecheckCamera";
    this.noClip = true;
    this.entityId = ForgeCameraPlatform.CAMERA_ENTITY_ID;
  }

  @Override
  protected void entityInit() {
    super.entityInit();
  }

  @Override
  public void onUpdate() {}

  @Override
  public void readEntityFromNBT(NBTTagCompound tag) {}

  @Override
  public void writeEntityToNBT(NBTTagCompound tag) {}


  @Override
  public String getCommandSenderName() {
    return "MinecheckCamera";
  }

  @Override
  public void sendChatToPlayer(String message) {
  }

  @Override
  public String translateString(String key, Object... args) {
    return key;
  }

  @Override
  public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
    return false;
  }

  @Override
  public ChunkCoordinates getPlayerCoordinates() {
    return new ChunkCoordinates(
        (int) Math.floor(posX), (int) Math.floor(posY), (int) Math.floor(posZ));
  }
}
//?}
//? if 1.7.10 {
final class MinecheckCameraEntity extends EntityPlayer {

  private static final GameProfile PROFILE =
      new GameProfile(new java.util.UUID(0L, 0L), "MinecheckCamera");

  MinecheckCameraEntity(World world) {
    super(world, PROFILE);
    this.noClip = true;
    setInvisible(true);
  }

  @Override
  protected void entityInit() {
    super.entityInit();
  }

  @Override
  public void onUpdate() {}

  @Override
  public int getEntityId() {
    return ForgeCameraPlatform.CAMERA_ENTITY_ID;
  }

  @Override
  public void readEntityFromNBT(NBTTagCompound tag) {}

  @Override
  public void writeEntityToNBT(NBTTagCompound tag) {}


  @Override
  public String getCommandSenderName() {
    return "MinecheckCamera";
  }

  @Override
  public void addChatMessage(net.minecraft.util.IChatComponent message) {
  }

  @Override
  public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
    return false;
  }

  @Override
  public net.minecraft.util.ChunkCoordinates getCommandSenderPosition() {
    return new net.minecraft.util.ChunkCoordinates(
        (int) Math.floor(posX), (int) Math.floor(posY), (int) Math.floor(posZ));
  }
}
//?}
//? if 1.8 {
final class MinecheckCameraEntity extends EntityPlayer {

  private static final GameProfile PROFILE =
      new GameProfile(new java.util.UUID(0L, 0L), "MinecheckCamera");

  MinecheckCameraEntity(World world) {
    super(world, PROFILE);
    this.noClip = true;
    setInvisible(true);
  }

  @Override
  protected void entityInit() {
    super.entityInit();
  }

  @Override
  public void onUpdate() {}

  @Override
  public boolean isSpectator() {
    return false;
  }

  @Override
  public int getEntityId() {
    return ForgeCameraPlatform.CAMERA_ENTITY_ID;
  }

  @Override
  public void readEntityFromNBT(NBTTagCompound tag) {}

  @Override
  public void writeEntityToNBT(NBTTagCompound tag) {}


  @Override
  public String getCommandSenderName() {
    return "MinecheckCamera";
  }

  @Override
  public void addChatMessage(IChatComponent message) {
  }

  @Override
  public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
    return false;
  }

  @Override
  public BlockPos getPosition() {
    return new BlockPos((int) Math.floor(posX), (int) Math.floor(posY), (int) Math.floor(posZ));
  }
}
//?}
//? if 1.8.8 || 1.8.9 {
final class MinecheckCameraEntity extends EntityPlayer {

  private static final GameProfile PROFILE =
      new GameProfile(new java.util.UUID(0L, 0L), "MinecheckCamera");

  MinecheckCameraEntity(World world) {
    super(world, PROFILE);
    this.noClip = true;
    setInvisible(true);
  }

  @Override
  protected void entityInit() {
    super.entityInit();
  }

  @Override
  public void onUpdate() {}

  @Override
  public boolean isSpectator() {
    return false;
  }

  @Override
  public int getEntityId() {
    return ForgeCameraPlatform.CAMERA_ENTITY_ID;
  }

  @Override
  public void readEntityFromNBT(NBTTagCompound tag) {}

  @Override
  public void writeEntityToNBT(NBTTagCompound tag) {}


  @Override
  public String getName() {
    return "MinecheckCamera";
  }

  @Override
  public void addChatMessage(IChatComponent message) {
  }

  @Override
  public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
    return false;
  }

  @Override
  public BlockPos getPosition() {
    return new BlockPos((int) Math.floor(posX), (int) Math.floor(posY), (int) Math.floor(posZ));
  }
}
//?}
//? if 1.9 || 1.9.4 {
final class MinecheckCameraEntity extends EntityPlayer {

  private static final GameProfile PROFILE =
      new GameProfile(new java.util.UUID(0L, 0L), "MinecheckCamera");

  MinecheckCameraEntity(World world) {
    super(world, PROFILE);
    this.noClip = true;
    setInvisible(true);
  }

  @Override
  protected void entityInit() {
    super.entityInit();
  }

  @Override
  public void onUpdate() {}

  @Override
  public boolean isSpectator() {
    return false;
  }

  @Override
  public boolean isCreative() {
    return false;
  }

  @Override
  public int getEntityId() {
    return ForgeCameraPlatform.CAMERA_ENTITY_ID;
  }

  @Override
  public void readEntityFromNBT(NBTTagCompound tag) {}

  @Override
  public void writeEntityToNBT(NBTTagCompound tag) {}


  @Override
  public String getName() {
    return "MinecheckCamera";
  }

  @Override
  public void addChatMessage(ITextComponent message) {
  }

  @Override
  public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
    return false;
  }

  @Override
  public BlockPos getPosition() {
    return new BlockPos((int) Math.floor(posX), (int) Math.floor(posY), (int) Math.floor(posZ));
  }
}
//?}
//? if 1.10.2 || 1.11 || 1.11.2 {
final class MinecheckCameraEntity extends EntityPlayer {

  private static final GameProfile PROFILE =
      new GameProfile(new java.util.UUID(0L, 0L), "MinecheckCamera");

  MinecheckCameraEntity(World world) {
    super(world, PROFILE);
    this.noClip = true;
    setInvisible(true);
  }

  @Override
  protected void entityInit() {
    super.entityInit();
  }

  @Override
  public void onUpdate() {}

  @Override
  public boolean isSpectator() {
    return false;
  }

  public boolean isCreative() {
    return false;
  }

  @Override
  public int getEntityId() {
    return ForgeCameraPlatform.CAMERA_ENTITY_ID;
  }

  @Override
  public void readEntityFromNBT(NBTTagCompound tag) {}

  @Override
  public void writeEntityToNBT(NBTTagCompound tag) {}


  @Override
  public String getName() {
    return "MinecheckCamera";
  }

  @Override
  public void sendMessage(ITextComponent message) {
  }

  @Override
  public boolean canUseCommand(int permissionLevel, String command) {
    return false;
  }

  @Override
  public BlockPos getPosition() {
    return new BlockPos((int) Math.floor(posX), (int) Math.floor(posY), (int) Math.floor(posZ));
  }
}
//?}
//? if 1.12 || 1.12.2 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(World world) {
    super(world);
    setSize(0.1f, 0.1f);
    this.noClip = true;
  }

  @Override
  protected void entityInit() {}

  @Override
  public void onUpdate() {}

  @Override
  protected void readEntityFromNBT(NBTTagCompound tag) {}

  @Override
  protected void writeEntityToNBT(NBTTagCompound tag) {}
}
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
    super(EntityType.ARMOR_STAND, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  @Override
  public Packet<?> getAddEntityPacket() {
    throw new UnsupportedOperationException("the camera entity is client-only");
  }

  @Override
  protected void defineSynchedData() {}

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {}

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {}
}
//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
    super(EntityType.MARKER, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  @Override
  public Packet<?> getAddEntityPacket() {
    throw new UnsupportedOperationException("the camera entity is client-only");
  }

  @Override
  protected void defineSynchedData() {}

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {}

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {}
}
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
    super(EntityType.MARKER, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  @Override
  protected void defineSynchedData() {}

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {}

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {}
}
//?}
//? if 1.21 || 1.21.1 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
    super(EntityType.MARKER, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  @Override
  protected void defineSynchedData(
      net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {}

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {}
}
//?}
//? if 1.21.4 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
    super(EntityType.MARKER, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  @Override
  public boolean hurtServer(
      net.minecraft.server.level.ServerLevel level,
      net.minecraft.world.damagesource.DamageSource source,
      float amount) {
    return false;
  }

  @Override
  protected void defineSynchedData(
      net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {}

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {}
}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
    super(EntityType.MARKER, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  @Override
  public boolean hurtServer(
      net.minecraft.server.level.ServerLevel level,
      net.minecraft.world.damagesource.DamageSource source,
      float amount) {
    return false;
  }

  @Override
  protected void defineSynchedData(
      net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

  @Override
  protected void readAdditionalSaveData(ValueInput input) {}

  @Override
  protected void addAdditionalSaveData(ValueOutput output) {}
}
//?}
//? if 26.2 || 26.3 {
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
    super(EntityTypes.MARKER, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  @Override
  public boolean hurtServer(
      net.minecraft.server.level.ServerLevel level,
      net.minecraft.world.damagesource.DamageSource source,
      float amount) {
    return false;
  }

  @Override
  protected void defineSynchedData(
      net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

  @Override
  protected void readAdditionalSaveData(ValueInput input) {}

  @Override
  protected void addAdditionalSaveData(ValueOutput output) {}
}
//?}
