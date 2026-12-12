//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21.4 {
package net.minecheck.platform.yarn;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.world.World;
//? if 1.14.4 || 1.15.2 || 1.16.4 {
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Packet;
//?}
//? if 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 {
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
//?}
//? if 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21.4 {
import net.minecraft.nbt.NbtCompound;
//?}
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
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 {
    super(EntityType.ARMOR_STAND, world);
//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21.4 {
    super(EntityType.MARKER, world);
//?}
    setNoGravity(true);
    this.noClip = true;
  }

  @Override
  public void tick() {}

  /**
   * Never sent anywhere: the camera exists on one client and has no server counterpart. Vanilla
   * declares this abstract on {@code Entity}, so it has to be answered even when the answer is
   * "impossible".
   */
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 {
  @Override
  public Packet<?> createSpawnPacket() {
    throw new UnsupportedOperationException("the camera entity is client-only");
  }

//?}
//? if 1.21.4 {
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
//? if 1.14.4 || 1.15.2 || 1.16.4 {
  public void writeCustomDataToTag(CompoundTag nbt) {}
//?}
//? if 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21.4 {
  public void writeCustomDataToNbt(NbtCompound nbt) {}
//?}

  @Override
//? if 1.14.4 || 1.15.2 || 1.16.4 {
  public void readCustomDataFromTag(CompoundTag nbt) {}
//?}
//? if 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21.4 {
  public void readCustomDataFromNbt(NbtCompound nbt) {}
//?}

  /** No tracked data: the camera has no state a client and server would need to agree on. */
  @Override
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
  protected void initDataTracker() {}
//?}
//? if 1.21.4 {
  protected void initDataTracker(net.minecraft.entity.data.DataTracker.Builder builder) {}
//?}
}
//?}
