package net.minecheck.common.checkpoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

final class CheckpointTest {

  /** A live world in a handful of fields; the checkpoint should see only what it declared. */
  private static final class FakeOps implements CheckpointOps {
    byte[] region = new byte[] {1, 2, 3};
    String player = "Pos:[0.0d,64.0d,0.0d]";
    final Map<String, String> rules = new LinkedHashMap<>(Map.of("randomTickSpeed", "3"));
    Long time = 6000L;
    String weather = "clear";

    @Override
    public byte[] captureRegion(Region region, boolean entities) {
      return this.region.clone();
    }

    @Override
    public void restoreRegion(Region region, boolean entities, byte[] structure) {
      this.region = structure.clone();
    }

    @Override
    public String playerNbt() {
      return player;
    }

    @Override
    public boolean restorePlayerNbt(String snbt) {
      player = snbt;
      return true;
    }

    @Override
    public Map<String, String> gameRules() {
      return Map.copyOf(rules);
    }

    @Override
    public boolean setGameRule(String name, String value) {
      rules.put(name, value);
      return true;
    }

    @Override
    public Long worldTime() {
      return time;
    }

    @Override
    public boolean setWorldTime(long ticks) {
      time = ticks;
      return true;
    }

    @Override
    public String weather() {
      return weather;
    }

    @Override
    public boolean setWeather(String weather) {
      this.weather = weather;
      return true;
    }
  }

  @Test
  void aCapturedCheckpointMatchesItselfAndRestoresEveryDeclaredPiece() {
    FakeOps ops = new FakeOps();
    Checkpoint checkpoint =
        Checkpoint.capture("arena", Region.of(0, 60, 0, 4, 3, 4), true, true, true, ops);

    assertTrue(checkpoint.matches(ops));
    assertEquals("arena", checkpoint.name());

    ops.region = new byte[] {9};
    ops.player = "Pos:[10.0d,64.0d,10.0d]";
    ops.rules.put("randomTickSpeed", "99");
    ops.time = 18000L;
    ops.weather = "rain";

    assertFalse(checkpoint.matches(ops));
    assertTrue(checkpoint.apply(ops));
    assertTrue(checkpoint.matches(ops));
    assertEquals("3", ops.rules.get("randomTickSpeed"));
    assertEquals(6000L, ops.time);
    assertEquals("clear", ops.weather);
  }

  @Test
  void aDifferenceInsideAListOfCompoundsIsNamedWithoutStalling() {
    // A 1.9-1.12 NBT string writes each list element as "index:value":
    // "Attributes:[0:{Base:20.0d,Name:"generic.maxHealth"},1:{...}]". Read as part of the value,
    // the "0:" makes the scalar rule swallow "0:{Base:20.0d" and stop at the element's own comma,
    // which leaves the walk sitting on the element's closing brace with nothing left to consume.
    // It spun there for the whole run instead of returning a message.
    FakeOps ops = new FakeOps();
    ops.player =
        "{Health:20.0f,Attributes:[0:{Base:20.0d,Name:\"generic.maxHealth\"},"
            + "1:{Base:0.0d,Name:\"generic.knockbackResistance\"}],Pos:[0:0.0d,1:64.0d,2:0.0d]}";
    Checkpoint checkpoint = Checkpoint.capture("arena", null, false, true, false, ops);

    ops.player = ops.player.replace("Base:20.0d", "Base:19.0d");
    String diff =
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> checkpoint.differenceSummary(ops));

    assertTrue(diff.contains("Attributes[0].Base"), diff);
  }

  @Test
  void aDifferenceInsideAnIndexedListOfScalarsIsNamedByItsElement() {
    FakeOps ops = new FakeOps();
    ops.player = "{Pos:[0:0.0d,1:64.0d,2:0.0d]}";
    Checkpoint checkpoint = Checkpoint.capture("arena", null, false, true, false, ops);

    ops.player = "{Pos:[0:0.0d,1:65.0d,2:0.0d]}";
    String diff = checkpoint.differenceSummary(ops);

    assertTrue(diff.contains("Pos[1]"), diff);
  }

  @Test
  void theWorldClockMayTickBetweenACaptureAndItsReadBack() {
    FakeOps ops = new FakeOps();
    Checkpoint checkpoint = Checkpoint.capture("arena", null, false, false, true, ops);

    // A read-back a tick later is the clock moving, not a difference: the world keeps running while
    // the state is read, and a restore settles for a few ticks before it is compared.
    ops.time = 6001L;
    assertTrue(checkpoint.matches(ops), checkpoint.differenceSummary(ops));

    // A script's own time change still differs by hours and is still noticed.
    ops.time = 18000L;
    assertFalse(checkpoint.matches(ops));
  }

  @Test
  void aPlayerDifferenceNamesTheFieldItIsIn() {
    FakeOps ops = new FakeOps();
    // The shape 1.4.7 actually differs in: an attribute modifier's UUID, deep inside two lists.
    ops.player =
        "{Attributes:[{Name:\"generic.movementSpeed\",Modifiers:[{UUIDMost:1L,UUIDLeast:2L}]}],"
            + "Pos:[0.0d,64.0d,0.0d]}";
    Checkpoint checkpoint = Checkpoint.capture("arena", null, false, true, false, ops);

    ops.player = ops.player.replace("UUIDMost:1L", "UUIDMost:0L");

    String summary = checkpoint.differenceSummary(ops);
    assertNotNull(summary);
    assertTrue(summary.contains("Attributes[0].Modifiers[0].UUIDMost"), summary);
  }

  @Test
  void applyingAnAlreadyMatchingCheckpointIsANoOp() {
    FakeOps ops = new FakeOps();
    Checkpoint checkpoint =
        Checkpoint.capture("arena", Region.of(0, 60, 0, 1, 1, 1), false, false, false, ops);
    byte[] before = ops.region.clone();

    assertTrue(checkpoint.apply(ops));
    assertEquals(new String(before), new String(ops.region));
  }

  @Test
  void theDigestIsStableAndChangesWithTheCapturedState() {
    FakeOps ops = new FakeOps();
    Checkpoint first =
        Checkpoint.capture("arena", Region.of(0, 60, 0, 1, 1, 1), false, true, true, ops);
    Checkpoint again =
        Checkpoint.capture("arena", Region.of(0, 60, 0, 1, 1, 1), false, true, true, ops);
    assertEquals(first.digest(), again.digest());

    ops.time = 12000L;
    Checkpoint later =
        Checkpoint.capture("arena", Region.of(0, 60, 0, 1, 1, 1), false, true, true, ops);
    assertNotEquals(first.digest(), later.digest());
  }

  @Test
  void aRegionIsAtMostFortyEightBlocksOnEachAxis() {
    assertThrows(IllegalArgumentException.class, () -> Region.of(0, 0, 0, 49, 1, 1));
    assertEquals(48, Region.of(0, 0, 0, 48, 48, 48).sizeX());
  }

  @Test
  void twoCornersAreNormalizedWhicheverOrderTheyAreGivenIn() {
    Region region = Region.between(5, 70, 5, 2, 60, 1);
    assertEquals(2, region.minX());
    assertEquals(60, region.minY());
    assertEquals(1, region.minZ());
    assertEquals(4, region.sizeX());
    assertEquals(11, region.sizeY());
    assertEquals(5, region.sizeZ());
  }

  @Test
  void aDeclarationWithNoPiecesIsRejected() {
    FakeOps ops = new FakeOps();
    assertThrows(
        CheckpointException.class,
        () -> Checkpoint.capture("empty", null, false, false, false, ops));
  }
}
