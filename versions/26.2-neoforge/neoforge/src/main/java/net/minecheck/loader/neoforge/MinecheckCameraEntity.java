package net.minecheck.loader.neoforge;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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
    super(EntityTypes.MARKER, level);
    setNoGravity(true);
    this.noPhysics = true;
  }

  @Override
  public void tick() {}

  /** Nothing can hurt a camera: 1.21.2 made hurtServer abstract on Entity. */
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

  /** 1.21.6 moved entity persistence onto the value views. */
  @Override
  protected void readAdditionalSaveData(ValueInput input) {}

  @Override
  protected void addAdditionalSaveData(ValueOutput output) {}
}
