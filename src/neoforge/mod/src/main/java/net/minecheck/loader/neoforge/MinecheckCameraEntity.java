package net.minecheck.loader.neoforge;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 {
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
//? if 26.2 || 26.3 {
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}
/**
 * The client-only entity the camera looks through, on the mojmap side.
 *
 * <p>Its tick does nothing, on purpose: the platform moves it from the client tick hook, and no
 * vanilla system — gravity, fluid, collision, block effects — may alter where the camera is. A
 * marker type is used because the entity is never rendered and never sent to a server; everything
 * the renderer reads is written by {@link NeoForgeCameraPlatform}.
 */
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(Level level) {
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 {
    super(EntityType.MARKER, level);
//?}
//? if 26.2 || 26.3 {
    super(EntityTypes.MARKER, level);
//?}
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  /** Nothing can hurt a camera: 1.21.2 made hurtServer abstract on Entity. */
//? if 1.20.1 || 1.20.4 {
  @Override
  protected void defineSynchedData() {}

//?}
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  @Override
  public boolean hurtServer(
      net.minecraft.server.level.ServerLevel level,
      net.minecraft.world.damagesource.DamageSource source,
      float amount) {
    return false;
  }

//?}
  @Override
//? if 1.20.1 || 1.20.4 {
  protected void readAdditionalSaveData(CompoundTag tag) {}
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  protected void defineSynchedData(
      net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}
//?}

  @Override
//? if 1.20.1 || 1.20.4 {
  protected void addAdditionalSaveData(CompoundTag tag) {}
//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
  protected void readAdditionalSaveData(CompoundTag tag) {}

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
  protected void readAdditionalSaveData(ValueInput input) {}

  @Override
  protected void addAdditionalSaveData(ValueOutput output) {}
//?}
}
