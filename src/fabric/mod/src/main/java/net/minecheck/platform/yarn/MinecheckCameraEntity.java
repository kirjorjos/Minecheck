package net.minecheck.platform.yarn;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
/**
 * The client-only entity the camera looks through.
 *
 * <p>Its tick does nothing, on purpose: the platform moves it from the client tick hook, and no
 * vanilla system — gravity, fluid, collision, block effects — may alter where the camera is. A
 * marker type is used because the entity is never rendered and never sent to a server; everything
 * the renderer reads (position, rotation and the previous position it interpolates from) is written
 * by {@link YarnCameraPlatform}.
 */
final class MinecheckCameraEntity extends Entity {

  MinecheckCameraEntity(World world) {
    super(EntityType.MARKER, world);
    setNoGravity(true);
    this.noClip = true;
  }

  @Override
  public void tick() {}

  /** Nothing can hurt a camera: 1.21.2 made damage abstract on Entity. */
//? if 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  @Override
  public boolean damage(
      net.minecraft.server.world.ServerWorld world,
      net.minecraft.entity.damage.DamageSource source,
      float amount) {
    return false;
  }

//?}
  /** Nothing worth saving: the pose lives in the platform and is rebuilt on attach. */
  @Override
//? if 1.21 || 1.21.1 || 1.21.4 {
  public void writeCustomDataToNbt(NbtCompound nbt) {}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  protected void writeCustomData(net.minecraft.storage.WriteView view) {}
//?}

  @Override
//? if 1.21 || 1.21.1 || 1.21.4 {
  public void readCustomDataFromNbt(NbtCompound nbt) {}
//?}
//? if 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 {
  protected void readCustomData(net.minecraft.storage.ReadView view) {}
//?}

  /** No tracked data: the camera has no state a client and server would need to agree on. */
  @Override
  protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {}
}
